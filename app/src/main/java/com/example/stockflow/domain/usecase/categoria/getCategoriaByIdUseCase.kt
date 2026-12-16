package com.example.stockflow.domain.usecase.categoria

import com.example.stockflow.domain.model.Categoria
import com.example.stockflow.domain.repository.CategoriaRepository

class getCategoriaByIdUseCase(
    private val repository: CategoriaRepository
) {
    suspend operator fun invoke(id: String): Result<Categoria>
    = repository.getCategoriaById(id)
}