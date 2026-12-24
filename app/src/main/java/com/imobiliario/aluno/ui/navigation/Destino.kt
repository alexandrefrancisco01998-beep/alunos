package com.imobiliario.aluno.ui.navigation

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.imobiliario.aluno.data.local.AppDatabase

data class Destino(val rota: String, val codigoAluno: String = "")

/** Único sítio que decide qual tela abrir. */
suspend fun resolverDestino(context: Context): Destino {
    if (FirebaseAuth.getInstance().currentUser == null) return Destino(Routes.LOGIN)

    val perfil = runCatching {
        AppDatabase.getDatabase(context.applicationContext).perfilAlunoDao().getPerfilAtivo()
    }.getOrNull()

    return if (perfil != null) Destino(Routes.PERFIL, perfil.codigoAluno)
    else Destino(Routes.CODIGO_ALUNO)
}
