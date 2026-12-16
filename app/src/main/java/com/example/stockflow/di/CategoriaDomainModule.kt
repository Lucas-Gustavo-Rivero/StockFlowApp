package com.example.stockflow.di

import com.example.stockflow.domain.usecase.categoria.GetCategoriasUseCase
import com.example.stockflow.domain.usecase.categoria.createCategoriaUseCase
import com.example.stockflow.domain.usecase.categoria.getCategoriaByIdUseCase
import com.example.stockflow.domain.usecase.categoria.patchEstadoCategoriaUseCase
import com.example.stockflow.domain.usecase.categoria.refreshCategoriasUseCase
import com.example.stockflow.domain.usecase.categoria.updateCategoriaUseCase
import org.koin.dsl.module

val categoriaDomainModule = module {
    factory { GetCategoriasUseCase(get()) }
    factory { getCategoriaByIdUseCase(get()) }
    factory { refreshCategoriasUseCase(get()) }
    factory { createCategoriaUseCase(get()) }
    factory { updateCategoriaUseCase(get()) }
    factory { patchEstadoCategoriaUseCase(get()) }
}