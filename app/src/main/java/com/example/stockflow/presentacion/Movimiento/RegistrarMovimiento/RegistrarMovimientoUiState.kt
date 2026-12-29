package com.example.stockflow.presentacion.Movimiento.RegistrarMovimiento

import com.example.stockflow.domain.model.MotivoMovimiento
import com.example.stockflow.domain.model.Producto
import com.example.stockflow.domain.model.TipoMovimiento

data class RegistrarMovimientoUiState(
    val producto: Producto? = null,
    val tipo: TipoMovimiento = TipoMovimiento.ENTRADA,
    val motivo: MotivoMovimiento = MotivoMovimiento.REPOSICION,
    val esAjustePositivo: Boolean = true,
    val cantidad: Int = 1,
    val observacion: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val showEscanerDialog: Boolean = false,
    val escanerError: String? = null
) {
    val tipoEfectivo: TipoMovimiento
        get() = when (tipo) {
            TipoMovimiento.ENTRADA -> TipoMovimiento.ENTRADA
            TipoMovimiento.SALIDA -> TipoMovimiento.SALIDA
            TipoMovimiento.AJUSTE_POSITIVO, TipoMovimiento.AJUSTE_NEGATIVO -> {
                if (esAjustePositivo) TipoMovimiento.AJUSTE_POSITIVO else TipoMovimiento.AJUSTE_NEGATIVO
            }
            TipoMovimiento.STOCK_INICIAL -> TipoMovimiento.STOCK_INICIAL
        }

    val esSuma: Boolean
        get() = tipoEfectivo == TipoMovimiento.ENTRADA || tipoEfectivo == TipoMovimiento.AJUSTE_POSITIVO || tipoEfectivo == TipoMovimiento.STOCK_INICIAL

    val stockActual: Int
        get() = producto?.stockActual ?: 0

    val stockResultante: Int
        get() = if (esSuma) stockActual + cantidad else stockActual - cantidad

    val esStockInsuficiente: Boolean
        get() = stockResultante < 0

    val canConfirm: Boolean
        get() = producto != null && cantidad > 0 && !esStockInsuficiente && !isLoading
}