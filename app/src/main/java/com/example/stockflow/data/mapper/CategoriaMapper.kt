package com.example.stockflow.data.mapper

import com.example.stockflow.data.local.entity.CategoriaEntity
import com.example.stockflow.data.remote.dto.CategoriaDto.CategoriaResponse
import com.example.stockflow.data.remote.dto.CategoriaDto.CrearCategoriaDto
import com.example.stockflow.data.remote.dto.CategoriaDto.ModificarCategoriaDto
import com.example.stockflow.domain.model.Categoria

fun CategoriaResponse.toDomain(): Categoria{
    return Categoria(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        activo = activo
    )
}

fun CategoriaEntity.toDomain(): Categoria{
    return Categoria(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        activo = activo
    )
}

fun Categoria.toEntity(): CategoriaEntity{
    return CategoriaEntity(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        activo = activo
    )
}

fun CategoriaResponse.toEntity(): CategoriaEntity{
    return CategoriaEntity(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        activo = activo
    )
}