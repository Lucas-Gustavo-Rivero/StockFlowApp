package com.example.stockflow.domain.repository

import com.example.stockflow.domain.model.Producto
import com.example.stockflow.domain.model.ResultadoPaginado

interface ProductoRepository {

    suspend fun getProductos(paginaActual: Int = 1, tamPagina: Int = 10, buscar: String?,
                             categoriaId: String?, stockBajo: Boolean,
                             activo: Boolean?): Result<ResultadoPaginado<Producto>>

    suspend fun getProductoById(id: String): Result<Producto>

    suspend fun getProductoByCodigoBarra(codigoBarra: String): Result<Producto>

    suspend fun getProductosConStockBajo(): Result<List<Producto>>

    suspend fun getProductosAgotados(): Result<List<Producto>>

    suspend fun createProducto(nombre: String, descripcion: String?, marca: String?,
                               codigoBarra: String, precio: Double, stockInicial: Int,
                               stockMinimo: Int, categoriaId: String): Result<Unit>

    suspend fun updateProducto(id: String, nombre: String, descripcion: String?, marca: String?,
                               codigoBarra: String, precio: Double, stockMinimo: Int,
                               categoriaId: String): Result<Unit>

    suspend fun patchEstadoProducto(id: String): Result<Unit>
}