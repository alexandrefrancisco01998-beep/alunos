package com.imobiliario.aluno.data.fcm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.util.Log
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

        exibirNotificacaoSistema(titulo, corpo, codigoAluno)
    }

    private fun registrarTokenNoBackend(token: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            logAvisoDebug("Token FCM recebido antes do login — será registado após entrarComGoogle")
            return
        }
        escopo.launch { tokenRepository.registrar(token) }
    }

    private fun exibirNotificacaoSistema(titulo: String, corpo: String, codigoAluno: String) {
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

        val notificacao = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable._000327606)
            .setContentTitle(titulo)
            .setContentText(corpo)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(System.currentTimeMillis().toInt(), notificacao)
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
