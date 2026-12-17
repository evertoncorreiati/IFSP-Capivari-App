package br.com.minhasviagens

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/** Utilitários de data e moeda usados nas telas. */
object Datas {
    private val utc = TimeZone.getTimeZone("UTC")
    private val ptBr = Locale("pt", "BR")

    /** Hoje à meia-noite UTC, no mesmo padrão das datas salvas. */
    fun hoje(): Long {
        val local = Calendar.getInstance()
        return Calendar.getInstance(utc).apply {
            clear()
            set(
                local.get(Calendar.YEAR),
                local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH)
            )
        }.timeInMillis
    }

    fun diasEntre(inicio: Long, fim: Long): Long =
        TimeUnit.MILLISECONDS.toDays(fim - inicio)

    fun curta(millis: Long): String =
        SimpleDateFormat("dd MMM", ptBr).apply { timeZone = utc }
            .format(Date(millis)).replace(".", "")

    fun completa(millis: Long): String =
        SimpleDateFormat("dd/MM/yyyy", ptBr).apply { timeZone = utc }.format(Date(millis))

    fun periodo(ida: Long, volta: Long): String = "${curta(ida)} – ${curta(volta)}"

    /** Texto da contagem regressiva para uma viagem. */
    fun contagem(ida: Long, volta: Long): String {
        val hoje = hoje()
        val faltam = diasEntre(hoje, ida)
        return when {
            hoje > volta -> "Encerrada"
            hoje >= ida -> "Em andamento"
            faltam == 1L -> "Amanhã"
            else -> "Em $faltam dias"
        }
    }

    fun moeda(valor: Double): String = NumberFormat.getCurrencyInstance(ptBr).format(valor)
}
