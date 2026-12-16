package com.example.stockflow.presentacion.categoria.categoriaLista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.domain.usecase.categoria.GetCategoriasUseCase
import com.example.stockflow.domain.usecase.categoria.refreshCategoriasUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoriasViewModel(
    private val getCategoriasUseCase: GetCategoriasUseCase,
    private val refreshCategoriasUseCase: refreshCategoriasUseCase
): ViewModel() {

    private val _filtroActivo = MutableStateFlow<Boolean?>(true)

    private val _uiEvent = Channel<CategoriasUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<CategoriasUiState> = _filtroActivo
        .flatMapLatest { filtro ->
            getCategoriasUseCase(filtro)
                .map { categorias ->
                    CategoriasUiState(categorias = categorias, filtroActivo = filtro)
                }
                .catch { e ->
                    emit(CategoriasUiState(errorMessage = e.message))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CategoriasUiState()
        )

    init {
        refreshCategorias()
    }

    fun onEvent(event: CategoriasUiEvent) {
        when(event) {
            is CategoriasUiEvent.onFilterChanged -> {
                _filtroActivo.value = event.activo
            }
            is CategoriasUiEvent.Navigate.Detail,
            is CategoriasUiEvent.Navigate.Create -> {
                viewModelScope.launch {
                    _uiEvent.send(event)
                }
            }
        }
    }

    private fun refreshCategorias(){
        viewModelScope.launch {
            try {
                refreshCategoriasUseCase()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}