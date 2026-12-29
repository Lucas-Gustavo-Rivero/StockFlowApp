package com.example.stockflow.presentacion.Movimiento.RegistrarMovimiento

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.domain.model.MotivoMovimiento
import com.example.stockflow.domain.model.TipoMovimiento
import com.example.stockflow.domain.usecase.Movimiento.CreateMovimientoUseCase
import com.example.stockflow.domain.usecase.producto.GetProductoByCodigoBarraUseCase
import com.example.stockflow.domain.usecase.producto.GetProductoByIdUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistrarMovimientoViewModel(
    private val createMovimientoUseCase: CreateMovimientoUseCase,
    private val getProductoByCodigoBarraUseCase: GetProductoByCodigoBarraUseCase,
    private val getProductoByIdUseCase: GetProductoByIdUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistrarMovimientoUiState())
    val uiState: StateFlow<RegistrarMovimientoUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<RegistrarMovimientoUiEffect>()
    val uiEffect = _uiEffect.receiveAsFlow()

    fun onEvent(event: RegistrarMovimientoUiEvent) {
        when (event) {
            is RegistrarMovimientoUiEvent.CargarProductoPorId -> cargarProductoPorId(event.productoId)
            is RegistrarMovimientoUiEvent.OnTipoChanged -> {
                val nuevoMotivo = obtenerMotivoPorDefecto(event.tipo)
                _uiState.update { it.copy(tipo = event.tipo, motivo = nuevoMotivo) }
            }
            is RegistrarMovimientoUiEvent.OnMotivoChanged -> {
                _uiState.update { it.copy(motivo = event.motivo) }
            }
            is RegistrarMovimientoUiEvent.OnAjusteDireccionChanged -> {
                _uiState.update { it.copy(esAjustePositivo = event.esPositivo) }
            }
            is RegistrarMovimientoUiEvent.OnCantidadChanged -> {
                val nuevaCantidad = event.cantidad.coerceAtLeast(1)
                _uiState.update { it.copy(cantidad = nuevaCantidad) }
            }
            is RegistrarMovimientoUiEvent.OnModificarCantidad -> {
                val nuevaCantidad = (_uiState.value.cantidad + event.delta).coerceAtLeast(1)
                _uiState.update { it.copy(cantidad = nuevaCantidad) }
            }
            is RegistrarMovimientoUiEvent.OnObservacionChanged -> {
                _uiState.update { it.copy(observacion = event.observacion) }
            }
            is RegistrarMovimientoUiEvent.OnCodigoEscaneado -> {
                buscarProductoPorCodigo(event.codigoBarra)
            }
            is RegistrarMovimientoUiEvent.OnToggleEscanerDialog -> {
                _uiState.update { it.copy(showEscanerDialog = event.show, escanerError = null) }
            }
            is RegistrarMovimientoUiEvent.ConfirmarMovimiento -> {
                confirmarMovimiento()
            }
        }
    }

    private fun obtenerMotivoPorDefecto(tipo: TipoMovimiento): MotivoMovimiento {
        return when (tipo) {
            TipoMovimiento.ENTRADA -> MotivoMovimiento.REPOSICION
            TipoMovimiento.SALIDA -> MotivoMovimiento.VENTA
            TipoMovimiento.AJUSTE_POSITIVO, TipoMovimiento.AJUSTE_NEGATIVO -> MotivoMovimiento.CORRECCION_INVENTARIO
            TipoMovimiento.STOCK_INICIAL -> MotivoMovimiento.OTRO
        }
    }

    private fun cargarProductoPorId(productoId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = getProductoByIdUseCase(productoId)
            result.onSuccess { producto ->
                _uiState.update { it.copy(isLoading = false, producto = producto) }
            }.onFailure { ex ->
                _uiState.update { it.copy(isLoading = false, error = ex.message ?: "Error al cargar producto") }
            }
        }
    }

    private fun buscarProductoPorCodigo(codigoBarra: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, escanerError = null, showEscanerDialog = false) }
            val result = getProductoByCodigoBarraUseCase(codigoBarra)
            result.onSuccess { producto ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        producto = producto
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        escanerError = "No se encontró ningún producto con el código $codigoBarra"
                    )
                }
            }
        }
    }

    private fun confirmarMovimiento() {
        val state = _uiState.value
        val producto = state.producto ?: return
        if (!state.canConfirm) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val result = createMovimientoUseCase(
                productoId = producto.id,
                tipo = state.tipoEfectivo,
                motivo = state.motivo,
                cantidad = state.cantidad
            )

            result.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
                _uiEffect.send(RegistrarMovimientoUiEffect.MovimientoConfirmadoSuccess)
            }.onFailure { ex ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = ex.message ?: "Error al registrar el movimiento"
                    )
                }
            }
        }
    }
}