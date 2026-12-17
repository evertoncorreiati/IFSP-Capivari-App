package com.everton.gastocerto.ui.home

import com.everton.gastocerto.domain.model.Transaction
import com.everton.gastocerto.domain.model.TransactionType
import java.math.BigDecimal

// Tudo o que a tela precisa para se desenhar, em um único objeto imutável.
data class HomeUiState(
    val transactions: List<Transaction> = emptyList(),
    val selectedCategory: String? = null,   // null = "Todas"
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val totalIncome: BigDecimal
        get() = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }

    val totalExpense: BigDecimal
        get() = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }

    val balance: BigDecimal
        get() = totalIncome - totalExpense
}
