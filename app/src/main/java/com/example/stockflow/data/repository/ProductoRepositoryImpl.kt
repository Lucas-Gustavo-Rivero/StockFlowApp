package com.example.stockflow.data.repository

import android.util.Log
import com.example.stockflow.data.mapper.toDomain
import com.example.stockflow.data.remote.api.ProductoApiService.ProductoApiService
import com.example.stockflow.data.remote.dto.ProductoDto.CrearProductoDto
import com.example.stockflow.data.remote.dto.ProductoDto.ModificarProductoDto
import com.example.stockflow.domain.model.Producto
import com.example.stockflow.domain.model.ResultadoPaginado
import com.example.stockflow.domain.repository.ProductoRepository

class ProductoRepositoryImpl(
    private val api: ProductoApiService
): ProductoRepository {
    override suspend fun getProductos(
        paginaActual: Int,
        tamPagina: Int,
        buscar: String?,
        categoriaId: String?,
        stockBajo: Boolean,
        activo: Boolean?
    ): Result<ResultadoPaginado<Producto>> {

        return try {
            val response = api.getProductos(
                paginaActual, tamPagina, buscar, categoriaId, stockBajo, activo)
            Result.success(value = response.toDomain())
        }catch (e: Exception){
            Log.e("ProductoRepository", "Error al obtener productos", e)
            Result.failure(exception = e)
        }
    }

    override suspend fun getProductoById(id: String): Result<Producto> {
        return try {
            val response = api.getProductoById(id)
            if(response.isSuccessful && response.body() != null){
                Result.success(response.body()!!.toDomain())
            }else{
                val err = response.errorBody()?.string() ?: "Error ${response.code()}"
                Result.failure(Exception(err))
            }
        }catch (e: Exception){
            Result.failure(exception = e)
        }
    }

    override suspend fun getProductoByCodigoBarra(codigoBarra: String): Result<Producto> {
        return try {
            val response = api.getProductoByCodigoBarra(codigoBarra)
            if(response.isSuccessful && response.body() != null){
                Result.success(response.body()!!.toDomain())
            }else{
                val err = response.errorBody()?.string() ?: "Error ${response.code()}"
                Result.failure(Exception(err))
            }
        }catch (e: Exception){
            Result.failure(exception = e)
        }
    }

    override suspend fun getProductosConStockBajo(): Result<List<Producto>> {
        return try {
            val response = api.getProductosConStockBajo()
            Result.success(response.map { it.toDomain() })
        }catch (e: Exception){
            Result.failure(exception = e)
        }
    }

    override suspend fun getProductosAgotados(): Result<List<Producto>> {
        return try {
            val response = api.getProductosAgotados()
            Result.success(response.map { it.toDomain() })
        }catch (e: Exception){
            Result.failure(exception = e)
        }
    }

    override suspend fun createProducto(
        nombre: String,
        descripcion: String?,
        marca: String?,
        codigoBarra: String,
        precio: Double,
        stockInicial: Int,
        stockMinimo: Int,
        categoriaId: String
    ): Result<Unit> {
        return try {
            val request = CrearProductoDto(
                nombre = nombre,
                descripcion = descripcion,
                marca = marca,
                codigoBarra = codigoBarra,
                precio = precio,
                stockInicial = stockInicial,
                stockMinimo = stockMinimo,
                categoriaId = categoriaId
            )
            val response = api.crearProducto(request)
            if(response.isSuccessful){
                Result.success(Unit)
            }else{
                val err = response.errorBody()?.string() ?: "Error ${response.code()}"
                Result.failure(Exception(err))
            }
        }catch (e: Exception){
            Result.failure(exception = e)
        }
    }

    override suspend fun updateProducto(
        id: String,
        nombre: String,
        descripcion: String?,
        marca: String?,
        codigoBarra: String,
        precio: Double,
        stockMinimo: Int,
        categoriaId: String
    ): Result<Unit> {

        return try {
            val request = ModificarProductoDto(
                nombre = nombre,
                descripcion = descripcion,
                marca = marca,
                codigoBarra = codigoBarra,
                precio = precio,
                stockMinimo = stockMinimo,
                categoriaId = categoriaId
            )

            val response = api.actualizarProducto(id, request)
            if (response.isSuccessful){
                Result.success(Unit)
            }else{
                val err = response.errorBody()?.toString() ?: "Error ${response.code()}"
                Result.failure(Exception(err))
            }
        }catch (e: Exception){
            Result.failure(exception = e)
        }
    }

    override suspend fun patchEstadoProducto(id: String): Result<Unit> {
        return try {
            var response = api.cambiarEstadoProducto(id)
            if (response.isSuccessful){
                Result.success(Unit)
            }else{
                val err = response.errorBody()?.toString() ?: "Error ${response.code()}"
                Result.failure(Exception(err))
            }
        }catch (e: Exception){
            Result.failure(exception = e)
        }
    }
}