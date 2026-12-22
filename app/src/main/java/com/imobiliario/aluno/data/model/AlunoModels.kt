package com.imobiliario.aluno.data.model

import kotlin.math.round

data class DisciplinaComNotas(
    val disciplinaId: Int,
    val nomeDisciplina: String,
    val professor: String,
    val notas: Map<String, String>
) {
    /**
     * Média Final das notas trimestrais (MT1, MT2, MT3):
     * - Se houver 3 MTs, divide por 3.
     * - Se houver 2 MTs, divide por 2.
     * - Se houver 1 MT, reflete a MT1.
     */
    val mediaFinal: Float?
        get() {
            fun f(i: Int): Float? {
                val str = notas["campo_$i"] ?: notas["$i"] ?: return null
                return str.replace(",", ".").toFloatOrNull()
            }

            fun calcMT(baseOffset: Int): Float? {
                val mtSalva = f(baseOffset + 5)
                if (mtSalva != null) return mtSalva

                val acsList = listOfNotNull(f(baseOffset), f(baseOffset + 1), f(baseOffset + 2))
                val macs = f(baseOffset + 3) ?: if (acsList.isNotEmpty()) acsList.average().toFloat() else null
                val at = f(baseOffset + 4)

                return when {
                    macs != null && at != null -> round((macs * 2f + at) / 3f)
                    macs != null -> macs
                    else -> null
                }
            }

            val mts = listOfNotNull(calcMT(0), calcMT(6), calcMT(12))
            return if (mts.isNotEmpty()) (mts.sum() / mts.size.toFloat()) else null
        }

    val aprovado: Boolean
        get() = (mediaFinal ?: 0f) >= 10f
}

data class DadosConsultaAluno(
    val alunoNome: String,
    val alunoNumero: Int,
    val turmaNome: String,
    val classeNome: String,
    val disciplinas: List<DisciplinaComNotas>
)
