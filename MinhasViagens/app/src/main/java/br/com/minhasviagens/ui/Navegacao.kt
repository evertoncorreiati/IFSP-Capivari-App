package br.com.minhasviagens.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.minhasviagens.ViagemViewModel
import br.com.minhasviagens.ui.screens.DetalhesScreen
import br.com.minhasviagens.ui.screens.FormularioScreen
import br.com.minhasviagens.ui.screens.ListaScreen

/** Rotas de navegação entre as telas. */
object Rotas {
    const val LISTA = "lista"
    const val FORMULARIO = "formulario?id={id}"
    const val DETALHES = "detalhes/{id}"

    fun formulario(id: Long? = null) = if (id == null) "formulario" else "formulario?id=$id"
    fun detalhes(id: Long) = "detalhes/$id"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    // ViewModel único, compartilhado entre as telas
    val viewModel: ViagemViewModel = viewModel(factory = ViagemViewModel.Factory)

    NavHost(navController = navController, startDestination = Rotas.LISTA) {

        composable(Rotas.LISTA) {
            ListaScreen(
                viewModel = viewModel,
                aoAdicionar = { navController.navigate(Rotas.formulario()) },
                aoAbrir = { navController.navigate(Rotas.detalhes(it)) }
            )
        }

        composable(
            route = Rotas.FORMULARIO,
            arguments = listOf(navArgument("id") {
                type = NavType.LongType
                defaultValue = -1L
            })
        ) { entrada ->
            val id = entrada.arguments?.getLong("id")?.takeIf { it > 0 }
            FormularioScreen(
                viewModel = viewModel,
                viagemId = id,
                aoVoltar = { navController.popBackStack() }
            )
        }

        composable(
            route = Rotas.DETALHES,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entrada ->
            val id = entrada.arguments?.getLong("id") ?: return@composable
            DetalhesScreen(
                viewModel = viewModel,
                viagemId = id,
                aoVoltar = { navController.popBackStack() },
                aoEditar = { navController.navigate(Rotas.formulario(it)) }
            )
        }
    }
}
