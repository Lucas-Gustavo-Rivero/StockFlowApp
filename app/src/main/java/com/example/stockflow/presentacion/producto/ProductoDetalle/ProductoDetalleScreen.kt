package com.example.stockflow.presentacion.producto.ProductoDetalle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stockflow.R
import com.example.stockflow.domain.model.Categoria
import com.example.stockflow.domain.model.Producto
import com.example.stockflow.presentacion.components.DetalleMetricaCard
import com.example.stockflow.presentacion.components.EstadoStockBadge
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProductoDetalleScreen(
    id: String,
    viewModel: ProductoDetalleViewModel = koinViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateModify: () -> Unit = {}
){

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val producto = uiState.producto
    val categoria = uiState.categoria

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect{effect ->
            when(effect){
                is ProductoDetalleUIEffect.StatusChangedSuccess -> {
                    onNavigateBack()
                }
            }
        }
    }

    LaunchedEffect(id) {
        viewModel.onEvent(ProductoDetalleUIEvent.LoadProduct(id))
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        bottomBar = {
            if(producto != null){
                ProductoDetalleActions(
                    producto = producto,
                    onToggleStatusClcik = {viewModel.onEvent(ProductoDetalleUIEvent.OnToggleStatus(id = it))},
                    onModifyClick = onNavigateModify
                )
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            ProductoDetalleHead(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                onNavigateBack = onNavigateBack
            )

            when {
                uiState.isLoading && producto == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.CircularProgressIndicator(color = Color(0xFF00796B))
                    }
                }
                uiState.error != null && producto == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Error: ${uiState.error}",
                            color = Color.Red,
                            fontSize = 14.sp
                        )
                    }
                }
                producto != null -> {
                    val resultadoStock = EstadoStockBadge.calcularEstado(producto.stockActual, producto.stockMinimo)
                    ProductoDetalleCard(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        producto = producto
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DetalleMetricaCard(
                            titulo = "Precio de Venta",
                            valor = "$ ${producto.precio}",
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            modifier = Modifier.weight(1f)
                        )

                        DetalleMetricaCard(
                            titulo = "Stock Actual",
                            valor = "${producto.stockActual} unidades",
                            containerColor = resultadoStock.colorFondo,
                            contentColor = resultadoStock.colorTexto,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    ProductoDetalleInfoCard(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        categoriaNombre = categoria?.nombre ?: "Sin Categoría",
                        producto = producto
                    )
                }
            }

        }
    }

}

@Composable
fun ProductoDetalleHead(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {}
){
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onNavigateBack
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver"
            )
        }
        Text(
            text = "Producto",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ProductoDetalleCard(
    modifier: Modifier = Modifier,
    producto: Producto
){

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.elevatedCardElevation(0.dp),
        border = BorderStroke(1.dp, Color(0xFF132D29))
    ) {
        CardHead(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 18.dp),
            producto = producto
        )
        CardBody(
            modifier = Modifier.padding(horizontal = 18.dp),
            descripcion = producto.descripcion
        )
        CardFooter(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 18.dp),
            codigoBarra = producto.codigoBarra
        )
    }


}

@Composable
fun CardHead(
    modifier: Modifier = Modifier,
    producto: Producto
){

    val textoActivo = if(producto.activo) "Activo" else "Inactivo"
    val colorActivo = if(producto.activo) Color(0xFFCFF3CA) else Color(0xFFF3BBBB)


    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                producto.nombre,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp)
            Text(
                producto.marca ?: "",
                fontWeight = FontWeight.Light,
                fontSize = 13.sp)
        }

        Box(
            modifier = Modifier
                .background(
                    color = colorActivo,
                    shape = RoundedCornerShape(50)
                )
                .padding(vertical = 6.dp, horizontal = 8.dp)
        ){
            Text(
                text = textoActivo,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color.Black)
        }
    }
}

@Composable
fun CardBody(
    modifier: Modifier = Modifier,
    descripcion: String?
){
    Text(
        modifier = modifier.fillMaxWidth(),
        text = descripcion ?: "",
        fontWeight = FontWeight.Light,
        fontSize = 13.sp)
}

@Composable
fun CardFooter(
    modifier: Modifier = Modifier,
    codigoBarra: String
){
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFECEEF8)
        ),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.elevatedCardElevation(0.dp),
        border = BorderStroke(1.dp, Color(0xFF132D29))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.barcode),
                contentDescription = "Bardcode",
                tint = Color(0xFF64736D)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(
                        color = Color.White,
                    ),
                horizontalArrangement = Arrangement.Center
            ) {

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "Codigo de barras",
                        fontWeight = FontWeight.Light,
                        fontSize = 13.sp
                    )
                    Text(
                        codigoBarra,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp)
                }
            }
        }

    }
}

@Composable
fun ProductoDetalleInfoCard(
    modifier: Modifier = Modifier,
    categoriaNombre: String,
    producto: Producto
){

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.elevatedCardElevation(0.dp),
        border = BorderStroke(1.dp, Color(0xFF132D29))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Información",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
                )
            ItemInfoCard(modifier = Modifier.height(40.dp), text = "Categoría", value = categoriaNombre)
            ItemInfoCard(modifier = Modifier.height(40.dp),text = "Stock mínimo", value = "${producto.stockMinimo} unidades")
            ItemInfoCard(modifier = Modifier.height(40.dp), text = "Estado", value = if(producto.activo) "Activo" else "Inactivo")
        }

    }
}

@Composable
fun ItemInfoCard(
    modifier: Modifier = Modifier,
    text: String,
    value: String
){
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text,
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.Light,
            fontSize = 14.sp)
        Text(value,
            fontWeight = FontWeight.Light,
            fontSize = 14.sp)
    }
}

@Composable
fun ProductoDetalleActions(
    producto: Producto,
    onToggleStatusClcik: (String) -> Unit = {},
    onModifyClick: () -> Unit = {}
){

    val estadoColor = if(producto.activo) Color(0xFFFD6161) else Color(0xFF6C8568)
    val textoEstado = if (producto.activo) "Desactivar producto" else "Activar producto"
    val iconoEstado = if(producto.activo)  Icons.Default.DeleteOutline else Icons.Default.CheckCircle

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = Color(0xFFF1F5F9),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { onToggleStatusClcik(producto.id) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = estadoColor
                ),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = iconoEstado,
                        contentDescription = textoEstado,
                        tint = Color.White
                    )
                    Text(
                        text = textoEstado,
                        color = Color.White

                    )
                }
            }
            OutlinedButton(
                onClick = onModifyClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFF334155)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Modificar producto",
                        tint = Color(0xFF334155)
                    )
                    Text(
                        text = "Modificar producto",
                        color = Color(0xFF334155)
                    )
                }
            }
        }

    }
}