package com.example.stockflow.presentacion.categoria.categoriaLista

import com.example.stockflow.domain.model.Categoria

data class CategoriasUiState(
    val categorias: List<Categoria> = emptyList(),
    val errorMessage: String? = null,
    val filtroActivo: Boolean? = null
)


