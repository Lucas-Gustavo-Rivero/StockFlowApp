package com.example.stockflow.domain.usecase.Movimiento

import com.example.stockflow.domain.model.Movimiento
import com.example.stockflow.domain.repository.MovimientoRepository

class GetMovimientoByIdUseCase(
    private val repository: MovimientoRepository
) {
    suspend operator fun invoke(id: String): Result<Movimiento>{
        if(id.isBlank()){
            return Result.failure(IllegalArgumentException("El id del movimiento es obligatorio"))
        }
        return repository.getMovimientoById(id)
    }
}