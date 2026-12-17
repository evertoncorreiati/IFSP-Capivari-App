package com.everton.gastocerto.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.everton.gastocerto.util.toBrl
import java.math.BigDecimal

@Composable
fun BalanceCard(
    income: BigDecimal,
    expense: BigDecimal,
    balance: BigDecimal,
    selectedCategory: String?
) {
    val onCard = MaterialTheme.colorScheme.onPrimary

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = if (selectedCategory == null) "Saldo geral" else "Saldo em $selectedCategory",
                color = onCard
            )
            Text(
                text = balance.toBrl(),
                color = onCard,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Entradas", color = onCard, style = MaterialTheme.typography.labelMedium)
                    Text(income.toBrl(), color = onCard, fontWeight = FontWeight.SemiBold)
                }
                Column {
                    Text("Saídas", color = onCard, style = MaterialTheme.typography.labelMedium)
                    Text(expense.toBrl(), color = onCard, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
