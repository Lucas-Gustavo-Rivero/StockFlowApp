package com.example.stockflow.presentacion.producto.ProductoCrear

sealed interface ProductoCrearUIEvent {

    data class LoadProduct(val id: String) : ProductoCrearUIEvent
    data class OnNombreChanged(val nombre: String): ProductoCrearUIEvent
    data class OnMarcaChanged(val marca: String?): ProductoCrearUIEvent
    data class OnDescripcionChanged(val descripcion: String?): ProductoCrearUIEvent
    data class OnCodigoBarraChanged(val codigoBarra: String): ProductoCrearUIEvent
    data class OnPrecioChanged(val precio: String): ProductoCrearUIEvent
    data class OnStockInicialChanged(val stockInicial: String): ProductoCrearUIEvent
    data class OnStockMinimoChanged(val stockMinimo: String): ProductoCrearUIEvent
    data class OnCategoriaChanged(val categoriaId: String): ProductoCrearUIEvent
    data object OnSubmit: ProductoCrearUIEvent
}