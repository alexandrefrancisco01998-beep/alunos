package com.imobiliario.aluno.data.model

data class DisciplinaComNotas(
    val disciplinaId: Int,
    val nomeDisciplina: String,
    val professor: String,
    val notas: Map<String, String>
) {
    /** Média simples das 3 notas trimestrais (MT), na escala 0–20. */
    val mediaFinal: Float?
        get() {
            fun obterNotaFloat(indice: Int): Float? {
                val str = notas["campo_$indice"] ?: notas["$indice"] ?: return null
                return str.replace(",", ".").toFloatOrNull()
            }
            val medias = listOfNotNull(obterNotaFloat(5), obterNotaFloat(11), obterNotaFloat(17))
            return if (medias.isNotEmpty()) medias.sum() / medias.size else null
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
