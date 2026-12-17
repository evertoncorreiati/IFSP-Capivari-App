package com.everton.gastocerto.domain.model

// Opções fixas exibidas nos chips do formulário e do filtro.
object TransactionOptions {

    val categories = listOf(
        "Alimentação",
        "Transporte",
        "Moradia",
        "Saúde",
        "Lazer",
        "Educação",
        "Salário",
        "Outros"
    )

    val paymentMethods = listOf(
        "Dinheiro",
        "Pix",
        "Débito",
        "Crédito"
    )
}
