package com.everton.gastocerto.data.remote

import com.everton.gastocerto.data.remote.dto.ApiResponseDto
import com.everton.gastocerto.data.remote.dto.TransactionDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

// Todos os métodos usam o mesmo endpoint; o PHP decide a operação pelo verbo HTTP.
interface GastoCertoApi {

    // Quando category é null, o Retrofit não envia o parâmetro e a API devolve tudo.
    @GET("transacoes.php")
    suspend fun getTransactions(
        @Query("categoria") category: String? = null
    ): List<TransactionDto>

    @POST("transacoes.php")
    suspend fun insertTransaction(@Body transaction: TransactionDto): ApiResponseDto

    @PUT("transacoes.php")
    suspend fun updateTransaction(@Body transaction: TransactionDto): ApiResponseDto

    @DELETE("transacoes.php")
    suspend fun deleteTransaction(@Query("id") id: Long): ApiResponseDto
}
