package com.example.stockflow.presentacion.producto.ProductoDetalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.domain.usecase.categoria.getCategoriaByIdUseCase
import com.example.stockflow.domain.usecase.producto.GetProductoByIdUseCase
import com.example.stockflow.domain.usecase.producto.PatchEstadoProductoUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductoDetalleViewModel(

    private val getProductoByIdUseCase: GetProductoByIdUseCase,
    private val getCategoriaByIdUseCase: getCategoriaByIdUseCase,
    private val patchEstadoProductoUseCase : PatchEstadoProductoUseCase

): ViewModel() {

    private val _uiState = MutableStateFlow(ProductoDetalleUIState())
    val uiState: StateFlow<ProductoDetalleUIState> = _uiState.asStateFlow()
    private val _uiEffect = Channel<ProductoDetalleUIEffect>()
    val uiEffect = _uiEffect.receiveAsFlow()

    fun onEvent(event: ProductoDetalleUIEvent){
        when(event){
            is ProductoDetalleUIEvent.LoadProduct -> {
                cargarProducto(event.id)
            }
            is ProductoDetalleUIEvent.OnToggleStatus -> {
                cambiarEstadoProducto(event.id)
            }
        }
    }

    private fun cargarProducto(id: String){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val resultProducto = getProductoByIdUseCase(id)

            resultProducto.onSuccess { producto ->
                if (producto.categoriaId.isNotBlank()) {
                    val resultCategoria = getCategoriaByIdUseCase(producto.categoriaId)
                    resultCategoria.onSuccess { categoria ->
                        _uiState.update { it.copy(
                            isLoading = false,
                            producto = producto,
                            categoria = categoria
                        ) }
                    }.onFailure {
                        _uiState.update { it.copy(
                            isLoading = false,
                            producto = producto,
                            categoria = null
                        ) }
                    }
                } else {
                    _uiState.update { it.copy(
                        isLoading = false,
                        producto = producto,
                        categoria = null
                    ) }
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = err.message ?: "Error al cargar el producto") }
            }

        }
    }

    private fun cambiarEstadoProducto(id: String){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = patchEstadoProductoUseCase(id)

            result.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
                _uiEffect.send(ProductoDetalleUIEffect.StatusChangedSuccess)
            }.onFailure { err ->
                _uiState.update { it.copy(
                    isLoading = false,
                    error = err.message ?: "Error al cambiar el estado del producto"
                    ) }
            }
        }
    }
}