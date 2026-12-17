package com.example.stockflow.data.remote.dto.ProductoDto

data class ProductoResponseDto(
    val id: String,
    val nombre: String,
    val descripcion: String?,
    val marca: String?,
    val codigoBarra: String,
    val precio: Double,
    val stockActual: Int,
    val stockMinimo: Int,
    val categoriaId: String,
    val activo: Boolean
)
