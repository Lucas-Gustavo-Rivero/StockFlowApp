package com.example.stockflow.domain.usecase.categoria

import com.example.stockflow.domain.repository.CategoriaRepository

class refreshCategoriasUseCase(
    private val repository: CategoriaRepository
) {
    suspend operator fun invoke() = repository.refreshCategorias()
}