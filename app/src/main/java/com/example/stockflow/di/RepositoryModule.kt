package com.example.stockflow.di

import com.example.stockflow.data.repository.CategoriaRepositoryImpl
import com.example.stockflow.domain.repository.CategoriaRepository
import org.koin.dsl.module

val repositoryModule = module{
    single<CategoriaRepository>{
        CategoriaRepositoryImpl(api = get(), dao = get())
    }
}