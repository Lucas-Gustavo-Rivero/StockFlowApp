package com.example.stockflow.presentacion.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.stockflow.presentacion.categoria.CategoriaForm.CategoriaFormScreen
import com.example.stockflow.presentacion.categoria.categoriaDetalle.CategoriaDetalleScreen
import com.example.stockflow.presentacion.categoria.categoriaLista.CategoriasScree
import kotlin.collections.listOf

@Composable
fun AppNavigation(){

    val backStack = rememberNavBackStack(CategoriaLista)

    NavDisplay(
        backStack = backStack,
        onBack = {backStack.removeLastOrNull()},
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<CategoriaLista> {
                CategoriasScree(
                    onNavegateDetail = {id -> backStack.add(CategoriaDetalle(id = id))},
                    onNavegateCreate = {backStack.add(CategoriaForm(id = null))}
                )
            }
            entry<CategoriaDetalle> {key ->
                CategoriaDetalleScreen(
                    categoriaId = key.id,
                    onNavigateBack = {backStack.removeLastOrNull()},
                    onNavigateModify = {backStack.add(CategoriaForm(key.id))}
                )
            }
            entry<CategoriaForm>{key ->
                CategoriaFormScreen(
                    categoriaId = key.id,
                    onNavigateBack = {backStack.removeLastOrNull()},
                    onNavigateList = {
                        while (backStack.size > 1 && backStack.last() !is CategoriaLista){
                            backStack.removeLastOrNull()
                        }
                    }
                )
            }
        }
    )
}