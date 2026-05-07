package com.example.smartrecetario

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartrecetario.data.RecetaRepository
import com.example.smartrecetario.data.local.AppDatabase
import com.example.smartrecetario.data.local.entity.*
import com.example.smartrecetario.ui.screens.*
import com.example.smartrecetario.ui.theme.SmartRecetarioTheme
import com.example.smartrecetario.ui.viewmodel.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    //NORMALIZAR (ACENTOS)
    fun String.normalizar(): String {
        return java.text.Normalizer
            .normalize(this, java.text.Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .lowercase()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(this)

        val recetaRepository = RecetaRepository(
            db.recetaDao()
        )

        fun obtenerIngredientes(idReceta: Int): List<Ingrediente> {
            return kotlinx.coroutines.runBlocking {
                db.ingredienteDao()
                    .obtenerIngredientesPorReceta(idReceta)
                    .first()
            }
        }

        setContent {

            SmartRecetarioTheme {

                LaunchedEffect(Unit) {
                    withContext(Dispatchers.IO) {

                        // =========================
                        // CATEGORÍAS
                        // =========================
                        if (db.categoriaDao().contarCategorias() == 0) {
                            listOf(
                                Categoria(nombre = "General"),
                                Categoria(nombre = "Pasta"),
                                Categoria(nombre = "Carne"),
                                Categoria(nombre = "Pescado"),
                                Categoria(nombre = "Postres"),
                                Categoria(nombre = "Vegetariano"),
                                Categoria(nombre = "Mixto")
                            ).forEach {
                                db.categoriaDao().insertar(it)
                            }
                        }

                        // =========================
                        // RECETAS
                        // =========================
                        if (db.recetaDao().contarRecetas() == 0) {

                            // FUNCIÓN PARA CALCULAR COSTE
                            suspend fun calcularCoste(idReceta: Int) {
                                val ingredientes = db.ingredienteDao()
                                    .obtenerIngredientesPorReceta(idReceta)
                                    .first()

                                val total = ingredientes.sumOf {
                                    it.precio * it.cantidad
                                }

                                db.recetaDao().actualizarCoste(idReceta, total)
                            }

                            // ========================
                            // PASTA
                            // ========================
                            val idPasta = db.recetaDao().insertarReceta(
                                Receta(
                                    titulo = "Pasta cremosa con queso y mantequilla",
                                    descripcion = "Receta cremosa y suave ideal para comidas rápidas.",
                                    tiempoPreparacion = 25,
                                    costeTotal = 0.0,
                                    idCategoria = 2,
                                    imagenUrl = "https://s3.amazonaws.com/static.realcaliforniamilk.com/media/recipes_2/fettuccine-alfredo-with-creme-fraiche.jpg",
                                    videoUrl = "https://www.youtube.com/watch?v=BDqeVnxFoa8"
                                )
                            ).toInt()

                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Pasta",2.0,0.2,idPasta,"kg"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Nata para cocinar",4.0,0.2,idPasta,"l"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Mantequilla",3.0,0.03,idPasta,"kg"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Queso parmesano",8.0,0.08,idPasta,"kg"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Ajo",0.02,1.0,idPasta,"ud"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Sal",0.5,0.03,idPasta,"kg"))

                            calcularCoste(idPasta)


                            // ========================
                            // ARROZ
                            // ========================
                            val idArroz = db.recetaDao().insertarReceta(
                                Receta(
                                    titulo = "Arroz con pollo",
                                    descripcion = "Plato tradicional completo con arroz sabroso y pollo jugoso.",
                                    tiempoPreparacion = 45,
                                    costeTotal = 0.0,
                                    idCategoria = 3,
                                    imagenUrl = "https://static.wixstatic.com/media/9755d8_ca62ce45bea34ec990a66fe48880e6b1~mv2.png",
                                    videoUrl = "https://www.youtube.com/watch?v=L5C4Hrb6R3Y"
                                )
                            ).toInt()

                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Arroz",1.5,0.2,idArroz,"kg"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Pechuga de pollo",6.0,0.5,idArroz,"kg"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Caldo de pollo",1.0,0.5,idArroz,"l"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Pimiento rojo",0.5,1.0,idArroz,"ud"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Ajo",0.02,2.0,idArroz,"ud"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Sal",0.5,0.02,idArroz,"kg"))

                            calcularCoste(idArroz)


                            // ========================
                            // ENSALADA
                            // ========================
                            val idEnsalada = db.recetaDao().insertarReceta(
                                Receta(
                                    titulo = "Ensalada César",
                                    descripcion = "Ensalada fresca con pollo, picatostes y salsa César.",
                                    tiempoPreparacion = 20,
                                    costeTotal = 0.0,
                                    idCategoria = 6,
                                    imagenUrl = "https://images.unsplash.com/photo-1550304943-4f24f54ddde9",
                                    videoUrl = "https://www.youtube.com/watch?v=-M8Oo5tHjvE"
                                )
                            ).toInt()

                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Lechuga",1.2,1.0,idEnsalada,"ud"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Pechuga de pollo",6.0,0.2,idEnsalada,"kg"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Queso parmesano",7.0,0.05,idEnsalada,"kg"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Picatostes",15.0,0.04,idEnsalada,"kg"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Salsa Cesar",5.0,0.06,idEnsalada,"l"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Aceite de oliva",6.0,0.01,idEnsalada,"l"))

                            calcularCoste(idEnsalada)


                            // ========================
                            // CARNE
                            // ========================
                            val idCarne = db.recetaDao().insertarReceta(
                                Receta(
                                    titulo = "Carne con patatas",
                                    descripcion = "Plato contundente con carne y patatas.",
                                    tiempoPreparacion = 50,
                                    costeTotal = 0.0,
                                    idCategoria = 3,
                                    imagenUrl = "https://www.recetasderechupete.com/wp-content/uploads/2024/10/carne-guisada-con-patatas-paso-20-1200x806.jpg",
                                    videoUrl = "https://www.youtube.com/watch?v=1aBgiznrjyQ"
                                )
                            ).toInt()

                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Carne de ternera",15.0,0.3,idCarne,"kg"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Patatas",3.5,0.4,idCarne,"kg"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Cebolla",0.5,1.0,idCarne,"ud"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Ajo",0.02,2.0,idCarne,"ud"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Aceite de oliva",6.0,0.02,idCarne,"l"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Sal",0.5,0.01,idCarne,"kg"))

                            calcularCoste(idCarne)


                            // ========================
                            // SALMÓN
                            // ========================
                            val idSalmon = db.recetaDao().insertarReceta(
                                Receta(
                                    titulo = "Salmón al horno",
                                    descripcion = "Salmón jugoso al horno con limón y especias.",
                                    tiempoPreparacion = 25,
                                    costeTotal = 0.0,
                                    idCategoria = 4,
                                    imagenUrl = "https://cdn.blog.paulinacocina.net/wp-content/uploads/2022/05/receta-de-salmon-al-horno.jpg",
                                    videoUrl = "https://www.youtube.com/watch?v=MfENP70qAiM"
                                )
                            ).toInt()

                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Salmón",15.0,0.5,idSalmon,"kg"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Limón",0.5,1.0,idSalmon,"ud"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Aceite de oliva",6.0,0.015,idSalmon,"l"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Ajo",0.02,1.0,idSalmon,"ud"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Sal",0.5,0.01,idSalmon,"kg"))
                            db.ingredienteDao().insertarIngrediente(Ingrediente(0,"Pimienta",0.5,0.01,idSalmon,"kg"))

                            calcularCoste(idSalmon)
                        }
                    }
                }

                val recetaViewModel: RecetaViewModel = viewModel(
                    factory = RecetaViewModelFactory(recetaRepository)
                )

                val recetas by recetaViewModel.recetas.collectAsState(initial = emptyList())

                val recetasFavoritas = recetas.filter { it.esFavorita }

                val mapaCategorias = mapOf(
                    1 to "General",
                    2 to "Pasta",
                    3 to "Carne",
                    4 to "Pescado",
                    5 to "Postres",
                    6 to "Vegetariano",
                    7 to "Mixto"
                )

                var pantallaActual by remember { mutableStateOf("inicio") }
                var presupuestoFiltro by remember { mutableStateOf<Double?>(null) }
                var textoBusqueda by remember { mutableStateOf("") }
                var categoriaFiltro by remember { mutableStateOf<Int?>(null) }
                var ingredientesFaltantes by remember {
                    mutableStateOf<List<String>>(emptyList())
                }
                var ingredientesBusqueda by remember { mutableStateOf("") }

                var recetaSeleccionada by remember { mutableStateOf<Receta?>(null) }
                var ingredienteSeleccionado by remember { mutableStateOf<Ingrediente?>(null) }

                val drawerState = rememberDrawerState(DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                var ingredientesTextoGuardado by remember { mutableStateOf("") }

                var resultadosGuardados by remember {
                    mutableStateOf<List<Pair<Receta, List<String>>>>(emptyList())
                }

                var ingredientesRecomendacion by remember { mutableStateOf("") }
                var presupuestoRecomendacion by remember { mutableStateOf<Double?>(null) }

                // FILTRO GLOBAL
                val recetasFiltradas = recetas

                    .filter {
                        textoBusqueda.isBlank() ||
                                it.titulo.contains(textoBusqueda, true)
                    }

                    .filter {
                        categoriaFiltro == null ||
                                it.idCategoria == categoriaFiltro
                    }

                    .filter {
                        presupuestoFiltro == null ||
                                it.costeTotal <= presupuestoFiltro!!
                    }

                    // FILTRO REAL POR INGREDIENTES + SIN ACENTOS
                    .filter { receta ->

                        if (ingredientesBusqueda.isBlank()) return@filter true

                        val palabrasUsuario = ingredientesBusqueda
                            .normalizar()
                            .split(" ")
                            .map { it.trim() }
                            .filter { it.isNotBlank() }

                        val ingredientes = obtenerIngredientes(receta.idReceta)

                        ingredientes.any { ingrediente ->

                            val nombre = ingrediente.nombre.normalizar()

                            palabrasUsuario.any { palabra ->
                                nombre.contains(palabra)
                            }
                        }
                    }

                    .filter { receta ->

                        // SI NO HAY FILTRO → NO FILTRAR
                        if (
                            ingredientesRecomendacion.isBlank() &&
                            presupuestoRecomendacion == null
                        ) return@filter true

                        val cumplePresupuesto =
                            presupuestoRecomendacion == null ||
                                    receta.costeTotal <= presupuestoRecomendacion!!

                        val cumpleIngredientes =
                            if (ingredientesRecomendacion.isBlank()) true
                            else {

                                val palabrasUsuario = ingredientesRecomendacion
                                    .normalizar()
                                    .split(" ")
                                    .map { it.trim() }
                                    .filter { it.isNotBlank() }

                                val ingredientes = obtenerIngredientes(receta.idReceta)

                                ingredientes.any { ingrediente ->

                                    val nombre = ingrediente.nombre.normalizar()

                                    palabrasUsuario.any { palabra ->
                                        nombre.contains(palabra)
                                    }
                                }
                            }

                        cumplePresupuesto && cumpleIngredientes
                    }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            drawerContainerColor = Color(0xFF1C0806)
                        ) {

                            Text(
                                "Menú principal",
                                fontSize = 30.sp,
                                modifier = Modifier.padding(16.dp),
                                color = Color(0xFFF6D342)
                            )

                            DrawerItem("¿Qué puedo cocinar?", pantallaActual == "ingredientesDisponibles") {
                                pantallaActual = "ingredientesDisponibles"
                                scope.launch { drawerState.close() }
                            }

                            DrawerItem("Recomendación inteligente", pantallaActual == "recomendacionInteligente") {
                                pantallaActual = "recomendacionInteligente"
                                scope.launch { drawerState.close() }
                            }

                        }
                    }
                ) {

                    Scaffold(

                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        "SmartRecetario",
                                        fontSize = 35.sp,
                                        color = Color(0xFFF6D342)
                                    )
                                },

                                navigationIcon = {
                                    IconButton({
                                        scope.launch { drawerState.open() }
                                    }) {
                                        Icon(Icons.Default.Menu, null, tint = Color(0xFFF6D342))
                                    }
                                },

                                actions = {

                                    val hayFiltrosActivos =
                                        presupuestoFiltro != null ||
                                                textoBusqueda.isNotBlank() ||
                                                categoriaFiltro != null ||
                                                ingredientesBusqueda.isNotBlank() ||
                                                ingredientesRecomendacion.isNotBlank() ||
                                                presupuestoRecomendacion != null

                                    if (hayFiltrosActivos) {

                                        IconButton(onClick = {

                                            presupuestoFiltro = null
                                            textoBusqueda = ""
                                            categoriaFiltro = null
                                            ingredientesBusqueda = ""
                                            ingredientesRecomendacion = ""
                                            presupuestoRecomendacion = null

                                            pantallaActual = "inicio"

                                        }) {
                                            Icon(
                                                Icons.Default.Refresh,
                                                contentDescription = "Limpiar filtros",
                                                tint = Color(0xFFF6D342)
                                            )
                                        }
                                    }
                                },

                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color(0xFF1C0806)
                                )
                            )
                        },

                        floatingActionButton = {
                            if (pantallaActual == "inicio") {
                                FloatingActionButton(
                                    onClick = {
                                        pantallaActual = "nueva"
                                    },
                                    containerColor = MaterialTheme.colorScheme.primary //
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color.Black
                                    )
                                }
                            }
                        },

                        bottomBar = {
                            NavigationBar(containerColor = Color(0xFF1C0806)) {

                                NavigationBarItem(
                                    selected = pantallaActual == "inicio",
                                    onClick = { pantallaActual = "inicio" },
                                    icon = { Icon(Icons.Default.Home, null, tint = Color(0xFFF6D342)) },
                                    label = { Text("Inicio", color = Color(0xFFF6D342)) }
                                )

                                NavigationBarItem(
                                    selected = pantallaActual == "filtro",
                                    onClick = { pantallaActual = "filtro" },
                                    icon = { Icon(Icons.Default.MonetizationOn, null, tint = Color(0xFFF6D342)) },
                                    label = { Text("Presupuesto", color = Color(0xFFF6D342)) }
                                )

                                NavigationBarItem(
                                    selected = pantallaActual == "favoritos",
                                    onClick = { pantallaActual = "favoritos" },
                                    icon = { Icon(Icons.Default.Favorite, null, tint = Color(0xFFF6D342)) },
                                    label = { Text("Favoritos", color = Color(0xFFF6D342)) }
                                )
                            }
                        }

                    ) { padding ->

                        Box(modifier = Modifier.padding(padding)) {

                            when (pantallaActual) {

                                "inicio" -> {
                                    ListaRecetasScreen(
                                        recetas = recetasFiltradas,
                                        textoBusqueda = textoBusqueda,
                                        onBusquedaChange = { textoBusqueda = it },
                                        categoriaFiltro = categoriaFiltro,
                                        onCategoriaChange = { categoriaFiltro = it },
                                        mapaCategorias = mapaCategorias,

                                        onRecetaClick = {
                                            recetaSeleccionada = it
                                            pantallaActual = "detalle"
                                        },

                                        onEditarReceta = {
                                            recetaSeleccionada = it
                                            pantallaActual = "editar"
                                        },

                                        onEliminarReceta = {
                                            recetaViewModel.eliminarReceta(it)
                                        },

                                        onToggleFavorito = {
                                            recetaViewModel.actualizarReceta(
                                                it.copy(esFavorita = !it.esFavorita)
                                            )
                                        }
                                    )
                                }

                                "ingredientesDisponibles" -> {

                                    IngredientesDisponiblesScreen(
                                        recetas = recetas,

                                        obtenerIngredientes = { id ->
                                            obtenerIngredientes(id).map { it.nombre }
                                        },

                                        ingredientesTextoInicial = ingredientesTextoGuardado,
                                        resultadosInicial = resultadosGuardados,

                                        onActualizarEstado = { texto, resultados ->
                                            ingredientesTextoGuardado = texto
                                            resultadosGuardados = resultados
                                        },

                                        onGenerarCompra = { faltantes ->
                                            ingredientesFaltantes = faltantes
                                            pantallaActual = "compraInteligente"
                                        },

                                        onVolver = {
                                            pantallaActual = "inicio"
                                        }
                                    )
                                }

                                "filtro" -> {
                                    FiltroPresupuestoScreen(
                                        onBuscar = { presupuesto ->
                                            presupuestoFiltro = presupuesto
                                            pantallaActual = "inicio"
                                        },
                                        onVolver = { pantallaActual = "inicio" }
                                    )
                                }

                                "detalle" -> {
                                    recetaSeleccionada?.let {
                                        DetalleRecetaScreen(
                                            receta = it,
                                            db = db,
                                            onVolver = { pantallaActual = "inicio" },
                                            onAgregarIngrediente = {
                                                ingredienteSeleccionado = null
                                                pantallaActual = "agregarIngrediente"
                                            },
                                            onEditarIngrediente = { ingrediente ->
                                                ingredienteSeleccionado = ingrediente
                                                pantallaActual = "agregarIngrediente"
                                            },
                                            onListaCompra = {
                                                pantallaActual = "listaCompra"
                                            }
                                        )
                                    }
                                }

                                "nueva" -> {
                                    NuevaRecetaScreen(
                                        onGuardar = {
                                            recetaViewModel.insertarReceta(it)
                                            pantallaActual = "inicio"
                                        },
                                        onVolver = { pantallaActual = "inicio" }
                                    )
                                }

                                "editar" -> {
                                    recetaSeleccionada?.let {
                                        NuevaRecetaScreen(
                                            recetaExistente = it,
                                            onGuardar = {
                                                recetaViewModel.actualizarReceta(it)
                                                pantallaActual = "inicio"
                                            },
                                            onVolver = { pantallaActual = "inicio" }
                                        )
                                    }
                                }

                                "agregarIngrediente" -> {
                                    recetaSeleccionada?.let { receta ->
                                        AgregarIngredienteScreen(
                                            idReceta = receta.idReceta,
                                            ingredienteExistente = ingredienteSeleccionado,
                                            onGuardar = {
                                                scope.launch(Dispatchers.IO) {
                                                    db.ingredienteDao().insertarIngrediente(it)
                                                }
                                                pantallaActual = "detalle"
                                            },
                                            onVolver = { pantallaActual = "detalle" }
                                        )
                                    }
                                }

                                "listaCompra" -> {

                                    val ingredientes = recetaSeleccionada?.let {

                                        obtenerIngredientes(it.idReceta).map { ingrediente ->
                                            "${ingrediente.nombre} (${ingrediente.cantidad})"
                                        }

                                    } ?: emptyList()

                                    ListaCompraScreen(
                                        ingredientesFaltantes = ingredientes,
                                        onVolver = { pantallaActual = "inicio" }
                                    )
                                }

                                "favoritos" -> {
                                    FavoritosScreen(
                                        recetasFavoritas = recetasFavoritas,
                                        onRecetaClick = {
                                            recetaSeleccionada = it
                                            pantallaActual = "detalle"
                                        },
                                        onEditarReceta = {
                                            recetaSeleccionada = it
                                            pantallaActual = "editar"
                                        },
                                        onEliminarReceta = {
                                            recetaViewModel.eliminarReceta(it)
                                        },
                                        onToggleFavorito = {
                                            recetaViewModel.actualizarReceta(
                                                it.copy(esFavorita = !it.esFavorita)
                                            )
                                        },
                                        onVolver = { pantallaActual = "inicio" }
                                    )
                                }

                                "compraInteligente" -> {

                                    CompraInteligenteScreen(
                                        ingredientesFaltantes = ingredientesFaltantes,
                                        onVolver = {
                                            pantallaActual = "ingredientesDisponibles"
                                        }
                                    )
                                }

                                "recomendacionInteligente" -> {
                                    RecomendacionInteligenteScreen(
                                        onBuscar = { ingredientes, presupuesto ->

                                            ingredientesRecomendacion = ingredientes
                                            presupuestoRecomendacion = presupuesto

                                            pantallaActual = "inicio"
                                        },
                                        onVolver = {
                                            pantallaActual = "inicio"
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
}

@Composable
fun DrawerItem(
    titulo: String,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor =
        if (seleccionado) Color(0x33F6D342)
        else Color.Transparent

    TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .background(backgroundColor, RoundedCornerShape(12.dp))
    ) {
        Text(
            text = titulo,
            fontSize = 20.sp,
            color = Color(0xFFF6D342)
        )
    }
}

