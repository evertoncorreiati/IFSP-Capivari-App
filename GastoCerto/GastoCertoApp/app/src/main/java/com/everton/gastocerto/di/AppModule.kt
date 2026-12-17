package com.everton.gastocerto.di

import com.everton.gastocerto.data.repository.TransactionRepositoryImpl
import com.everton.gastocerto.domain.repository.TransactionRepository
import com.everton.gastocerto.ui.home.HomeViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    // Uma única instância do repositório para o app inteiro.
    single<TransactionRepository> { TransactionRepositoryImpl(get()) }

    viewModel { HomeViewModel(get()) }
}
