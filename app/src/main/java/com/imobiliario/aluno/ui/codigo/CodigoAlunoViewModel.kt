package com.imobiliario.aluno.ui.codigo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.imobiliario.aluno.data.local.AppDatabase
import com.imobiliario.aluno.data.local.PerfilAluno
import com.imobiliario.aluno.data.local.ValidadeConsulta
import com.imobiliario.aluno.data.local.paraCache
import com.imobiliario.aluno.data.repository.AlunoRepository
import com.imobiliario.aluno.data.repository.ConsultaErro
import com.imobiliario.aluno.data.repository.ConsultaResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CodigoAlunoUiState(
    val codigo: String = "",
    val carregando: Boolean = false,
    val erro: String? = null,
    val erroTemporario: Boolean = false,
    val consultaSucesso: String? = null
) {
    val codigoLimpo get() = codigo.replace("-", "").replace(" ", "").uppercase()
    val botaoHabilitado get() = codigoLimpo.length == 10 && !carregando
}

class CodigoAlunoViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val alunoRepository = AlunoRepository()
    private val validade = ValidadeConsulta(application)

    private val _uiState = MutableStateFlow(CodigoAlunoUiState())
    val uiState: StateFlow<CodigoAlunoUiState> = _uiState.asStateFlow()

    fun onCodigoChange(novoValor: String) {
        val limpo = novoValor.replace("-", "").replace(" ", "").uppercase().take(10)
        val formatado = if (limpo.length > 4) {
            "${limpo.substring(0, 4)}-${limpo.substring(4)}"
        } else limpo
        _uiState.value = _uiState.value.copy(codigo = formatado, erro = null)
    }

    fun consultar() {
        val estado = _uiState.value
        if (!estado.botaoHabilitado) return

        _uiState.value = estado.copy(carregando = true, erro = null)

        viewModelScope.launch {
            when (val resultado = alunoRepository.consultarPorCodigo(estado.codigo)) {
                is ConsultaResult.Sucesso -> {
                    val dados = resultado.dados
                    // As notas são gravadas ANTES de ativar o perfil, para a
                    // Home já as encontrar e não consultar outra vez.
                    database.disciplinaDao().substituir(estado.codigoLimpo, dados.disciplinas.paraCache(estado.codigoLimpo))
                    validade.marcar(estado.codigoLimpo)
                    database.perfilAlunoDao().inserirPerfil(
                        PerfilAluno(
                            codigoAluno = estado.codigoLimpo,
                            nomeAluno = dados.alunoNome,
                            numeroAluno = dados.alunoNumero,
                            turmaNome = dados.turmaNome,
                            classeNome = dados.classeNome,
                            ativo = false
                        )
                    )
                    database.perfilAlunoDao().ativarPerfil(estado.codigoLimpo)
                    _uiState.value = _uiState.value.copy(
                        carregando = false,
                        consultaSucesso = estado.codigoLimpo
                    )
                }
                is ConsultaResult.Erro -> {
                    _uiState.value = _uiState.value.copy(
                        carregando = false,
                        erro = resultado.mensagem,
                        erroTemporario = resultado.tipo == ConsultaErro.SEM_REDE ||
                                resultado.tipo == ConsultaErro.FALHA_SERVIDOR
                    )
                }
            }
        }
    }

    fun consumirEventoConsulta() {
        _uiState.value = _uiState.value.copy(consultaSucesso = null)
    }
}
