package com.example.stockflow.presentacion.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class TabNavegacion {
    PRODUCTOS, CATEGORIAS, MOVIMIENTOS
}

@Composable
fun FooterNavegacion(
    modifier: Modifier = Modifier,
    tabActual: TabNavegacion = TabNavegacion.PRODUCTOS,
    onNavigateCategory: () -> Unit = {},
    onNavigateProduct: () -> Unit = {},
    onNavigateMovimiento: () -> Unit = {}
){
    Surface(
        modifier = modifier.fillMaxWidth().navigationBarsPadding(),
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FooterItem(
                icon = Icons.Default.Inventory2,
                label = "Productos",
                isSelected = tabActual == TabNavegacion.PRODUCTOS,
                onClick = onNavigateProduct
            )

            FooterItem(
                icon = Icons.Default.GridView,
                label = "Categorías",
                isSelected = tabActual == TabNavegacion.CATEGORIAS,
                onClick = onNavigateCategory
            )

            FooterItem(
                icon = Icons.Default.Tune,
                label = "Movimientos",
                isSelected = tabActual == TabNavegacion.MOVIMIENTOS,
                onClick = onNavigateMovimiento
            )
        }
    }
}

@Composable
private fun FooterItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
){
    val activeColor = Color(0xFF00796B)
    val inactiveColor = Color(0xFF64748B)
    val contentColor = if (isSelected) activeColor else inactiveColor

    Column(
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor
        )
    }
}