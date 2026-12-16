package com.example.stockflow.data.repository

import android.util.Log
import com.example.stockflow.data.local.dao.CategoriaDao
import com.example.stockflow.data.mapper.toDomain
import com.example.stockflow.data.mapper.toEntity
import com.example.stockflow.data.remote.api.CategoriaApiService.CategoriaApiService
import com.example.stockflow.data.remote.dto.CategoriaDto.CrearCategoriaDto
import com.example.stockflow.data.remote.dto.CategoriaDto.ModificarCategoriaDto
import com.example.stockflow.domain.model.Categoria
import com.example.stockflow.domain.repository.CategoriaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoriaRepositoryImpl(
    private val api: CategoriaApiService,
    private val dao: CategoriaDao
): CategoriaRepository {

    override fun getCategorias(activo: Boolean?): Flow<List<Categoria>> {
        return dao.getCategorias(activo).map { entity ->
            entity.map { it.toDomain() }
        }
    }

    override suspend fun refreshCategorias() {
        try {
            val response = api.getCategorias()
            dao.clearCategorias()
            dao.insertCategorias(response.map { it.toEntity() })
        }catch (e: Exception){
            Log.e("CategoriaRepository", "Error al sincronizar con la API", e)
        }
    }

    override suspend fun getCategoriaById(id: String): Result<Categoria> {
        return try {
            val entity = dao.getCategoriaById(id)
            if(entity != null){
                return Result.success(entity.toDomain())
            }

            val response = api.getCategoriaById(id)
            if(response.isSuccessful && response.body() != null){
                val categoria = response.body()!!.toDomain()
                Result.success(categoria)
            }else{
                val error = response.errorBody()?.string() ?: "Error ${response.code()}"
                Result.failure(Exception(error))
            }
        } catch (e: Exception){
            Result.failure(e)
        }
    }

    override suspend fun createCategoria(
        nombre: String,
        descripcion: String?,
    ): Result<Unit> {
        return try {
            val request = CrearCategoriaDto(nombre = nombre, descripcion = descripcion)
            val response = api.createCategoria(request)
            if(response.isSuccessful){
                refreshCategorias()
                Result.success(Unit)
            }else{
                val error = response.errorBody()?.string() ?: "Error ${response.code()}"
                Result.failure(Exception(error))
            }
        }catch (e: Exception){
            Result.failure(e)
        }
    }

    override suspend fun updateCategoria(
        id: String,
        nombre: String,
        descripcion: String?,
    ): Result<Unit> {
        return try{
            val request = ModificarCategoriaDto(nombre, descripcion)
            val response = api.updateCategoria(id, request)
            if(response.isSuccessful){
                refreshCategorias()
                Result.success(Unit)
            }else{
                val error = response.errorBody()?.string() ?: "Error al actualizar categoría: ${response.code()}"
                Result.failure(Exception(error))
            }
        }catch (e: Exception){
            Result.failure(e)
        }
    }

    override suspend fun patchEstadoCategoria(id: String): Result<Unit> {
        return try {
            val response = api.patchEstadoCategoria(id)
            if(response.isSuccessful){
                refreshCategorias()
                Result.success(Unit)
            }else{
                val error = response.errorBody()?.string() ?: "Error al cambiar estado: ${response.code()}"
                Result.failure(Exception(error))
            }
        }catch (e: Exception){
            Result.failure(e)
        }
    }

}