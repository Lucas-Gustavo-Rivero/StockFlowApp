package com.example.stockflow.presentacion.producto.ProductoCrear

sealed interface ProductoCrearUiEffect {
    data object SaveSuccess : ProductoCrearUiEffect
}