package com.everton.gastocerto.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.everton.gastocerto.domain.model.Transaction
import com.everton.gastocerto.domain.model.TransactionOptions
import com.everton.gastocerto.domain.model.TransactionType
import com.everton.gastocerto.util.toAmountOrNull
import com.everton.gastocerto.util.toScreenDate
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

// Formulário usado tanto para criar (transaction = null) quanto para editar.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormSheet(
    transaction: Transaction?,
    onDismiss: () -> Unit,
    onSave: (Transaction) -> Unit
) {
    var description by remember { mutableStateOf(transaction?.description ?: "") }
    var amountText by remember {
        mutableStateOf(transaction?.amount?.toPlainString()?.replace(".", ",") ?: "")
    }
    var type by remember { mutableStateOf(transaction?.type ?: TransactionType.EXPENSE) }
    var category by remember {
        mutableStateOf(transaction?.category ?: TransactionOptions.categories.first())
    }
    var paymentMethod by remember {
        mutableStateOf(transaction?.paymentMethod ?: TransactionOptions.paymentMethods.first())
    }
    var note by remember { mutableStateOf(transaction?.note ?: "") }
    var date by remember { mutableStateOf(transaction?.date ?: LocalDateTime.now()) }

    var showDatePicker by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = if (transaction == null) "Nova transação" else "Editar transação",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Tipo
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = type == TransactionType.EXPENSE,
                    onClick = { type = TransactionType.EXPENSE },
                    label = { Text("Saída") }
                )
                FilterChip(
                    selected = type == TransactionType.INCOME,
                    onClick = { type = TransactionType.INCOME },
                    label = { Text("Entrada") }
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descrição") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Valor (R$)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.DateRange, contentDescription = null)
                Text("  Data: ${date.toScreenDate()}")
            }
            Spacer(modifier = Modifier.height(12.dp))

            Text("Categoria", style = MaterialTheme.typography.labelLarge)
            ChipSelector(
                options = TransactionOptions.categories,
                selected = category,
                onSelect = { category = it }
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text("Forma de pagamento", style = MaterialTheme.typography.labelLarge)
            ChipSelector(
                options = TransactionOptions.paymentMethods,
                selected = paymentMethod,
                onSelect = { paymentMethod = it }
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Observação (opcional)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val amount = amountText.toAmountOrNull()
                    errorMessage = when {
                        description.isBlank() -> "Informe a descrição"
                        amount == null || amount <= BigDecimal.ZERO -> "Informe um valor válido"
                        else -> null
                    }
                    if (errorMessage == null && amount != null) {
                        onSave(
                            Transaction(
                                id = transaction?.id ?: 0L,
                                description = description.trim(),
                                amount = amount,
                                date = date,
                                type = type,
                                category = category,
                                note = note.trim(),
                                paymentMethod = paymentMethod
                            )
                        )
                    }
                }
            ) { Text("Salvar") }
        }
    }

    if (showDatePicker) {
        // O DatePicker trabalha em UTC; por isso a conversão usa ZoneOffset.UTC.
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.toLocalDate()
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        date = picked.atTime(date.toLocalTime())
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun ChipSelector(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options) { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(option) }
            )
        }
    }
}
