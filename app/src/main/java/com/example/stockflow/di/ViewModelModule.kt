package com.example.stockflow.di

import com.example.stockflow.presentacion.Movimiento.MovimientoLista.MovimientoListaViewModel
import com.example.stockflow.presentacion.Movimiento.RegistrarMovimiento.RegistrarMovimientoViewModel
import com.example.stockflow.presentacion.categoria.CategoriaForm.CategoriaFormViewModel
import com.example.stockflow.presentacion.categoria.categoriaDetalle.CategoriaDetalleViewModel
import com.example.stockflow.presentacion.categoria.categoriaLista.CategoriasViewModel
import com.example.stockflow.presentacion.producto.ProductoCrear.ProductoCrearViewModel
import com.example.stockflow.presentacion.producto.ProductoDetalle.ProductoDetalleViewModel
import com.example.stockflow.presentacion.producto.ProductosFiltrados.ProductosAgotadosViewModel
import com.example.stockflow.presentacion.producto.ProductosFiltrados.ProductosStockBajoViewModel
import com.example.stockflow.presentacion.producto.ProductosLista.ProductosListaViewModel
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
    viewModel{
        ProductosListaViewModel(getProductosUseCase = get(), getCategoriasUseCase = get())
    }

    viewModel {
        ProductoCrearViewModel(
            createProductoUseCase = get(),
            getCategoriasUseCase = get(),
            getProductoByIdUseCase = get(),
            updateProductoUseCase = get()
        )
    }

    viewModel {
        ProductoDetalleViewModel(
            getProductoByIdUseCase = get(),
            getCategoriaByIdUseCase = get(),
            patchEstadoProductoUseCase = get()
        )
    }

    viewModel {
        MovimientoListaViewModel(
            getMovimientosUseCase = get(),
            getProductoByCodigoBarraUseCase = get()
        )
    }

    viewModel {
        RegistrarMovimientoViewModel(
            createMovimientoUseCase = get(),
            getProductoByCodigoBarraUseCase = get(),
            getProductoByIdUseCase = get()
        )
    }

    viewModel {
        ProductosStockBajoViewModel(getProductosConStockBajoUseCase = get())
    }

    viewModel {
        ProductosAgotadosViewModel(getProductosAgotadosUseCase = get())
    }
}