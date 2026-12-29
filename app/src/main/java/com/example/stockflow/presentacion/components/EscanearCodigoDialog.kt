package com.example.stockflow.presentacion.components

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning

@Composable
fun EscanerCodigoDialog(
    onDismissRequest: () -> Unit,
    onCodigoEscaneado: (String) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    // 1. Instanciamos el escaner de IA de ML Kit
    val barcodeScanner = remember { BarcodeScanning.getClient() }

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier
                .fillMaxSize(0.85f), // Ocupa el 85% de la pantalla
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {

                // 2. Renderizamos la Vista Previa de la Cámara tradicional en Compose
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()

                            // A. Vista previa del lente
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }

                            // B. Analizador de ML Kit
                            val analyzer = MlKitAnalyzer(
                                listOf(barcodeScanner),
                                ImageAnalysis.COORDINATE_SYSTEM_ORIGINAL,
                                ContextCompat.getMainExecutor(ctx)
                            ) { result ->
                                val barcode = result.getValue(barcodeScanner)?.firstOrNull()
                                barcode?.rawValue?.let { codigo ->
                                    if (codigo.isNotBlank()) {
                                        onCodigoEscaneado(codigo)
                                    }
                                }
                            }

                            // C. Configuración del flujo de fotogramas
                            val imageAnalysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(STRATEGY_KEEP_ONLY_LATEST) // No acumula frames atrasados
                                .build().also {
                                    it.setAnalyzer(ContextCompat.getMainExecutor(ctx), analyzer)
                                }

                            // D. Vinculamos al ciclo de vida de la pantalla
                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA, // Cámara trasera
                                    preview,
                                    imageAnalysis
                                )
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }, ContextCompat.getMainExecutor(ctx))

                        previewView
                    }
                )

                // Texto flotante de ayuda sobre la cámara
                Text(
                    text = "Apunta al código de barras",
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp)
                )
            }
        }
    }

    // 3. Liberar la cámara al cerrar el diálogo (Buenas Prácticas)
    DisposableEffect(Unit) {
        onDispose {
            barcodeScanner.close()
        }
    }
}