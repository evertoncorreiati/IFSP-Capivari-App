package com.everton.gastocerto.data.repository

import com.everton.gastocerto.data.mapper.toDomain
import com.everton.gastocerto.data.mapper.toDto
import com.everton.gastocerto.data.remote.GastoCertoApi
import com.everton.gastocerto.domain.model.Transaction
import com.everton.gastocerto.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TransactionRepositoryImpl(
    private val api: GastoCertoApi
) : TransactionRepository {

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    override val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    // Guarda o último filtro usado para recarregar a lista certa após cada operação.
    private var currentCategory: String? = null

    override suspend fun refresh(category: String?) {
        currentCategory = category
        _transactions.value = api.getTransactions(category).map { it.toDomain() }
    }

    override suspend fun insert(transaction: Transaction) {
        api.insertTransaction(transaction.toDto())
        refresh(currentCategory)
    }

    override suspend fun update(transaction: Transaction) {
        api.updateTransaction(transaction.toDto())
        refresh(currentCategory)
    }

    override suspend fun delete(id: Long) {
        api.deleteTransaction(id)
        refresh(currentCategory)
    }
}
