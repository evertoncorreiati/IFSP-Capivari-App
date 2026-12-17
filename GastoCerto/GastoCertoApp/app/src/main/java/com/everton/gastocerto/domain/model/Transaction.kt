package com.everton.gastocerto.domain.model

import java.math.BigDecimal
import java.time.LocalDateTime

// Modelo usado dentro do app. Não depende de JSON nem de Retrofit.
data class Transaction(
    val id: Long = 0L,
    val description: String,
    val amount: BigDecimal,
    val date: LocalDateTime,
    val type: TransactionType,
    val category: String,
    val note: String,
    val paymentMethod: String
)

enum class TransactionType {
    INCOME,
    EXPENSE
}
