package com.example.stockflow.presentacion.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.stockflow.domain.model.TipoMovimiento
import com.example.stockflow.presentacion.Movimiento.MovimientoLista.MovimientoListaScreen
import com.example.stockflow.presentacion.Movimiento.RegistrarMovimiento.RegistrarMovimientoScreen
import com.example.stockflow.presentacion.categoria.CategoriaForm.CategoriaFormScreen
import com.example.stockflow.presentacion.categoria.categoriaDetalle.CategoriaDetalleScreen
import com.example.stockflow.presentacion.categoria.categoriaLista.CategoriasScree
import com.example.stockflow.presentacion.producto.ProductoCrear.ProductoCrearScreen
import com.example.stockflow.presentacion.producto.ProductoDetalle.ProductoDetalleScreen
import com.example.stockflow.presentacion.producto.ProductosFiltrados.ProductosAgotadosScreen
import com.example.stockflow.presentacion.producto.ProductosFiltrados.ProductosStockBajoScreen
import com.example.stockflow.presentacion.producto.ProductosLista.ProductosListaScreen
import kotlinx.coroutines.launch
import kotlin.collections.listOf

@Composable
fun AppNavigation(){

    val backStack = rememberNavBackStack(MainTabs(0))

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<MainTabs> { key ->
                MainTabScreen(
                    initialPage = key.initialPage,
                    onNavigateCreateProduct = { backStack.add(ProductoForm(null)) },
                    onNavigateDetailProduct = { id -> backStack.add(ProductoDetalle(id = id)) },
                    onNavigateStockBajo = { backStack.add(ProductosStockBajo) },
                    onNavigateAgotados = { backStack.add(ProductosAgotados) },
                    onNavigateCreateCategory = { backStack.add(CategoriaForm(id = null)) },
                    onNavigateDetailCategory = { id -> backStack.add(CategoriaDetalle(id = id)) },
                    onNavigateRegistrarMovimiento = { tipo -> backStack.add(RegistrarMovimientoForm(tipo = tipo.apiKey)) }
                )
            }
            entry<CategoriaDetalle> { key ->
                CategoriaDetalleScreen(
                    categoriaId = key.id,
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onNavigateModify = { backStack.add(CategoriaForm(key.id)) }
                )
            }
            entry<CategoriaForm> { key ->
                CategoriaFormScreen(
                    categoriaId = key.id,
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onNavigateList = {
                        while (backStack.size > 1 && backStack.last() !is MainTabs) {
                            backStack.removeLastOrNull()
                        }
                    }
                )
            }
            entry<ProductoForm> { key ->
                ProductoCrearScreen(
                    id = key.id,
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onNavigateList = {
                        while (backStack.size > 1 && backStack.last() !is MainTabs) {
                            backStack.removeLastOrNull()
                        }
                    }
                )
            }
            entry<ProductoDetalle> { key ->
                ProductoDetalleScreen(
                    id = key.id,
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onNavigateModify = { backStack.add(ProductoForm(key.id)) }
                )
            }
            entry<RegistrarMovimientoForm> { key ->
                val tipo = TipoMovimiento.fromApiKey(key.tipo)
                RegistrarMovimientoScreen(
                    tipoInicial = tipo,
                    productoId = key.productoId,
                    onNavigateBack = { backStack.removeLastOrNull() }
                )
            }
            entry<ProductosStockBajo> {
                ProductosStockBajoScreen(
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onNavigateDetail = { id -> backStack.add(ProductoDetalle(id = id)) }
                )
            }
            entry<ProductosAgotados> {
                ProductosAgotadosScreen(
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onNavigateDetail = { id -> backStack.add(ProductoDetalle(id = id)) }
                )
            }
        }
    )
}

@Composable
fun MainTabScreen(
    initialPage: Int = 0,
    onNavigateCreateProduct: () -> Unit,
    onNavigateDetailProduct: (String) -> Unit,
    onNavigateStockBajo: () -> Unit,
    onNavigateAgotados: () -> Unit,
    onNavigateCreateCategory: () -> Unit,
    onNavigateDetailCategory: (String) -> Unit,
    onNavigateRegistrarMovimiento: (TipoMovimiento) -> Unit
) {
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize()
    ) { page ->
        when (page) {
            0 -> ProductosListaScreen(
                onNavegateCreate = onNavigateCreateProduct,
                onNavegateCategory = {
                    coroutineScope.launch { pagerState.animateScrollToPage(1) }
                },
                onNavegateMovimiento = {
                    coroutineScope.launch { pagerState.animateScrollToPage(2) }
                },
                onNavegateDetail = onNavigateDetailProduct,
                onNavegateStockBajo = onNavigateStockBajo,
                onNavegateAgotados = onNavigateAgotados
            )
            1 -> CategoriasScree(
                onNavegateDetail = onNavigateDetailCategory,
                onNavegateCreate = onNavigateCreateCategory,
                onNavegateProduct = {
                    coroutineScope.launch { pagerState.animateScrollToPage(0) }
                },
                onNavegateMovimiento = {
                    coroutineScope.launch { pagerState.animateScrollToPage(2) }
                }
            )
            2 -> MovimientoListaScreen(
                onNavigateRegistrar = onNavigateRegistrarMovimiento,
                onNavigateProduct = {
                    coroutineScope.launch { pagerState.animateScrollToPage(0) }
                },
                onNavigateCategory = {
                    coroutineScope.launch { pagerState.animateScrollToPage(1) }
                }
            )
        }
    }
}