package com.example.smartrecetario

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartrecetario.data.IngredienteRepository
import com.example.smartrecetario.data.RecetaRepository
import com.example.smartrecetario.data.local.AppDatabase
import com.example.smartrecetario.data.local.entity.Categoria
import com.example.smartrecetario.data.local.entity.Ingrediente
import com.example.smartrecetario.data.local.entity.Receta
import com.example.smartrecetario.ui.screens.*
import com.example.smartrecetario.ui.theme.SmartRecetarioTheme
import com.example.smartrecetario.ui.viewmodel.IngredienteViewModel
import com.example.smartrecetario.ui.viewmodel.IngredienteViewModelFactory
import com.example.smartrecetario.ui.viewmodel.RecetaViewModel
import com.example.smartrecetario.ui.viewmodel.RecetaViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(this)
        val categoriaDao = db.categoriaDao()

        val recetaRepository = RecetaRepository(
            db.recetaDao()
        )

        val ingredienteRepository = IngredienteRepository(
            db.ingredienteDao()
        )

        setContent {

            SmartRecetarioTheme {

                val recetaViewModel: RecetaViewModel = viewModel(
                    factory = RecetaViewModelFactory(recetaRepository)
                )

                val ingredienteViewModel: IngredienteViewModel = viewModel(
                    factory = IngredienteViewModelFactory(
                        ingredienteRepository
                    )
                )

                val recetas by recetaViewModel.recetas
                    .collectAsState(initial = emptyList())

                var recetasFiltradas by remember {
                    mutableStateOf<List<Receta>?>(null)
                }

                val listaAMostrar = recetasFiltradas ?: recetas

                var recetaSeleccionada by remember {
                    mutableStateOf<Receta?>(null)
                }

                var ingredienteSeleccionado by remember {
                    mutableStateOf<Ingrediente?>(null)
                }

                var ingredientesFaltantes by remember {
                    mutableStateOf<List<String>>(emptyList())
                }

                var recetasFavoritas by remember {
                    mutableStateOf<List<Receta>>(emptyList())
                }

                var pantallaActual by remember {
                    mutableStateOf("lista")
                }

                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    scope.launch(Dispatchers.IO) {

                        val categorias = categoriaDao.obtenerTodas()

                        if (categorias.isEmpty()) {
                            categoriaDao.insertar(
                                Categoria(nombre = "General")
                            )
                        }

                        val recetasActuales = recetaRepository
                            .obtenerTodas()
                            .first()

                        if (recetasActuales.isEmpty()) {

                            recetaViewModel.insertarReceta(
                                Receta(
                                    titulo = "Tortilla de patatas",
                                    descripcion = "Receta tradicional española",
                                    tiempoPreparacion = 35,
                                    costeTotal = 0.0,
                                    imagenUrl = "https://cdn.pixabay.com/photo/2017/06/02/18/24/food-2367029_1280.jpg",
                                    esFavorita = false,
                                    idCategoria = 1
                                )
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier,
                    color = MaterialTheme.colorScheme.background
                ) {

                    when (pantallaActual) {

                        // =========================
                        // LISTA
                        // =========================
                        "lista" -> {

                            ListaRecetasScreen(
                                recetas = listaAMostrar,

                                onRecetaClick = {
                                    recetaSeleccionada = it
                                    pantallaActual = "detalle"
                                },

                                onEditarReceta = {
                                    recetaSeleccionada = it
                                    pantallaActual = "editar"
                                },

                                onNuevaReceta = {
                                    recetasFiltradas = null
                                    pantallaActual = "nueva"
                                },

                                onFiltrar = {
                                    pantallaActual = "filtro"
                                },

                                onEliminarReceta = {
                                    recetaViewModel.eliminarReceta(it)
                                },

                                onIngredientesDisponibles = {
                                    pantallaActual = "ingredientesDisponibles"
                                },

                                onRecomendacionInteligente = {
                                    pantallaActual = "recomendacionInteligente"
                                },

                                onVerFavoritos = {
                                    scope.launch(Dispatchers.IO) {

                                        recetasFavoritas =
                                            recetaRepository.obtenerFavoritas()

                                        pantallaActual = "favoritos"
                                    }
                                },

                                onToggleFavorito = { receta ->

                                    val recetaActualizada = receta.copy(
                                        esFavorita = !receta.esFavorita
                                    )

                                    recetaViewModel.actualizarReceta(
                                        recetaActualizada
                                    )
                                }
                            )
                        }

                        // =========================
                        // FAVORITOS
                        // =========================
                        "favoritos" -> {

                            FavoritosScreen(
                                recetasFavoritas = recetasFavoritas,

                                onQuitarFavorito = { receta ->

                                    val recetaActualizada = receta.copy(
                                        esFavorita = false
                                    )

                                    recetaViewModel.actualizarReceta(
                                        recetaActualizada
                                    )

                                    recetasFavoritas = recetasFavoritas
                                        .filter {
                                            it.idReceta != receta.idReceta
                                        }
                                },

                                onVolver = {
                                    pantallaActual = "lista"
                                }
                            )
                        }

                        // =========================
                        // NUEVA RECETA
                        // =========================
                        "nueva" -> {

                            NuevaRecetaScreen(

                                onGuardar = {
                                    recetaViewModel.insertarReceta(it)
                                    pantallaActual = "lista"
                                },

                                onVolver = {
                                    pantallaActual = "lista"
                                }
                            )
                        }

                        // =========================
                        // EDITAR RECETA
                        // =========================
                        "editar" -> {

                            recetaSeleccionada?.let { receta ->

                                NuevaRecetaScreen(
                                    recetaExistente = receta,

                                    onGuardar = {
                                        recetaViewModel.actualizarReceta(it)
                                        pantallaActual = "lista"
                                    },

                                    onVolver = {
                                        pantallaActual = "lista"
                                    }
                                )
                            }
                        }

                        // =========================
                        // DETALLE
                        // =========================
                        "detalle" -> {

                            recetaSeleccionada?.let { receta ->

                                DetalleRecetaScreen(
                                    receta = receta,
                                    db = db,

                                    onVolver = {
                                        pantallaActual = "lista"
                                    },

                                    onAgregarIngrediente = {
                                        pantallaActual = "agregarIngrediente"
                                    },

                                    onEditarIngrediente = {
                                        ingredienteSeleccionado = it
                                        pantallaActual = "editarIngrediente"
                                    },

                                    onListaCompra = {
                                        pantallaActual = "listaCompra"
                                    }
                                )
                            }
                        }

                        // =========================
                        // AGREGAR INGREDIENTE
                        // =========================
                        "agregarIngrediente" -> {

                            recetaSeleccionada?.let { receta ->

                                AgregarIngredienteScreen(
                                    idReceta = receta.idReceta,

                                    onGuardar = {
                                        ingredienteViewModel
                                            .insertarIngrediente(it)

                                        pantallaActual = "detalle"
                                    },

                                    onVolver = {
                                        pantallaActual = "detalle"
                                    }
                                )
                            }
                        }

                        // =========================
                        // EDITAR INGREDIENTE
                        // =========================
                        "editarIngrediente" -> {

                            recetaSeleccionada?.let { receta ->

                                AgregarIngredienteScreen(
                                    idReceta = receta.idReceta,
                                    ingredienteExistente = ingredienteSeleccionado,

                                    onGuardar = {
                                        ingredienteViewModel
                                            .insertarIngrediente(it)

                                        pantallaActual = "detalle"
                                    },

                                    onVolver = {
                                        pantallaActual = "detalle"
                                    }
                                )
                            }
                        }

                        // =========================
                        // FILTRO
                        // =========================
                        "filtro" -> {

                            FiltroPresupuestoScreen(

                                onBuscar = { presupuesto ->

                                    scope.launch(Dispatchers.IO) {

                                        recetasFiltradas =
                                            recetaRepository
                                                .obtenerPorPresupuesto(
                                                    presupuesto
                                                )

                                        pantallaActual = "lista"
                                    }
                                },

                                onVolver = {
                                    pantallaActual = "lista"
                                }
                            )
                        }

                        // resto de pantallas igual que ya tienes:
                        // ingredientesDisponibles
                        // compraInteligente
                        // recomendacionInteligente
                        // listaCompra
                    }
                }
            }
        }
    }
}