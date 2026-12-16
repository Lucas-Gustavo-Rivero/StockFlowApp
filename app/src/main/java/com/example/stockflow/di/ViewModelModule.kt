package com.example.stockflow.di

import com.example.stockflow.presentacion.categoria.CategoriaForm.CategoriaFormViewModel
import com.example.stockflow.presentacion.categoria.categoriaDetalle.CategoriaDetalleViewModel
import com.example.stockflow.presentacion.categoria.categoriaLista.CategoriasViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel{
        CategoriasViewModel(getCategoriasUseCase = get(), refreshCategoriasUseCase = get())
    }
    viewModel {
        CategoriaDetalleViewModel(getCategoriaByIdUseCase = get(), pathEstadoCategoriaUseCase = get())
    }
    viewModel {
        CategoriaFormViewModel(
            createCategoriaUseCase = get(),
            updateCategoriaUseCase = get(),
            getCategoriaByIdUseCase = get()
        )
    }
}