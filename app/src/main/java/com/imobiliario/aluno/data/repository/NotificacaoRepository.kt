package com.imobiliario.aluno.data.repository

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.imobiliario.aluno.ui.notificacoes.NotificacaoNota
import com.imobiliario.aluno.ui.notificacoes.TipoNotificacao
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date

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
            // Só as 30 mais recentes deste aluno (precisa de índice composto).
            .whereEqualTo("codigoAluno", codigoLimpo)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snapshot, erro ->
                if (erro != null) {
                    Log.e("NotificacaoRepository", "Erro ao observar notificações: ${erro.message}", erro)
                    // Sai do "a carregar" e permite assinar de novo depois.
                    trySend(emptyList())
                    close()
                    return@addSnapshotListener
                }
                val lista = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val d = doc.data ?: return@mapNotNull null
                        val notifCodigo = (d["codigoAluno"] as? String ?: "").replace("-", "").replace(" ", "").uppercase()
                        if (notifCodigo.isNotBlank() && notifCodigo != codigoLimpo) {
                            return@mapNotNull null
                        }

                        val tipoStr = d["tipo"] as? String ?: "NOTA_ALTERADA"

                        val tsRaw = d["timestamp"]
                        val dateObj = when (tsRaw) {
                            is Timestamp -> tsRaw.toDate()
                            is Date -> tsRaw
                            is Long -> Date(tsRaw)
                            is Number -> Date(tsRaw.toLong())
                            else -> Date()
                        }

                        NotificacaoNota(
                            id = doc.id,
                            uid = d["uid"] as? String ?: "",
                            codigoAluno = d["codigoAluno"] as? String ?: "",
                            codigoTurma = d["codigoTurma"] as? String ?: "",
                            turmaNome = d["turmaNome"] as? String ?: "",
                            disciplina = d["disciplina"] as? String ?: "",
                            professorNome = d["professorNome"] as? String ?: "",
                            tipoStr = tipoStr,
                            campo = d["campo"]?.toString() ?: "",
                            valorNota = d["valorNota"] as? String ?: "",
                            lida = d["lida"] as? Boolean ?: false,
                            timestamp = dateObj
                        )
                    } catch (e: Exception) {
                        Log.e("NotificacaoRepository", "Erro ao converter doc ${doc.id}: ${e.message}", e)
                        null
                    }
                }?.sortedByDescending { it.timestampMillis } ?: emptyList()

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
