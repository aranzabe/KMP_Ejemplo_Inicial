# Ejemplo KMP: Calculadora con MVVM y Navigation

Guía paso a paso para transformar el proyecto inicial de KMP en una pequeña calculadora con dos pantallas, usando MVVM simple (sin `UiState`, con `MutableStateFlow`/`StateFlow`) y navegación con Navigation Compose para Kotlin Multiplatform.

## Objetivo final

- **Pantalla 1 (calculadora)**: dos cajas de texto para introducir números y cuatro botones: `Sumar`, `Restar`, `Multiplicar` y `Dividir`.
- Al pulsar un botón:
  - si falta algún número o el valor no es válido, se muestra un **diálogo emergente** con el error;
  - si se intenta dividir por cero, se muestra un **diálogo emergente** con el error;
  - si la operación es correcta, se navega a la **Pantalla 2**.
- **Pantalla 2 (resultado)**: muestra el resultado de la operación y un botón `Volver` para regresar a la pantalla principal.

> Nota: se usa `AlertDialog` de Compose Multiplatform para los errores porque funciona en Android y Desktop con código común.

## Estructura del proyecto

Código compartido en `shared/src/commonMain/kotlin/com/example/demoinicial/`:

- `Rutas.kt`: objeto con las rutas de navegación.
- `CalculadoraViewModel.kt`: lógica y estado.
- `App.kt`: `Scaffold`, `NavHost` y pantallas Composable.

Los puntos de entrada no cambian:
- `androidApp/src/main/kotlin/com/example/demoinicial/MainActivity.kt`
- `desktopApp/src/main/kotlin/com/example/demoinicial/main.kt`

---

## Paso 1. Añadir la dependencia de Navigation Compose

La navegación en KMP se hace con el artefacto multiplataforma de JetBrains:

- **Coordenadas**: `org.jetbrains.androidx.navigation:navigation-compose`
- **Se declara en** `commonMain`, porque la navegación se usa desde código común.

### 1.1. Modificar `gradle/libs.versions.toml`

Añade la versión dentro de `[versions]`:

```toml
navigationCompose = "2.9.1"
```

Añade la librería dentro de `[libraries]`:

```toml
navigation-compose = { module = "org.jetbrains.androidx.navigation:navigation-compose", version.ref = "navigationCompose" }
```

### 1.2. Modificar `shared/build.gradle.kts`

Dentro de `commonMain.dependencies { ... }`, añade:

```kotlin
implementation(libs.navigation.compose)
```

Quedaría así:

```kotlin
commonMain.dependencies {
    implementation(libs.compose.runtime)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui)
    implementation(libs.compose.components.resources)
    implementation(libs.compose.uiToolingPreview)
    implementation(libs.androidx.lifecycle.viewmodelCompose)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.navigation.compose)
}
```

### 1.3. Sincronizar Gradle

Después de tocar `libs.versions.toml` o `build.gradle.kts`, haz **Sync Gradle** en el IDE. Si no sincronizas, el import `androidx.navigation.compose...` no se resolverá.

### Posibles bloqueos en este paso

- **No encuentra la dependencia**: revisa que la has puesto en `[versions]` y `[libraries]` con los nombres exactos, y que usas `libs.navigation.compose` en `build.gradle.kts`.
- **Error al sincronizar**: comprueba la conexión a repositorios Maven Central/Google; este proyecto ya los tiene configurados en `settings.gradle.kts`.
- **Imports en rojo**: tras sincronizar, invalida cachés/reconstruye si el IDE no actualiza. Los imports correctos son:

```kotlin
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
```

---

## Paso 2. Crear el objeto de rutas

Crea el archivo:

`shared/src/commonMain/kotlin/com/example/demoinicial/Rutas.kt`

```kotlin
package com.example.demoinicial

object Rutas {
    val pantallaCalculadora = "PantallaCalculadora"
    val pantallaResultado = "PantallaResultado"
}
```

### Por qué usar un `object`

- Centraliza los nombres de rutas en un solo sitio.
- Evita errores por escribir mal un String en `navigate(...)` o en `composable(...)`.
- Es el mismo patrón del ejemplo: `Rutas.pantallaPrincipal`, `Rutas.pantallaSecundaria`.

---

## Paso 3. Crear el ViewModel (MVVM, sin UiState)

Crea el archivo:

`shared/src/commonMain/kotlin/com/example/demoinicial/CalculadoraViewModel.kt`

