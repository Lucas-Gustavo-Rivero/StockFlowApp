package com.example.stockflow.di

import com.example.stockflow.domain.usecase.producto.CreateProductoUseCase
import com.example.stockflow.domain.usecase.producto.GetProductoByCodigoBarraUseCase
import com.example.stockflow.domain.usecase.producto.GetProductoByIdUseCase
import com.example.stockflow.domain.usecase.producto.GetProductosAgotadosUseCase
import com.example.stockflow.domain.usecase.producto.GetProductosConStockBajoUseCase
import com.example.stockflow.domain.usecase.producto.GetProductosUseCase
import com.example.stockflow.domain.usecase.producto.PatchEstadoProductoUseCase
import com.example.stockflow.domain.usecase.producto.UpdateProductoUseCase
import org.koin.dsl.module

val productoDomainModule = module {
    factory { CreateProductoUseCase(get()) }
    factory { GetProductoByCodigoBarraUseCase(get()) }
    factory { GetProductoByIdUseCase(get()) }
    factory { GetProductosAgotadosUseCase(get())  }
    factory { GetProductosConStockBajoUseCase(get()) }
    factory { GetProductosUseCase(get()) }
    factory { PatchEstadoProductoUseCase(get()) }
    factory { UpdateProductoUseCase(get()) }
}