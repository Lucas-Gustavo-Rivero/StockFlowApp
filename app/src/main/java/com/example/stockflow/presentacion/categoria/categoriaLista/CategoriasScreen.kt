package com.example.stockflow.presentacion.categoria.categoriaLista

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.example.stockflow.presentacion.components.FooterNavegacion
import com.example.stockflow.presentacion.components.TabNavegacion
import org.koin.androidx.compose.koinViewModel

@Composable
fun CategoriasScree(
    viewModel: CategoriasViewModel = koinViewModel(),
    onNavegateDetail: (String) -> Unit = {},
    onNavegateCreate: () -> Unit = {},
    onNavegateProduct: () -> Unit = {},
    onNavegateMovimiento: () -> Unit = {}
){

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { evento ->
            when(evento){
                is CategoriasUiEvent.Navigate.Detail -> onNavegateDetail(evento.id)
                is CategoriasUiEvent.Navigate.Create -> onNavegateCreate()
                else -> Unit
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        bottomBar = {
            FooterNavegacion(
                tabActual = TabNavegacion.CATEGORIAS,
                onNavigateCategory = {},
                onNavigateProduct = onNavegateProduct,
                onNavigateMovimiento = onNavegateMovimiento
            )
        }
    ) {paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            CategoriasHead(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                onCreateClick = { viewModel.onEvent(CategoriasUiEvent.Navigate.Create)}
            )
            CategoriasCantidad(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                filtroActual = uiState.filtroActivo,
                cantCategorias = uiState.categorias.size)
            CategoriasOpciones(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                filtroActual = uiState.filtroActivo,
                onSelectionChange = {nuevaOpcion ->
                    val activoParam = when(nuevaOpcion){
                        "Activos" -> true
                        "Inactivos" -> false
                        else -> null
                    }
                    viewModel.onEvent(CategoriasUiEvent.onFilterChanged(activoParam))
                })
            CategoriasLista(
                modifier = Modifier.padding(horizontal = 12.dp),
                categorias = uiState.categorias,
                errorMessage = uiState.errorMessage,
                onDetailClick = { viewModel.onEvent(CategoriasUiEvent.Navigate.Detail(id = it)) }
            )
        }
    }
}


@Composable
fun CategoriasHead(
    modifier: Modifier,
    onCreateClick: () -> Unit
){
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column() {
            Text(
                text = "Categorías",
                fontSize = 32.sp,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Organiza tus productos",
                fontSize = 14.sp,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
        }
        FloatingActionButton(
            onClick = onCreateClick,
            containerColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
                focusedElevation = 0.dp,
                hoveredElevation = 0.dp
            )
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Agregar categoria"
            )
        }
    }
}


@Composable
fun CategoriasCantidad(
    modifier: Modifier,
    filtroActual: Boolean?,
    cantCategorias: Int
){

    val textoCantidad = when (filtroActual) {
        true -> if (cantCategorias == 1) "1 categoría activa" else "$cantCategorias categorías activas"
        false -> if (cantCategorias == 1) "1 categoría inactiva" else "$cantCategorias categorías inactivas"
        null -> if (cantCategorias == 1) "1 categoría en total" else "$cantCategorias categorías en total"
    }


    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFFCEE0D2),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(18.dp),
        contentAlignment = Alignment.CenterStart
    ){
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.GridView,
                contentDescription = null,
                tint = Color(0xFF47694E)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = textoCantidad,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF47694E)
                )
        }
    }
}

@Composable
fun CategoriasOpciones(
    modifier: Modifier = Modifier,
    filtroActual: Boolean?,
    onSelectionChange: (String) -> Unit
){

    val opciones = listOf("Activos","Inactivos","Todos")

    var textoSelec = when(filtroActual){
        true -> "Activos"
        false -> "Inactivos"
        else -> "Todos"
    }

    SingleChoiceSegmentedButtonRow(
        modifier = modifier.fillMaxWidth()
    ) {

        opciones.forEachIndexed { index, opcion ->
            SegmentedButton(
                selected = textoSelec == opcion,
                onClick = { onSelectionChange(opcion)},
                icon = {},
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = opciones.size,
                    baseShape = RoundedCornerShape(12.dp)
                ),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = Color(0xFF2563EB),
                    activeContentColor = Color.White,
                    inactiveContainerColor = Color.White,
                    inactiveContentColor = Color(0xFF475569),
                    activeBorderColor = Color(0xFF2563EB),
                    inactiveBorderColor = Color(0xFFE2E8F0)
                )
            ) {
                Text(opcion)
            }
        }
    }
}

@Composable
fun CategoriasLista(
    modifier: Modifier,
    categorias : List<Categoria>,
    errorMessage: String? = null,
    onDetailClick: (String) -> Unit
){
    when {
        errorMessage != null -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Error: $errorMessage",
                    color = Color.Red,
                    fontSize = 14.sp
                )
            }
        }
        categorias.isEmpty() -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No se encontraron categorías",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
        else -> {
            LazyColumn(
                modifier = modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(items = categorias, key = {it.id}){categoria ->
                    CategoriasCard(
                        categoria = categoria,
                        modifier = Modifier.padding(vertical = 8.dp),
                        onDetailClick = onDetailClick)
                }
            }
        }
    }
}

@Composable
fun CategoriasCard(
    modifier: Modifier = Modifier,
    categoria : Categoria,
    onDetailClick: (String) -> Unit
){
    Card(
        onClick = {onDetailClick(categoria.id)},
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.elevatedCardElevation(0.dp),
        border = BorderStroke(1.dp, Color(0xFF132D29))
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ){
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        Color(0xFFCEE0D2), shape = RoundedCornerShape(18.dp)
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
                    text = categoria.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF233B35),
                    fontSize = 20.sp
                )
                if(!categoria.descripcion.isNullOrBlank()){
                    Text(
                        text = categoria.descripcion,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF292F2E),
                        fontSize = 14.sp
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "ver detalle",
                tint = Color(0xFF64736D)
            )
        }
    }
}