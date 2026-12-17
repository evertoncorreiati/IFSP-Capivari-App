package br.com.minhasviagens.data

import kotlinx.coroutines.flow.Flow

/** Intermedia o acesso aos dados para o ViewModel. */
class ViagemRepository(private val dao: ViagemDao) {

    val viagens: Flow<List<Viagem>> = dao.listarViagens()

    fun buscarViagem(id: Long): Flow<Viagem?> = dao.buscarViagem(id)

    suspend fun salvarViagem(viagem: Viagem) {
        if (viagem.id == 0L) dao.inserirViagem(viagem) else dao.atualizarViagem(viagem)
    }

    suspend fun excluirViagem(viagem: Viagem) = dao.excluirViagem(viagem)

    fun itens(viagemId: Long): Flow<List<ItemChecklist>> = dao.listarItens(viagemId)

    suspend fun adicionarItem(viagemId: Long, descricao: String) =
        dao.inserirItem(ItemChecklist(viagemId = viagemId, descricao = descricao))

    suspend fun alternarItem(item: ItemChecklist) =
        dao.atualizarItem(item.copy(concluido = !item.concluido))

    suspend fun excluirItem(item: ItemChecklist) = dao.excluirItem(item)
}
