# SmartRecetario

**Ingredientes, costes y planificación de recetas**

SmartRecetario es una aplicación Android para guardar recetas y decidir qué cocinar sin pasarse del presupuesto. Calcula automáticamente el coste estimado de cada receta a partir de las cantidades y los precios unitarios de sus ingredientes, y ayuda a elegir plato según el dinero disponible y lo que ya tienes en casa.

> Trabajo Final de Ciclo (TFC) del CFGS **Desarrollo de Aplicaciones Multiplataforma (DAM)**, Tech Hub FP Euroformac, mayo de 2026.

---

## Índice

- [Funcionalidades](#funcionalidades)
- [Tecnologías](#tecnologías)
- [Arquitectura](#arquitectura)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Modelo de datos](#modelo-de-datos)
- [Cálculo del coste](#cálculo-del-coste)
- [Instalación y ejecución](#instalación-y-ejecución)
- [Pruebas](#pruebas)
- [Alcance y limitaciones](#alcance-y-limitaciones)
- [Mejoras futuras](#mejoras-futuras)
- [Autor](#autor)

---

## Funcionalidades

| Funcionalidad | Descripción |
|---|---|
| **Gestión de recetas** | Crear, editar y eliminar recetas con título, descripción, tiempo de preparación, categoría, imagen y vídeo. |
| **Gestión de ingredientes** | Añadir, editar y eliminar ingredientes de cada receta con cantidad, unidad (`kg`, `l`, `ud`) y precio unitario. |
| **Coste automático** | El coste total de la receta se recalcula en tiempo real al cambiar sus ingredientes. |
| **Búsqueda y categorías** | Búsqueda por nombre y filtro por categoría (General, Pasta, Carne, Pescado, Postres, Vegetariano, Mixto). |
| **Filtro por presupuesto** | Muestra solo las recetas cuyo coste no supera el importe indicado. |
| **¿Qué puedo cocinar?** | A partir de los ingredientes que tienes en casa, muestra las recetas compatibles y lo que te falta para cada una (sin distinguir tildes ni mayúsculas). |
| **Compra inteligente** | Genera la lista de ingredientes que faltan y permite compartirla con otras apps (WhatsApp, correo…). |
| **Lista de la compra** | Lista con todos los ingredientes de una receta, accesible desde su detalle. |
| **Recomendación inteligente** | Sugiere recetas combinando los ingredientes disponibles y un presupuesto máximo. |
| **Favoritos** | Marca recetas como favoritas y accede a ellas desde su propia pestaña. |
| **Vídeo de apoyo** | Abre el vídeo de la receta (p. ej. YouTube) en la app o el navegador del dispositivo. |
| **Exportar a PDF** | Genera un PDF con los datos y los ingredientes de la receta en la carpeta *Descargas*. |
| **Datos locales** | Toda la información se guarda en el dispositivo con Room; no necesita servidor ni cuenta de usuario. |

La primera vez que se abre la app se crean automáticamente las categorías y cinco recetas de ejemplo (pasta cremosa, arroz con pollo, ensalada César, carne con patatas y salmón al horno) para poder probarla desde el primer momento.

---

## Tecnologías

| Ámbito | Tecnología |
|---|---|
| Lenguaje | Kotlin 2.3 |
| IDE | Android Studio |
| Interfaz | Jetpack Compose + Material 3 (Compose BOM 2026.05) |
| Persistencia | Room 2.8 (SQLite) con KSP |
| Asincronía | Kotlin Coroutines y `Flow` (`collectAsState`) |
| Ciclo de vida | AndroidX Lifecycle / ViewModel 2.10 |
| Imágenes | Coil 2.7 |
| Build | Gradle 9.4 (Kotlin DSL) + Version Catalog (`libs.versions.toml`), AGP 9.2 |
| Pruebas | JUnit 4 |
| SDK | `minSdk 24` · `targetSdk 36` · `compileSdk 36` |

---

## Arquitectura

La aplicación sigue el patrón **MVVM (Model-View-ViewModel)**. Las pantallas de Compose se comunican con el ViewModel, este con los repositorios y los repositorios con los DAO y las entidades de Room.

- **View:** pantallas en Jetpack Compose. La navegación se resuelve con una variable de estado (`pantallaActual`) en `MainActivity`, con barra inferior (Inicio, Presupuesto, Favoritos) y menú lateral (¿Qué puedo cocinar?, Recomendación inteligente).
- **ViewModel:** expone las recetas como `Flow` y lanza las operaciones de escritura en `viewModelScope`.
- **Model:** entidades y DAO de Room. Los cambios en la base de datos se reflejan en la interfaz automáticamente gracias a `Flow`.

---

## Estructura del proyecto

| Ruta (dentro de `app/src/main/java/com/example/smartrecetario/`) | Contenido |
|---|---|
| `MainActivity.kt` | Punto de entrada, navegación, filtros y datos iniciales |
| `data/RecetaRepository.kt`, `data/IngredienteRepository.kt` | Repositorios |
| `data/local/AppDataBase.kt` | Base de datos Room (`smartrecetario_db`) |
| `data/local/RecetaDao.kt`, `IngredienteDao.kt`, `CategoriaDao.kt` | Acceso a datos |
| `data/local/entity/` | Entidades `Receta`, `Ingrediente` y `Categoria` |
| `ui/screens/ListaRecetasScreen.kt` | Pantalla principal |
| `ui/screens/DetalleRecetaScreen.kt` | Detalle, coste, vídeo y PDF |
| `ui/screens/NuevaRecetaScreen.kt` | Crear y editar recetas |
| `ui/screens/AgregarIngredienteScreen.kt` | Crear y editar ingredientes |
| `ui/screens/FiltroPresupuestoScreen.kt` | Filtro por presupuesto |
| `ui/screens/FavoritosScreen.kt` | Recetas favoritas |
| `ui/screens/IngredientesDisponiblesScreen.kt` | ¿Qué puedo cocinar? |
| `ui/screens/CompraInteligenteScreen.kt` | Compra inteligente |
| `ui/screens/ListaCompraScreen.kt` | Lista de la compra |
| `ui/screens/RecomendacionInteligenteScreen.kt` | Recomendación inteligente |
| `ui/theme/` | Colores, tipografía y tema Material 3 |
| `ui/viewmodel/` | `RecetaViewModel` y `RecetaViewModelFactory` |
| `utils/Utils.kt` | Lógica pura: coste, presupuesto y coincidencias |
| `utils/PdfGenerator.kt` | Exportación de recetas a PDF |

Las pruebas unitarias están en `app/src/test/java/com/example/smartrecetario/`.

---

## Modelo de datos

Relaciones uno a muchos: una **categoría** tiene varias **recetas** y una **receta** tiene varios **ingredientes**. Al borrar una receta se borran sus ingredientes (`ON DELETE CASCADE`).

| Tabla | Campos |
|---|---|
| `categorias` | `idCategoria` (PK), `nombre` |
| `recetas` | `idReceta` (PK), `titulo`, `descripcion`, `tiempoPreparacion`, `costeTotal`, `imagenUrl`, `videoUrl`, `esFavorita`, `idCategoria` (FK) |
| `ingredientes` | `idIngrediente` (PK), `nombre`, `cantidad`, `unidad`, `precio`, `idReceta` (FK) |

---

## Cálculo del coste

El coste de una receta es la suma de cada ingrediente multiplicado por su cantidad:

```
costeTotal = suma de (precio unitario × cantidad) de todos los ingredientes
```

Por ejemplo, 0,2 kg de pasta a 2,00 €/kg aportan 0,40 € a la receta. El coste se recalcula y se guarda en la base de datos cada vez que cambian los ingredientes de la receta. Los precios son **orientativos**, en euros y pensados para España.

---

## Instalación y ejecución

### Requisitos

- [Android Studio](https://developer.android.com/studio) (versión reciente compatible con AGP 9.2)
- JDK 17 o superior (incluido con Android Studio)
- Android SDK 36
- Emulador o dispositivo físico con **Android 7.0 (API 24)** o superior

### Pasos

1. Clona el repositorio:
   ```bash
   git clone https://github.com/josedfc20/SmartRecetario.git
   ```
2. Abre la carpeta en Android Studio (**File > Open**).
3. Espera a que Gradle sincronice las dependencias.
4. Selecciona un emulador o un dispositivo conectado y pulsa **Run**.

También puedes generar un APK desde **Build > Generate App Bundles or APKs > Generate APKs** e instalarlo manualmente en otro dispositivo.

> Las imágenes y los vídeos de las recetas se cargan desde Internet; el resto de la aplicación funciona sin conexión.

---

## Pruebas

Pruebas unitarias con JUnit sobre la lógica de negocio de `utils/Utils.kt`:

| Clase | Qué comprueba |
|---|---|
| `CalculoCosteTest` | El coste total a partir de precio × cantidad. |
| `FiltroPresupuestoTest` | Que solo se devuelven recetas con coste menor o igual que el presupuesto. |
| `IngredientesTest` | La coincidencia entre ingredientes de la receta y los del usuario. |

Para ejecutarlas:

```bash
./gradlew test          # Linux / macOS
gradlew.bat test        # Windows
```

Además se hicieron pruebas funcionales manuales en emulador y dispositivo físico (CRUD, coste automático, filtros, persistencia) y se revisó la base de datos con **App Inspection** de Android Studio.

---

## Alcance y limitaciones

- Los precios son orientativos y los introduce el usuario; no proceden de supermercados reales.
- No hay comparación de precios entre tiendas ni integración con APIs comerciales.
- No hay cuentas de usuario ni sincronización en la nube: los datos se quedan en el dispositivo.
- Si se cambia el esquema de la base de datos, Room la recrea (`fallbackToDestructiveMigration`) y se pierden los datos guardados.

---

## Mejoras futuras

- Nuevas clasificaciones: tipo de cocina, origen, dificultad o tipo de dieta.
- Sistema de recomendación más preciso.
- Copia de seguridad / exportación de datos.
- Búsqueda avanzada y posibilidad de compartir recetas entre usuarios.
- Sincronización en la nube y gestión de usuarios.
- Navegación con Navigation Compose y más lógica movida al ViewModel.

---

## Autor

**José Daniel Flores Castillo**
CFGS Desarrollo de Aplicaciones Multiplataforma · Tech Hub FP Euroformac
Tutor del TFC: Endika Avellaneda Martínez

GitHub: [@josedfc20](https://github.com/josedfc20)
