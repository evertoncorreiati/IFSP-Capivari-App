package br.com.minhasviagens.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasviagens.Datas
import br.com.minhasviagens.ViagemViewModel
import br.com.minhasviagens.data.ItemChecklist
import br.com.minhasviagens.data.StatusViagem
import br.com.minhasviagens.data.Viagem
import br.com.minhasviagens.ui.components.StatusTag
import br.com.minhasviagens.ui.components.TituloSecao
import br.com.minhasviagens.ui.components.bordaCard

/** Tela 3: detalhes da viagem, checklist do que levar, edição e exclusão. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalhesScreen(
    viewModel: ViagemViewModel,
    viagemId: Long,
    aoVoltar: () -> Unit,
    aoEditar: (Long) -> Unit
) {
    val viagem by remember(viagemId) { viewModel.viagem(viagemId) }
        .collectAsStateWithLifecycle(initialValue = null)
    val itens by remember(viagemId) { viewModel.itens(viagemId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var confirmarExclusao by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    IconButton(onClick = { aoEditar(viagemId) }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Editar")
                    }
                    IconButton(onClick = { confirmarExclusao = true }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Excluir")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        val atual = viagem
        if (atual == null) {
            Box(Modifier.padding(padding).fillMaxSize())
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Cabecalho(atual)
            Informacoes(atual)

            if (atual.notas.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TituloSecao("Notas")
                    Text(atual.notas, style = MaterialTheme.typography.bodyLarge)
                }
            }

            Checklist(
                itens = itens,
                aoAdicionar = { viewModel.adicionarItem(viagemId, it) },
                aoAlternar = viewModel::alternarItem,
                aoExcluir = viewModel::excluirItem
            )
        }

        if (confirmarExclusao) {
            AlertDialog(
                onDismissRequest = { confirmarExclusao = false },
                title = { Text("Excluir viagem") },
                text = { Text("A viagem para ${atual.destino} e o checklist dela serão removidos. Esta ação não pode ser desfeita.") },
                confirmButton = {
                    TextButton(onClick = {
                        confirmarExclusao = false
                        viewModel.excluirViagem(atual)
                        aoVoltar()
                    }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(onClick = { confirmarExclusao = false }) { Text("Cancelar") }
                }
            )
        }
    }
}

@Composable
private fun Cabecalho(viagem: Viagem) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusTag(viagem.status)
            if (viagem.status != StatusViagem.CONCLUIDA) {
                Spacer(Modifier.width(12.dp))
                Text(
                    Datas.contagem(viagem.dataIda, viagem.dataVolta),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
        Text(viagem.destino, style = MaterialTheme.typography.displaySmall)
        if (viagem.local.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Place,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    viagem.local,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun Informacoes(viagem: Viagem) {
    val dias = Datas.diasEntre(viagem.dataIda, viagem.dataVolta) + 1
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = bordaCard()
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            LinhaInfo(
                Icons.Outlined.CalendarToday,
                "Período",
                "${Datas.completa(viagem.dataIda)} a ${Datas.completa(viagem.dataVolta)}"
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            LinhaInfo(Icons.Outlined.Schedule, "Duração", if (dias == 1L) "1 dia" else "$dias dias")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            LinhaInfo(
                Icons.Outlined.Payments,
                "Orçamento",
                viagem.orcamento?.let { Datas.moeda(it) } ?: "Não definido"
            )
        }
    }
}

@Composable
private fun LinhaInfo(icone: ImageVector, rotulo: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icone,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(16.dp))
        Text(
            rotulo,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(valor, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Checklist(
    itens: List<ItemChecklist>,
    aoAdicionar: (String) -> Unit,
    aoAlternar: (ItemChecklist) -> Unit,
    aoExcluir: (ItemChecklist) -> Unit
) {
    var novoItem by rememberSaveable { mutableStateOf("") }
    val concluidos = itens.count { it.concluido }

    fun adicionar() {
        if (novoItem.isNotBlank()) {
            aoAdicionar(novoItem)
            novoItem = ""
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TituloSecao("O que levar", Modifier.weight(1f))
            if (itens.isNotEmpty()) {
                Text(
                    "$concluidos de ${itens.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (itens.isNotEmpty()) {
            LinearProgressIndicator(
                progress = { concluidos.toFloat() / itens.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                strokeCap = StrokeCap.Round,
                drawStopIndicator = {}
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = bordaCard()
        ) {
            Column {
                itens.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.concluido,
                            onCheckedChange = { aoAlternar(item) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.primary,
                                uncheckedColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        Text(
                            item.descricao,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (item.concluido) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (item.concluido) TextDecoration.LineThrough else null,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { aoExcluir(item) }) {
                            Icon(
                                Icons.Outlined.Close,
                                contentDescription = "Remover item",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                OutlinedTextField(
                    value = novoItem,
                    onValueChange = { novoItem = it },
                    placeholder = { Text("Adicionar item, ex.: passaporte") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { adicionar() }, enabled = novoItem.isNotBlank()) {
                            Icon(Icons.Outlined.Add, contentDescription = "Adicionar item")
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { adicionar() }),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                        focusedBorderColor = androidx.compose.ui.graphics.Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
