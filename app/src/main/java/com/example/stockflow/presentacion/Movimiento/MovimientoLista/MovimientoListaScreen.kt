package com.example.stockflow.presentacion.Movimiento.MovimientoLista

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stockflow.domain.model.Movimiento
import com.example.stockflow.domain.model.TipoMovimiento
import com.example.stockflow.presentacion.components.EscanerCodigoDialog
import com.example.stockflow.presentacion.components.FooterNavegacion
import com.example.stockflow.presentacion.components.TabNavegacion
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun MovimientoListaScreen(
    viewModel: MovimientoListaViewModel = koinViewModel(),
    onNavigateRegistrar: (TipoMovimiento) -> Unit = {},
    onNavigateProduct: () -> Unit = {},
    onNavigateCategory: () -> Unit = {}
){

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        bottomBar = {
            FooterNavegacion(
                tabActual = TabNavegacion.MOVIMIENTOS,
                onNavigateCategory = onNavigateCategory,
                onNavigateProduct = onNavigateProduct,
                onNavigateMovimiento = {}
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 8.dp)
        ) {
            MovimientoListaHeader(modifier = Modifier.padding(horizontal = 8.dp))
            
            Spacer(modifier = Modifier.height(16.dp))

            RegistrarMovimientoAcciones(
                modifier = Modifier.padding(horizontal = 8.dp),
                onEntradaClick = { onNavigateRegistrar(TipoMovimiento.ENTRADA) },
                onSalidaClick = { onNavigateRegistrar(TipoMovimiento.SALIDA) },
                onAjusteClick = { onNavigateRegistrar(TipoMovimiento.AJUSTE_POSITIVO) }
            )

            Spacer(modifier = Modifier.height(20.dp))

            MovimientoListaFiltrosSeccion(
                modifier = Modifier.padding(horizontal = 8.dp),
                uiState = uiState,
                onEvent = viewModel::onEvent
            )

            Spacer(modifier = Modifier.height(12.dp))

            MovimientoListaContenido(
                modifier = Modifier.padding(horizontal = 8.dp),
                uiState = uiState,
                onLoadMore = { viewModel.onEvent(MovimientoListaUiEvent.CargarSiguientePagina) }
            )
        }
    }

    if (uiState.showEscanerDialog) {
        EscanerCodigoDialog(
            onDismissRequest = {
                viewModel.onEvent(MovimientoListaUiEvent.FiltrosEvent.OnToggleEscanerDialog(false))
            },
            onCodigoEscaneado = { codigo ->
                viewModel.onEvent(MovimientoListaUiEvent.FiltrosEvent.OnProductoEscaneado(codigo))
            }
        )
    }

    if (uiState.showFechaDesdePicker) {
        SingleDatePickerDialog(
            titulo = "Seleccionar Fecha Desde",
            onDismissRequest = {
                viewModel.onEvent(MovimientoListaUiEvent.FiltrosEvent.OnToggleFechaDesdePicker(false))
            },
            onFechaConfirmada = { fecha ->
                viewModel.onEvent(MovimientoListaUiEvent.FiltrosEvent.OnFechaDesdeSelected(fecha))
            }
        )
    }

    if (uiState.showFechaHastaPicker) {
        SingleDatePickerDialog(
            titulo = "Seleccionar Fecha Hasta",
            onDismissRequest = {
                viewModel.onEvent(MovimientoListaUiEvent.FiltrosEvent.OnToggleFechaHastaPicker(false))
            },
            onFechaConfirmada = { fecha ->
                viewModel.onEvent(MovimientoListaUiEvent.FiltrosEvent.OnFechaHastaSelected(fecha))
            }
        )
    }
}

@Composable
fun MovimientoListaHeader(
    modifier: Modifier = Modifier
){
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Movimientos",
            fontSize = 30.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Registrá y consultá cambios de stock",
            fontSize = 14.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun RegistrarMovimientoAcciones(
    modifier: Modifier = Modifier,
    onEntradaClick: () -> Unit = {},
    onSalidaClick: () -> Unit = {},
    onAjusteClick: () -> Unit = {}
){
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Registrar movimiento",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MovimientoAccionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.ArrowDownward,
                titulo = "Entrada",
                subtitulo = "de stock",
                containerColor = Color(0xFFE6F4EA),
                contentColor = Color(0xFF137333),
                onClick = onEntradaClick
            )

            MovimientoAccionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.ArrowUpward,
                titulo = "Salida",
                subtitulo = "de stock",
                containerColor = Color(0xFFFCE8E6),
                contentColor = Color(0xFFC5221F),
                onClick = onSalidaClick
            )

            MovimientoAccionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Tune,
                titulo = "Ajuste",
                subtitulo = "de stock",
                containerColor = Color(0xFFE8F0FE),
                contentColor = Color(0xFF1A73E8),
                onClick = onAjusteClick
            )
        }
    }
}

