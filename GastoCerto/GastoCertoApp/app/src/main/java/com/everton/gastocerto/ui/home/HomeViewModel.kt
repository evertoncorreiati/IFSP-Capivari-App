package com.everton.gastocerto.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.everton.gastocerto.domain.model.Transaction
import com.everton.gastocerto.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Sempre que o repositório publicar uma nova lista, a tela é atualizada.
        viewModelScope.launch {
            repository.transactions.collect { list ->
                _uiState.update { it.copy(transactions = list) }
            }
        }
        refresh()
    }

    // Funcionalidade extra: filtro por categoria feito na API (GET ?categoria=...).
    fun onCategorySelected(category: String?) {
        _uiState.update { it.copy(selectedCategory = category) }
        refresh()
    }

    fun refresh() = runRequest {
        repository.refresh(_uiState.value.selectedCategory)
    }

    // id 0 = nova transação (POST); id existente = edição (PUT).
    fun save(transaction: Transaction) = runRequest {
        if (transaction.id == 0L) repository.insert(transaction)
        else repository.update(transaction)
    }

    fun delete(transaction: Transaction) = runRequest {
        repository.delete(transaction.id)
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // Centraliza loading e tratamento de erro de todas as chamadas à API.
    private fun runRequest(block: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                block()
            } catch (e: Exception) {
                Log.e("GastoCerto", "Falha na requisição", e)
                _uiState.update {
                    it.copy(errorMessage = "Não foi possível falar com o servidor")
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
