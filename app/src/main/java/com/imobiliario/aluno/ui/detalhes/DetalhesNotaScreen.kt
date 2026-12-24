package com.imobiliario.aluno.ui.detalhes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imobiliario.aluno.ui.theme.CapulanaRed
import com.imobiliario.aluno.ui.theme.Spacing
import java.util.Locale
import kotlin.math.roundToInt

data class LinhaTrimestre(
    val trimestre: String,
    val acs1: String,
    val acs2: String,
    val acs3: String,
    val macs: String,
    val at: String,
    val mt: String
)

private fun fmtNota(v: Float?): String {
    if (v == null) return "-"
    return if (v % 1f == 0f) v.toInt().toString() else String.format(Locale.US, "%.1f", v)
}

private fun texto(notas: Map<String, String>, i: Int): String? = notas["campo_$i"] ?: notas["$i"]

private fun fVal(notas: Map<String, String>, i: Int): Float? =
    texto(notas, i)?.replace(",", ".")?.toFloatOrNull()

private fun calcMacs(notas: Map<String, String>, base: Int): Float? {
    val acs = listOfNotNull(fVal(notas, base), fVal(notas, base + 1), fVal(notas, base + 2))
    return fVal(notas, base + 3) ?: if (acs.isNotEmpty()) acs.average().toFloat() else null
}

private fun calcMt(notas: Map<String, String>, base: Int): Float? {
    fVal(notas, base + 5)?.let { return it }
    val macs = calcMacs(notas, base) ?: return null
    val at = fVal(notas, base + 4) ?: return macs
    return kotlin.math.round((macs * 2f + at) / 3f)
}

private fun calcLinhaTrimestre(rotulo: String, notas: Map<String, String>, base: Int): LinhaTrimestre {
    fun salvo(i: Int) = texto(notas, i)?.takeIf { it.isNotBlank() && it != "-" }
    return LinhaTrimestre(
        trimestre = rotulo,
        acs1 = salvo(base) ?: "-",
        acs2 = salvo(base + 1) ?: "-",
        acs3 = salvo(base + 2) ?: "-",
        macs = salvo(base + 3) ?: fmtNota(calcMacs(notas, base)),
        at = salvo(base + 4) ?: "-",
        mt = salvo(base + 5) ?: fmtNota(calcMt(notas, base))
    )
}

@Composable
private fun corDaNota(valor: String): Color {
    val nota = valor.replace(",", ".").toFloatOrNull()
    return when {
        nota == null -> MaterialTheme.colorScheme.onSurfaceVariant
        nota < 10f -> vermelho()
        else -> MaterialTheme.colorScheme.onSurface
    }
}

// No tema escuro, o vermelho Capulana quase não se leem sobre o fundo
@Composable
private fun temaEscuro() = MaterialTheme.colorScheme.surface.luminance() < 0.5f

@Composable
private fun vermelho() = if (temaEscuro()) MaterialTheme.colorScheme.error else CapulanaRed

@Composable
fun DetalhesNotaScreen(
    alunoNome: String,
    alunoNumero: Int,
    turmaNome: String,
    disciplinaNome: String,
    professor: String,
    notas: Map<String, String>,
    onVoltar: () -> Unit
) {
    val linhas = remember(notas) {
        listOf(
            calcLinhaTrimestre("1º", notas, 0),
            calcLinhaTrimestre("2º", notas, 6),
            calcLinhaTrimestre("3º", notas, 12)
        )
    }
    val mediaFinal = remember(notas) {
        val mts = listOfNotNull(calcMt(notas, 0), calcMt(notas, 6), calcMt(notas, 12))
        if (mts.isEmpty()) null else (mts.sum() / mts.size).roundToInt()
    }
    // Abre no último trimestre que já tem notas
    var selecionado by rememberSaveable(alunoNumero, disciplinaNome) {
        mutableIntStateOf(linhas.indexOfLast { it.mt != "-" }.coerceAtLeast(0))
    }

    // A barra de topo, o rodapé e o gesto de voltar são do PerfilScreen
    LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            item {
                Quadro(alunoNome, alunoNumero, turmaNome, disciplinaNome, professor, mediaFinal)
            }
            item {
                Trimestres(linhas, selecionado) { selecionado = it }
            }
            item {
                FolhaCaderno(linhas[selecionado])
            }
            item {
                Text(
                    "MT = (2 × MACS + AT) ÷ 3",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { SeloEscola() }
    }
}

@Composable
private fun Quadro(
    alunoNome: String,
    alunoNumero: Int,
    turmaNome: String,
    disciplinaNome: String,
    professor: String,
    mediaFinal: Int?
) {
    Column(Modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.md)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CaraCrianca(
                    triste = mediaFinal != null && mediaFinal < 7,
                    modifier = Modifier.size(68.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        alunoNome,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "$turmaNome, Nº $alunoNumero",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            Spacer(Modifier.height(Spacing.md))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        disciplinaNome,
                        style = MaterialTheme.typography.headlineLarge,
                        fontFamily = FontFamily.Cursive,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        if (professor.isBlank()) "Boletim de notas" else "Prof. $professor",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FontFamily.Cursive,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Carimbo(mediaFinal)
            }
        }
    }
}

@Composable
private fun CaraCrianca(triste: Boolean, modifier: Modifier = Modifier) {
    val tracos = remember(triste) {
        (if (triste) desenhoCaraTriste else desenhoCara).map { it to PathParser().parsePathString(it.caminho).toPath() }
    }
    Canvas(modifier) {
        // Desenhado numa grelha de 64 x 64
        scale(size.width / 64f, pivot = Offset.Zero) {
            tracos.forEach { (traco, path) ->
                if (traco.espessura == 0f) drawPath(path, traco.cor)
                else drawPath(path, traco.cor, style = Stroke(traco.espessura, cap = StrokeCap.Round))
            }
        }
    }
}

