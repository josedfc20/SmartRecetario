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
import com.example.smartrecetario.data.RecetaRepository
import com.example.smartrecetario.data.local.AppDatabase
import com.example.smartrecetario.data.local.entity.Categoria
import com.example.smartrecetario.data.local.entity.Ingrediente
import com.example.smartrecetario.data.local.entity.Receta
import com.example.smartrecetario.ui.screens.*
import com.example.smartrecetario.ui.theme.SmartRecetarioTheme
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

        val repository = RecetaRepository(
            db.recetaDao()
        )

        setContent {

            SmartRecetarioTheme {

                val recetaViewModel: RecetaViewModel = viewModel(
                    factory = RecetaViewModelFactory(repository)
                )

                val recetas by recetaViewModel
                    .recetas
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

                var pantallaActual by remember {
                    mutableStateOf("lista")
                }

                val scope = rememberCoroutineScope()

                // =====================================
                // PRECARGA AUTOMÁTICA
                // =====================================
                LaunchedEffect(Unit) {
                    scope.launch(Dispatchers.IO) {

                        val categorias = categoriaDao.obtenerTodas()

                        if (categorias.isEmpty()) {
                            categoriaDao.insertar(
                                Categoria(
                                    nombre = "General"
                                )
                            )
                        }

                        val recetasActuales = repository
                            .obtenerTodas()
                            .first()

                        if (recetasActuales.isEmpty()) {

                            // =========================
                            // RECETA 1
                            // =========================

                            repository.insertarReceta(
                                Receta(
                                    titulo = "Tortilla de patatas",
                                    descripcion = "Receta tradicional española",
                                    tiempoPreparacion = 35,
                                    costeTotal = 0.0,
                                    imagenUrl = "https://cdn.pixabay.com/photo/2017/06/02/18/24/food-2367029_1280.jpg",
                                    idCategoria = 1
                                )
                            )

                            // =========================
                            // RECETA 2
                            // =========================

                            repository.insertarReceta(
                                Receta(
                                    titulo = "Arroz con pollo",
                                    descripcion = "Plato clásico fácil y económico",
                                    tiempoPreparacion = 40,
                                    costeTotal = 0.0,
                                    imagenUrl = "https://images.unsplash.com/photo-1512058564366-18510be2db19",
                                    idCategoria = 1
                                )
                            )

                            // =========================
                            // RECETA 3
                            // =========================

                            repository.insertarReceta(
                                Receta(
                                    titulo = "Batido de plátano",
                                    descripcion = "Bebida rápida y saludable",
                                    tiempoPreparacion = 10,
                                    costeTotal = 0.0,
                                    imagenUrl = "https://images.unsplash.com/photo-1553530666-ba11a7da3888",
                                    idCategoria = 1
                                )
                            )

                            val ingredientes = listOf(

                                // Tortilla
                                Ingrediente(
                                    nombre = "Patatas",
                                    precio = 1.20,
                                    cantidad = 1.0,
                                    idReceta = 1,
                                    unidad = "kg"
                                ),
                                Ingrediente(
                                    nombre = "Huevos",
                                    precio = 1.50,
                                    cantidad = 6.0,
                                    idReceta = 1,
                                    unidad = "ud"
                                ),
                                Ingrediente(
                                    nombre = "Cebolla",
                                    precio = 0.50,
                                    cantidad = 1.0,
                                    idReceta = 1,
                                    unidad = "ud"
                                ),

                                // Arroz con pollo
                                Ingrediente(
                                    nombre = "Arroz",
                                    precio = 1.00,
                                    cantidad = 1.0,
                                    idReceta = 2,
                                    unidad = "kg"
                                ),
                                Ingrediente(
                                    nombre = "Pollo",
                                    precio = 4.50,
                                    cantidad = 1.0,
                                    idReceta = 2,
                                    unidad = "kg"
                                ),
                                Ingrediente(
                                    nombre = "Pimiento",
                                    precio = 0.80,
                                    cantidad = 1.0,
                                    idReceta = 2,
                                    unidad = "ud"
                                ),

                                // Batido
                                Ingrediente(
                                    nombre = "Plátano",
                                    precio = 1.00,
                                    cantidad = 2.0,
                                    idReceta = 3,
                                    unidad = "ud"
                                ),
                                Ingrediente(
                                    nombre = "Leche",
                                    precio = 1.20,
                                    cantidad = 1.0,
                                    idReceta = 3,
                                    unidad = "L"
                                )
                            )

                            db.ingredienteDao()
                                .insertarLista(ingredientes)
                        }
                    }
                }

                Surface(
                    modifier = Modifier,
                    color = MaterialTheme.colorScheme.background
                ) {

                    when (pantallaActual) {

                        // =====================================
                        // LISTA RECETAS
                        // =====================================
                        "lista" -> {

                            ListaRecetasScreen(
                                recetas = listaAMostrar,

                                onRecetaClick = {
                                    recetaSeleccionada = it
                                    pantallaActual = "detalle"
                                },

                                onEditarReceta = { receta ->
                                    recetaSeleccionada = receta
                                    pantallaActual = "editar"
                                },

                                onNuevaReceta = {
                                    recetasFiltradas = null
                                    pantallaActual = "nueva"
                                },

                                onFiltrar = {
                                    pantallaActual = "filtro"
                                },

                                onEliminarReceta = { receta ->
                                    recetaViewModel.eliminarReceta(receta)
                                },

                                onIngredientesDisponibles = {
                                    pantallaActual = "ingredientesDisponibles"
                                },

                                onRecomendacionInteligente = {
                                    pantallaActual = "recomendacionInteligente"
                                }
                            )
                        }

                        // =====================================
                        // NUEVA RECETA
                        // =====================================
                        "nueva" -> {

                            NuevaRecetaScreen(

                                onGuardar = { receta ->
                                    recetaViewModel.insertarReceta(receta)
                                    pantallaActual = "lista"
                                },

                                onVolver = {
                                    pantallaActual = "lista"
                                }
                            )
                        }

                        // =====================================
                        // EDITAR RECETA
                        // =====================================
                        "editar" -> {

                            recetaSeleccionada?.let { receta ->

                                NuevaRecetaScreen(
                                    recetaExistente = receta,

                                    onGuardar = { recetaEditada ->
                                        recetaViewModel.actualizarReceta(
                                            recetaEditada
                                        )
                                        pantallaActual = "lista"
                                    },

                                    onVolver = {
                                        pantallaActual = "lista"
                                    }
                                )
                            }
                        }

                        // =====================================
                        // DETALLE RECETA
                        // =====================================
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

                                    onEditarIngrediente = { ingrediente ->
                                        ingredienteSeleccionado = ingrediente
                                        pantallaActual = "editarIngrediente"
                                    },

                                    onListaCompra = {
                                        pantallaActual = "listaCompra"
                                    }
                                )
                            }
                        }

                        // =====================================
                        // AGREGAR INGREDIENTE
                        // =====================================
                        "agregarIngrediente" -> {

                            recetaSeleccionada?.let { receta ->

                                AgregarIngredienteScreen(
                                    idReceta = receta.idReceta,

                                    onGuardar = { ingrediente ->
                                        scope.launch(Dispatchers.IO) {
                                            db.ingredienteDao()
                                                .insertarIngrediente(ingrediente)
                                        }
                                        pantallaActual = "detalle"
                                    },

                                    onVolver = {
                                        pantallaActual = "detalle"
                                    }
                                )
                            }
                        }

                        // =====================================
                        // EDITAR INGREDIENTE
                        // =====================================
                        "editarIngrediente" -> {

                            recetaSeleccionada?.let { receta ->

                                AgregarIngredienteScreen(
                                    idReceta = receta.idReceta,
                                    ingredienteExistente = ingredienteSeleccionado,

                                    onGuardar = { ingrediente ->
                                        scope.launch(Dispatchers.IO) {
                                            db.ingredienteDao()
                                                .insertarIngrediente(ingrediente)
                                        }
                                        pantallaActual = "detalle"
                                    },

                                    onVolver = {
                                        pantallaActual = "detalle"
                                    }
                                )
                            }
                        }

                        // =====================================
                        // FILTRO PRESUPUESTO
                        // =====================================
                        "filtro" -> {

                            FiltroPresupuestoScreen(

                                onBuscar = { presupuesto ->

                                    scope.launch(Dispatchers.IO) {

                                        val filtradas = repository
                                            .obtenerPorPresupuesto(
                                                presupuesto
                                            )

                                        recetasFiltradas = filtradas
                                        pantallaActual = "lista"
                                    }

                                },

                                onVolver = {
                                    pantallaActual = "lista"
                                }
                            )
                        }

                        // =====================================
                        // ¿QUÉ PUEDO COCINAR?
                        // =====================================
                        "ingredientesDisponibles" -> {

                            IngredientesDisponiblesScreen(

                                onBuscar = { texto ->

                                    val ingredientesUsuario = texto
                                        .split(",")
                                        .map {
                                            it.trim().lowercase()
                                        }

                                    val ingredientesDB = runBlocking {
                                        db.ingredienteDao()
                                            .obtenerTodosLosIngredientes()
                                    }

                                    recetas.mapNotNull { receta ->

                                        val ingredientesReceta = ingredientesDB
                                            .filter {
                                                it.idReceta == receta.idReceta
                                            }
                                            .map {
                                                it.nombre.lowercase()
                                            }

                                        val faltantes = ingredientesReceta
                                            .filter {
                                                !ingredientesUsuario.contains(it)
                                            }

                                        if (
                                            ingredientesReceta.any {
                                                ingredientesUsuario.contains(it)
                                            }
                                        ) {
                                            ResultadoReceta(
                                                titulo = receta.titulo,
                                                descripcion = receta.descripcion,
                                                costeTotal = receta.costeTotal,
                                                ingredientesFaltantes = faltantes
                                            )
                                        } else {
                                            null
                                        }

                                    }

                                },

                                onGenerarCompra = { faltantes ->
                                    ingredientesFaltantes = faltantes
                                    pantallaActual = "compraInteligente"
                                },

                                onVolver = {
                                    pantallaActual = "lista"
                                }
                            )
                        }

                        // =====================================
                        // COMPRA INTELIGENTE
                        // =====================================
                        "compraInteligente" -> {

                            CompraInteligenteScreen(
                                ingredientesFaltantes = ingredientesFaltantes,

                                onVolver = {
                                    pantallaActual = "ingredientesDisponibles"
                                }
                            )
                        }

                        // =====================================
                        // RECOMENDACIÓN INTELIGENTE
                        // =====================================
                        "recomendacionInteligente" -> {

                            RecomendacionInteligenteScreen(

                                onBuscar = { presupuesto, texto ->

                                    val ingredientesUsuario = texto
                                        .split(",")
                                        .map {
                                            it.trim().lowercase()
                                        }

                                    val ingredientesDB = runBlocking {
                                        db.ingredienteDao()
                                            .obtenerTodosLosIngredientes()
                                    }

                                    recetas
                                        .filter {
                                            it.costeTotal <= presupuesto
                                        }
                                        .mapNotNull { receta ->

                                            val ingredientesReceta = ingredientesDB
                                                .filter {
                                                    it.idReceta == receta.idReceta
                                                }
                                                .map {
                                                    it.nombre.lowercase()
                                                }

                                            val faltantes = ingredientesReceta
                                                .filter {
                                                    !ingredientesUsuario.contains(it)
                                                }

                                            if (
                                                ingredientesReceta.any {
                                                    ingredientesUsuario.contains(it)
                                                }
                                            ) {
                                                ResultadoReceta(
                                                    titulo = receta.titulo,
                                                    descripcion = receta.descripcion,
                                                    costeTotal = receta.costeTotal,
                                                    ingredientesFaltantes = faltantes
                                                )
                                            } else {
                                                null
                                            }

                                        }

                                },

                                onVolver = {
                                    pantallaActual = "lista"
                                }
                            )
                        }

                        // =====================================
                        // LISTA DE COMPRA
                        // =====================================
                        "listaCompra" -> {

                            recetaSeleccionada?.let { receta ->

                                val ingredientes = db
                                    .ingredienteDao()
                                    .obtenerIngredientesPorReceta(
                                        receta.idReceta
                                    )
                                    .collectAsState(initial = emptyList())

                                ListaCompraScreen(
                                    ingredientes = ingredientes.value,

                                    onVolver = {
                                        pantallaActual = "detalle"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}