```kotlin
package com.example.demoinicial

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CalculadoraViewModel : ViewModel() {

    private val _numero1 = MutableStateFlow("")
    val numero1: StateFlow<String> = _numero1.asStateFlow()

    private val _numero2 = MutableStateFlow("")
    val numero2: StateFlow<String> = _numero2.asStateFlow()

    private val _resultado = MutableStateFlow("")
    val resultado: StateFlow<String> = _resultado.asStateFlow()

    // Evento de navegación: la UI navega cuando es true y luego lo consume.
    private val _irAResultado = MutableStateFlow(false)
    val irAResultado: StateFlow<Boolean> = _irAResultado.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    fun onNumero1Change(valor: String) {
        _numero1.value = valor
    }

    fun onNumero2Change(valor: String) {
        _numero2.value = valor
    }

    fun sumar() = operar("Suma") { a, b -> a + b }
    fun restar() = operar("Resta") { a, b -> a - b }
    fun multiplicar() = operar("Multiplicación") { a, b -> a * b }

    fun dividir() {
        val valores = obtenerValores() ?: return
        val (a, b) = valores
        if (b == 0.0) {
            _mensajeError.value = "No se puede dividir por cero"
            return
        }
        mostrarResultado("División", a / b)
    }

    fun limpiarError() {
        _mensajeError.value = null
    }

    fun consumirNavegacion() {
        _irAResultado.value = false
    }

    private fun operar(nombreOperacion: String, operacion: (Double, Double) -> Double) {
        val valores = obtenerValores() ?: return
        val (a, b) = valores
        mostrarResultado(nombreOperacion, operacion(a, b))
    }

    private fun obtenerValores(): Pair<Double, Double>? {
        val n1 = _numero1.value.trim().toDoubleOrNull()
        val n2 = _numero2.value.trim().toDoubleOrNull()
        if (n1 == null || n2 == null) {
            _mensajeError.value = "Introduce dos números válidos"
            return null
        }
        return n1 to n2
    }

    private fun mostrarResultado(nombreOperacion: String, valor: Double) {
        _resultado.value = "$nombreOperacion: ${formatear(valor)}"
        _irAResultado.value = true
    }

    private fun formatear(valor: Double): String {
        return if (valor % 1.0 == 0.0) valor.toLong().toString() else valor.toString()
    }
}
```

### Puntos importantes

- **Sin `UiState`**: cada dato tiene su propio `MutableStateFlow`, como en el ejemplo de clase.
- **`irAResultado`**: es un evento simple. La vista lo observa; cuando vale `true`, navega y llama a `consumirNavegacion()` para ponerlo a `false`. Si no se consume, una recomposición puede volver a navegar.
- **El ViewModel no navega**: no recibe `NavController`. Calcula y expone estado; la UI decide cuándo navegar.

---

## Paso 4. Configurar la navegación en `App.kt`

Este es el paso clave. La idea es:

1. Crear el `navController` con `rememberNavController()`.
2. Crear **un solo** `CalculadoraViewModel` en el ámbito de `App()`.
3. Definir un `NavHost` con la ruta inicial.
4. Registrar cada pantalla con `composable(Rutas...)`.
5. Pasar `navController` y `viewModel` a las pantallas.

### 4.1. Estructura de `App()`

```kotlin
@Composable
@Preview
fun App() {
    MaterialTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            val navController = rememberNavController()
            val calculadoraViewModel: CalculadoraViewModel = viewModel { CalculadoraViewModel() }

            NavHost(
                navController = navController,
                startDestination = Rutas.pantallaCalculadora,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Rutas.pantallaCalculadora) {
                    PantallaCalculadora(
                        navController = navController,
                        viewModel = calculadoraViewModel
                    )
                }
                composable(Rutas.pantallaResultado) {
                    PantallaResultado(
                        navController = navController,
                        viewModel = calculadoraViewModel
                    )
                }
            }
        }
    }
}
```

### 4.2. Por qué el ViewModel se crea en `App()`

Si creas el ViewModel dentro de cada `composable(...)`, cada pantalla tendrá su propia instancia y **la pantalla de resultado no verá el resultado calculado**. Al crearlo en `App()` y pasarlo como parámetro, ambas pantallas comparten el mismo estado.

### 4.3. Imports necesarios

```kotlin
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
```

---

## Paso 5. Crear la pantalla de la calculadora

La pantalla inicial recibe `navController` y `viewModel`. Observa el estado con `collectAsState()`. Cuando `irAResultado` sea `true`, navega y consume el evento.

