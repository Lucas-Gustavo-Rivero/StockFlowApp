package com.example.stockflow.presentacion.producto.ProductosLista

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stockflow.R
import com.example.stockflow.domain.model.Producto
import com.example.stockflow.presentacion.components.EstadoStockBadge
import com.example.stockflow.presentacion.components.FooterNavegacion
import com.example.stockflow.presentacion.components.TabNavegacion
import org.koin.androidx.compose.koinViewModel

//Terminar el acoplamiento con navigation
//Mejorar el diseño
//Agregar el footer de abajo para el scaffold asi podemos navegar entre productos y categorias
@Composable
fun ProductosListaScreen(
    viewModel: ProductosListaViewModel = koinViewModel(),
    onNavegateCreate: () -> Unit = {},
    onNavegateCategory: () -> Unit = {},
    onNavegateMovimiento: () -> Unit = {},
    onNavegateStockBajo: () -> Unit = {},
    onNavegateAgotados: () -> Unit = {},
    onNavegateDetail: (String) -> Unit = {}
){

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onEvent(ProductosListaUIEvent.CargarProductos)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        bottomBar = {
            FooterNavegacion(
                tabActual = TabNavegacion.PRODUCTOS,
                onNavigateCategory = onNavegateCategory,
                onNavigateProduct = {},
                onNavigateMovimiento = onNavegateMovimiento
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 8.dp)
        ) {
            ProductosListaHeader(
                modifier = Modifier.padding(horizontal = 8.dp),
                cantProductos = uiState.productos.size,
                onNavegateCreate = onNavegateCreate,
                onNavegateStockBajo = onNavegateStockBajo,
                onNavegateAgotados = onNavegateAgotados
            )
            Spacer(modifier = Modifier.height(16.dp))
            ProductosListaSearch(modifier = Modifier.padding(horizontal = 8.dp), onSearchChange = {viewModel.onEvent(
                ProductosListaUIEvent.FiltrosEvent.OnBuscarChanged(it))}, query = uiState.buscar)
            Spacer(modifier = Modifier.height(16.dp))
            ProductoListaFiltros(
                uiState = uiState,
                onEvent = viewModel::onEvent,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            ProductoLista(
                modifier = Modifier.padding(horizontal = 8.dp),
                productos = uiState.productos,
                isLoading = uiState.isLoading,
                isLoadingMore = uiState.isLoadingMore,
                error = uiState.error,
                onLoadMore = {viewModel.onEvent(ProductosListaUIEvent.CargarSiguientePagina)},
                onNavegateDetail = onNavegateDetail
            )
        }
    }
}

@Composable
fun ProductosListaHeader(
    modifier: Modifier = Modifier,
    cantProductos: Int,
    onNavegateCreate: () -> Unit = {},
    onNavegateStockBajo: () -> Unit = {},
    onNavegateAgotados: () -> Unit = {}
){

    var showMenu by remember{mutableStateOf(false)}

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Productos",
                fontSize = 30.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold)
            Text(
                text = "${cantProductos} productos registrados",
                fontSize = 14.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
        }

        Box{
            IconButton(
                onClick = {showMenu = true}
            ) {
                Icon(
                    imageVector = Icons.Default.MoreHoriz,
                    contentDescription = "Mas opciones",
                    tint = Color.Black
                )
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = {showMenu = false}
            ) {
                DropdownMenuItem(
                    text = {Text("Crear producto")},
                    onClick = {
                        onNavegateCreate()
                        showMenu = false
                    }
                )

                DropdownMenuItem(
                    text = {Text("Productos con stock bajo")},
                    onClick = {
                        onNavegateStockBajo()
                        showMenu = false
                    }
                )

                DropdownMenuItem(
                    text = {Text("Productos agotados")},
                    onClick = {
                        onNavegateAgotados()
                        showMenu = false
                    }
                )
            }
        }
    }
}

