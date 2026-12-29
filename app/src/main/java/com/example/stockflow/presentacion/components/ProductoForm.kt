package com.example.stockflow.presentacion.components

import androidx.appcompat.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stockflow.domain.model.Categoria

@Composable
fun ProductoForm(
    modifier: Modifier = Modifier,
    nombreCampo: String,
    placeHolderCampo: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
){

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = nombreCampo,
            fontSize = 14.sp
        )

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = value,
            onValueChange = onValueChange,
            placeholder = {Text(placeHolderCampo, fontSize = 14.sp)},
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = keyboardOptions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedPlaceholderColor = Color.Gray,
                unfocusedPlaceholderColor = Color.Gray
            )
        )
    }
}

@Composable
fun ProductoFormCodigoBarra(
    modifier: Modifier = Modifier,
    nombreCampo: String,
    placeHolderCampo: String,
    value: String,
    onValueChange: (String) -> Unit,
    onEscanearClick: () -> Unit
){
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(nombreCampo, fontSize = 14.sp)
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = value,
            onValueChange = onValueChange,
            placeholder = {Text(placeHolderCampo, fontSize = 14.sp)},
            leadingIcon = {
                Icon(
                    painter = painterResource(com.example.stockflow.R.drawable.barcode),
                    contentDescription = "Bardcode",
                    tint = Color(0xFF64736D)
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = onEscanearClick
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Bardcode",
                        tint = Color(0xFF64736D))
                }

            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedPlaceholderColor = Color.Gray,
                unfocusedPlaceholderColor = Color.Gray
            )
        )
    }
}

@Composable
fun ProductoFormCategoria(
    categorias: List<Categoria>,
    categoriaSeleccionadaId: String,
    onCategoriaSelected: (String) -> Unit,
    modifier: Modifier = Modifier
){
    var expanded by remember { mutableStateOf(false) }


    val nombreCategoriaSeleccionada = categorias
        .find { it.id == categoriaSeleccionadaId }?.nombre ?: ""

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Categoría",
            fontSize = 14.sp
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = nombreCategoriaSeleccionada,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                placeholder = { Text("Seleccionar categoría", fontSize = 14.sp) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                trailingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Desplegar",
                        tint = Color(0xFF0F766E)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Color.Black,
                    disabledBorderColor = Color(0xFFCBD5E1),
                    disabledPlaceholderColor = Color.Gray,
                    disabledTrailingIconColor = Color(0xFF0F766E)
                )
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                categorias.forEach { categoria ->
                    DropdownMenuItem(
                        text = { Text(text = categoria.nombre) },
                        onClick = {
                            onCategoriaSelected(categoria.id)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}