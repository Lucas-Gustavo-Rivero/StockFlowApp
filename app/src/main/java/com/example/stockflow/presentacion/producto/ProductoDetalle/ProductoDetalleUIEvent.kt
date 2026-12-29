package com.example.stockflow.presentacion.producto.ProductoDetalle

sealed interface ProductoDetalleUIEvent {

    data class LoadProduct(val id: String): ProductoDetalleUIEvent
    data class OnToggleStatus(val id: String): ProductoDetalleUIEvent

}