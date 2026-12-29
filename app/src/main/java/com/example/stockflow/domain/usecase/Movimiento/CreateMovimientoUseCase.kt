package com.example.stockflow.domain.usecase.Movimiento

import com.example.stockflow.domain.model.MotivoMovimiento
import com.example.stockflow.domain.model.TipoMovimiento
import com.example.stockflow.domain.repository.MovimientoRepository

class CreateMovimientoUseCase(
    private val repository: MovimientoRepository
) {
    suspend operator fun invoke(productoId: String,
                                tipo: TipoMovimiento,
                                motivo: MotivoMovimiento,
                                cantidad: Int,): Result<Unit>{

        if(productoId.isBlank()){
            return Result.failure(IllegalArgumentException("El id del producto es obligatorio"))
        }

        if(cantidad <= 0){
            return Result.failure(IllegalArgumentException("La cantidad debe ser mayor a 0"))
        }

        return repository.createMovimiento(productoId, tipo, motivo, cantidad)
    }
}