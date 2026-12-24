package com.imobiliario.aluno.ui.login

import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.BiasAlignment
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.imobiliario.aluno.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onAutenticado: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.jaAutenticado) {
        if (uiState.jaAutenticado) onAutenticado()
    }

    LaunchedEffect(uiState.autenticadoAgora) {
        if (uiState.autenticadoAgora) {
            onAutenticado()
            viewModel.consumirEventoAutenticado()
        }
    }

    val escuro = isSystemInDarkTheme()
    var mostrarEmail by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = mostrarEmail) { mostrarEmail = false }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (escuro) Color(0xFF131E2F) else Color(0xFF52CFCE))
    ) {
        // drawable-nodpi = dia, drawable-night-nodpi = noite
        Image(
            painter = painterResource(R.drawable.fundo_escola),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (uiState.verificandoSessao) {
            CircularProgressIndicator(strokeWidth = 3.dp, modifier = Modifier.align(Alignment.Center))
            return@Box
        }

        // Título no céu, entre as nuvens e a bandeira
        if (!mostrarEmail) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(BiasAlignment(0f, -0.45f))
                    .padding(horizontal = 28.dp)
            ) {
                val corTitulo = if (escuro) Color.White else Color(0xFF06383A)
                Text(
                    text = "Acompanhar meu filho",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = corTitulo,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "As notas da escola, sempre consigo",
                    style = MaterialTheme.typography.bodyLarge,
                    color = corTitulo,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (!mostrarEmail) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 28.dp, vertical = 16.dp)
            ) {
                uiState.erroGoogle?.let {
                    Surface(shape = MaterialTheme.shapes.medium, modifier = Modifier.padding(bottom = 8.dp)) {
                        ErroTexto(it, modifier = Modifier.padding(10.dp))
                    }
                }
                BotaoGoogle(uiState.entrandoComGoogle, { viewModel.entrarComGoogle(context) })
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { mostrarEmail = true },
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Entrar com e-mail", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .imePadding()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 28.dp, vertical = 20.dp)
                ) {
                    Text(
                        text = if (uiState.modoCadastro) "Criar conta" else "Entrar com e-mail",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(16.dp))
                    FormularioEmailSenha(
                        uiState = uiState,
                        onEmailChange = viewModel::onEmailChange,
                        onSenhaChange = viewModel::onSenhaChange,
                        onConfirmarSenhaChange = viewModel::onConfirmarSenhaChange,
                        onEnviar = viewModel::enviarFormularioEmail
                    )
                    Spacer(Modifier.height(8.dp))
                    val corTexto = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.tertiary
                    )
                    TextButton(onClick = viewModel::alternarModoCadastro, colors = corTexto) {
                        Text(if (uiState.modoCadastro) "Já tem conta? Entrar" else "Não tem conta? Criar conta")
                    }
                    TextButton(onClick = { mostrarEmail = false }, colors = corTexto) {
                        Text("Voltar")
                    }
                }
            }
        }
    }
}

@Composable
private fun BotaoGoogle(entrando: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        enabled = !entrando,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth().height(52.dp)
    ) {
        if (entrando) {
            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text("Conectando…", fontWeight = FontWeight.Medium)
        } else {
            Icon(
                painter = painterResource(id = R.drawable.ic_google_logo),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text("Entrar com Google", fontWeight = FontWeight.Medium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormularioEmailSenha(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onSenhaChange: (String) -> Unit,
    onConfirmarSenhaChange: (String) -> Unit,
    onEnviar: () -> Unit
) {
    var senhaVisivel by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = { Text("E-mail") },
            singleLine = true,
            enabled = !uiState.carregandoEmail,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.tertiary,
                cursorColor = MaterialTheme.colorScheme.tertiary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.senha,
            onValueChange = onSenhaChange,
            label = { Text("Senha") },
            singleLine = true,
            enabled = !uiState.carregandoEmail,
            visualTransformation = if (senhaVisivel) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = if (uiState.modoCadastro) ImeAction.Next else ImeAction.Done
            ),
            trailingIcon = {
                IconButton(onClick = { senhaVisivel = !senhaVisivel }) {
                    Icon(
                        imageVector = if (senhaVisivel) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (senhaVisivel) "Ocultar senha" else "Mostrar senha"
                    )
                }
            },
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.tertiary,
                cursorColor = MaterialTheme.colorScheme.tertiary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedVisibility(visible = uiState.modoCadastro) {
            Column {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = uiState.confirmarSenha,
                    onValueChange = onConfirmarSenhaChange,
                    label = { Text("Confirmar senha") },
                    singleLine = true,
                    enabled = !uiState.carregandoEmail,
                    isError = uiState.confirmarSenha.isNotEmpty() && uiState.confirmarSenha != uiState.senha,
                    visualTransformation = if (senhaVisivel) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.tertiary,
                        cursorColor = MaterialTheme.colorScheme.tertiary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        AnimatedVisibility(
            visible = uiState.erroEmail != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 2 }),
            exit = fadeOut() + shrinkVertically()
        ) {
            ErroTexto(uiState.erroEmail ?: "", modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onEnviar,
            enabled = uiState.botaoEmailHabilitado,
            shape = MaterialTheme.shapes.large,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            AnimatedContent(targetState = uiState.carregandoEmail, label = "botaoEmailState") { carregando ->
                if (carregando) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(if (uiState.modoCadastro) "Criando conta…" else "Entrando…", fontWeight = FontWeight.Medium)
                    }
                } else {
                    Text(
                        text = if (uiState.modoCadastro) "Criar conta" else "Entrar",
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun ErroTexto(mensagem: String, modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Icon(
            imageVector = Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = mensagem,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}
