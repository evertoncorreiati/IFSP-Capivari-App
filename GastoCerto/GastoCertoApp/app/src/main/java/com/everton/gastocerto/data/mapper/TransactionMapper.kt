package com.everton.gastocerto.data.mapper

import com.everton.gastocerto.data.remote.dto.TransactionDto
import com.everton.gastocerto.domain.model.Transaction
import com.everton.gastocerto.domain.model.TransactionType
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// Mesmo formato do DATETIME do MySQL, assim não é preciso converter nada no PHP.
private val apiDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

fun TransactionDto.toDomain(): Transaction = Transaction(
    id = id ?: 0L,
    description = description,
    amount = BigDecimal.valueOf(amount),
    date = LocalDateTime.parse(date, apiDateFormatter),
    type = TransactionType.valueOf(type),
    category = category,
    note = observacao.orEmpty(),
    paymentMethod = formaPagamento
)

fun Transaction.toDto(): TransactionDto = TransactionDto(
    // id 0 significa "transação nova": vai como null e o MySQL gera o id.
    id = if (id == 0L) null else id,
    description = description,
    amount = amount.toDouble(),
    date = date.withNano(0).format(apiDateFormatter),
    type = type.name,
    category = category,
    observacao = note,
    formaPagamento = paymentMethod
)
