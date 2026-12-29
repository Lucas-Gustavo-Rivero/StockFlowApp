package com.example.stockflow.presentacion.producto.ProductoCrear

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stockflow.presentacion.components.EscanerCodigoDialog
import com.example.stockflow.presentacion.components.ProductoForm
import com.example.stockflow.presentacion.components.ProductoFormCategoria
import com.example.stockflow.presentacion.components.ProductoFormCodigoBarra
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProductoCrearScreen(
    id: String? = null,
    viewModel: ProductoCrearViewModel = koinViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateList: () -> Unit
){

    val context = LocalContext.current

    var mostrarEscaner by remember { mutableStateOf(false) }

    val launcherPermisoCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ){concedido ->
        if (concedido){
            mostrarEscaner = true
        }else{
            Toast.makeText(context, "Permiso denegado", Toast.LENGTH_SHORT).show()
        }
    }

    if(mostrarEscaner){
        EscanerCodigoDialog(
            onDismissRequest = { mostrarEscaner = false },
            onCodigoEscaneado = { codigo ->
                viewModel.onEvent(ProductoCrearUIEvent.OnCodigoBarraChanged(codigo))
                mostrarEscaner = false
            }
        )
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect{effect ->
            when(effect){
                is ProductoCrearUiEffect.SaveSuccess -> {
                    onNavigateList()
                }
            }
        }
    }

    LaunchedEffect(id) {
        if (id != null){
            viewModel.onEvent(ProductoCrearUIEvent.LoadProduct(id))
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        bottomBar = {
            ProductoCrearAction(
                onSaveClick = {viewModel.onEvent(ProductoCrearUIEvent.OnSubmit)},
                onCancelClick = onNavigateBack
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState()),
        ) {
            ProductoCrearHead(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                onNavigateBack = onNavigateBack
            )

            ProductoForm(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                nombreCampo = "Nombre",
                placeHolderCampo = "Ingrese el nombre del producto",
                value = uiState.nombre,
                onValueChange = {viewModel.onEvent(ProductoCrearUIEvent.OnNombreChanged(it))}
            )

            ProductoForm(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                nombreCampo = "Marca",
                placeHolderCampo = "Ingrese la marca del producto",
                value = uiState.marca ?: "",
                onValueChange = {viewModel.onEvent(ProductoCrearUIEvent.OnMarcaChanged(it))}
            )

            ProductoForm(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                nombreCampo = "Descripcion",
                placeHolderCampo = "Ingrese la descripcion del producto",
                value = uiState.descripcion ?: "",
                onValueChange = {viewModel.onEvent(ProductoCrearUIEvent.OnDescripcionChanged(it))}
            )

            ProductoFormCodigoBarra(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                nombreCampo = "Codigo de barras",
                placeHolderCampo = "Codigo de barras",
                value = uiState.codigoBarra,
                onValueChange = {viewModel.onEvent(ProductoCrearUIEvent.OnCodigoBarraChanged(it))},
                onEscanearClick = {
                    val tienePermiso = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED

                    if (tienePermiso){
                        mostrarEscaner = true
                    }else{
                        launcherPermisoCamara.launch(Manifest.permission.CAMERA)
                    }
                }

            )

            ProductoForm(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                nombreCampo = "Precio de venta",
                placeHolderCampo = "$ 0",
                value = uiState.precio,
                onValueChange = {viewModel.onEvent(ProductoCrearUIEvent.OnPrecioChanged(it))},
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp),
            ) {

                if(id == null){
                    ProductoForm(
                        modifier = Modifier.weight(1f),
                        nombreCampo = "Stock inicial",
                        placeHolderCampo = "0 Unidades",
                        value = uiState.stockInicial,
                        onValueChange = {viewModel.onEvent(ProductoCrearUIEvent.OnStockInicialChanged(it))},
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)

                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                ProductoForm(
                    modifier = Modifier.weight(1f),
                    nombreCampo = "Stock minimo",
                    placeHolderCampo = "0 Unidades",
                    value = uiState.stockMinimo,
                    onValueChange = {viewModel.onEvent(ProductoCrearUIEvent.OnStockMinimoChanged(it))},
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            ProductoFormCategoria(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                categorias = uiState.categorias,
                categoriaSeleccionadaId = uiState.categoriaId,
                onCategoriaSelected = {
                    viewModel.onEvent(ProductoCrearUIEvent.OnCategoriaChanged(it))
                }
            )

            if (uiState.error != null) {
                Text(
                    text = uiState.error ?: "",
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun ProductoCrearHead(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit
){
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onNavigateBack
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver"
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Nuevo Producto",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Completa los datos del producto",
                fontSize = 14.sp,
                fontWeight = FontWeight.Light
                )
        }
    }
}

@Composable
fun ProductoCrearAction(
    modifier: Modifier = Modifier,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit
){
    Surface(
        modifier = modifier.fillMaxWidth().navigationBarsPadding(),
        color = Color(0xFFF1F5F9),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ){
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onSaveClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Gray
                ),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    "Guardar producto",
                    color = Color.White)
            }
            OutlinedButton(
                onClick = onCancelClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFF334155)
                )
            ) {
                Text("Cancelar",
                    color = Color(0xFF334155))
            }
        }
    }
}

