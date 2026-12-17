package com.everton.gastocerto.di

import android.util.Log
import com.everton.gastocerto.data.remote.GastoCertoApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// 10.0.2.2 é o "localhost" do computador visto de dentro do emulador.
// Os arquivos PHP devem ficar em htdocs/gastocerto/api no XAMPP.
private const val BASE_URL = "http://10.0.2.2/gastocerto/api/"

val networkModule = module {

    // Logs HTTP: no Logcat, filtre pela tag GastoCertoHttp.
    single {
        HttpLoggingInterceptor(object : HttpLoggingInterceptor.Logger {
            override fun log(message: String) {
                Log.d("GastoCertoHttp", message)
            }
        }).apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    single {
        OkHttpClient.Builder()
            .addInterceptor(get<HttpLoggingInterceptor>())
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single<GastoCertoApi> {
        get<Retrofit>().create(GastoCertoApi::class.java)
    }
}
