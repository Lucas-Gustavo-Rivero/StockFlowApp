package com.example.stockflow.presentacion.categoria.CategoriaForm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.domain.usecase.categoria.createCategoriaUseCase
import com.example.stockflow.domain.usecase.categoria.getCategoriaByIdUseCase
import com.example.stockflow.domain.usecase.categoria.updateCategoriaUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoriaFormViewModel(
    private val createCategoriaUseCase: createCategoriaUseCase,
    private val updateCategoriaUseCase: updateCategoriaUseCase,
    private val getCategoriaByIdUseCase: getCategoriaByIdUseCase
): ViewModel() {

    private val _uiState = MutableStateFlow(CategoriaFormUiState())
    val uiState: StateFlow<CategoriaFormUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<CategoriaFormEffect>()
    val uiEffect = _uiEffect.receiveAsFlow()

    fun obtenerCategoria(id: String){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = getCategoriaByIdUseCase(id)
            result.onSuccess { categoria ->
                _uiState.update { it.copy(
                    id = categoria.id,
                    nombre = categoria.nombre,
                    descripcion = categoria.descripcion,
                    isLoading = false
                ) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Error al cargar la categoria") }
            }
        }
    }

    fun onEvent(event: CategoriaFormEvent){
        when(event){
            is CategoriaFormEvent.OnNombreChanged -> {
                _uiState.update { it.copy(nombre = event.nombre) }
            }
            is CategoriaFormEvent.OnDescripcionChanged -> {
                _uiState.update { it.copy(descripcion = event.descripcion) }
            }
            is CategoriaFormEvent.OnSubmit -> {
                submitCategoria()
            }
        }
    }

    private fun submitCategoria(){
        val estadoActual = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if(estadoActual.id.isNullOrBlank()){
                createCategoriaUseCase(estadoActual.nombre, estadoActual.descripcion)
            }else{
                updateCategoriaUseCase(estadoActual.id, estadoActual.nombre, estadoActual.descripcion)
            }
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
                _uiEffect.send(CategoriaFormEffect.SaveSuccess)
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Error al crear la categoria") }
            }
        }
    }
}