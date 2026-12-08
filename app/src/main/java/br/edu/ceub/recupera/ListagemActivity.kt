package br.edu.ceub.recupera

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

// Componente: Kauã Igergryan Machado de Sousa
// Consulta dos registros (INNER JOIN itens x pontos_coleta) com busca e filtro por situacao
class ListagemActivity : ComponentActivity() {

    private val banco by lazy { Banco(this) }
    // muda a cada onResume para forcar uma nova consulta ao voltar de outra tela
    private var versao by mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaRecupera {
                var busca by rememberSaveable { mutableStateOf("") }
                var filtro by rememberSaveable { mutableStateOf("TODOS") }
                val situacao = Situacao.entries.firstOrNull { it.name == filtro }

                // refaz a consulta quando a busca, o filtro ou a versao mudam
                val itens = remember(busca, filtro, versao) { banco.listarItens(busca, situacao) }

                TelaBase("Consultar registros", "${itens.size} resultado(s)", aoVoltar = { finish() }, rolavel = false) {

                    // Componente: Kauã Igergryan Machado de Sousa
                    OutlinedTextField(
                        value = busca,
                        onValueChange = { busca = it },
                        label = { Text("Buscar por nome, descrição ou local") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Componente: Kauã Igergryan Machado de Sousa (filtros)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = filtro == "TODOS", onClick = { filtro = "TODOS" }, label = { Text("Todos") }, colors = coresChip())
                        Situacao.entries.forEach { s ->
                            FilterChip(
                                selected = filtro == s.name,
                                onClick = { filtro = s.name },
                                label = { Text(s.rotulo) },
                                colors = coresChip()
                            )
                        }
                    }

                    if (itens.isEmpty()) {
                        Text("Nenhum registro encontrado para este filtro.", color = TextoSecundario)
                    }

                    // Componente: Kauã Igergryan Machado de Sousa
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(itens, key = { it.id }) { item ->
                            Cartao(Modifier.fillMaxWidth(), aoClicar = {
                                // Intent explicito levando o id do item escolhido
                                val tela = Intent(this@ListagemActivity, DetalheActivity::class.java)
                                tela.putExtra(Extras.ITEM_ID, item.id)
                                startActivity(tela)
                            }) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            item.titulo,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Roxo,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text("${item.pontoNome} • ${item.pontoReferencia}", style = MaterialTheme.typography.bodySmall)
                                        Text("Registrado em ${item.registradoEm}", style = MaterialTheme.typography.labelSmall, color = TextoSecundario)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    SeloSituacao(item.situacao)
                                }
                            }
                        }
                    }

                    BotaoPrimario("Novo registro", icone = Icons.Default.Add) {
                        startActivity(Intent(this@ListagemActivity, CadastroActivity::class.java))
                    }
                }
            }
        }
    }

    // atualiza a listagem sempre que a tela volta ao primeiro plano
    override fun onResume() {
        super.onResume()
        versao++
    }
}
