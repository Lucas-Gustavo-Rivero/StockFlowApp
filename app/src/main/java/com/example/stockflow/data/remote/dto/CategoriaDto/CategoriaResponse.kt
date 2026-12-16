package com.example.stockflow.data.remote.dto.CategoriaDto

data class CategoriaResponse(
    val id: String,
    val nombre: String,
    val descripcion: String?,
    val activo: Boolean
)

