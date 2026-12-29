package com.example.stockflow.domain.model

data class Movimiento(
    val id: String,
    val productoId: String,
    val productoNombre: String? = null,
    val tipo: TipoMovimiento,
    val motivo: MotivoMovimiento?,
    val cantidad: Int,
    val stockAnterior: Int,
    val stockResultante: Int,
    val fecha: String
)