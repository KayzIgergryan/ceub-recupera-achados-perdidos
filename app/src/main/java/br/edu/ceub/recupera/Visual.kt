package br.edu.ceub.recupera

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Componente: Kauã Igergryan Machado de Sousa
// Identidade visual unica do app: paleta roxo/magenta sugerida pela disciplina

val Roxo = Color(0xFF4B0054)
val RoxoMedio = Color(0xFF7A0A6B)
val RoxoSuave = Color(0xFFEFE3F1)
val Magenta = Color(0xFFE6007E)
val FundoClaro = Color(0xFFF8F5F9)
val Branco = Color(0xFFFFFFFF)
val TextoPrincipal = Color(0xFF2A1A2E)
val TextoSecundario = Color(0xFF6B5A70)
val VerdeOk = Color(0xFF1B6B3A)
val VerdeOkFundo = Color(0xFFE3F4E8)
val Erro = Color(0xFFB3261E)
val ErroFundo = Color(0xFFFBE9E7)
val RosaSelo = Color(0xFFFCE4F1)
val RosaSeloTexto = Color(0xFF9C0055)

// Componente: Kauã Igergryan Machado de Sousa
@Composable
fun TemaRecupera(conteudo: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Roxo,
            onPrimary = Branco,
            secondary = Magenta,
            onSecondary = Branco,
            background = FundoClaro,
            onBackground = TextoPrincipal,
            surface = Branco,
            onSurface = TextoPrincipal,
            secondaryContainer = RoxoSuave,
            onSecondaryContainer = Roxo,
            error = Erro
        ),
        content = conteudo
    )
}

// Componente: Kauã Igergryan Machado de Sousa
// Estrutura comum das telas: cabecalho em degrade + faixa magenta + corpo
@Composable
fun TelaBase(
    titulo: String,
    subtitulo: String? = null,
    aoVoltar: (() -> Unit)? = null,
    rolavel: Boolean = true,
    conteudo: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize().background(FundoClaro)) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Roxo, RoxoMedio)))
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (aoVoltar != null) {
                IconButton(onClick = aoVoltar) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Branco)
                }
            } else {
                Spacer(Modifier.width(12.dp))
            }
            Column {
                Text(titulo, color = Branco, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (subtitulo != null) {
                    Text(subtitulo, color = Color(0xFFE9D3EE), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(Magenta))
        val corpo = Modifier
            .weight(1f)
            .fillMaxWidth()
            .then(if (rolavel) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .navigationBarsPadding()
            .imePadding()
            .padding(16.dp)
        Column(corpo, verticalArrangement = Arrangement.spacedBy(12.dp), content = conteudo)
    }
}

// Componente: Kauã Igergryan Machado de Sousa
@Composable
fun Cartao(
    modifier: Modifier = Modifier,
    aoClicar: (() -> Unit)? = null,
    conteudo: @Composable ColumnScope.() -> Unit
) {
    val forma = RoundedCornerShape(16.dp)
    val cores = CardDefaults.cardColors(containerColor = Branco)
    val borda = BorderStroke(1.dp, RoxoSuave)
    if (aoClicar != null) {
        Card(onClick = aoClicar, modifier = modifier, shape = forma, colors = cores, border = borda, content = conteudo)
    } else {
        Card(modifier = modifier, shape = forma, colors = cores, border = borda, content = conteudo)
    }
}

@Composable
fun TituloSecao(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Roxo)
}

// Componente: Kauã Igergryan Machado de Sousa
@Composable
fun BotaoPrimario(
    texto: String,
    modifier: Modifier = Modifier,
    icone: ImageVector? = null,
    habilitado: Boolean = true,
    aoClicar: () -> Unit
) {
    Button(
        onClick = aoClicar,
        enabled = habilitado,
        modifier = modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Roxo, contentColor = Branco)
    ) {
        if (icone != null) {
            Icon(icone, contentDescription = null)
            Spacer(Modifier.width(8.dp))
        }
        Text(texto, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BotaoSecundario(
    texto: String,
    modifier: Modifier = Modifier,
    icone: ImageVector? = null,
    perigo: Boolean = false,
    aoClicar: () -> Unit
) {
    val cor = if (perigo) Erro else Roxo
    OutlinedButton(
        onClick = aoClicar,
        modifier = modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, cor),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = cor)
    ) {
        if (icone != null) {
            Icon(icone, contentDescription = null)
            Spacer(Modifier.width(8.dp))
        }
        Text(texto, fontWeight = FontWeight.SemiBold)
    }
}

// cores dos chips de filtro/selecao
@Composable
fun coresChip() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = Roxo,
    selectedLabelColor = Branco
)

// Mensagem de sucesso ou erro mostrada dentro da tela
data class Aviso(val texto: String, val sucesso: Boolean)

@Composable
fun CaixaAviso(aviso: Aviso?) {
    if (aviso == null) return
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (aviso.sucesso) VerdeOkFundo else ErroFundo,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            aviso.texto,
            color = if (aviso.sucesso) VerdeOk else Erro,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(12.dp)
        )
    }
}

// Selo colorido com a situacao do item
@Composable
fun SeloSituacao(situacao: Situacao) {
    val devolvido = situacao == Situacao.DEVOLVIDO
    Surface(
        shape = RoundedCornerShape(50),
        color = if (devolvido) VerdeOkFundo else RosaSelo
    ) {
        Text(
            situacao.rotulo,
            color = if (devolvido) VerdeOk else RosaSeloTexto,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

// Componente: Kauã Igergryan Machado de Sousa
// Cartao de acao da tela inicial (icone + titulo + descricao)
@Composable
fun AcaoCard(
    titulo: String,
    descricao: String,
    icone: ImageVector,
    modifier: Modifier = Modifier,
    aoClicar: () -> Unit
) {
    Cartao(modifier = modifier.heightIn(min = 132.dp), aoClicar = aoClicar) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                Modifier.size(44.dp).background(RoxoSuave, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icone, contentDescription = null, tint = Magenta)
            }
            Text(titulo, fontWeight = FontWeight.Bold, color = Roxo, style = MaterialTheme.typography.titleSmall)
            Text(descricao, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
        }
    }
}

@Composable
fun Indicador(valor: Int, rotulo: String, modifier: Modifier = Modifier) {
    Cartao(modifier) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$valor", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Roxo)
            Text(rotulo, style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
        }
    }
}
