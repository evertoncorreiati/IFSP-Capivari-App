package br.com.minhasviagens

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.minhasviagens.data.AppDatabase
import br.com.minhasviagens.data.ItemChecklist
import br.com.minhasviagens.data.StatusViagem
import br.com.minhasviagens.data.Viagem
import br.com.minhasviagens.data.ViagemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Estado da tela de lista. */
data class ListaUiState(
    val viagens: List<Viagem> = emptyList(),
    val proxima: Viagem? = null,
    val filtro: StatusViagem? = null,
    val totalCadastradas: Int = 0
)

/** ViewModel compartilhado pelas telas (arquitetura MVVM). */
class ViagemViewModel(private val repository: ViagemRepository) : ViewModel() {

    private val filtro = MutableStateFlow<StatusViagem?>(null)
    val filtroAtual: StateFlow<StatusViagem?> = filtro.asStateFlow()

    val listaUiState: StateFlow<ListaUiState> =
        combine(repository.viagens, filtro) { todas, status ->
            val hoje = Datas.hoje()
            ListaUiState(
                viagens = if (status == null) todas else todas.filter { it.status == status },
                proxima = todas
                    .filter { it.status != StatusViagem.CONCLUIDA && it.dataVolta >= hoje }
                    .minByOrNull { it.dataIda },
                filtro = status,
                totalCadastradas = todas.size
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListaUiState())

    fun selecionarFiltro(status: StatusViagem?) {
        filtro.value = status
    }

    fun viagem(id: Long): Flow<Viagem?> = repository.buscarViagem(id)

    fun itens(viagemId: Long): Flow<List<ItemChecklist>> = repository.itens(viagemId)

    fun progressoChecklist(viagemId: Long): Flow<Pair<Int, Int>> =
        repository.itens(viagemId).map { lista -> lista.count { it.concluido } to lista.size }

    fun salvarViagem(viagem: Viagem) {
        viewModelScope.launch { repository.salvarViagem(viagem) }
    }

    fun excluirViagem(viagem: Viagem) {
        viewModelScope.launch { repository.excluirViagem(viagem) }
    }

    fun adicionarItem(viagemId: Long, descricao: String) {
        if (descricao.isBlank()) return
        viewModelScope.launch { repository.adicionarItem(viagemId, descricao.trim()) }
    }

    fun alternarItem(item: ItemChecklist) {
        viewModelScope.launch { repository.alternarItem(item) }
    }

    fun excluirItem(item: ItemChecklist) {
        viewModelScope.launch { repository.excluirItem(item) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                ViagemViewModel(ViagemRepository(AppDatabase.getInstance(app).viagemDao()))
            }
        }
    }
}
