package br.edu.ceub.recupera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Componente: Kauã Igergryan Machado de Sousa
// Detalhamento de um item: editar, marcar como devolvido/reabrir e excluir
class DetalheActivity : ComponentActivity() {

    private val banco by lazy { Banco(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // recupera o id enviado pela ListagemActivity ou pela MainActivity
        val itemId = intent.getIntExtra(Extras.ITEM_ID, -1)

        setContent {
            TemaRecupera {
                var item by remember { mutableStateOf(banco.buscarItem(itemId)) }
                val pontos = remember { banco.listarPontos() }

                var titulo by rememberSaveable { mutableStateOf(item?.titulo ?: "") }
                var detalhes by rememberSaveable { mutableStateOf(item?.detalhes ?: "") }
                var pontoId by rememberSaveable { mutableStateOf(item?.pontoId ?: -1) }
                var aviso by remember { mutableStateOf<Aviso?>(null) }
                var confirmarExclusao by remember { mutableStateOf(false) }

                val atual = item

                TelaBase("Detalhes do registro", "Registro #$itemId", aoVoltar = { finish() }) {
                    if (atual == null) {
                        CaixaAviso(Aviso("Registro não encontrado.", false))
                        BotaoSecundario("Voltar") { finish() }
                    } else {
                        // Componente: Kauã Igergryan Machado de Sousa (resumo do item vindo do INNER JOIN)
                        Cartao(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        atual.titulo,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Roxo
                                    )
                                    SeloSituacao(atual.situacao)
                                }
                                Text("Registrado em ${atual.registradoEm}", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                                Text("Guardado em: ${atual.pontoNome} (${atual.pontoReferencia})")
                                Text("Retirada: ${atual.pontoHorario}", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                                if (atual.lidoPorIa && !atual.textoEtiqueta.isNullOrBlank()) {
                                    Text("Texto lido da etiqueta (ML Kit):", style = MaterialTheme.typography.labelMedium, color = Roxo)
                                    Text(atual.textoEtiqueta, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }

                        TituloSecao("Editar informações")

                        // Componente: Kauã Igergryan Machado de Sousa
                        OutlinedTextField(
                            value = titulo,
                            onValueChange = { titulo = it },
                            label = { Text("Nome do objeto") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        // Componente: Kauã Igergryan Machado de Sousa
                        OutlinedTextField(
                            value = detalhes,
                            onValueChange = { detalhes = it },
                            label = { Text("Descrição") },
                            minLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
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

                        CaixaAviso(aviso)

                        // Componente: Kauã Igergryan Machado de Sousa
                        BotaoPrimario("Salvar alterações", icone = Icons.Default.Check) {
                            if (titulo.trim().length < 3 || detalhes.isBlank() || pontoId < 0) {
                                aviso = Aviso("Informe nome (mín. 3 letras), descrição e ponto de coleta.", false)
                            } else {
                                banco.atualizarItem(itemId, titulo.trim(), detalhes.trim(), pontoId)
                                item = banco.buscarItem(itemId)
                                aviso = Aviso("Alterações salvas!", true)
                            }
                        }

                        // alterna entre ENCONTRADO e DEVOLVIDO
                        val devolvido = atual.situacao == Situacao.DEVOLVIDO
                        BotaoSecundario(if (devolvido) "Reabrir registro" else "Marcar como devolvido") {
                            val nova = if (devolvido) Situacao.ENCONTRADO else Situacao.DEVOLVIDO
                            banco.alterarSituacao(itemId, nova)
                            item = banco.buscarItem(itemId)
                            aviso = Aviso("Situação alterada para ${nova.rotulo.lowercase()}.", true)
                        }

                        BotaoSecundario("Excluir registro", icone = Icons.Default.Delete, perigo = true) {
                            confirmarExclusao = true
                        }
                    }
                }

                // confirmacao antes de apagar o registro
                if (confirmarExclusao) {
                    AlertDialog(
                        onDismissRequest = { confirmarExclusao = false },
                        title = { Text("Excluir registro?") },
                        text = { Text("Esta ação não pode ser desfeita.") },
                        confirmButton = {
                            TextButton(onClick = {
                                banco.excluirItem(itemId)
                                confirmarExclusao = false
                                finish()
                            }) { Text("Excluir", color = Erro) }
                        },
                        dismissButton = {
                            TextButton(onClick = { confirmarExclusao = false }) { Text("Cancelar") }
                        }
                    )
                }
            }
        }
    }
}
