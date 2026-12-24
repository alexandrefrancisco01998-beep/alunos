package com.imobiliario.aluno.data.repository

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.ktx.functions
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.FirebaseMessaging
import com.imobiliario.aluno.BuildConfig
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Registra o token FCM no backend.
 *
 * A Cloud Function registrarFcmToken grava o token em:
 *
 * Firestore
 * users/{uid}/fcmToken
 *
 * É chamado:
 *  - logo após o login;
 *  - sempre que o Firebase gerar um novo token.
 */
class FcmTokenRepository(
    private val functions: FirebaseFunctions =
        Firebase.functions("us-central1")
) {

    companion object {
        private const val TAG = "FcmTokenRepository"

        // Reenvia o mesmo token no máximo uma vez por dia.
        private const val VALIDADE_MS = 24 * 60 * 60 * 1000L
    }

    // Último envio com sucesso, guardado mesmo depois de a app fechar.
    private val prefs
        get() = FirebaseApp.getInstance().applicationContext
            .getSharedPreferences("fcm_registo", Context.MODE_PRIVATE)

    suspend fun registrarTokenAtual() {
        try {
            val token = FirebaseMessaging.getInstance().token.await()
            registrar(token)
        } catch (e: Exception) {
            logAvisoDebug(
                "Falha ao obter/registar token FCM: ${e.message}"
            )
        }
    }

    suspend fun registrar(token: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val chave = "$uid|$token"
        val idade = System.currentTimeMillis() - prefs.getLong("quando", 0L)
        if (prefs.getString("chave", null) == chave && idade in 0 until VALIDADE_MS) return
        try {
            functions
                .getHttpsCallable("registrarFcmToken")
                .call(
                    hashMapOf(
                        "fcmToken" to token
                    )
                )
                .await()

            prefs.edit()
                .putString("chave", chave)
                .putLong("quando", System.currentTimeMillis())
                .apply()
            logAvisoDebug("Token FCM registado com sucesso.")

        } catch (e: Exception) {
            logAvisoDebug(
                "Falha ao registar token FCM: ${e.message}"
            )
        }
    }

    /** Invalida o token no logout. Offline pode falhar: não bloqueia a saída. */
    suspend fun apagarToken() {
        prefs.edit().clear().apply()
        try {
            withTimeoutOrNull(5_000) { FirebaseMessaging.getInstance().deleteToken().await() }
        } catch (e: Exception) {
            logAvisoDebug("Falha ao apagar token FCM: ${e.message}")
        }
    }

    private fun logAvisoDebug(mensagem: String) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG, mensagem)
        }
    }
}