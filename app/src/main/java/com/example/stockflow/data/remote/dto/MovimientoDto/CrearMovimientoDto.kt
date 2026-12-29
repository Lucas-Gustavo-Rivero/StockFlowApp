package com.example.stockflow.data.remote.dto.MovimientoDto

import com.example.stockflow.domain.model.MotivoMovimiento
import com.example.stockflow.domain.model.TipoMovimiento

data class CrearMovimientoDto(
    val productoId: String,
    val tipo: String,
    val motivo: String,
    val cantidad: Int
)