private data class Traco(val caminho: String, val cor: Color, val espessura: Float = 0f)

private val desenhoCara = listOf(
    Traco("M3 36a6 6 0 1 0 12 0a6 6 0 1 0 -12 0ZM49 36a6 6 0 1 0 12 0a6 6 0 1 0 -12 0Z", Color(0xFF8A5433)),
    Traco("M8 35a24 24 0 1 0 48 0a24 24 0 1 0 -48 0Z", Color(0xFF9B6440)),
    Traco("M8 34C6 15 18 8 32 8S58 15 56 34C52 24 46 20 39 21Q32 25 25 21C18 20 12 24 8 34ZM27 10Q29 0 39 2Q33 5 36 9Z", Color(0xFF1A1C19)),
    Traco("M17 35a6 6 0 1 0 12 0a6 6 0 1 0 -12 0ZM35 35a6 6 0 1 0 12 0a6 6 0 1 0 -12 0Z", Color(0xFFFFFFFF)),
    Traco("M20.4 36a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0ZM36.4 36a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0Z", Color(0xFF1A1C19)),
    Traco("M24.2 34.5a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0 -2.6 0ZM40.2 34.5a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0 -2.6 0Z", Color(0xFFFFFFFF)),
    Traco("M18 28Q23 24.5 28 27M36 27Q41 24.5 46 28", Color(0xFF1A1C19), 1.6f),
    Traco("M30 42Q32 44 34 42", Color(0xFF5E3620), 1.4f),
    Traco("M12.5 44a3.5 3.5 0 1 0 7.0 0a3.5 3.5 0 1 0 -7.0 0ZM44.5 44a3.5 3.5 0 1 0 7.0 0a3.5 3.5 0 1 0 -7.0 0Z", Color(0xFFD9776A)),
    Traco("M22 46Q32 49 42 46Q40 56 32 56T22 46Z", Color(0xFF4A211C)),
    Traco("M28 47.3H36V50H28Z", Color(0xFFFFFFFF)),
    Traco("M27 53.5Q32 49.5 37 53.5Q32 57 27 53.5Z", Color(0xFFE0736A))
)

// Mesma cabeça, olhos e cabelo; mudam as sobrancelhas, a boca e há uma lágrima
private val desenhoCaraTriste = desenhoCara.take(6) + listOf(
    Traco("M18 28.5Q24 28 28 24.5M36 24.5Q40 28 46 28.5", Color(0xFF1A1C19), 1.6f),
    Traco("M30 42Q32 44 34 42", Color(0xFF5E3620), 1.4f),
    Traco("M24 53Q32 45 40 53", Color(0xFF4A211C), 2.2f),
    Traco("M18 42Q22 48 18 50Q14 48 18 42Z", Color(0xFF49C0F8))
)

@Composable
private fun Carimbo(mediaFinal: Int?) {
    val negativa = mediaFinal != null && mediaFinal < 10
    val fundo = if (negativa) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val texto = if (negativa) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
    Box(
        Modifier
            .size(96.dp)
            .rotate(-8f)
            .background(fundo, CircleShape)
            .padding(5.dp)
            .border(1.dp, texto, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                mediaFinal?.toString() ?: "-",
                fontSize = 38.sp,
                lineHeight = 40.sp,
                fontFamily = FontFamily.Cursive,
                fontWeight = FontWeight.Bold,
                color = texto
            )
            Text(
                when {
                    mediaFinal == null -> "Sem nota"
                    negativa -> "Negativa"
                    else -> "Positiva"
                },
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = texto
            )
        }
    }
}

@Composable
private fun Trimestres(linhas: List<LinhaTrimestre>, selecionado: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.screenHorizontal),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        linhas.forEachIndexed { index, linha ->
            val ativo = index == selecionado
            Surface(
                selected = ativo,
                onClick = { onSelect(index) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = if (ativo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                contentColor = if (ativo) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    Modifier.padding(vertical = Spacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("${linha.trimestre} trim.", style = MaterialTheme.typography.labelMedium)
                    Text(
                        linha.mt,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FolhaCaderno(linha: LinhaTrimestre) {
    val margem = vermelho().copy(alpha = 0.5f)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.screenHorizontal),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            Modifier.drawBehind {
                val x = 36.dp.toPx()
                drawLine(margem, Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
            }
        ) {
            Text(
                "Avaliações do ${linha.trimestre} trimestre",
                modifier = Modifier.padding(start = 48.dp, top = 12.dp, bottom = 8.dp, end = 16.dp),
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FontFamily.Cursive,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.outlineVariant)
            LinhaNota("ACS 1", linha.acs1)
            LinhaNota("ACS 2", linha.acs2)
            LinhaNota("ACS 3", linha.acs3)
            LinhaNota("Média contínua (MACS)", linha.macs)
            LinhaNota("Avaliação trimestral (AT)", linha.at)
            LinhaNota("Média do trimestre (MT)", linha.mt)
        }
    }
}

@Composable
private fun LinhaNota(nome: String, valor: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .padding(start = 48.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(nome, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Text(
            if (valor == "-") "Sem nota" else valor,
            style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = corDaNota(valor)
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun SeloEscola() {
    val cor = MaterialTheme.colorScheme.outline
    Text(
        "Notas registadas pela escola",
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Spacing.screenHorizontal, end = Spacing.screenHorizontal, bottom = Spacing.md)
            .drawBehind {
                drawRoundRect(
                    color = cor,
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))
                    )
                )
            }
            .padding(12.dp),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold
    )
}
