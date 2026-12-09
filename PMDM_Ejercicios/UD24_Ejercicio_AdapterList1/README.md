# UD2.4 – Adaptadores y Listas · Ejercicio 12

Ampliación del Ejercicio 11: la lista de usuarios (RecyclerView) ahora tiene tres botones.

- **Nuevo Usuario:** añade un usuario al RecyclerView.
- **Borrar Usuario:** borra un usuario por su nombre.
- **Modificar usuario:** cambia la edad de un usuario por su nombre.

**Proyecto:** `UD24_Ejercicio_AdapterList1` · **Paquete:** `com.example.ud24_ejercicio_adapterlist1` · **Tema:** UD2.4 – Adaptadores y Listas

---

## Paso 0 – Gradle (dependencia de RecyclerView)

**1. `gradle/libs.versions.toml`**

```toml
[versions]
recyclerview = "1.4.0"

[libraries]
androidx-recyclerview = { group = "androidx.recyclerview", name = "recyclerview", version.ref = "recyclerview" }
```

**2. `app/build.gradle.kts`**, dentro de `dependencies { }`:

```kotlin
implementation(libs.androidx.recyclerview)
```

**3.** Pulsar **Sync Now**.

---

## Archivos que NO cambian respecto al Ejercicio 11

| Archivo | Qué es |
|---|---|
| `Usuario.kt` | Clase de datos: `class Usuario (var nombre : String, var apellido : String, var edad : Int)`. La edad es `var` porque se modifica |
| `item_usuario.xml` | Molde de cada fila: nombre y apellido en negrita y la edad debajo (`layout_height="wrap_content"`) |
| `AdapterUsuario.kt` | ViewHolder + `onCreateViewHolder`, `onBindViewHolder` y `getItemCount`. La edad se muestra con `getString(R.string.edad, usuario.edad)` → «25 años» |

---

## Paso 1 – Campos y botones: `activity_main.xml`

Ruta: `app/src/main/res/layout/activity_main.xml`

Debajo del título «USUARIOS» se añade, en este orden:

1. Tres `EditText`:
   - `etNombre` y `etApellido`, con `inputType="textPersonName"`.
   - `etEdad`, con `inputType="number"` (solo números) y `maxLength="3"` (como mucho 3 cifras).
   - Los tres llevan `minHeight="48dp"`: es la altura mínima para tocarlos con el dedo. Sin ella, Android Studio marca error de accesibilidad.
2. Un `LinearLayout` horizontal con los tres botones: `btnNuevo`, `btnBorrar` y `btnModificar`.
   - Cada botón lleva `layout_width="0dp"` y `layout_weight="1"`, así los tres miden lo mismo.
3. El `RecyclerView` `rvUsuarios`, con `layout_height="0dp"` y `layout_weight="1"`: ocupa el espacio que sobra.

---

## Paso 2 – Textos: `strings.xml`

Ruta: `app/src/main/res/values/strings.xml`

Se añaden los textos de los campos (`hint_nombre`, `hint_apellido`, `hint_edad`), de los botones (`btn_nuevo`, `btn_borrar`, `btn_modificar`) y los mensajes de los `Toast`:

- Errores: `error_nuevo`, `error_borrar`, `error_modificar` y `no_encontrado`.
- Confirmaciones: `usuario_anadido`, `usuario_borrado` y `usuario_modificado`.

---

## Paso 3 – La lógica: `MainActivity.kt`

Ruta: `app/src/main/java/com/example/ud24_ejercicio_adapterlist1/MainActivity.kt`

### 3.1 Atributos de la clase (fuera de `onCreate`)

```kotlin
private val usuarios = mutableListOf<Usuario>()
private lateinit var adapter: AdapterUsuario
private lateinit var etNombre: EditText
private lateinit var etApellido: EditText
private lateinit var etEdad: EditText
```

Son atributos porque los usan las funciones de los tres botones.

> **Error típico:** escribir otra vez `val usuarios = ...` o `val adapter = ...` dentro de `onCreate`. Eso crea una lista nueva solo para `onCreate`: el Adapter enseña esa y los botones cambian la otra, así que la pantalla no se actualiza.

### 3.2 En `onCreate`

1. `findViewById` del RecyclerView, los 3 `EditText` y los 3 botones.
2. Cargar los 5 usuarios iniciales con `usuarios.add(...)`.
3. `adapter = AdapterUsuario(usuarios)` (sin `val`), y después el `layoutManager` y el `adapter` del RecyclerView.
4. Conectar cada botón con su función:

```kotlin
btnNuevo.setOnClickListener { nuevoUsuario() }
btnBorrar.setOnClickListener { borrarUsuario() }
btnModificar.setOnClickListener { modificarUsuario() }
```

### 3.3 Las funciones de los botones

| Función | Qué comprueba | Qué hace en la lista | Aviso al adapter |
|---|---|---|---|
| `nuevoUsuario()` | Nombre, apellido y edad escritos | `usuarios.add(Usuario(...))` | `notifyItemInserted(usuarios.size - 1)` |
| `borrarUsuario()` | Nombre escrito y que exista | `usuarios.removeAt(posicion)` | `notifyItemRemoved(posicion)` |
| `modificarUsuario()` | Nombre y edad escritos, y que exista | `usuarios[posicion].edad = edad` | `notifyItemChanged(posicion)` |

Funciones de ayuda:

- `buscarPorNombre(nombre)`: recorre la lista con un `for` y devuelve la posición del primer usuario con ese nombre, o `-1` si no existe. `ignoreCase = true` hace que «ana» encuentre a «Ana».
- `limpiarCampos()`: deja los 3 campos vacíos después de cada operación.
- `toIntOrNull()`: convierte la edad a número y devuelve `null` si está vacía. Así la App no se cierra con un error.

---

## Paso 4 – Probar

1. Escribir *Pedro / Ruiz / 40* y pulsar **Nuevo** → aparece al final de la lista.
2. Escribir *ana* y pulsar **Borrar** → desaparece Ana García.
3. Escribir *Jon* y *50* y pulsar **Modificar** → Jon pasa a «50 años».
4. Pulsar **Borrar** con el nombre vacío → `Toast` de aviso.
5. Escribir un nombre que no existe y pulsar **Borrar** → «No hay ningún usuario con ese nombre».

> Los cambios se hacen **en la memoria** de la App, no en el código: en `MainActivity.kt` Jon sigue teniendo 17. Al cerrar y volver a abrir la App se cargan otra vez los 5 usuarios iniciales. Para guardar los cambios haría falta una base de datos (ROOM, tema UD4.2).

---

## Cómo funciona (para la defensa)

1. Los botones cambian la lista `usuarios`, que es la **misma** lista que tiene el Adapter.
2. El RecyclerView no se entera solo de los cambios: hay que avisar al Adapter con `notifyItemInserted`, `notifyItemRemoved` o `notifyItemChanged`.
3. Con ese aviso, el Adapter vuelve a llamar a `onBindViewHolder` y repinta solo la fila afectada.
4. Para borrar y modificar se busca la posición del usuario por su nombre. Si dos usuarios se llaman igual, se usa el primero de la lista.

---

## Siguiente: Ejercicio 13

En lugar de la edad, mostrar un icono de **mayor de edad** (18 o más) o de **menor**:

- En `item_usuario.xml`, el `TextView` de la edad se cambia por un `ImageView`.
- Se crean dos iconos en `res/drawable`: `ic_mayor` e `ic_menor`.
- En `onBindViewHolder` se elige el icono según `usuario.edad >= 18`.
