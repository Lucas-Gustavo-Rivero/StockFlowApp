package com.example.stockflow.di

import com.example.stockflow.data.repository.CategoriaRepositoryImpl
import com.example.stockflow.data.repository.MovimientoRepositoryImpl
import com.example.stockflow.data.repository.ProductoRepositoryImpl
import com.example.stockflow.domain.repository.CategoriaRepository
import com.example.stockflow.domain.repository.MovimientoRepository
import com.example.stockflow.domain.repository.ProductoRepository
import org.koin.dsl.module

val repositoryModule = module{
    single<CategoriaRepository>{
        CategoriaRepositoryImpl(api = get(), dao = get())
    }

    single<ProductoRepository> {
        ProductoRepositoryImpl(api = get())
    }

    single<MovimientoRepository>{
        MovimientoRepositoryImpl(api = get())
    }
}