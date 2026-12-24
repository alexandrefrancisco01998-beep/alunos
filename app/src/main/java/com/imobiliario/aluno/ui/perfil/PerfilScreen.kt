package com.imobiliario.aluno.ui.perfil

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.imobiliario.aluno.data.model.DisciplinaComNotas
import com.imobiliario.aluno.ui.components.CasaSorridente
import com.imobiliario.aluno.ui.components.MeuFilhoTopBar
import com.imobiliario.aluno.ui.components.MeuFilhoTopBarIconButton
import com.imobiliario.aluno.ui.detalhes.DetalhesNotaScreen
import com.imobiliario.aluno.ui.notificacoes.NotificacaoNota
import com.imobiliario.aluno.ui.notificacoes.NotificacoesViewModel
import com.imobiliario.aluno.ui.notificacoes.TipoNotificacao
import com.imobiliario.aluno.ui.theme.Spacing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private enum class Aba { INICIO, NOTIFICACOES, DETALHES }

private data class DetalhesAtivos(
    val disciplina: DisciplinaComNotas,
    val alunoNome: String,
    val alunoNumero: Int,
    val turmaNome: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    codigoAluno: String,
    onNovaConsulta: () -> Unit,
    onSairDaConta: () -> Unit,
    perfilViewModel: PerfilViewModel = viewModel(),
    notificacoesViewModel: NotificacoesViewModel = viewModel()
) {
    val perfilAtivo by perfilViewModel.perfilAtivo.collectAsState()
    val codigoAtual = perfilAtivo?.codigoAluno ?: codigoAluno
    LaunchedEffect(codigoAtual) {
        perfilViewModel.carregar(codigoAtual)
        notificacoesViewModel.iniciar(codigoAtual)
    }

    val perfisSalvos by perfilViewModel.perfisSalvos.collectAsState()
    var mostrarSeletorAluno by remember { mutableStateOf(false) }
    var mostrarAdicionarAluno by remember { mutableStateOf(false) }

    val uiState by perfilViewModel.uiState.collectAsState()
    val notificacoes by notificacoesViewModel.notificacoes.collectAsState()
    val naoLidas = notificacoes.count { !it.lida }
    val notifCarregando by notificacoesViewModel.carregando.collectAsState()

    var abaAtiva by remember { mutableStateOf(Aba.INICIO) }
    var detalhesAtivos by remember { mutableStateOf<DetalhesAtivos?>(null) }

    var mostrarDialogoSair by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scopeDrawer = rememberCoroutineScope()
    var mostrarMenuNotif by remember { mutableStateOf(false) }
    var termoPesquisa by remember { mutableStateOf("") }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    BackHandler(enabled = drawerState.isOpen) {
        scopeDrawer.launch { drawerState.close() }
    }

    BackHandler(enabled = !drawerState.isOpen && abaAtiva == Aba.DETALHES) {
        abaAtiva = Aba.INICIO
    }

    BackHandler(enabled = !drawerState.isOpen && abaAtiva == Aba.NOTIFICACOES) {
        abaAtiva = Aba.INICIO
    }

    val onAbrirGerenciarAlunos: () -> Unit = {
        if (perfisSalvos.size > 1) mostrarSeletorAluno = true
        else mostrarAdicionarAluno = true
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = abaAtiva == Aba.INICIO,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(304.dp)) {
                val estadoAtual = uiState
                if (estadoAtual is PerfilUiState.Sucesso) {
                    MenuHamburguerCabecalho(
                        fotoUrl = perfilViewModel.fotoPerfilUrl,
                        alunoNome = estadoAtual.dados.alunoNome,
                        alunoNumero = estadoAtual.dados.alunoNumero,
                        turmaNome = estadoAtual.dados.turmaNome
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = Spacing.xs))
                }
                NavigationDrawerItem(
                    label = { Text("Adicionar ou trocar aluno") },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scopeDrawer.launch { drawerState.close() }
                        onAbrirGerenciarAlunos()
                    },
                    modifier = Modifier.padding(horizontal = Spacing.sm)
                )
                NavigationDrawerItem(
                    label = { Text("Sair da conta") },
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scopeDrawer.launch { drawerState.close() }
                        mostrarDialogoSair = true
                    },
                    modifier = Modifier.padding(horizontal = Spacing.sm)
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                MeuFilhoTopBar(
                    title = "",
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        MeuFilhoTopBarIconButton(
                            icon = Icons.Filled.Menu,
                            contentDescription = "Menu",
                            onClick = { scopeDrawer.launch { drawerState.open() } }
                        )
                    },
                    titleContent = {
                        PesquisarDisciplinasField(
                            valor = termoPesquisa,
                            onValorChange = { termoPesquisa = it }
                        )
                    },
                    actions = {
                        IconButton(onClick = { abaAtiva = Aba.NOTIFICACOES }) {
                            BadgedBox(
                                badge = {
                                    if (naoLidas > 0) Badge {
                                        Text(if (naoLidas > 99) "99+" else "$naoLidas")
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Filled.Notifications,
                                    contentDescription = "Notificações",
                                    tint = Color(0xFFFF86D0)
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                InicioBottomBar(
                    abaAtiva = abaAtiva,
                    naoLidas = naoLidas,
                    onIrInicio = { abaAtiva = Aba.INICIO },
                    onIrNotificacoes = { abaAtiva = Aba.NOTIFICACOES },
                    onNovaConsulta = onAbrirGerenciarAlunos
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                AnimatedContent(
                    targetState = abaAtiva,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                    label = "abaContent"
                ) { aba ->
                    when (aba) {
                        Aba.INICIO -> {
                            AnimatedContent(
                                targetState = uiState,
                                transitionSpec = {
                                    if (initialState::class != targetState::class) {
                                        fadeIn(tween(220)) togetherWith fadeOut(tween(140))
                                    } else {
                                        EnterTransition.None togetherWith ExitTransition.None
                                    }
                                },
                                label = "perfilState"
                            ) { state ->
                                when (state) {
                                    is PerfilUiState.Carregando -> LoadingState()
                                    is PerfilUiState.Erro -> ErroState(state.mensagem)
                                    is PerfilUiState.Sucesso -> {
                                        InicioContent(
                                            state = state,
                                            termoPesquisa = termoPesquisa,
                                            onAbrirDetalhes = { disciplina ->
                                                detalhesAtivos = DetalhesAtivos(
                                                    disciplina = disciplina,
                                                    alunoNome = state.dados.alunoNome,
                                                    alunoNumero = state.dados.alunoNumero,
                                                    turmaNome = state.dados.turmaNome
                                                )
                                                abaAtiva = Aba.DETALHES
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Aba.NOTIFICACOES -> {
                            NotificacoesContent(
                                notificacoes = notificacoes,
                                carregando = notifCarregando,
                                onToggleLida = { notificacoesViewModel.toggleLida(it) },
                                onDeletar = { notificacoesViewModel.deletar(it) },
                                mostrarMenu = mostrarMenuNotif,
                                onMostrarMenuChange = { mostrarMenuNotif = it },
                                onMarcarTodasLidas = { notificacoesViewModel.marcarTodasComoLidas() }
                            )
                        }

                        Aba.DETALHES -> {
                            val d = detalhesAtivos
                            if (d != null) {
                                DetalhesNotaScreen(
                                    disciplinaNome = d.disciplina.nomeDisciplina,
                                    professor = d.disciplina.professor,
                                    alunoNome = d.alunoNome,
                                    alunoNumero = d.alunoNumero,
                                    turmaNome = d.turmaNome,
                                    notas = d.disciplina.notas,
                                    onVoltar = { abaAtiva = Aba.INICIO }
                                )
                            } else {
                                LaunchedEffect(Unit) { abaAtiva = Aba.INICIO }
                                LoadingState()
                            }
                        }
                    }
                }
            }
        }

        if (mostrarDialogoSair) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoSair = false },
                icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                title = { Text("Sair da conta") },
                text = { Text("Deseja sair da sua conta? Será preciso entrar novamente para acompanhar as notas.") },
                confirmButton = {
                    TextButton(
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                        onClick = {
                            mostrarDialogoSair = false
                            perfilViewModel.sairDaConta(onSairDaConta)
                        }
                    ) { Text("Sair") }
                },
                dismissButton = {
                    TextButton(
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                        onClick = { mostrarDialogoSair = false }
                    ) { Text("Cancelar") }
                }
            )
        }

        if (mostrarSeletorAluno) {
            SeletorAlunoSheet(
                perfis = perfisSalvos,
                onSelecionar = { perfil ->
                    mostrarSeletorAluno = false
                    abaAtiva = Aba.INICIO
                    perfilViewModel.ativarPerfil(perfil.codigoAluno)
                },
                onAdicionarOutro = {
                    mostrarSeletorAluno = false
                    mostrarAdicionarAluno = true
                },
                onDismiss = { mostrarSeletorAluno = false }
            )
        }

        if (mostrarAdicionarAluno) {
            AdicionarAlunoSheet(
                onDismiss = { mostrarAdicionarAluno = false },
                onAlunoAtivado = {
                    abaAtiva = Aba.INICIO
                    mostrarAdicionarAluno = false
                }
            )
        }
    }
}

@Composable
private fun InicioContent(
    state: PerfilUiState.Sucesso,
    termoPesquisa: String,
    onAbrirDetalhes: (DisciplinaComNotas) -> Unit
) {
    val disciplinasFiltradas = remember(state.dados.disciplinas, termoPesquisa) {
        state.dados.disciplinas.filter { d ->
            termoPesquisa.isBlank() || d.nomeDisciplina.contains(termoPesquisa, ignoreCase = true)
        }
    }
    val pesquisaAtiva = termoPesquisa.isNotBlank()

    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.md)
        ) {
            Text(
                "Início",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            if (state.offline) {
                Spacer(Modifier.height(Spacing.xs))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.CloudOff,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Exibindo dados salvos · sem conexão",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = Spacing.xl)
        ) {
            if (disciplinasFiltradas.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.xl),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = if (pesquisaAtiva) Icons.Filled.Search else Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(96.dp)
                        )
                        Spacer(Modifier.height(Spacing.lg))
                        Text(
                            if (pesquisaAtiva) "Nenhuma disciplina encontrada" else "Nenhuma disciplina por aqui ainda",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(Spacing.xs))
                        Text(
                            if (pesquisaAtiva) "Tente outro termo de pesquisa."
                            else "Assim que as notas forem lançadas, as disciplinas aparecem aqui.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(disciplinasFiltradas, key = { it.disciplinaId }) { disciplina ->
                    DisciplinaCard(
                        disciplina = disciplina,
                        onClick = { onAbrirDetalhes(disciplina) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.xs + 2.dp)
                            .animateItem()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificacoesContent(
    notificacoes: List<NotificacaoNota>,
    carregando: Boolean,
    onToggleLida: (NotificacaoNota) -> Unit,
    onDeletar: (NotificacaoNota) -> Unit,
    mostrarMenu: Boolean,
    onMostrarMenuChange: (Boolean) -> Unit,
    onMarcarTodasLidas: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Notificações",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Box {
                Surface(
                    onClick = { onMostrarMenuChange(true) },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            Icons.Filled.DoneAll,
                            contentDescription = "Mais opções",
                            tint = if (notificacoes.isEmpty())
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                DropdownMenu(
                    expanded = mostrarMenu,
                    onDismissRequest = { onMostrarMenuChange(false) }
                ) {
                    DropdownMenuItem(
                        text = { Text("Marcar todas como lidas") },
                        onClick = {
                            onMostrarMenuChange(false)
                            onMarcarTodasLidas()
                        }
                    )
                }
            }
        }

        HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.outlineVariant)

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = Spacing.xl)
        ) {
            when {
                carregando -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.xl),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(strokeWidth = 3.dp)
                    }
                }
                notificacoes.isEmpty() -> item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.xl),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.NotificationsNone,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                        Spacer(Modifier.height(Spacing.sm + 4.dp))
                        Text(
                            "Nenhuma notificação por aqui",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(Spacing.xs))
                        Text(
                            "Você será avisado quando uma nova nota for lançada",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                else -> items(notificacoes, key = { it.id }) { notificacao ->
                    NotificacaoItem(
                        notificacao = notificacao,
                        onMarcarLida = { onToggleLida(notificacao) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificacaoItem(
    notificacao: NotificacaoNota,
    onMarcarLida: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.md)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                ) {
                    Icon(
                        Icons.Filled.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Turma ${notificacao.turmaNome}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatarDataHora(notificacao.timestampMillis),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!notificacao.lida) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = buildAnnotatedString {
                    val quem = notificacao.professorNome.ifBlank { null }
                    if (quem != null) {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(quem) }
                        append(" ")
                    } else {
                        append("O professor ")
                    }
                    val acao = when (notificacao.tipo) {
                        TipoNotificacao.NOTA_LANCADA -> "lançou nota"
                        TipoNotificacao.NOTA_ALTERADA -> "atualizou a nota"
                        TipoNotificacao.NOTA_DELETADA -> "removeu a nota"
                    }
                    append(acao)

                    val campoStr = notificacao.nomeCampoFormatado
                    if (campoStr.isNotBlank()) {
                        append(" de ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(campoStr) }
                    }

                    if (notificacao.valorNota.isNotBlank() && notificacao.tipo != TipoNotificacao.NOTA_DELETADA) {
                        append(" (")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("${notificacao.valorNota} v.") }
                        append(")")
                    }

                    append(" em ")
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(notificacao.disciplina) }
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.alpha(if (notificacao.lida) 0.6f else 1f)
            )

            Spacer(Modifier.height(12.dp))

            BotaoMarcarLida(lida = notificacao.lida, onClick = onMarcarLida)
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = Spacing.screenHorizontal),
            thickness = 2.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@Composable
private fun BotaoMarcarLida(lida: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(14.dp)
    Box(Modifier.background(MaterialTheme.colorScheme.outlineVariant, forma)) {
        Surface(
            onClick = onClick,
            enabled = !lida,
            shape = forma,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.padding(bottom = 3.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (lida) Icons.Filled.DoneAll else Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = if (lida) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (lida) "Lida" else "Marcar como lida",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun LoadingState() {
    var visivel by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(400)
        visivel = true
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (visivel) CircularProgressIndicator(strokeWidth = 3.dp)
    }
}

@Composable
private fun ErroState(mensagem: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.CloudOff, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(Spacing.md))
        Text(mensagem, textAlign = TextAlign.Center)
    }
}

@Composable
private fun PesquisarDisciplinasField(
    valor: String,
    onValorChange: (String) -> Unit
) {
    TextField(
        value = valor,
        onValueChange = onValorChange,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        placeholder = { Text(text = "Pesquisar disciplinas", maxLines = 1) },
        singleLine = true,
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            if (valor.isNotEmpty()) {
                IconButton(onClick = { onValorChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Clear,
                        contentDescription = "Limpar",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = MaterialTheme.shapes.extraLarge,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            errorContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent
        )
    )
}

@Composable
private fun DisciplinaCard(disciplina: DisciplinaComNotas, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val visual = remember(disciplina.nomeDisciplina) { visualParaDisciplina(disciplina.nomeDisciplina) }
    val mediaFinal = disciplina.mediaFinal
    val mediaTexto = remember(mediaFinal) {
        if (mediaFinal == null) null else "${mediaFinal.roundToInt()} v."
    }

    val fonte = remember { MutableInteractionSource() }
    val premido by fonte.collectIsPressedAsState()
    val forma = RoundedCornerShape(16.dp)

    Box(modifier) {
        Box(
            Modifier
                .matchParentSize()
                .padding(top = 4.dp)
                .background(MaterialTheme.colorScheme.outlineVariant, forma)
        )
        Card(
            onClick = onClick,
            shape = forma,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            interactionSource = fonte,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
                .offset(y = if (premido) 4.dp else 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.md, vertical = Spacing.sm + 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = visual.icone,
                    contentDescription = null,
                    tint = visual.corIcone,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.width(Spacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        disciplina.nomeDisciplina,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (disciplina.professor.isNotBlank() && disciplina.professor != "—") {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "Prof. ${disciplina.professor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (mediaTexto != null && mediaFinal != null) {
                    val cor = if (mediaFinal < 10f) Color(0xFFFF4B4B) else Color(0xFF58CC02)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = cor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = mediaTexto,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.width(Spacing.sm))
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@Composable
private fun MenuHamburguerCabecalho(
    fotoUrl: String?,
    alunoNome: String,
    alunoNumero: Int,
    turmaNome: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier.size(48.dp)
        ) {
            if (fotoUrl != null) {
                AsyncImage(model = fotoUrl, contentDescription = null, modifier = Modifier.fillMaxSize())
            } else {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
        Spacer(Modifier.width(Spacing.sm + 4.dp))
        Column {
            Text(
                alunoNome,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                "$turmaNome · Nº $alunoNumero",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun InicioBottomBar(
    abaAtiva: Aba,
    naoLidas: Int,
    onIrInicio: () -> Unit,
    onIrNotificacoes: () -> Unit,
    onNovaConsulta: () -> Unit
) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            @Composable
            fun Item(icone: ImageVector, nome: String, cor: Color, ativo: Boolean, numero: Int, onClick: () -> Unit) {
                Surface(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp),
                    color = if (ativo) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    border = if (ativo) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        BadgedBox(
                            badge = {
                                if (numero > 0) Badge {
                                    Text(if (numero > 99) "99+" else "$numero")
                                }
                            }
                        ) {
                            Icon(icone, contentDescription = nome, tint = cor, modifier = Modifier.size(32.dp))
                        }
                    }
                }
            }
            Item(
                icone = CasaSorridente,
                nome = "Início",
                cor = MaterialTheme.colorScheme.primary,
                ativo = abaAtiva == Aba.INICIO || abaAtiva == Aba.DETALHES,
                numero = 0,
                onClick = onIrInicio
            )
            Item(
                icone = Icons.Filled.Notifications,
                nome = "Notificações",
                cor = Color(0xFFFF86D0),
                ativo = abaAtiva == Aba.NOTIFICACOES,
                numero = naoLidas,
                onClick = onIrNotificacoes
            )
            Item(
                icone = Icons.Filled.AddCircle,
                nome = "Nova consulta",
                cor = Color(0xFF49C0F8),
                ativo = false,
                numero = 0,
                onClick = onNovaConsulta
            )
        }
    }
}

private fun formatarDataHora(timestamp: Long): String {
    val diferenca = System.currentTimeMillis() - timestamp
    return when {
        diferenca < 60_000 -> "agora"
        diferenca < 3_600_000 -> "${diferenca / 60_000}min"
        diferenca < 86_400_000 -> "${diferenca / 3_600_000}h"
        diferenca < 604_800_000 -> "${diferenca / 86_400_000}d"
        else -> SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(timestamp))
    }
}