```kotlin
@Composable
fun PantallaCalculadora(navController: NavHostController, viewModel: CalculadoraViewModel) {
    val numero1 by viewModel.numero1.collectAsState()
    val numero2 by viewModel.numero2.collectAsState()
    val mensajeError by viewModel.mensajeError.collectAsState()
    val irAResultado by viewModel.irAResultado.collectAsState()

    LaunchedEffect(irAResultado) {
        if (irAResultado) {
            navController.navigate(Rutas.pantallaResultado)
            viewModel.consumirNavegacion()
        }
    }

    if (mensajeError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.limpiarError() },
            confirmButton = {
                Button(onClick = { viewModel.limpiarError() }) {
                    Text("Aceptar")
                }
            },
            title = { Text("Error") },
            text = { Text(mensajeError ?: "") }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Calculadora", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = numero1,
            onValueChange = { viewModel.onNumero1Change(it) },
            label = { Text("Número 1") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = numero2,
            onValueChange = { viewModel.onNumero2Change(it) },
            label = { Text("Número 2") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { viewModel.sumar() }, modifier = Modifier.weight(1f)) { Text("Sumar") }
            Button(onClick = { viewModel.restar() }, modifier = Modifier.weight(1f)) { Text("Restar") }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { viewModel.multiplicar() }, modifier = Modifier.weight(1f)) { Text("Multiplicar") }
            Button(onClick = { viewModel.dividir() }, modifier = Modifier.weight(1f)) { Text("Dividir") }
        }
    }
}
```

### Detalle importante: `LaunchedEffect`

`LaunchedEffect(irAResultado)` ejecuta el bloque cuando cambia `irAResultado`. Dentro:

- comprueba que sea `true`;
- navega a `Rutas.pantallaResultado`;
- llama a `viewModel.consumirNavegacion()` para evitar que vuelva a navegar.

No navegues directamente dentro del `onClick` del botón si la validación está en el ViewModel: primero el ViewModel decide si hay error o si hay resultado, y la UI reacciona al estado.

---

## Paso 6. Crear la pantalla de resultado

```kotlin
@Composable
fun PantallaResultado(navController: NavHostController, viewModel: CalculadoraViewModel) {
    val resultado by viewModel.resultado.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Resultado", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = resultado,
            onValueChange = {},
            readOnly = true,
            label = { Text("Resultado") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = { navController.popBackStack() }) {
            Text("Volver")
        }
    }
}
```

### Por qué `popBackStack()` y no `navigate(...)`

- `popBackStack()` vuelve a la pantalla anterior y la saca de la pila. Es el comportamiento natural del botón Volver.
- Si usas `navigate(Rutas.pantallaCalculadora)`, puedes apilar otra instancia de la pantalla inicial y el botón atrás del sistema se comportará raro.

---

## Paso 7. Comprobar el flujo completo

1. El usuario escribe dos números.
2. Pulsa una operación.
3. El ViewModel valida:
   - si hay error, pone `mensajeError` y la UI muestra `AlertDialog`;
   - si es correcto, calcula `resultado` y pone `irAResultado = true`.
4. `LaunchedEffect` detecta `irAResultado == true`, navega a `PantallaResultado` y consume el evento.
5. `PantallaResultado` lee `resultado` del mismo ViewModel compartido.
6. Al pulsar `Volver`, `popBackStack()` regresa a la calculadora.

---

## Paso 8. Ejecutar y probar

### Desktop

```bash
./gradlew :desktopApp:run
```

### Android

```bash
./gradlew :androidApp:assembleDebug
```

## Casos de prueba

1. `5 + 3` -> navega y muestra `Suma: 8`.
2. `10 - 4` -> `Resta: 6`.
3. `2.5 * 4` -> `Multiplicación: 10`.
4. `7 / 2` -> `División: 3.5`.
5. `5 / 0` -> diálogo `No se puede dividir por cero`, no navega.
6. Campo vacío -> diálogo `Introduce dos números válidos`.
7. Valor no numérico (`abc`) -> diálogo `Introduce dos números válidos`.
8. `Volver` en resultado -> regresa a la calculadora.

## Errores típicos al implementar la navegación

- **El resultado sale vacío en la segunda pantalla**: el ViewModel no es compartido. Créalo en `App()` y pásalo a ambos destinos.
- **Navega varias veces o se queda bloqueado**: no se consumió `irAResultado`. Usa `LaunchedEffect` + `consumirNavegacion()`.
- **`navigate` en cada recomposición**: nunca llames a `navigate` directamente en el cuerpo del Composable; hazlo dentro de `LaunchedEffect` o en un callback de evento.
- **Volver crea pantallas duplicadas**: usa `popBackStack()` en lugar de `navigate` a la pantalla inicial.
- **Imports de navigation no resuelven**: falta sincronizar Gradle tras añadir `navigation-compose`.
- **`viewModel()` no encontrado**: revisa la dependencia `lifecycle-viewmodel-compose`, que ya está en el proyecto.

