package com.example.stockflow.domain.repository

import com.example.stockflow.domain.model.Categoria
import kotlinx.coroutines.flow.Flow

interface CategoriaRepository {

    //Lectura reactiva
    fun getCategorias(activo: Boolean? = null): Flow<List<Categoria>>

    //Sincronizacion con la api (fuente de verdad)
    suspend fun refreshCategorias()

    suspend fun getCategoriaById(id: String): Result<Categoria>

    suspend fun createCategoria(nombre: String, descripcion: String?): Result<Unit>

    suspend fun updateCategoria(id: String, nombre: String, descripcion: String?): Result<Unit>

    suspend fun patchEstadoCategoria(id: String): Result<Unit>
}