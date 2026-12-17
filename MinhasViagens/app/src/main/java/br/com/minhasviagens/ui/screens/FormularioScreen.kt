package br.com.minhasviagens.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.minhasviagens.Datas
import br.com.minhasviagens.ViagemViewModel
import br.com.minhasviagens.data.StatusViagem
import br.com.minhasviagens.data.Viagem
import br.com.minhasviagens.ui.components.TituloSecao
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

private enum class CampoData { IDA, VOLTA }

/**
 * Tela 2: cadastro de uma nova viagem ou edição de uma existente.
 * @param viagemId null para cadastrar; id da viagem para editar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioScreen(
    viewModel: ViagemViewModel,
    viagemId: Long?,
    aoVoltar: () -> Unit
) {
    val editando = viagemId != null

    var destino by rememberSaveable { mutableStateOf("") }
    var local by rememberSaveable { mutableStateOf("") }
    var dataIda by rememberSaveable { mutableLongStateOf(Datas.hoje() + TimeUnit.DAYS.toMillis(30)) }
    var dataVolta by rememberSaveable { mutableLongStateOf(Datas.hoje() + TimeUnit.DAYS.toMillis(37)) }
    var orcamento by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf(StatusViagem.PLANEJADA) }
    var notas by rememberSaveable { mutableStateOf("") }
    var carregado by rememberSaveable { mutableStateOf(false) }
    var tentouSalvar by rememberSaveable { mutableStateOf(false) }
    var calendarioAberto by rememberSaveable { mutableStateOf<CampoData?>(null) }

    // Ao editar, preenche o formulário com os dados salvos (uma única vez)
    LaunchedEffect(viagemId) {
        if (viagemId != null && !carregado) {
            viewModel.viagem(viagemId).first()?.let { v ->
                destino = v.destino
                local = v.local
                dataIda = v.dataIda
                dataVolta = v.dataVolta
                orcamento = v.orcamento?.let { "%.2f".format(java.util.Locale.US, it).replace('.', ',') } ?: ""
                status = v.status
                notas = v.notas
            }
            carregado = true
        }
    }

    // Aceita "1.500,50" (formato brasileiro) ou "1500.50"
    val orcamentoValor = if (orcamento.contains(',')) {
        orcamento.replace(".", "").replace(',', '.').toDoubleOrNull()
    } else {
        orcamento.toDoubleOrNull()
    }
    val erroDestino = tentouSalvar && destino.isBlank()
    val erroOrcamento = orcamento.isNotBlank() && orcamentoValor == null

    fun salvar() {
        tentouSalvar = true
        if (destino.isBlank() || erroOrcamento) return
        viewModel.salvarViagem(
            Viagem(
                id = viagemId ?: 0,
                destino = destino.trim(),
                local = local.trim(),
                dataIda = dataIda,
                dataVolta = dataVolta,
                orcamento = orcamentoValor,
                status = status,
                notas = notas.trim()
            )
        )
        aoVoltar()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (editando) "Editar viagem" else "Nova viagem") },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(Icons.Outlined.Close, contentDescription = "Cancelar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Box(
                Modifier
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = { salvar() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(if (editando) "Salvar alterações" else "Cadastrar viagem")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TituloSecao("Destino")
            OutlinedTextField(
                value = destino,
                onValueChange = { destino = it },
                label = { Text("Destino") },
                placeholder = { Text("Ex.: Lisboa") },
                isError = erroDestino,
                supportingText = if (erroDestino) {
                    { Text("Informe o destino") }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = local,
                onValueChange = { local = it },
                label = { Text("Cidade / país") },
                placeholder = { Text("Ex.: Portugal") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(4.dp))
            TituloSecao("Período")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoDeData(
                    rotulo = "Ida",
                    valor = dataIda,
                    aoClicar = { calendarioAberto = CampoData.IDA },
                    modifier = Modifier.weight(1f)
                )
                CampoDeData(
                    rotulo = "Volta",
                    valor = dataVolta,
                    aoClicar = { calendarioAberto = CampoData.VOLTA },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(4.dp))
            TituloSecao("Planejamento")
            OutlinedTextField(
                value = orcamento,
                onValueChange = { novo -> orcamento = novo.filter { it.isDigit() || it == ',' || it == '.' } },
                label = { Text("Orçamento (opcional)") },
                prefix = { Text("R$ ") },
                isError = erroOrcamento,
                supportingText = if (erroOrcamento) {
                    { Text("Valor inválido") }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                "Status",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                val opcoes = StatusViagem.entries
                opcoes.forEachIndexed { indice, opcao ->
                    SegmentedButton(
                        selected = status == opcao,
                        onClick = { status = opcao },
                        shape = SegmentedButtonDefaults.itemShape(indice, opcoes.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primary,
                            activeContentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(opcao.rotulo)
                    }
                }
            }

            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                label = { Text("Notas (opcional)") },
                placeholder = { Text("Hospedagem, voos, roteiro...") },
                minLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
        }
    }

    calendarioAberto?.let { campo ->
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = if (campo == CampoData.IDA) dataIda else dataVolta
        )
        DatePickerDialog(
            onDismissRequest = { calendarioAberto = null },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { escolhida ->
                        if (campo == CampoData.IDA) {
                            dataIda = escolhida
                            if (dataVolta < escolhida) dataVolta = escolhida
                        } else {
                            dataVolta = escolhida
                            if (dataIda > escolhida) dataIda = escolhida
                        }
                    }
                    calendarioAberto = null
                }) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { calendarioAberto = null }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = estado)
        }
    }
}

/** Campo somente leitura que abre o calendário ao ser tocado. */
@Composable
private fun CampoDeData(
    rotulo: String,
    valor: Long,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cores = MaterialTheme.colorScheme
    OutlinedTextField(
        value = Datas.completa(valor),
        onValueChange = {},
        label = { Text(rotulo) },
        trailingIcon = { Icon(Icons.Outlined.CalendarToday, contentDescription = null) },
        enabled = false,
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            disabledTextColor = cores.onSurface,
            disabledBorderColor = cores.outline,
            disabledLabelColor = cores.onSurfaceVariant,
            disabledTrailingIconColor = cores.onSurfaceVariant
        ),
        modifier = modifier.clickable(onClick = aoClicar)
    )
}
