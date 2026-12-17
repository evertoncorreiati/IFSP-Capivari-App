package com.everton.gastocerto.domain.repository

import com.everton.gastocerto.domain.model.Transaction
import kotlinx.coroutines.flow.StateFlow

// Contrato do repositório. O ViewModel conhece só esta interface.
interface TransactionRepository {

    val transactions: StateFlow<List<Transaction>>

    // category = null traz todas as transações.
    suspend fun refresh(category: String? = null)

    suspend fun insert(transaction: Transaction)

    suspend fun update(transaction: Transaction)

    suspend fun delete(id: Long)
}
