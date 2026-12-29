package com.example.stockflow.presentacion.producto.ProductoCrear

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.domain.usecase.categoria.GetCategoriasUseCase
import com.example.stockflow.domain.usecase.producto.CreateProductoUseCase
import com.example.stockflow.domain.usecase.producto.GetProductoByIdUseCase
import com.example.stockflow.domain.usecase.producto.UpdateProductoUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class ProductoCrearViewModel(
    private val createProductoUseCase: CreateProductoUseCase,
    private val getCategoriasUseCase: GetCategoriasUseCase,
    private val getProductoByIdUseCase: GetProductoByIdUseCase,
    private val updateProductoUseCase: UpdateProductoUseCase
): ViewModel() {

    private val _uiState = MutableStateFlow(ProductoCrearUiState())
    val uiState: StateFlow<ProductoCrearUiState> = _uiState.asStateFlow()
    private val _uiEffect = Channel<ProductoCrearUiEffect>()
    val uiEffect = _uiEffect.receiveAsFlow()

    init {
        viewModelScope.launch {
            getCategoriasUseCase().collect { categorias ->
                _uiState.update { it.copy(categorias = categorias) }
            }
        }
    }

    fun onEvent(event: ProductoCrearUIEvent){
        when(event){
            is ProductoCrearUIEvent.LoadProduct -> {
                cargarProductoParaModificar(event.id)
            }
            is ProductoCrearUIEvent.OnNombreChanged -> {
                _uiState.update { it.copy(nombre = event.nombre) }
            }
            is ProductoCrearUIEvent.OnMarcaChanged -> {
                _uiState.update { it.copy(marca = event.marca) }
            }
            is ProductoCrearUIEvent.OnDescripcionChanged -> {
                _uiState.update { it.copy(descripcion = event.descripcion) }
            }
            is ProductoCrearUIEvent.OnCodigoBarraChanged -> {
                _uiState.update { it.copy(codigoBarra = event.codigoBarra) }
            }
            is ProductoCrearUIEvent.OnPrecioChanged -> {
                _uiState.update { it.copy(precio = event.precio) }
            }
            is ProductoCrearUIEvent.OnStockInicialChanged -> {
                _uiState.update { it.copy(stockInicial = event.stockInicial) }
            }
            is ProductoCrearUIEvent.OnStockMinimoChanged -> {
                _uiState.update { it.copy(stockMinimo = event.stockMinimo) }
            }
            is ProductoCrearUIEvent.OnCategoriaChanged -> {
                _uiState.update { it.copy(categoriaId = event.categoriaId) }
            }
            is ProductoCrearUIEvent.OnSubmit -> {
                submitProducto()
            }
        }
    }

    private fun cargarProductoParaModificar(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = getProductoByIdUseCase(id)

            result.onSuccess { producto ->
                _uiState.update {
                    it.copy(
                        id = producto.id,
                        nombre = producto.nombre,
                        marca = producto.marca ?: "",
                        descripcion = producto.descripcion ?: "",
                        codigoBarra = producto.codigoBarra,
                        precio = producto.precio.toString(),
                        stockMinimo = producto.stockMinimo.toString(),
                        categoriaId = producto.categoriaId,
                        isLoading = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = err.message ?: "Error al cargar el producto"
                    )
                }
            }
        }
    }
    private fun submitProducto(){
        val estadoActual = _uiState.value

        val precio = estadoActual.precio.toDoubleOrNull() ?: 1.0
        val stockInicial = estadoActual.stockInicial.toIntOrNull() ?: 0
        val stockMinimo = estadoActual.stockMinimo.toIntOrNull() ?: 0

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val result = if (estadoActual.id.isNullOrBlank()) {
                // 🆕 MODO CREAR
                createProductoUseCase(
                    nombre = estadoActual.nombre,
                    descripcion = estadoActual.descripcion,
                    marca = estadoActual.marca,
                    codigoBarra = estadoActual.codigoBarra,
                    precio = precio,
                    stockInicial = stockInicial,
                    stockMinimo = stockMinimo,
                    categoriaId = estadoActual.categoriaId
                )
            } else {
                // ✏️ MODO MODIFICAR
                updateProductoUseCase(
                    id = estadoActual.id,
                    nombre = estadoActual.nombre,
                    descripcion = estadoActual.descripcion,
                    marca = estadoActual.marca,
                    codigoBarra = estadoActual.codigoBarra,
                    precio = precio,
                    stockMinimo = stockMinimo,
                    categoriaId = estadoActual.categoriaId
                )
            }

            result.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
                _uiEffect.send(ProductoCrearUiEffect.SaveSuccess)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = err.message ?: "Error al guardar el producto"
                    )
                }
            }
        }
    }
}