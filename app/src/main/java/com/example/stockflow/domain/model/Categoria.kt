package com.example.stockflow.domain.model

data class Categoria(
    val id: String,
    val nombre: String,
    val descripcion: String?,
    val activo: Boolean
)

//Lo de la fecha de creacion opcional por el momento


