package br.com.minhasviagens.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Acesso ao banco: operações de CRUD das viagens e do checklist. */
@Dao
interface ViagemDao {

    // Viagens
    @Query("SELECT * FROM viagens ORDER BY dataIda ASC")
    fun listarViagens(): Flow<List<Viagem>>

    @Query("SELECT * FROM viagens WHERE id = :id")
    fun buscarViagem(id: Long): Flow<Viagem?>

    @Insert
    suspend fun inserirViagem(viagem: Viagem): Long

    @Update
    suspend fun atualizarViagem(viagem: Viagem)

    @Delete
    suspend fun excluirViagem(viagem: Viagem)

    // Checklist
    @Query("SELECT * FROM itens_checklist WHERE viagemId = :viagemId ORDER BY concluido ASC, id ASC")
    fun listarItens(viagemId: Long): Flow<List<ItemChecklist>>

    @Insert
    suspend fun inserirItem(item: ItemChecklist)

    @Update
    suspend fun atualizarItem(item: ItemChecklist)

    @Delete
    suspend fun excluirItem(item: ItemChecklist)
}
