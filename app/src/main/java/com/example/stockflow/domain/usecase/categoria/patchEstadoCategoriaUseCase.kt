package com.example.stockflow.domain.usecase.categoria

import com.example.stockflow.domain.repository.CategoriaRepository

class patchEstadoCategoriaUseCase(
    private val repository: CategoriaRepository
) {
    suspend operator fun invoke(id: String): Result<Unit> = repository.patchEstadoCategoria(id)
}