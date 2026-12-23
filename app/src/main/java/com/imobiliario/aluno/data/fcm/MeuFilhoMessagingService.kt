package com.imobiliario.aluno.data.fcm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.util.Log
import android.provider.Settings
import android.net.Uri
import android.graphics.Typeface
import android.graphics.Paint
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Bitmap
import androidx.core.app.NotificationCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.imobiliario.aluno.BuildConfig
import com.imobiliario.aluno.MainActivity
import com.imobiliario.aluno.R
import com.imobiliario.aluno.data.repository.FcmTokenRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MeuFilhoMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "MeuFilhoFcm"
        private const val CHANNEL_ID = "pautaa_notificacoes"
    }

    private val escopo = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val tokenRepository = FcmTokenRepository()

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        registrarTokenNoBackend(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val dados = message.data
        val codigoAluno = dados["codigoAluno"]
        if (codigoAluno.isNullOrBlank()) {
            logAvisoDebug("Push recebido sem codigoAluno no payload — ignorado")
            return
        }

        val titulo = message.notification?.title ?: dados["titulo"] ?: "Notas atualizadas"
        val corpo = message.notification?.body ?: dados["corpo"] ?: "Confira as notas atualizadas no app."

        exibirNotificacaoSistema(titulo, corpo, codigoAluno, dados["valorNota"])
    }

    private fun registrarTokenNoBackend(token: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            logAvisoDebug("Token FCM recebido antes do login — será registado após entrarComGoogle")
            return
        }
        escopo.launch { tokenRepository.registrar(token) }
    }

    private fun exibirNotificacaoSistema(titulo: String, corpo: String, codigoAluno: String, valorNota: String?) {
        criarCanalSeNecessario()

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("codigoAluno", codigoAluno)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            codigoAluno.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Botão "Compartilhar": abre o menu de partilha do Android
        val partilhar = Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "$titulo\n$corpo"),
            "Compartilhar"
        )
        // Botão "Silenciar": abre as definições deste canal, onde se desliga o som
        val silenciar = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                .putExtra(Settings.EXTRA_CHANNEL_ID, CHANNEL_ID)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
        }
        fun acao(codigo: Int, destino: Intent) = PendingIntent.getActivity(
            this, codigo, destino, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val id = System.currentTimeMillis().toInt()

        val notificacao = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable._000327606)
            .setContentTitle(titulo)
            .setContentText(corpo)
            .setLargeIcon(valorNota?.takeIf { it.isNotBlank() }?.let { iconeDaNota(it) })
            .addAction(0, "Compartilhar", acao(id, partilhar))
            .addAction(0, "Silenciar", acao(id + 1, silenciar))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(id, notificacao)
    }

    /** Círculo com a nota, no lugar da foto: verde se positiva, vermelho se abaixo de 10. */
    private fun iconeDaNota(valor: String): Bitmap {
        val lado = 192
        val bitmap = Bitmap.createBitmap(lado, lado, Bitmap.Config.ARGB_8888)
        val tela = Canvas(bitmap)
        val tinta = Paint(Paint.ANTI_ALIAS_FLAG)
        val numero = valor.replace(',', '.').toFloatOrNull()
        tinta.color = if (numero != null && numero < 10f) 0xFFFF4B4B.toInt() else 0xFF58CC02.toInt()
        tela.drawCircle(lado / 2f, lado / 2f, lado / 2f, tinta)
        tinta.color = Color.WHITE
        tinta.textAlign = Paint.Align.CENTER
        tinta.typeface = Typeface.DEFAULT_BOLD
        tinta.textSize = if (valor.length > 2) 64f else 96f
        tela.drawText(valor, lado / 2f, lado / 2f - (tinta.ascent() + tinta.descent()) / 2f, tinta)
        return bitmap
    }

    private fun criarCanalSeNecessario() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val canal = NotificationChannel(
            CHANNEL_ID,
            "Notas Atualizadas",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisos de novas notas lançadas pelos professores"
            enableLights(true)
            enableVibration(true)
        }
        manager.createNotificationChannel(canal)
    }

    private fun logAvisoDebug(mensagem: String) {
        if (BuildConfig.DEBUG) Log.w(TAG, mensagem)
    }
}
