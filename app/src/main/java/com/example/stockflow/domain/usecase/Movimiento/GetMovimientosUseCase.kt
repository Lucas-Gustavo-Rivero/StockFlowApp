package com.example.stockflow.domain.usecase.Movimiento

import com.example.stockflow.domain.model.TipoMovimiento
import com.example.stockflow.domain.repository.MovimientoRepository

class GetMovimientosUseCase(
    private val repository: MovimientoRepository
) {

    suspend operator fun invoke(paginaActual: Int = 1,
                                tamPagina: Int = 10,
                                productoId: String? = null,
                                tipo: TipoMovimiento? = null,
                                fechaDesde: String? = null,
                                fechaHasta: String? = null)
    = repository.getMovimientos(paginaActual, tamPagina, productoId, tipo, fechaDesde, fechaHasta)
}