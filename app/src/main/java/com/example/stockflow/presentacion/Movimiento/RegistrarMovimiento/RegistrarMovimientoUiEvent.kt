package com.example.stockflow.presentacion.Movimiento.RegistrarMovimiento

import com.example.stockflow.domain.model.MotivoMovimiento
import com.example.stockflow.domain.model.TipoMovimiento

sealed interface RegistrarMovimientoUiEvent {
    data class CargarProductoPorId(val productoId: String) : RegistrarMovimientoUiEvent
    data class OnTipoChanged(val tipo: TipoMovimiento) : RegistrarMovimientoUiEvent
    data class OnMotivoChanged(val motivo: MotivoMovimiento) : RegistrarMovimientoUiEvent
    data class OnAjusteDireccionChanged(val esPositivo: Boolean) : RegistrarMovimientoUiEvent
    data class OnCantidadChanged(val cantidad: Int) : RegistrarMovimientoUiEvent
    data class OnModificarCantidad(val delta: Int) : RegistrarMovimientoUiEvent
    data class OnObservacionChanged(val observacion: String) : RegistrarMovimientoUiEvent
    data class OnCodigoEscaneado(val codigoBarra: String) : RegistrarMovimientoUiEvent
    data class OnToggleEscanerDialog(val show: Boolean) : RegistrarMovimientoUiEvent
    data object ConfirmarMovimiento : RegistrarMovimientoUiEvent
}