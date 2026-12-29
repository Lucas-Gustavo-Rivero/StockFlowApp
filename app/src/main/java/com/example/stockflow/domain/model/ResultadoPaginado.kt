package com.example.stockflow.domain.model

data class ResultadoPaginado<T>(
    val items: List<T>,
    val paginaActual: Int,
    val tamPagina: Int,
    val totalItems: Int,
    val totalPaginas: Int
){
    val tienePaginaSiguiente: Boolean
        get() = paginaActual < totalPaginas
}
