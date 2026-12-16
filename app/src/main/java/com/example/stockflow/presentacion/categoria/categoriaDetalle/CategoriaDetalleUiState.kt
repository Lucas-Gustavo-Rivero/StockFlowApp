package com.example.stockflow.presentacion.categoria.categoriaDetalle

import com.example.stockflow.domain.model.Categoria

data class CategoriaDetalleUiState(
    val categoria: Categoria? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
