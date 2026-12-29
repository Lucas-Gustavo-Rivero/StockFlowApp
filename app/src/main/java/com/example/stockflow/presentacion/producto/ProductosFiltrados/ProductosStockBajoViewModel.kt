package com.example.stockflow.presentacion.producto.ProductosFiltrados

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.domain.usecase.producto.GetProductosConStockBajoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductosStockBajoViewModel(
    private val getProductosConStockBajoUseCase: GetProductosConStockBajoUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductosFiltradosUiState())
    val uiState: StateFlow<ProductosFiltradosUiState> = _uiState.asStateFlow()

    init {
        cargarProductosStockBajo()
    }

    fun cargarProductosStockBajo() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = getProductosConStockBajoUseCase()
            result.onSuccess { lista ->
                _uiState.update { it.copy(isLoading = false, productos = lista) }
            }.onFailure { ex ->
                _uiState.update { it.copy(isLoading = false, error = ex.message ?: "Error al cargar productos con stock bajo") }
            }
        }
    }
}