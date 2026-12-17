package com.example.stockflow.domain.model

data class Producto(
    val id: String,
    val nombre: String,
    val descripcion: String?,
    val marca: String?,
    val codigoBarra: String,
    val precio: Double,
    val stockActual: Int,
    val stockMinimo: Int,
    val categoriaId: String,
    val activo: Boolean,
)

//Fecha de creacion y modificacion por el momento opcional

