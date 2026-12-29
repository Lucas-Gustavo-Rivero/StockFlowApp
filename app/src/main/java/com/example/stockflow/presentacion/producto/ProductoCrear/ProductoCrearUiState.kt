package com.example.stockflow.presentacion.producto.ProductoCrear

import com.example.stockflow.domain.model.Categoria

data class ProductoCrearUiState(
    val id: String? = null,
    val nombre: String = "",
    val marca: String? = "",
    val descripcion: String? = "",
    val codigoBarra: String = "",
    val precio: String = "",
    val stockInicial: String = "",
    val stockMinimo: String = "",
    val categoriaId: String = "",

    val categorias: List<Categoria> = emptyList(),

    val isLoading: Boolean = false,
    val error: String? = null
)
