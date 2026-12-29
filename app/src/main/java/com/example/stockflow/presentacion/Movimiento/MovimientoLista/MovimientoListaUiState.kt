package com.example.stockflow.presentacion.Movimiento.MovimientoLista

import com.example.stockflow.domain.model.Movimiento
import com.example.stockflow.domain.model.TipoMovimiento

data class MovimientoListaUiState(

    val movimientos: List<Movimiento> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,

    // Paginacion
    val paginaActual: Int = 1,
    val totalPaginas: Int = 1,
    val totalItems: Int = 0,
    val finDeLista: Boolean = false,

    // Filtros
    val productoId: String? = null,
    val productoNombreSeleccionado: String? = null,
    val tipo: TipoMovimiento? = null,
    val fechaDesde: String? = null,
    val fechaHasta: String? = null,

    // Dialog Control
    val showEscanerDialog: Boolean = false,
    val showFechaDesdePicker: Boolean = false,
    val showFechaHastaPicker: Boolean = false,
    val escanerError: String? = null
)