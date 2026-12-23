package com.imobiliario.aluno.data.repository

import android.util.Log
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

        // Último par (uid, token) enviado com sucesso nesta execução.
        @Volatile private var ultimoRegistado: Pair<String, String>? = null
    }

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
        if (ultimoRegistado == uid to token) return
        try {
            functions
                .getHttpsCallable("registrarFcmToken")
                .call(
                    hashMapOf(
                        "fcmToken" to token
                    )
                )
                .await()

            ultimoRegistado = uid to token
            logAvisoDebug("Token FCM registado com sucesso.")

        } catch (e: Exception) {
            logAvisoDebug(
                "Falha ao registar token FCM: ${e.message}"
            )
        }
    }

    /** Invalida o token no logout. Offline pode falhar: não bloqueia a saída. */
    suspend fun apagarToken() {
        ultimoRegistado = null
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