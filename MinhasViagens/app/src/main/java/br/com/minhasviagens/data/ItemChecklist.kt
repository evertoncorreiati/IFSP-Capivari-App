package br.com.minhasviagens.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Item do checklist "o que levar" de uma viagem.
 * Ao excluir a viagem, os itens dela são excluídos junto (CASCADE).
 */
@Entity(
    tableName = "itens_checklist",
    foreignKeys = [
        ForeignKey(
            entity = Viagem::class,
            parentColumns = ["id"],
            childColumns = ["viagemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("viagemId")]
)
data class ItemChecklist(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val viagemId: Long,
    val descricao: String,
    val concluido: Boolean = false
)
