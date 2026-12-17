package com.everton.gastocerto.data.remote.dto

// Espelha exatamente o JSON trafegado com a API PHP.
data class TransactionDto(
    val id: Long?,
    val description: String,
    val amount: Double,
    val date: String,          // formato "yyyy-MM-dd HH:mm:ss"
    val type: String,          // "INCOME" ou "EXPENSE"
    val category: String,
    val observacao: String?,
    val formaPagamento: String
)
