package com.imobiliario.aluno.data.local

import android.content.Context

/** Guarda quando cada aluno foi consultado, para não repetir a consulta logo a seguir. */
class ValidadeConsulta(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("validade_consulta", Context.MODE_PRIVATE)

    fun aindaValida(codigo: String): Boolean =
        System.currentTimeMillis() - prefs.getLong(codigo, 0L) in 0 until VALIDADE_MS

    fun marcar(codigo: String) {
        prefs.edit().putLong(codigo, System.currentTimeMillis()).apply()
    }

    fun limpar() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val VALIDADE_MS = 10 * 60 * 1000L
    }
}
