package com.everton.gastocerto.util

import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val brazilLocale: Locale = Locale.forLanguageTag("pt-BR")
private val currencyFormat: NumberFormat = NumberFormat.getCurrencyInstance(brazilLocale)
private val screenDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

fun BigDecimal.toBrl(): String = currencyFormat.format(this)

fun LocalDateTime.toScreenDate(): String = format(screenDateFormatter)

// Aceita "120,50" ou "120.50" digitado pelo usuário.
fun String.toAmountOrNull(): BigDecimal? =
    trim().replace(",", ".").toBigDecimalOrNull()
