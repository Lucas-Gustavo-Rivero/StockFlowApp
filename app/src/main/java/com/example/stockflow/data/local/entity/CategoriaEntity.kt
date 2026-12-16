package com.example.stockflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categorias")
data class CategoriaEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String,
    val nombre: String,
    val descripcion: String?,
    val activo: Boolean
)
