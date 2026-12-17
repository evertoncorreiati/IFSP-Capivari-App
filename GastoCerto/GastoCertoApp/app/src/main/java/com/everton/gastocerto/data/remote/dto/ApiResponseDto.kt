package com.everton.gastocerto.data.remote.dto

// Resposta padrão da API para POST, PUT e DELETE.
data class ApiResponseDto(
    val success: Boolean,
    val message: String?,
    val id: Long?
)
