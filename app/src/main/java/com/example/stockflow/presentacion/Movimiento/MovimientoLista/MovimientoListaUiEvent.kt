package com.example.stockflow.presentacion.Movimiento.MovimientoLista

import com.example.stockflow.domain.model.TipoMovimiento

sealed interface MovimientoListaUiEvent {

    data object CargarMovimientos : MovimientoListaUiEvent
    data object CargarSiguientePagina : MovimientoListaUiEvent

    sealed interface FiltrosEvent : MovimientoListaUiEvent {
        data class OnTipoSelected(val tipo: TipoMovimiento?) : FiltrosEvent
        data class OnProductoEscaneado(val codigoBarra: String) : FiltrosEvent
        data object OnLimpiarProductoSelected : FiltrosEvent
        data class OnFechaDesdeSelected(val fechaDesde: String?) : FiltrosEvent
        data class OnFechaHastaSelected(val fechaHasta: String?) : FiltrosEvent
        data class OnToggleEscanerDialog(val show: Boolean) : FiltrosEvent
        data class OnToggleFechaDesdePicker(val show: Boolean) : FiltrosEvent
        data class OnToggleFechaHastaPicker(val show: Boolean) : FiltrosEvent
        data object OnLimpiarFiltros : FiltrosEvent
    }

    data object OnRefresh : MovimientoListaUiEvent
}