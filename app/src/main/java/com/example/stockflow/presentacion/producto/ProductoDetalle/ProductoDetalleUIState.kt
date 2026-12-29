package com.example.stockflow.presentacion.producto.ProductoDetalle

import com.example.stockflow.domain.model.Categoria
import com.example.stockflow.domain.model.Producto

data class ProductoDetalleUIState(

    val producto: Producto? = null,
    val categoria: Categoria? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