## Ampliación: función `expect`/`actual`

Una funcionalidad sencilla y útil para KMP es registrar un log de la operación usando la herramienta de cada plataforma: `Log.d` en Android y `println` en Desktop/JVM.

### 1. Declaración común (`commonMain`)

En `shared/src/commonMain/kotlin/com/example/demoinicial/Platform.kt`:

```kotlin
expect fun registrarLog(tag: String, mensaje: String)
```

`expect` declara la función en código común: define qué se puede llamar, pero no cómo se implementa.

### 2. Implementación Android (`androidMain`)

En `shared/src/androidMain/kotlin/com/example/demoinicial/Platform.android.kt`:

```kotlin
import android.util.Log

actual fun registrarLog(tag: String, mensaje: String) {
    Log.d(tag, mensaje)
}
```

### 3. Implementación Desktop/JVM (`jvmMain`)

En `shared/src/jvmMain/kotlin/com/example/demoinicial/Platform.jvm.kt`:

```kotlin
actual fun registrarLog(tag: String, mensaje: String) {
    println("[$tag] $mensaje")
}
```

### 4. Uso desde código común

En `CalculadoraViewModel.kt`, cuando se calcula un resultado correcto:

```kotlin
private fun mostrarResultado(nombreOperacion: String, valor: Double) {
    val texto = "$nombreOperacion: ${formatear(valor)}"
    _resultado.value = texto
    registrarLog("Calculadora", "Operación realizada: $texto")
    _irAResultado.value = true
}
```

Así, el ViewModel común llama a la misma función, pero cada plataforma ejecuta su implementación nativa. No cambia la UI; se comprueba en Logcat (Android) o en la consola (Desktop).

## Ampliación: añadir una imagen con Compose Resources

Para que una imagen funcione en todas las plataformas KMP, debe ir en **Compose Resources**, no en `androidMain/res/drawable`.

### 1. Colocar el archivo en la carpeta correcta

Copia la imagen a:

`shared/src/commonMain/composeResources/drawable/`

Puedes usar XML vectorial (`.xml`) o imágenes raster (`.png`, `.jpg`), por ejemplo:

- `ic_calculadora.xml`
- `Gandalf.jpg`
- `mongo.png`

> Los recursos de `androidMain/res/...` se usan con `R.drawable` en Android nativo. En Compose Multiplatform común se usan con `Res.drawable` desde `composeResources`.

### 2. Si es XML vectorial, usa formato compatible

El parser de Compose Resources no soporta referencias Android como `@android:color/white` ni siempre aplica `android:tint` del `<vector>`. Usa colores hex directos:

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="960"
    android:viewportHeight="960">
    <path
        android:fillColor="#295CCA"
        android:pathData="..." />
</vector>
```

Para `.png`/`.jpg` no hace falta modificar el archivo.

### 3. Usar la imagen en un Composable común

En `PantallaCalculadora.kt` (o el Composable donde quieras mostrarla):

```kotlin
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import demoinicial.shared.generated.resources.Res
import demoinicial.shared.generated.resources.ic_calculadora
// Para PNG/JPG, el nombre se genera a partir del archivo:
// demoinicial.shared.generated.resources.mongo
// demoinicial.shared.generated.resources.Gandalf

Image(
    painter = painterResource(Res.drawable.ic_calculadora),
    contentDescription = "Calculadora",
    modifier = Modifier.size(64.dp)
)
```

Ejemplo con un JPG existente en la carpeta:

```kotlin
import demoinicial.shared.generated.resources.Gandalf

Image(
    painter = painterResource(Res.drawable.Gandalf),
    contentDescription = "Gandalf",
    modifier = Modifier.size(120.dp)
)
```

### 4. Regenerar recursos y ejecutar

Después de añadir el recurso, recompila o regenera recursos:

```bash
./gradlew :shared:generateComposeResClass
```

Si usas hot reload y no aparece, reinicia la app: los cambios de recursos no siempre se recargan en caliente.

### Errores típicos

- **`Unresolved reference Res` / no encuentra la imagen**: el archivo no está en `composeResources/drawable` o falta recompilar para generar `Res`.
- **`Invalid color value @android:color/white`**: en XML vectorial, sustituye referencias `@android:...` por colores hex.
- **No se ve la imagen**: revisa el `fillColor`/contraste, que el `Image` tenga tamaño (`Modifier.size(...)`) y que el nombre importado coincida con el generado (el nombre del archivo, sin extensión).
