package com.example.stockflow.presentacion.Movimiento.MovimientoLista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.domain.usecase.Movimiento.GetMovimientosUseCase
import com.example.stockflow.domain.usecase.producto.GetProductoByCodigoBarraUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MovimientoListaViewModel(
    private val getMovimientosUseCase: GetMovimientosUseCase,
    private val getProductoByCodigoBarraUseCase: GetProductoByCodigoBarraUseCase
): ViewModel()  {

    private val _uiState = MutableStateFlow(MovimientoListaUiState())
    val uiState: StateFlow<MovimientoListaUiState> = _uiState.asStateFlow()

    init {
        cargarMovimientosIniciales()
    }

    fun onEvent(event: MovimientoListaUiEvent){
        when(event){
            is MovimientoListaUiEvent.CargarMovimientos -> cargarMovimientosIniciales()
            is MovimientoListaUiEvent.CargarSiguientePagina -> cargarSiguientePagina()
            is MovimientoListaUiEvent.FiltrosEvent.OnTipoSelected -> {
                _uiState.update { it.copy(tipo = event.tipo) }
                cargarMovimientosIniciales()
            }
            is MovimientoListaUiEvent.FiltrosEvent.OnProductoEscaneado -> {
                buscarYFiltrarPorCodigo(event.codigoBarra)
            }
            is MovimientoListaUiEvent.FiltrosEvent.OnLimpiarProductoSelected -> {
                _uiState.update {
                    it.copy(
                        productoId = null,
                        productoNombreSeleccionado = null
                    )
                }
                cargarMovimientosIniciales()
            }
            is MovimientoListaUiEvent.FiltrosEvent.OnFechaDesdeSelected -> {
                _uiState.update {
                    it.copy(
                        fechaDesde = event.fechaDesde,
                        showFechaDesdePicker = false
                    )
                }
                cargarMovimientosIniciales()
            }
            is MovimientoListaUiEvent.FiltrosEvent.OnFechaHastaSelected -> {
                _uiState.update {
                    it.copy(
                        fechaHasta = event.fechaHasta,
                        showFechaHastaPicker = false
                    )
                }
                cargarMovimientosIniciales()
            }
            is MovimientoListaUiEvent.FiltrosEvent.OnToggleEscanerDialog -> {
                _uiState.update { it.copy(showEscanerDialog = event.show, escanerError = null) }
            }
            is MovimientoListaUiEvent.FiltrosEvent.OnToggleFechaDesdePicker -> {
                _uiState.update { it.copy(showFechaDesdePicker = event.show) }
            }
            is MovimientoListaUiEvent.FiltrosEvent.OnToggleFechaHastaPicker -> {
                _uiState.update { it.copy(showFechaHastaPicker = event.show) }
            }
            is MovimientoListaUiEvent.FiltrosEvent.OnLimpiarFiltros -> {
                _uiState.update {
                    it.copy(
                        productoId = null,
                        productoNombreSeleccionado = null,
                        tipo = null,
                        fechaDesde = null,
                        fechaHasta = null
                    )
                }
                cargarMovimientosIniciales()
            }
            is MovimientoListaUiEvent.OnRefresh -> cargarMovimientosIniciales()
        }
    }

    private fun buscarYFiltrarPorCodigo(codigoBarra: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(escanerError = null, showEscanerDialog = false) }

            val result = getProductoByCodigoBarraUseCase(codigoBarra)

            result.onSuccess { producto ->
                _uiState.update {
                    it.copy(
                        productoId = producto.id,
                        productoNombreSeleccionado = producto.nombre
                    )
                }
                cargarMovimientosIniciales()
            }.onFailure {
                _uiState.update {
                    it.copy(
                        escanerError = "No se encontró ningún producto con el código $codigoBarra"
                    )
                }
            }
        }
    }

    private fun cargarMovimientosIniciales(){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val result = getMovimientosUseCase(
                paginaActual = 1,
                tamPagina = 10,
                productoId = _uiState.value.productoId,
                tipo = _uiState.value.tipo,
                fechaDesde = _uiState.value.fechaDesde,
                fechaHasta = _uiState.value.fechaHasta
            )

            result.onSuccess { paginado ->
                _uiState.update { it.copy(
                    isLoading = false,
                    movimientos = paginado.items,
                    paginaActual = paginado.paginaActual,
                    totalItems = paginado.totalItems,
                    totalPaginas = paginado.totalPaginas,
                    finDeLista = !paginado.tienePaginaSiguiente
                ) }
            }.onFailure { ex ->
                _uiState.update { it.copy(
                    isLoading = false,
                    error = ex.message
                ) }
            }
        }
    }

    private fun cargarSiguientePagina() {
        val state = _uiState.value

        if (state.isLoadingMore || state.finDeLista) return

        val siguientePagina = state.paginaActual + 1

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }

            val result = getMovimientosUseCase(
                paginaActual = siguientePagina,
                tamPagina = 10,
                productoId = state.productoId,
                tipo = state.tipo,
                fechaDesde = state.fechaDesde,
                fechaHasta = state.fechaHasta
            )

            result.onSuccess { paginado ->
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoadingMore = false,
                        movimientos = currentState.movimientos + paginado.items,
                        paginaActual = paginado.paginaActual,
                        totalItems = paginado.totalItems,
                        totalPaginas = paginado.totalPaginas,
                        finDeLista = !paginado.tienePaginaSiguiente
                    )
                }
            }.onFailure { ex ->
                _uiState.update { it.copy(isLoadingMore = false, error = ex.message) }
            }
        }
    }
}