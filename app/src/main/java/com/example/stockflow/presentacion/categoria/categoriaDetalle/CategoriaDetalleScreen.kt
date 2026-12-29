package com.example.stockflow.presentacion.categoria.categoriaDetalle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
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
import org.koin.androidx.compose.koinViewModel


//Agregar navegacion hacia modificar
@Composable
fun CategoriaDetalleScreen(
    categoriaId: String,
    viewModel: CategoriaDetalleViewModel = koinViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateModify: ()-> Unit
){

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when(event){
                is CategoriaDetalleUiEvent.Navigate.OnBackChanged -> {
                    onNavigateBack()
                }
                is CategoriaDetalleUiEvent.Navigate.OnModifyChanged -> {
                    onNavigateModify()
                }
                else -> {}
            }
        }
    }

    LaunchedEffect(categoriaId) {
        viewModel.loadCategoria(categoriaId)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        bottomBar = {
            uiState.categoria?.let { categoria ->
                CategoriaDetalleActions(
                    categoria = categoria,
                    onToggleStatusClcik = {viewModel.onEvent(CategoriaDetalleUiEvent.OnToggleStatus(id = it))},
                    onModifyClick = {viewModel.onEvent(CategoriaDetalleUiEvent.Navigate.OnModifyChanged)}
                )
            }
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading && uiState.categoria == null -> {
                    androidx.compose.material3.CircularProgressIndicator(
                        color = Color(0xFF00796B),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.errorMessage != null && uiState.categoria == null -> {
                    Text(
                        text = "Error: ${uiState.errorMessage}",
                        color = Color.Red,
                        fontSize = 14.sp,
                        modifier = Modifier.align(Alignment.Center).padding(16.dp)
                    )
                }
                uiState.categoria != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        CategoriaDetalleHeard(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            onBackClick = { viewModel.onEvent(CategoriaDetalleUiEvent.Navigate.OnBackChanged) }
                        )
                        CategoriaDetalleCard(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            categoria = uiState.categoria!!
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoriaDetalleHeard(
    modifier: Modifier,
    onBackClick: () -> Unit
){
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SmallFloatingActionButton (
            onClick = onBackClick,
            containerColor = Color.Gray,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
                focusedElevation = 0.dp,
                hoveredElevation = 0.dp
            )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver"
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            modifier = Modifier.weight(1f),
            text = "Detalle de categoría",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall
        )
    }
}

@Composable
fun CategoriaDetalleCard(
    modifier: Modifier,
    categoria: Categoria
){
    val descripcion = if(!categoria.descripcion.isNullOrBlank()){
        categoria.descripcion
    }else{
        "No hay descripción"
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.elevatedCardElevation(0.dp),
        border = BorderStroke(1.dp, Color(0xFF132D29))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
            ) {
            CategoriaDetalleItem(categoria = categoria)
            Text("Descripcion",
                modifier = Modifier.padding(horizontal = 16.dp),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF292F2E)
                )
            Text(descripcion,
                modifier = Modifier.padding(horizontal = 16.dp),
                fontSize = 15.sp,
                color = Color(0xFF292F2E)
                )
        }
    }
}

@Composable
fun CategoriaDetalleItem(
    categoria: Categoria
){
    val estado = if(categoria.activo){
        "Activa"
    }else{
        "Inactiva"
    }

    val colorEstado = if(categoria.activo){
        Color(0xFFCEE0D2)
    }else{
        Color(0xFFFF377A)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(
                    Color(0xFFCEE0D2), shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center

        ){
            Icon(
                painter = painterResource(id = R.drawable.icon_box),
                contentDescription = "Icono de caja",
                tint = Color(0xFF132D29)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Categoría",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Black
            )
            Text(
                text = categoria.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        Box(
            modifier = Modifier
                .background(
                    color = colorEstado,
                    shape = RoundedCornerShape(50)
                )
                .padding(horizontal = 14.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = estado,
                color = Color(0xFF132D29),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun CategoriaDetalleActions(
    categoria: Categoria,
    onToggleStatusClcik: (String) -> Unit,
    onModifyClick: () -> Unit
){

    val estadoColor = if(categoria.activo) Color(0xFFFD6161) else Color(0xFF6C8568)
    val textoEstado = if (categoria.activo) "Desactivar categoria" else "Activar categoria"
    val iconoEstado = if(categoria.activo)  Icons.Default.DeleteOutline else Icons.Default.CheckCircle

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
                onClick = { onToggleStatusClcik(categoria.id) },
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
                        contentDescription = "Modificar categoria",
                        tint = Color(0xFF334155)
                    )
                    Text(
                        text = "Modificar categoría",
                        color = Color(0xFF334155)
                    )
                }
            }
        }

    }
}
