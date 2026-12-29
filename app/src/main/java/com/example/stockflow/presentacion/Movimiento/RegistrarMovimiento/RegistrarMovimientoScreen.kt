package com.example.stockflow.presentacion.Movimiento.RegistrarMovimiento

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stockflow.domain.model.MotivoMovimiento
import com.example.stockflow.domain.model.Producto
import com.example.stockflow.domain.model.TipoMovimiento
import com.example.stockflow.presentacion.components.EscanerCodigoDialog
import org.koin.androidx.compose.koinViewModel

@Composable
fun RegistrarMovimientoScreen(
    productoId: String? = null,
    tipoInicial: TipoMovimiento = TipoMovimiento.ENTRADA,
    viewModel: RegistrarMovimientoViewModel = koinViewModel(),
    onNavigateBack: () -> Unit = {}
){

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.onEvent(RegistrarMovimientoUiEvent.OnTipoChanged(tipoInicial))
        if (!productoId.isNullOrBlank()) {
            viewModel.onEvent(RegistrarMovimientoUiEvent.CargarProductoPorId(productoId))
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                RegistrarMovimientoUiEffect.MovimientoConfirmadoSuccess -> {
                    onNavigateBack()
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        bottomBar = {
            if (uiState.producto != null) {
                ConfirmarMovimientoBoton(
                    modifier = Modifier.padding(16.dp),
                    enabled = uiState.canConfirm,
                    isLoading = uiState.isLoading,
                    onClick = { viewModel.onEvent(RegistrarMovimientoUiEvent.ConfirmarMovimiento) }
                )
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            RegistrarMovimientoHead(
                onNavigateBack = onNavigateBack
            )

            Spacer(modifier = Modifier.height(16.dp))

            SeleccionarProductoCard(
                producto = uiState.producto,
                isLoading = uiState.isLoading,
                escanerError = uiState.escanerError,
                onEscanearClick = {
                    viewModel.onEvent(RegistrarMovimientoUiEvent.OnToggleEscanerDialog(true))
                }
            )

            if (uiState.producto != null) {
                Spacer(modifier = Modifier.height(20.dp))

                MovimientoTipoMotivoCard(
                    uiState = uiState,
                    onEvent = viewModel::onEvent
                )

                Spacer(modifier = Modifier.height(20.dp))

                MovimientoCantidadControl(
                    cantidad = uiState.cantidad,
                    onEvent = viewModel::onEvent
                )

                Spacer(modifier = Modifier.height(20.dp))

                MovimientoVistaPreviaStockCard(
                    uiState = uiState
                )

                Spacer(modifier = Modifier.height(20.dp))

                MovimientoObservacionCampo(
                    observacion = uiState.observacion,
                    onObservacionChanged = {
                        viewModel.onEvent(RegistrarMovimientoUiEvent.OnObservacionChanged(it))
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

            if (uiState.error != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.error ?: "",
                    color = Color.Red,
                    fontSize = 14.sp
                )
            }
        }
    }

    if (uiState.showEscanerDialog) {
        EscanerCodigoDialog(
            onDismissRequest = {
                viewModel.onEvent(RegistrarMovimientoUiEvent.OnToggleEscanerDialog(false))
            },
            onCodigoEscaneado = { codigo ->
                viewModel.onEvent(RegistrarMovimientoUiEvent.OnCodigoEscaneado(codigo))
            }
        )
    }
}

@Composable
fun RegistrarMovimientoHead(
    onNavigateBack: () -> Unit = {}
){
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onNavigateBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver"
            )
        }

        Column {
            Text(
                text = "Registrar movimiento",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
            Text(
                text = "Paso 2 de 2 • Revisá y confirmá",
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun SeleccionarProductoCard(
    producto: Producto?,
    isLoading: Boolean,
    escanerError: String? = null,
    onEscanearClick: () -> Unit
){
    if (producto == null) {
        Card(
            onClick = onEscanearClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color(0xFF00796B))
                } else {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Escanear",
                        tint = Color(0xFF00796B),
                        modifier = Modifier.height(40.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Escanear código de barras",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "Apuntá la cámara para identificar el producto",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    if (escanerError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = escanerError,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Red
                        )
                    }
                }
            }
        }
    } else {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Producto seleccionado",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = producto.nombre,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = producto.codigoBarra,
                        fontSize = 14.sp,
                        color = Color(0xFF64748B)
                    )
                }

                Surface(
                    color = Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Stock actual",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                        Text(
                            text = "${producto.stockActual} unidades",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MovimientoTipoMotivoCard(
    uiState: RegistrarMovimientoUiState,
    onEvent: (RegistrarMovimientoUiEvent) -> Unit
){
    var showMotivoMenu by remember { mutableStateOf(false) }

    val (tipoBg, tipoText, tipoIcon, tipoLabel) = when (uiState.tipo) {
        TipoMovimiento.ENTRADA -> Quadruple(Color(0xFFE6F4EA), Color(0xFF137333), Icons.Default.ArrowDownward, "Entrada")
        TipoMovimiento.SALIDA -> Quadruple(Color(0xFFFCE8E6), Color(0xFFC5221F), Icons.Default.ArrowUpward, "Salida")
        TipoMovimiento.AJUSTE_POSITIVO, TipoMovimiento.AJUSTE_NEGATIVO -> Quadruple(Color(0xFFE8F0FE), Color(0xFF1E40AF), Icons.Default.Tune, "Ajuste")
        TipoMovimiento.STOCK_INICIAL -> Quadruple(Color(0xFFF1F5F9), Color(0xFF334155), Icons.Default.Tune, "Inicial")
    }

    val motivosPermitidos = when (uiState.tipo) {
        TipoMovimiento.ENTRADA -> listOf(MotivoMovimiento.REPOSICION, MotivoMovimiento.DEVOLUCION, MotivoMovimiento.OTRO)
        TipoMovimiento.SALIDA -> listOf(MotivoMovimiento.VENTA, MotivoMovimiento.PERDIDA, MotivoMovimiento.DETERIORO, MotivoMovimiento.VENCIMIENTO, MotivoMovimiento.OTRO)
        TipoMovimiento.AJUSTE_POSITIVO, TipoMovimiento.AJUSTE_NEGATIVO -> listOf(MotivoMovimiento.CORRECCION_INVENTARIO, MotivoMovimiento.OTRO)
        TipoMovimiento.STOCK_INICIAL -> listOf(MotivoMovimiento.OTRO)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Columna Tipo
            Column(modifier = Modifier.weight(0.4f)) {
                Text(
                    text = "Tipo",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF475569)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = tipoBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = tipoIcon,
                            contentDescription = null,
                            tint = tipoText,
                            modifier = Modifier.height(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tipoLabel,
                            color = tipoText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            // Columna Motivo
            Column(modifier = Modifier.weight(0.6f)) {
                Text(
                    text = "Motivo",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF475569)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box {
                    Surface(
                        onClick = { showMotivoMenu = true },
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = uiState.motivo.label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFF0F172A)
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Dropdown",
                                tint = Color.Gray
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showMotivoMenu,
                        onDismissRequest = { showMotivoMenu = false }
                    ) {
                        motivosPermitidos.forEach { motivo ->
                            DropdownMenuItem(
                                text = { Text(motivo.label) },
                                onClick = {
                                    onEvent(RegistrarMovimientoUiEvent.OnMotivoChanged(motivo))
                                    showMotivoMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Si es Ajuste, se muestra el selector de Dirección (Aumentar / Reducir)
        if (uiState.tipo == TipoMovimiento.AJUSTE_POSITIVO || uiState.tipo == TipoMovimiento.AJUSTE_NEGATIVO) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Dirección",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF475569)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = uiState.esAjustePositivo,
                        onClick = { onEvent(RegistrarMovimientoUiEvent.OnAjusteDireccionChanged(true)) },
                        label = { Text("Aumentar") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF1E40AF),
                            selectedLabelColor = Color.White
                        )
                    )

                    FilterChip(
                        selected = !uiState.esAjustePositivo,
                        onClick = { onEvent(RegistrarMovimientoUiEvent.OnAjusteDireccionChanged(false)) },
                        label = { Text("Reducir") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFC5221F),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun MovimientoCantidadControl(
    cantidad: Int,
    onEvent: (RegistrarMovimientoUiEvent) -> Unit
){
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Cantidad",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Caja de número principal
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier.padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$cantidad",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "unidades",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Botones de incremento y decremento (-1 +, -5 +, -10 +)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BotonControlCantidad(
                modifier = Modifier.weight(1f),
                valor = 1,
                onDecrement = { onEvent(RegistrarMovimientoUiEvent.OnModificarCantidad(-1)) },
                onIncrement = { onEvent(RegistrarMovimientoUiEvent.OnModificarCantidad(1)) }
            )

            BotonControlCantidad(
                modifier = Modifier.weight(1f),
                valor = 5,
                onDecrement = { onEvent(RegistrarMovimientoUiEvent.OnModificarCantidad(-5)) },
                onIncrement = { onEvent(RegistrarMovimientoUiEvent.OnModificarCantidad(5)) }
            )

            BotonControlCantidad(
                modifier = Modifier.weight(1f),
                valor = 10,
                onDecrement = { onEvent(RegistrarMovimientoUiEvent.OnModificarCantidad(-10)) },
                onIncrement = { onEvent(RegistrarMovimientoUiEvent.OnModificarCantidad(10)) }
            )
        }
    }
}

@Composable
private fun BotonControlCantidad(
    modifier: Modifier = Modifier,
    valor: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
){
    Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onDecrement, modifier = Modifier.height(32.dp)) {
                Icon(Icons.Default.Remove, contentDescription = "-$valor", tint = Color(0xFF00796B))
            }

            Text(
                text = "$valor",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color(0xFF0F172A)
            )

            IconButton(onClick = onIncrement, modifier = Modifier.height(32.dp)) {
                Icon(Icons.Default.Add, contentDescription = "+$valor", tint = Color(0xFF00796B))
            }
        }
    }
}

@Composable
fun MovimientoVistaPreviaStockCard(
    uiState: RegistrarMovimientoUiState
){
    val esStockInsuficiente = uiState.esStockInsuficiente

    val (cardBg, cardBorder, textColor) = when {
        esStockInsuficiente -> Triple(Color(0xFFFEF2F2), Color(0xFFFCA5A5), Color(0xFF991B1B))
        uiState.esSuma -> Triple(Color(0xFFE6F4EA), Color(0xFFA7F3D0), Color(0xFF137333))
        uiState.tipoEfectivo == TipoMovimiento.SALIDA -> Triple(Color(0xFFFCE8E6), Color(0xFFFCA5A5), Color(0xFFC5221F))
        else -> Triple(Color(0xFFE8F0FE), Color(0xFFBFDBFE), Color(0xFF1E40AF))
    }

    val operacionTexto = if (uiState.esSuma) "+" else "-"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Vista previa del stock",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Text(
                        text = "Stock actual $operacionTexto cantidad",
                        fontSize = 12.sp,
                        color = textColor.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${uiState.stockActual} $operacionTexto ${uiState.cantidad} =",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (esStockInsuficiente) "Resultado no válido" else "Nuevo stock",
                        fontSize = 12.sp,
                        color = textColor
                    )
                    Text(
                        text = "${uiState.stockResultante} unid.",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
            }

            if (esStockInsuficiente) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alerta",
                            tint = Color(0xFF991B1B)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Stock insuficiente",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF991B1B)
                            )
                            Text(
                                text = "No se permite stock negativo.",
                                fontSize = 12.sp,
                                color = Color(0xFF991B1B)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MovimientoObservacionCampo(
    observacion: String,
    onObservacionChanged: (String) -> Unit
){
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Observación (opcional)",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = observacion,
            onValueChange = onObservacionChanged,
            placeholder = { Text("Agregá una nota sobre este movimiento") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )
    }
}

@Composable
fun ConfirmarMovimientoBoton(
    modifier: Modifier = Modifier,
    enabled: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit
){
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF00796B),
            disabledContainerColor = Color(0xFFE2E8F0)
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.height(24.dp)
            )
        } else {
            Text(
                text = "Confirmar movimiento",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (enabled) Color.White else Color.Gray,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)