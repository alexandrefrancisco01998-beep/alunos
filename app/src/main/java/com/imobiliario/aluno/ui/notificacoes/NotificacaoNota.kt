package com.imobiliario.aluno.ui.notificacoes

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class NotificacaoNota(
    @DocumentId
    val id: String = "",

    @get:PropertyName("uid") @set:PropertyName("uid")
    var uid: String = "",

    @get:PropertyName("codigoAluno") @set:PropertyName("codigoAluno")
    var codigoAluno: String = "",

    @get:PropertyName("codigoTurma") @set:PropertyName("codigoTurma")
    var codigoTurma: String = "",

    @get:PropertyName("turmaNome") @set:PropertyName("turmaNome")
    var turmaNome: String = "",

    @get:PropertyName("disciplina") @set:PropertyName("disciplina")
    var disciplina: String = "",

    @get:PropertyName("professorNome") @set:PropertyName("professorNome")
    var professorNome: String = "",

    @get:PropertyName("tipo") @set:PropertyName("tipo")
    var tipoStr: String = "NOTA_ALTERADA",

    @get:PropertyName("campo") @set:PropertyName("campo")
    var campo: String = "",

    @get:PropertyName("valorNota") @set:PropertyName("valorNota")
    var valorNota: String = "",

    @get:PropertyName("lida") @set:PropertyName("lida")
    var lida: Boolean = false,

    @ServerTimestamp
    @get:PropertyName("timestamp") @set:PropertyName("timestamp")
    var timestamp: Date? = null
) {
    val tipo: TipoNotificacao
        get() = runCatching { TipoNotificacao.valueOf(tipoStr) }.getOrDefault(TipoNotificacao.NOTA_ALTERADA)

    val timestampMillis: Long
        get() = timestamp?.time ?: 0L

    val nomeCampoFormatado: String
        get() {
            val idx = campo.replace("campo_", "").toIntOrNull() ?: return ""
            return when (idx) {
                0 -> "1ºACS"
                1 -> "2ºACS"
                2 -> "3ºACS"
                3 -> "MACS"
                4 -> "AT"
                5 -> "MT1"
                6 -> "1ºACS (2º Trim.)"
                7 -> "2ºACS (2º Trim.)"
                8 -> "3ºACS (2º Trim.)"
                9 -> "MACS (2º Trim.)"
                10 -> "AT (2º Trim.)"
                11 -> "MT2"
                12 -> "1ºACS (3º Trim.)"
                13 -> "2ºACS (3º Trim.)"
                14 -> "3ºACS (3º Trim.)"
                15 -> "MACS (3º Trim.)"
                16 -> "AT (3º Trim.)"
                17 -> "MT3"
                else -> ""
            }
        }
}
