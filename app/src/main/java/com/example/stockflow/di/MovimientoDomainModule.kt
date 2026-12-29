package com.example.stockflow.di

import com.example.stockflow.domain.usecase.Movimiento.CreateMovimientoUseCase
import com.example.stockflow.domain.usecase.Movimiento.GetMovimientoByIdUseCase
import com.example.stockflow.domain.usecase.Movimiento.GetMovimientosUseCase
import org.koin.dsl.module

val movimientoDomainModule = module {
    factory { CreateMovimientoUseCase(get()) }
    factory { GetMovimientoByIdUseCase(get()) }
    factory { GetMovimientosUseCase(get()) }
}