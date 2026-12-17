package br.com.minhasviagens.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Situação de uma viagem. */
enum class StatusViagem(val rotulo: String) {
    PLANEJADA("Planejada"),
    CONFIRMADA("Confirmada"),
    CONCLUIDA("Concluída")
}

/** Uma viagem cadastrada pelo usuário (tabela "viagens"). */
@Entity(tableName = "viagens")
data class Viagem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val destino: String,
    val local: String,
    /** Datas em milissegundos, à meia-noite UTC (mesmo padrão do DatePicker). */
    val dataIda: Long,
    val dataVolta: Long,
    val orcamento: Double?,
    val status: StatusViagem,
    val notas: String
)
