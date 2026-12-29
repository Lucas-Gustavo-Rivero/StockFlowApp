package com.example.stockflow.presentacion.producto.ProductosFiltrados

import com.example.stockflow.domain.model.Producto

data class ProductosFiltradosUiState(
    val productos: List<Producto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)