package br.edu.ceub.recupera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Componente: Kauã Igergryan Machado de Sousa
// CRUD da tabela pontos_coleta (lado "1" do relacionamento 1:N com itens)
class PontosActivity : ComponentActivity() {

    private val banco by lazy { Banco(this) }
    private val pontos = mutableStateListOf<Ponto>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recarregar()
        setContent {
            TemaRecupera {
                var editandoId by remember { mutableStateOf<Int?>(null) }
                var nome by remember { mutableStateOf("") }
                var referencia by remember { mutableStateOf("") }
                var horario by remember { mutableStateOf("") }
                var aviso by remember { mutableStateOf<Aviso?>(null) }

                TelaBase("Pontos de coleta", "Onde os itens ficam guardados", aoVoltar = { finish() }, rolavel = false) {
                    // Componente: Kauã Igergryan Machado de Sousa
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // formulario de cadastro/edicao como primeiro item da lista
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                TituloSecao(if (editandoId == null) "Novo ponto" else "Editando ponto #$editandoId")

                                // Componente: Kauã Igergryan Machado de Sousa
                                OutlinedTextField(
                                    value = nome,
                                    onValueChange = { nome = it },
                                    label = { Text("Nome do ponto") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                // Componente: Kauã Igergryan Machado de Sousa
                                OutlinedTextField(
                                    value = referencia,
                                    onValueChange = { referencia = it },
                                    label = { Text("Referência (bloco, andar, sala)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                // Componente: Kauã Igergryan Machado de Sousa
                                OutlinedTextField(
                                    value = horario,
                                    onValueChange = { horario = it },
                                    label = { Text("Horário de retirada") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                CaixaAviso(aviso)

                                // Componente: Kauã Igergryan Machado de Sousa
                                BotaoPrimario(if (editandoId == null) "Cadastrar ponto" else "Salvar alterações", icone = Icons.Default.Check) {
                                    if (nome.isBlank() || referencia.isBlank() || horario.isBlank()) {
                                        aviso = Aviso("Preencha nome, referência e horário.", false)
                                    } else {
                                        val id = editandoId
                                        val deuCerto = if (id == null) {
                                            banco.inserirPonto(nome.trim(), referencia.trim(), horario.trim()) > 0
                                        } else {
                                            banco.atualizarPonto(id, nome.trim(), referencia.trim(), horario.trim()) > 0
                                        }
                                        aviso = if (deuCerto) Aviso("Ponto salvo com sucesso!", true) else Aviso("Não foi possível salvar o ponto.", false)
                                        if (deuCerto) {
                                            editandoId = null; nome = ""; referencia = ""; horario = ""
                                            recarregar()
                                        }
                                    }
                                }
                                if (editandoId != null) {
                                    BotaoSecundario("Cancelar edição") {
                                        editandoId = null; nome = ""; referencia = ""; horario = ""; aviso = null
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                TituloSecao("Pontos cadastrados (${pontos.size})")
                            }
                        }

                        items(pontos, key = { it.id }) { ponto ->
                            Cartao(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(ponto.nome, fontWeight = FontWeight.Bold, color = Roxo, style = MaterialTheme.typography.titleMedium)
                                    Text(ponto.referencia, style = MaterialTheme.typography.bodyMedium)
                                    Text("Retirada: ${ponto.horario}", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                                    Text(
                                        "${ponto.totalItens} item(ns) guardado(s)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = RosaSeloTexto
                                    )
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(onClick = {
                                            // carrega os dados do ponto no formulario para editar
                                            editandoId = ponto.id
                                            nome = ponto.nome; referencia = ponto.referencia; horario = ponto.horario
                                            aviso = null
                                        }) { Text("Editar", color = Roxo) }
                                        TextButton(onClick = {
                                            // o banco recusa a exclusao se ainda houver itens neste ponto
                                            val apagou = banco.excluirPonto(ponto.id)
                                            aviso = if (apagou) {
                                                Aviso("Ponto removido.", true)
                                            } else {
                                                Aviso("Não é possível remover: há ${ponto.totalItens} item(ns) neste ponto.", false)
                                            }
                                            recarregar()
                                        }) { Text("Excluir", color = Erro) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // le novamente os pontos (e a contagem de itens) do banco
    private fun recarregar() {
        pontos.clear()
        pontos.addAll(banco.listarPontos())
    }

    override fun onResume() {
        super.onResume()
        recarregar()
    }
}
