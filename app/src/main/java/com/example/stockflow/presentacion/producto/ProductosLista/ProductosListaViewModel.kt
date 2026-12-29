package com.example.stockflow.presentacion.producto.ProductosLista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.domain.usecase.categoria.GetCategoriasUseCase
import com.example.stockflow.domain.usecase.producto.GetProductosUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductosListaViewModel(
    private val getProductosUseCase: GetProductosUseCase,
    private val getCategoriasUseCase: GetCategoriasUseCase
): ViewModel() {

    private val _uiState = MutableStateFlow(ProductosListaUiEstate())
    val uiState: StateFlow<ProductosListaUiEstate> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getCategoriasUseCase().collect{ categorias ->
                _uiState.update { it.copy(categorias = categorias) }
            }
        }
    }

    fun onEvent(event: ProductosListaUIEvent){
        when(event){
            is ProductosListaUIEvent.CargarProductos -> cargarProductosIniciales()
            is ProductosListaUIEvent.CargarSiguientePagina -> cargarSiguientePagina()
            is ProductosListaUIEvent.FiltrosEvent.OnBuscarChanged -> {
                _uiState.update { it.copy(buscar = event.buscar) }
                cargarProductosIniciales()
            }
            is ProductosListaUIEvent.FiltrosEvent.OnCategoriaSelected -> {
                _uiState.update { it.copy(categoriaId = event.categoriaId) }
                cargarProductosIniciales()
            }
            is ProductosListaUIEvent.FiltrosEvent.OnStockBajoToggled -> {
                _uiState.update { it.copy(stockBajo = event.stockBajo) }
                cargarProductosIniciales()
            }
            is ProductosListaUIEvent.FiltrosEvent.OnActivFilterChanged -> {
                _uiState.update { it.copy(activo = event.activo) }
                cargarProductosIniciales()
            }
            is ProductosListaUIEvent.OnRefresh -> cargarProductosIniciales()
        }
    }

    private fun cargarProductosIniciales(){
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true, error = null) }

            val result = getProductosUseCase(
                paginaActual = 1,
                tamPagina = 10,
                buscar = _uiState.value.buscar,
                categoriaId = _uiState.value.categoriaId,
                stockBajo = _uiState.value.stockBajo,
                activo = _uiState.value.activo
            )

            result.onSuccess { paginado ->
                _uiState.update { it.copy(
                    isLoading = false,
                    productos = paginado.items,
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

    private fun cargarSiguientePagina(){
        if(_uiState.value.isLoadingMore || _uiState.value.finDeLista) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true, error = null) }

            val result = getProductosUseCase(
                paginaActual = _uiState.value.paginaActual + 1,
                tamPagina = 10,
                buscar = _uiState.value.buscar,
                categoriaId = _uiState.value.categoriaId,
                stockBajo = _uiState.value.stockBajo,
                activo = _uiState.value.activo
            )

            result.onSuccess { paginado ->
                _uiState.update { it.copy(
                    isLoadingMore = false,
                    productos = _uiState.value.productos + paginado.items,
                    paginaActual = paginado.paginaActual,
                    totalItems = paginado.totalItems,
                    totalPaginas = paginado.totalPaginas,
                    finDeLista = !paginado.tienePaginaSiguiente
                ) }
            }.onFailure { ex ->
                _uiState.update { it.copy(
                    isLoadingMore = false,
                    error = ex.message
                ) }
            }
        }
    }
}