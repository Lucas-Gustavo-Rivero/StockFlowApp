package com.example.stockflow.presentacion.categoria.CategoriaForm

data class CategoriaFormUiState(
    val id: String? = null,
    val nombre: String = "",
    val descripcion: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
