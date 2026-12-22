package com.imobiliario.aluno.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.imobiliario.aluno.ui.notificacoes.NotificacaoNota
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class NotificacaoRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private fun colecao() = firestore.collection("notificacoesAluno")

    fun observarPorAluno(codigoAluno: String): Flow<List<NotificacaoNota>> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val codigoLimpo = codigoAluno.replace("-", "").replace(" ", "").uppercase()

        val registration: ListenerRegistration = colecao()
            .whereEqualTo("uid", uid)
            .addSnapshotListener { snapshot, erro ->
                if (erro != null) {
                    Log.e("NotificacaoRepository", "Erro ao observar notificações: ${erro.message}", erro)
                    return@addSnapshotListener
                }
                val lista = try {
                    snapshot?.documents?.mapNotNull { doc ->
                        val obj = runCatching { doc.toObject(NotificacaoNota::class.java) }.getOrNull() ?: return@mapNotNull null
                        val notifCodigo = obj.codigoAluno.replace("-", "").replace(" ", "").uppercase()
                        if (notifCodigo.isBlank() || notifCodigo == codigoLimpo) {
                            obj.copy(id = doc.id)
                        } else null
                    }?.sortedByDescending { it.timestampMillis } ?: emptyList()
                } catch (e: Exception) {
                    emptyList()
                }
                trySend(lista)
            }

        awaitClose { registration.remove() }
    }

    suspend fun marcarComoLida(notificacaoId: String) {
        if (notificacaoId.isBlank()) return
        try {
            colecao().document(notificacaoId).update("lida", true).await()
        } catch (e: Exception) {
            Log.e("NotificacaoRepository", "Erro ao marcar notificação como lida: ${e.message}")
        }
    }

    suspend fun deletar(notificacaoId: String) {
        if (notificacaoId.isBlank()) return
        try {
            colecao().document(notificacaoId).delete().await()
        } catch (e: Exception) {
            Log.e("NotificacaoRepository", "Erro ao deletar notificação: ${e.message}")
        }
    }

    suspend fun marcarComoLidas(notificacaoIds: List<String>) {
        if (notificacaoIds.isEmpty()) return
        try {
            val batch = firestore.batch()
            for (id in notificacaoIds) {
                if (id.isNotBlank()) {
                    batch.update(colecao().document(id), "lida", true)
                }
            }
            batch.commit().await()
        } catch (e: Exception) {
            Log.e("NotificacaoRepository", "Erro ao marcar notificações como lidas: ${e.message}")
        }
    }
}
