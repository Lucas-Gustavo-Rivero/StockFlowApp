package com.example.stockflow.domain.usecase.categoria

import com.example.stockflow.domain.repository.CategoriaRepository

class updateCategoriaUseCase(
    private val repository: CategoriaRepository
) {
    suspend operator fun invoke(id: String, nombre: String, descripcion: String?): Result<Unit>{
        if(nombre.isBlank()){
            return Result.failure(exception = IllegalArgumentException("El nombre de la categoria" +
                    "mo puede estar vacio."))
        }
        if(nombre.length > 100){
            return Result.failure(IllegalArgumentException("El nombre solo puede tener" +
                    "hasta 100 caracteres."))
        }
        if(descripcion != null && descripcion.length > 250){
            return Result.failure(IllegalArgumentException("La descripcion solo puede" +
                    "tener hasta 250 caracteres."))
        }
        return repository.updateCategoria(id, nombre, descripcion)
    }
}