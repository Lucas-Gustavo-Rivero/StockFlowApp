package com.example.stockflow.presentacion.categoria.categoriaDetalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.domain.usecase.categoria.getCategoriaByIdUseCase
import com.example.stockflow.domain.usecase.categoria.patchEstadoCategoriaUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoriaDetalleViewModel(
    private val getCategoriaByIdUseCase: getCategoriaByIdUseCase,
    private val pathEstadoCategoriaUseCase: patchEstadoCategoriaUseCase
): ViewModel() {
    private val _uiState = MutableStateFlow(CategoriaDetalleUiState())
    val uiState: StateFlow<CategoriaDetalleUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<CategoriaDetalleUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()


    fun loadCategoria(id: String){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = getCategoriaByIdUseCase(id)

            result.onSuccess { categoria ->
                _uiState.update { it.copy(isLoading = false, categoria = categoria)  }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false,
                    errorMessage = err.message ?: "Error al cargar la categoria" ) }
            }
        }
    }

    fun onEvent(event: CategoriaDetalleUiEvent){
        when(event){
            is CategoriaDetalleUiEvent.OnToggleStatus -> {
                cambiarEstadoCategoria(event.id)
            }
            is CategoriaDetalleUiEvent.Navigate.OnBackChanged -> {
                viewModelScope.launch {
                    _uiEvent.send(event)
                }
            }
            is CategoriaDetalleUiEvent.Navigate.OnModifyChanged -> {
                viewModelScope.launch {
                    _uiEvent.send(event)
                }
            }
        }
    }
    private fun cambiarEstadoCategoria(id: String){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = pathEstadoCategoriaUseCase(id)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
                _uiEvent.send(CategoriaDetalleUiEvent.Navigate.OnBackChanged)
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false,
                    errorMessage = err.message ?: "Error al cambiar el estado de la categoria") }
            }
        }
    }

}