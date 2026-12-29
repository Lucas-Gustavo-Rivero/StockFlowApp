package com.example.stockflow.presentacion.producto.ProductosLista

sealed interface ProductosListaUIEvent {

    data object CargarProductos: ProductosListaUIEvent

    data object CargarSiguientePagina: ProductosListaUIEvent

    sealed interface FiltrosEvent{
        data class OnBuscarChanged(val buscar: String): ProductosListaUIEvent
        data class OnCategoriaSelected(val categoriaId: String?): ProductosListaUIEvent
        data class OnStockBajoToggled(val stockBajo: Boolean): ProductosListaUIEvent
        data class OnActivFilterChanged(val activo: Boolean?): ProductosListaUIEvent
    }
    data object OnRefresh: ProductosListaUIEvent
}