@Composable
fun ProductosListaSearch(
    modifier: Modifier = Modifier,
    onSearchChange: (String) -> Unit,
    query: String
){
    OutlinedTextField(
        value = query,
        onValueChange = onSearchChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {Text("Buscar productos", fontSize = 16.sp)},
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Buscar"
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun ProductoListaFiltros(
    uiState: ProductosListaUiEstate,
    onEvent: (ProductosListaUIEvent) -> Unit,
    modifier: Modifier = Modifier
){
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        var expandedCategoria by remember { mutableStateOf(false) }

        val textoCategoriaSeleccionada = uiState.categorias
            .find { it.id == uiState.categoriaId }?.nombre ?: "Todas"

        Box() {
            FilterChip(
                selected = uiState.categoriaId != null,
                onClick = { expandedCategoria = true },
                label = { Text(
                    text = textoCategoriaSeleccionada,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(40.dp)
                ) },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Desplegar categorías"
                    )
                }
            )

            DropdownMenu(
                expanded = expandedCategoria,
                onDismissRequest = { expandedCategoria = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Todas") },
                    onClick = {
                        onEvent(ProductosListaUIEvent.FiltrosEvent.OnCategoriaSelected(null))
                        expandedCategoria = false
                    }
                )

                // Lista de categorías reales
                uiState.categorias.forEach { categoria ->
                    DropdownMenuItem(
                        text = { Text(categoria.nombre) },
                        onClick = {
                            onEvent(ProductosListaUIEvent.FiltrosEvent.OnCategoriaSelected(categoria.id))
                            expandedCategoria = false
                        }
                    )
                }
            }
        }

        FilterChip(
            selected = uiState.stockBajo,
            onClick = {
                onEvent(ProductosListaUIEvent.FiltrosEvent.OnStockBajoToggled(!uiState.stockBajo))
            },
            label = { Text("Stock bajo") }
        )

        var expandedActivo by remember { mutableStateOf(false) }

        val textoActivo = when (uiState.activo) {
            true -> "Activos"
            false -> "Inactivos"
            null -> "Todos los estados"
        }

        Box {
            FilterChip(
                selected = uiState.activo != null,
                onClick = { expandedActivo = true },
                label = { Text(
                    text = textoActivo,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(50.dp)
                ) },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Desplegar estados"
                    )
                }
            )

            DropdownMenu(
                expanded = expandedActivo,
                onDismissRequest = { expandedActivo = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Activos") },
                    onClick = {
                        onEvent(ProductosListaUIEvent.FiltrosEvent.OnActivFilterChanged(true))
                        expandedActivo = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Inactivos") },
                    onClick = {
                        onEvent(ProductosListaUIEvent.FiltrosEvent.OnActivFilterChanged(false))
                        expandedActivo = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Todos los estados") },
                    onClick = {
                        onEvent(ProductosListaUIEvent.FiltrosEvent.OnActivFilterChanged(null))
                        expandedActivo = false
                    }
                )
            }
        }
    }
}

@Composable
fun ProductoLista(
    modifier: Modifier = Modifier,
    productos: List<Producto>,
    isLoading: Boolean = false,
    isLoadingMore: Boolean = false,
    error: String? = null,
    onLoadMore: () -> Unit,
    onNavegateDetail: (String) -> Unit
){

    val listState = rememberLazyListState()

    val cargarMas = remember {
        derivedStateOf {
            val visibleItems = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            val totalItems = listState.layoutInfo.totalItemsCount
            visibleItems != null && visibleItems.index >= totalItems - 2
        }
    }

    LaunchedEffect(cargarMas.value) {
        if (cargarMas.value){
            onLoadMore()
        }
    }

    when {
        isLoading && productos.isEmpty() -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF00796B))
            }
        }
        error != null && productos.isEmpty() -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Error: $error",
                    color = Color.Red,
                    fontSize = 14.sp
                )
            }
        }
        !isLoading && productos.isEmpty() -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No se encontraron productos",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
        else -> {
            LazyColumn(
                state = listState,
                modifier = modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(items = productos, key = {it.id}){producto ->
                    ProductoListaCard(
                        producto = producto, modifier = Modifier.padding(vertical = 8.dp),
                        onNavegateDetail = onNavegateDetail
                        )
                }

                if (isLoadingMore) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF00796B))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductoListaCard(
    modifier: Modifier = Modifier,
    producto: Producto,
    onNavegateDetail: (String) -> Unit
){
    val estadoBadge = remember(producto.stockActual, producto.stockMinimo) {
        EstadoStockBadge.calcularEstado(producto.stockActual, producto.stockMinimo)
    }

    Card(
        onClick = {onNavegateDetail(producto.id)},
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.elevatedCardElevation(0.dp),
        border = BorderStroke(1.dp, Color(0xFF132D29))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
        ) {
            ProductoCardHeader(
                producto = producto,
                modifier = Modifier.padding(8.dp),
                estadoBadge = estadoBadge
            )
            ProductoCodigoBarra(
                producto = producto,
                modifier = Modifier.padding(8.dp)
            )
            ProductoCardFooter(
                producto = producto,
                modifier = Modifier.padding(8.dp),
                estadoBadge = estadoBadge
            )
        }
    }
}

@Composable
fun ProductoCardHeader(
    modifier: Modifier = Modifier,
    producto: Producto,
    estadoBadge: EstadoStockBadge
){
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = producto.nombre,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp)
            Text(
                text = producto.descripcion ?: "",
                fontWeight = FontWeight.Light,
                fontSize = 13.sp
                )
        }
        Box(
            modifier = Modifier
                .background(
                    color = estadoBadge.colorFondo,
                    shape = RoundedCornerShape(50)
                )
                .padding(vertical = 4.dp, horizontal = 6.dp)
        ){
            Text(
                text = estadoBadge.texto,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = estadoBadge.colorTexto
            )
        }
    }
}

@Composable
fun ProductoCodigoBarra(
    modifier: Modifier = Modifier,
    producto: Producto
){
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.barcode),
            contentDescription = "Bardcode",
            tint = Color(0xFF64736D))
        Text(
            text = producto.codigoBarra,
            fontWeight = FontWeight.Light,
            fontSize = 15.sp
        )
    }
}

@Composable
fun ProductoCardFooter(
    modifier: Modifier = Modifier,
    producto: Producto,
    estadoBadge: EstadoStockBadge
){
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Precio",
                fontWeight = FontWeight.Light,
                fontSize = 15.sp)
            Text(
                text = "$${producto.precio}",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Stock actual",
                fontWeight = FontWeight.Light,
                fontSize = 15.sp)
            Text(
                text = "${producto.stockActual} unid.",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = estadoBadge.colorTexto
            )
        }
    }
}

