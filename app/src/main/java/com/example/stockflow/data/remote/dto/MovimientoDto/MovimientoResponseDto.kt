package com.example.stockflow.data.remote.dto.MovimientoDto

data class MovimientoResponseDto (
    val id: String,
    val productoId: String,
    val productoNombre: String? = null,
    val tipo: String,
    val motivo: String?,
    val cantidad: Int,
    val stockAnterior: Int,
    val stockResultante: Int,
    val fecha: String
)