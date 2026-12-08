package br.edu.ceub.recupera

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Componente: Kauã Igergryan Machado de Sousa
// Cadastro de um item achado. Pode receber os dados ja lidos pelo Scanner (Intent extras).
class CadastroActivity : ComponentActivity() {

    private val banco by lazy { Banco(this) }
    private val pontos = mutableStateListOf<Ponto>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // recupera os parametros enviados pela ScannerActivity (vazios se vier do menu)
        val tituloInicial = intent.getStringExtra(Extras.TITULO).orEmpty()
        val detalhesIniciais = intent.getStringExtra(Extras.DETALHES).orEmpty()
        val etiquetaRecebida = intent.getStringExtra(Extras.TEXTO_ETIQUETA)
        val veioDoScanner = intent.getBooleanExtra(Extras.LIDO_IA, false)

        setContent {
            TemaRecupera {
                var titulo by rememberSaveable { mutableStateOf(tituloInicial) }
                var detalhes by rememberSaveable { mutableStateOf(detalhesIniciais) }
                var pontoId by rememberSaveable { mutableStateOf(-1) }
                var tentouSalvar by rememberSaveable { mutableStateOf(false) }
                var origemScanner by rememberSaveable { mutableStateOf(veioDoScanner) }
                var etiqueta by rememberSaveable { mutableStateOf(etiquetaRecebida) }
                var aviso by remember { mutableStateOf<Aviso?>(null) }
                var salvouAgora by remember { mutableStateOf(false) }

                // validacoes: so aparecem depois da primeira tentativa de salvar
                val erroTitulo = when {
                    titulo.isBlank() -> "Informe o nome do objeto."
                    titulo.trim().length < 3 -> "Use pelo menos 3 caracteres."
                    else -> null
                }
                val erroDetalhes = if (detalhes.isBlank()) "Descreva cor, marca ou outras características." else null
                val erroPonto = if (pontoId < 0) "Escolha onde o objeto ficará guardado." else null

                TelaBase("Registrar item", "Objeto encontrado no campus", aoVoltar = { finish() }) {

                    if (origemScanner) {
                        Surface(shape = RoundedCornerShape(12.dp), color = RoxoSuave, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "Campos preenchidos com o texto lido da etiqueta. Revise antes de salvar.",
                                color = Roxo,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Componente: Kauã Igergryan Machado de Sousa
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = { Text("Nome do objeto") },
                        singleLine = true,
                        isError = tentouSalvar && erroTitulo != null,
                        supportingText = if (tentouSalvar && erroTitulo != null) {
                            { Text(erroTitulo) }
                        } else null,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Componente: Kauã Igergryan Machado de Sousa
                    OutlinedTextField(
                        value = detalhes,
                        onValueChange = { detalhes = it },
                        label = { Text("Descrição") },
                        minLines = 3,
                        isError = tentouSalvar && erroDetalhes != null,
                        supportingText = if (tentouSalvar && erroDetalhes != null) {
                            { Text(erroDetalhes) }
                        } else null,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Componente: Kauã Igergryan Machado de Sousa (escolha do ponto de coleta = chave estrangeira do item)
                    TituloSecao("Onde o item ficará guardado?")
                    if (pontos.isEmpty()) {
                        Text("Nenhum ponto de coleta cadastrado.")
                        BotaoSecundario("Cadastrar ponto de coleta") {
                            startActivity(Intent(this@CadastroActivity, PontosActivity::class.java))
                        }
                    } else {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pontos.forEach { ponto ->
                                FilterChip(
                                    selected = pontoId == ponto.id,
                                    onClick = { pontoId = ponto.id },
                                    label = { Text(ponto.nome) },
                                    colors = coresChip()
                                )
                            }
                        }
                        if (tentouSalvar && erroPonto != null) {
                            Text(erroPonto, color = Erro, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    CaixaAviso(aviso)

                    // Componente: Kauã Igergryan Machado de Sousa
                    BotaoPrimario("Salvar registro", icone = Icons.Default.Check) {
                        tentouSalvar = true
                        if (erroTitulo != null || erroDetalhes != null || erroPonto != null) {
                            aviso = Aviso("Corrija os campos destacados.", false)
                        } else {
                            val novoId = banco.inserirItem(
                                titulo.trim(), detalhes.trim(), pontoId, etiqueta, origemScanner
                            )
                            if (novoId > 0) {
                                aviso = Aviso("Registro #$novoId salvo com sucesso!", true)
                                // limpa o formulario para um novo cadastro
                                titulo = ""; detalhes = ""; pontoId = -1
                                tentouSalvar = false; origemScanner = false; etiqueta = null
                                salvouAgora = true
                            } else {
                                aviso = Aviso("Não foi possível salvar o registro.", false)
                            }
                        }
                    }

                    if (salvouAgora) {
                        BotaoSecundario("Ver registros") {
                            startActivity(Intent(this@CadastroActivity, ListagemActivity::class.java))
                            finish()
                        }
                    }
                    BotaoSecundario("Ler etiqueta com a câmera", icone = Icons.Default.CameraAlt) {
                        startActivity(Intent(this@CadastroActivity, ScannerActivity::class.java))
                        finish()
                    }
                }
            }
        }
    }

    // relê os pontos ao voltar da tela de pontos de coleta
    override fun onResume() {
        super.onResume()
        pontos.clear()
        pontos.addAll(banco.listarPontos())
    }
}
