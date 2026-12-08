package br.edu.ceub.recupera

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Componente: Kauã Igergryan Machado de Sousa
// Tela inicial: painel com numeros do banco e atalhos para as demais Activities
class MainActivity : ComponentActivity() {

    private val banco by lazy { Banco(this) }
    private var resumo by mutableStateOf(Resumo(0, 0, 0))
    private val recentes = mutableStateListOf<Item>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaRecupera {
                TelaBase(
                    titulo = "CEUB Recupera",
                    subtitulo = "Achados e Perdidos • projeto acadêmico não oficial"
                ) {
                    // Componente: Kauã Igergryan Machado de Sousa (logo e texto de boas-vindas)
                    Cartao(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_recupera),
                                contentDescription = "Logo do CEUB Recupera",
                                modifier = Modifier.size(64.dp)
                            )
                            Column {
                                Text("Perdeu ou achou algo?", fontWeight = FontWeight.Bold, color = Roxo, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Registre objetos encontrados no campus e ajude o dono a recuperá-los.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextoSecundario
                                )
                            }
                        }
                    }

                    // Componente: Kauã Igergryan Machado de Sousa (indicadores vindos de consulta com GROUP BY)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Indicador(resumo.encontrados, "Aguardando dono", Modifier.weight(1f))
                        Indicador(resumo.devolvidos, "Devolvidos", Modifier.weight(1f))
                        Indicador(resumo.pontos, "Pontos de coleta", Modifier.weight(1f))
                    }

                    // Componente: Kauã Igergryan Machado de Sousa (atalhos para as outras telas via Intent explicito)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AcaoCard("Registrar item", "Cadastre um objeto achado", Icons.Default.Add, Modifier.weight(1f)) {
                            startActivity(Intent(this@MainActivity, CadastroActivity::class.java))
                        }
                        AcaoCard("Ler etiqueta", "Fotografe e reconheça o texto", Icons.Default.CameraAlt, Modifier.weight(1f)) {
                            startActivity(Intent(this@MainActivity, ScannerActivity::class.java))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AcaoCard("Consultar", "Busque e filtre os registros", Icons.Default.Search, Modifier.weight(1f)) {
                            startActivity(Intent(this@MainActivity, ListagemActivity::class.java))
                        }
                        AcaoCard("Pontos de coleta", "Onde os itens ficam guardados", Icons.Default.Place, Modifier.weight(1f)) {
                            startActivity(Intent(this@MainActivity, PontosActivity::class.java))
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    TituloSecao("Últimos registros")
                    if (recentes.isEmpty()) {
                        Text("Nenhum item registrado ainda. Comece pelo botão \"Registrar item\".", color = TextoSecundario)
                    }
                    // repeticao sobre a colecao de itens recentes
                    recentes.forEach { item ->
                        Cartao(Modifier.fillMaxWidth(), aoClicar = {
                            // envia o id do item para a tela de detalhes
                            val tela = Intent(this@MainActivity, DetalheActivity::class.java)
                            tela.putExtra(Extras.ITEM_ID, item.id)
                            startActivity(tela)
                        }) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.titulo, fontWeight = FontWeight.Bold, color = Roxo, maxLines = 1)
                                    Text(item.pontoNome, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                                }
                                SeloSituacao(item.situacao)
                            }
                        }
                    }

                    Text(
                        "Projeto acadêmico não oficial. Dados fictícios.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextoSecundario,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }

    // ao voltar de qualquer outra tela os numeros e a lista sao relidos do banco
    override fun onResume() {
        super.onResume()
        resumo = banco.resumo()
        recentes.clear()
        recentes.addAll(banco.listarItens().take(3))
    }
}
