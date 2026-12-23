package com.imobiliario.aluno.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.imobiliario.aluno.data.model.DadosConsultaAluno
import com.imobiliario.aluno.data.model.DisciplinaComNotas

class NotasTempoRealRepository(
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) {
    fun observar(codigoAluno: String, aoReceber: (Map<String, DisciplinaComNotas>) -> Unit): Listener {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Listener(null)

        val codigoLimpo = codigoAluno.replace("-", "").replace(" ", "").uppercase()
        val ref = database.getReference("notas_tempo_real/$uid/$codigoLimpo")

        val callback = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val disciplinas = snapshot.children.mapNotNull { item ->
                    val id = item.key ?: return@mapNotNull null
                    val notas = item.child("notas").children.mapNotNull { nota ->
                        val chave = nota.key ?: return@mapNotNull null
                        nota.getValue(String::class.java)?.let { chave to it }
                    }.toMap()
                    id to DisciplinaComNotas(
                        disciplinaId = id.hashCode(),
                        nomeDisciplina = item.child("nomeDisciplina").getValue(String::class.java).orEmpty(),
                        professor = item.child("professor").getValue(String::class.java) ?: "—",
                        notas = notas
                    )
                }.toMap()
                aoReceber(disciplinas)
            }
            override fun onCancelled(error: DatabaseError) = Unit
        }
        ref.addValueEventListener(callback)
        return Listener(ref, callback)
    }

    class Listener internal constructor(private val ref: DatabaseReference?, private val callback: ValueEventListener? = null) {
        fun remover() { if (ref != null && callback != null) ref.removeEventListener(callback) }
    }
}

/**
 * Mescla as atualizações em tempo real (RTDB) com os dados iniciais da consulta (Firestore):
 * 1. Preserva as disciplinas existentes que não foram alteradas nesta atualização.
 * 2. Mescla o mapa de notas de cada disciplina (mantém as notas antigas e atualiza/adiciona as novas do RTDB).
 * 3. Adiciona disciplinas novas se houver.
 */
fun DadosConsultaAluno.comNotasTempoReal(notasTempoReal: Map<String, DisciplinaComNotas>): DadosConsultaAluno {
    if (notasTempoReal.isEmpty()) return this

    val rtdbPorNome = notasTempoReal.values.associateBy { it.nomeDisciplina.trim().lowercase() }

    val disciplinasAtualizadas = disciplinas.map { discExistente ->
        val chaveNome = discExistente.nomeDisciplina.trim().lowercase()
        val discRtdb = rtdbPorNome[chaveNome]

        if (discRtdb != null) {
            val notasMescladas = discExistente.notas.toMutableMap()
            notasMescladas.putAll(discRtdb.notas)

            discExistente.copy(
                professor = if (discRtdb.professor.isNotBlank() && discRtdb.professor != "—") discRtdb.professor else discExistente.professor,
                notas = notasMescladas
            )
        } else {
            discExistente
        }
    }.toMutableList()

    val nomesExistentes = disciplinas.map { it.nomeDisciplina.trim().lowercase() }.toSet()
    for (discRtdb in notasTempoReal.values) {
        if (discRtdb.nomeDisciplina.trim().lowercase() !in nomesExistentes && discRtdb.nomeDisciplina.isNotBlank()) {
            disciplinasAtualizadas.add(discRtdb)
        }
    }

    return copy(disciplinas = disciplinasAtualizadas)
}
