package com.example.stockflow.data.remote.dto

data class PaginacionResponse<T>(
    val items: List<T>,
    val pagina: Int,
    val tamPagina: Int,
    val cantidadElem: Int,
    val paginasTotales: Int
)