@Composable
private fun MovimientoAccionCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    titulo: String,
    subtitulo: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
){
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = titulo,
                tint = contentColor
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = titulo,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitulo,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = contentColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun MovimientoListaFiltrosSeccion(
    modifier: Modifier = Modifier,
    uiState: MovimientoListaUiState,
    onEvent: (MovimientoListaUiEvent) -> Unit
){
    var showTipoMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Historial",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Fila 1: Tipo de Movimiento y Escáner de Producto
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Pill: Tipo de Movimiento
            Box(modifier = Modifier.weight(1f)) {
                val tipoText = uiState.tipo?.label ?: "Tipo de movimiento"
                val tieneTipo = uiState.tipo != null

                FilterChip(
                    selected = tieneTipo,
                    onClick = { showTipoMenu = true },
                    label = { Text(tipoText, maxLines = 1) },
                    trailingIcon = {
                        if (tieneTipo) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpiar tipo",
                                tint = Color.White
                            )
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF00796B),
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                DropdownMenu(
                    expanded = showTipoMenu,
                    onDismissRequest = { showTipoMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Todos los tipos") },
                        onClick = {
                            onEvent(MovimientoListaUiEvent.FiltrosEvent.OnTipoSelected(null))
                            showTipoMenu = false
                        }
                    )
                    TipoMovimiento.entries.forEach { tipo ->
                        DropdownMenuItem(
                            text = { Text(tipo.label) },
                            onClick = {
                                onEvent(MovimientoListaUiEvent.FiltrosEvent.OnTipoSelected(tipo))
                                showTipoMenu = false
                            }
                        )
                    }
                }
            }

            // 2. Pill: Producto (Escáner)
            val tieneProducto = uiState.productoId != null
            val productoText = if (tieneProducto) "📦 ${uiState.productoNombreSeleccionado ?: "Producto"}" else "📷 Escanear"

            FilterChip(
                selected = tieneProducto,
                onClick = {
                    if (tieneProducto) {
                        onEvent(MovimientoListaUiEvent.FiltrosEvent.OnLimpiarProductoSelected)
                    } else {
                        onEvent(MovimientoListaUiEvent.FiltrosEvent.OnToggleEscanerDialog(true))
                    }
                },
                label = { Text(productoText, maxLines = 1) },
                leadingIcon = {
                    if (!tieneProducto) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Escanear producto",
                            tint = Color(0xFF334155)
                        )
                    }
                },
                trailingIcon = {
                    if (tieneProducto) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Limpiar producto",
                            tint = Color.White
                        )
                    }
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF0F172A),
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Fila 2: Fecha Desde y Fecha Hasta (+ Limpiar si corresponde)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 3. Pill: Fecha Desde
            val tieneFechaDesde = uiState.fechaDesde != null
            val fechaDesdeText = if (tieneFechaDesde) "📅 Desde: ${uiState.fechaDesde}" else "📅 Fecha desde"

            FilterChip(
                selected = tieneFechaDesde,
                onClick = {
                    if (tieneFechaDesde) {
                        onEvent(MovimientoListaUiEvent.FiltrosEvent.OnFechaDesdeSelected(null))
                    } else {
                        onEvent(MovimientoListaUiEvent.FiltrosEvent.OnToggleFechaDesdePicker(true))
                    }
                },
                label = { Text(fechaDesdeText, maxLines = 1) },
                trailingIcon = {
                    if (tieneFechaDesde) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Limpiar fecha desde",
                            tint = Color.White
                        )
                    }
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF0F172A),
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )

            // 4. Pill: Fecha Hasta
            val tieneFechaHasta = uiState.fechaHasta != null
            val fechaHastaText = if (tieneFechaHasta) "📅 Hasta: ${uiState.fechaHasta}" else "📅 Fecha hasta"

            FilterChip(
                selected = tieneFechaHasta,
                onClick = {
                    if (tieneFechaHasta) {
                        onEvent(MovimientoListaUiEvent.FiltrosEvent.OnFechaHastaSelected(null))
                    } else {
                        onEvent(MovimientoListaUiEvent.FiltrosEvent.OnToggleFechaHastaPicker(true))
                    }
                },
                label = { Text(fechaHastaText, maxLines = 1) },
                trailingIcon = {
                    if (tieneFechaHasta) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Limpiar fecha hasta",
                            tint = Color.White
                        )
                    }
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF0F172A),
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )

            // Botón Limpiar Todo
            if (uiState.productoId != null || uiState.tipo != null || uiState.fechaDesde != null || uiState.fechaHasta != null) {
                IconButton(
                    onClick = { onEvent(MovimientoListaUiEvent.FiltrosEvent.OnLimpiarFiltros) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Limpiar todos los filtros",
                        tint = Color.Gray
                    )
                }
            }
        }

        if (uiState.escanerError != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = uiState.escanerError,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
fun MovimientoListaContenido(
    modifier: Modifier = Modifier,
    uiState: MovimientoListaUiState,
    onLoadMore: () -> Unit
){
    val listState = rememberLazyListState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val totalItems = listState.layoutInfo.totalItemsCount
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisibleItem >= totalItems - 2
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            onLoadMore()
        }
    }

    when {
        uiState.isLoading -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF00796B))
            }
        }
        uiState.error != null -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Error: ${uiState.error}",
                    color = Color.Red,
                    fontSize = 14.sp
                )
            }
        }
        uiState.movimientos.isEmpty() -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay movimientos registrados",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
        else -> {
            LazyColumn(
                state = listState,
                modifier = modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(uiState.movimientos, key = { it.id }) { movimiento ->
                    MovimientoItemCard(movimiento = movimiento)
                }

                if (!uiState.finDeLista) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.isLoadingMore) {
                                CircularProgressIndicator(
                                    color = Color(0xFF00796B),
                                    modifier = Modifier.size(24.dp)
                                )
                            } else {
                                TextButton(
                                    onClick = onLoadMore
                                ) {
                                    Text(
                                        text = "Cargar más movimientos",
                                        color = Color(0xFF00796B),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Cargar más",
                                        tint = Color(0xFF00796B)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MovimientoItemCard(
    movimiento: Movimiento
){
    val (badgeBg, badgeColor, esPositivo) = when (movimiento.tipo) {
        TipoMovimiento.ENTRADA, TipoMovimiento.STOCK_INICIAL -> Triple(Color(0xFFE6F4EA), Color(0xFF137333), true)
        TipoMovimiento.AJUSTE_POSITIVO -> Triple(Color(0xFFE8F0FE), Color(0xFF1E40AF), true)
        TipoMovimiento.SALIDA -> Triple(Color(0xFFFCE8E6), Color(0xFFC5221F), false)
        TipoMovimiento.AJUSTE_NEGATIVO -> Triple(Color(0xFFFFF7ED), Color(0xFFC2410C), false)
    }

    val signo = if (esPositivo) "+" else "-"

    val tagText = if (movimiento.motivo != null) {
        "${movimiento.tipo.label} · ${movimiento.motivo.label}"
    } else {
        movimiento.tipo.label
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Fila 1: Nombre del Producto (Izquierda) + Cantidad destacada (Derecha)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = movimiento.productoNombre ?: "Producto #${movimiento.productoId.take(6)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "$signo${movimiento.cantidad}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Fila 2: Tag Badge (Tipo · Motivo) (Izquierda) + Stock: X ➔ Y (Derecha)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = tagText,
                        color = badgeColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Stock: ${movimiento.stockAnterior} ➔ ${movimiento.stockResultante}",
                    fontSize = 13.sp,
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Fila 3: Fecha
            Text(
                text = formatearFechaMovimiento(movimiento.fecha),
                fontSize = 12.sp,
                color = Color(0xFF94A3B8)
            )
        }
    }
}

private fun formatearFechaMovimiento(fechaRaw: String): String {
    return try {
        val cleanFecha = fechaRaw.take(19)
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = inputFormat.parse(cleanFecha) ?: return fechaRaw
        val outputFormat = SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault())
        outputFormat.format(date)
    } catch (_: Exception) {
        fechaRaw
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SingleDatePickerDialog(
    titulo: String,
    onDismissRequest: () -> Unit,
    onFechaConfirmada: (String?) -> Unit
){
    val datePickerState = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = datePickerState.selectedDateMillis
                    val fechaFormatted = millis?.let {
                        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        formatter.format(Date(it))
                    }
                    onFechaConfirmada(fechaFormatted)
                }
            ) {
                Text("Aceptar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancelar")
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            title = {
                Text(
                    text = titulo,
                    modifier = Modifier.padding(16.dp),
                    fontWeight = FontWeight.Bold
                )
            }
        )
    }
}