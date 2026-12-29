package com.example.stockflow.presentacion.producto.ProductoDetalle

sealed interface ProductoDetalleUIEffect {
    data object StatusChangedSuccess : ProductoDetalleUIEffect
}