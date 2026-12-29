package com.example.stockflow.presentacion.Movimiento.RegistrarMovimiento

sealed interface RegistrarMovimientoUiEffect {
    data object MovimientoConfirmadoSuccess : RegistrarMovimientoUiEffect
}