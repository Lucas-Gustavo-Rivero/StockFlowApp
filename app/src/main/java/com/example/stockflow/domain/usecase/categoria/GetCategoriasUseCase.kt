package com.example.stockflow.domain.usecase.categoria

import com.example.stockflow.domain.model.Categoria
import com.example.stockflow.domain.repository.CategoriaRepository
import kotlinx.coroutines.flow.Flow

class GetCategoriasUseCase(
    private val repository: CategoriaRepository
) {
    operator fun invoke(activo: Boolean? = null): Flow<List<Categoria>>
        = repository.getCategorias(activo)
}