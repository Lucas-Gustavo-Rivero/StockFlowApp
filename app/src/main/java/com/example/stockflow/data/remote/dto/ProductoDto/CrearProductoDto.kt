package com.example.stockflow.data.remote.dto.ProductoDto

data class CrearProductoDto(
    val nombre: String,
    val descripcion: String?,
    val marca: String?,
    val codigoBarra: String,
    val precio: Double,
    val stockInicial: Int,
    val stockMinimo: Int,
    val categoriaId: String
)
