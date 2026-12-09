# UD2.4 – Adaptadores y Listas · Ejercicio 11

App que muestra en un **RecyclerView** una lista de objetos `Usuario` (nombre, apellido y edad), con al menos cinco usuarios.

- **Proyecto:** `UD2.4_Ejercicio_AdapterList`
- **Paquete:** `com.example.ud24_ejercicio_adapterlist`
- **Tema:** UD2.4 – Adaptadores y Listas

---

## Paso 0 – Preparar Gradle (dependencia de RecyclerView)

El RecyclerView está en una librería aparte, así que hay que añadirla en dos ficheros.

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

> `libs.versions.toml` guarda en un solo sitio las versiones de las librerías; `build.gradle.kts` dice qué librerías usa el módulo `app`.

---

## Paso 1 – La clase de datos: `Usuario.kt`

Ruta: `app/src/main/java/com/example/ud24_ejercicio_adapterlist/Usuario.kt`

```kotlin
class Usuario (var nombre : String, var apellido : String, var edad : Int)
```

- Igual que la clase `Lenguajes` del tema: el constructor va en la cabecera.
- Cada `var` es un atributo con get/set automáticos.
- Cada objeto `Usuario` será una fila de la lista.

---

## Paso 2 – El molde de cada fila: `item_usuario.xml`

Ruta: `app/src/main/res/layout/item_usuario.xml` (clic derecho en `layout` › *New › Layout Resource File*).

- Un `LinearLayout` vertical con dos `TextView`:
  - `txtNombreCompleto`: nombre y apellido, en negrita.
  - `txtEdad`: la edad.
- **Importante:** el `LinearLayout` lleva `android:layout_height="wrap_content"`. Con `match_parent`, cada fila ocuparía toda la pantalla (errata del tema).

---

## Paso 3 – El Adapter: `AdapterUsuario.kt`

Ruta: `app/src/main/java/com/example/ud24_ejercicio_adapterlist/AdapterUsuario.kt`

El RecyclerView no trae adaptador: hay que hacerlo a mano, extendiendo `RecyclerView.Adapter`.

| Parte | Qué hace |
|---|---|
| `UsuarioViewHolder` | Guarda los widgets de UNA fila (`findViewById` de `txtNombreCompleto` y `txtEdad`) |
| `onCreateViewHolder` | Crea una fila vacía «inflando» el molde `item_usuario.xml` |
| `onBindViewHolder` | Rellena la fila de la posición `position` con los datos de su usuario |
| `getItemCount` | Dice cuántas filas hay (`usuarios.size`) |

Código clave de `onBindViewHolder`:

```kotlin
val usuario = usuarios[position]
holder.name.text = usuario.nombre + " " + usuario.apellido
holder.edad.text = usuario.edad.toString()
```

---

## Paso 4 – La pantalla: `activity_main.xml`

Ruta: `app/src/main/res/layout/activity_main.xml`

- `LinearLayout` vertical (id `main`) con:
  - Un `TextView` de título (`@string/txt_User` = «USUARIOS»).
  - El `RecyclerView` con id `rvUsuarios`.
- El RecyclerView tiene `layout_height="0dp"` + `layout_weight="1"`: ocupa todo el espacio que sobra debajo del título, en cualquier pantalla.
- El margen de la pantalla va en `layout_margin` y no en `padding`, porque la MainActivity le pone a `main` el padding de las barras del sistema.

---

## Paso 5 – Los textos: `strings.xml`

Ruta: `app/src/main/res/values/strings.xml`

```xml
<string name="app_name">UD2.4_Ejercicio_AdapterList</string>
<string name="txt_User">USUARIOS</string>
```

Los textos van en `strings.xml` y no escritos en el layout.

---

## Paso 6 – Unir todo en la Activity: `MainActivity.kt`

Ruta: `app/src/main/java/com/example/ud24_ejercicio_adapterlist/MainActivity.kt`

1. Buscar el RecyclerView: `val rvUsuarios = findViewById<RecyclerView>(R.id.rvUsuarios)`.
2. Crear la lista y cargar **al menos 5 usuarios**:
   ```kotlin
   val usuarios = mutableListOf<Usuario>()
   usuarios.add(Usuario("Ana", "García", 25))
   // ... hasta 5 o más
   ```
3. Crear el Adapter con la lista: `val adapter = AdapterUsuario(usuarios)`.
4. Darle al RecyclerView un **LayoutManager** (filas una debajo de otra) y el adapter:
   ```kotlin
   rvUsuarios.layoutManager = LinearLayoutManager(this)
   rvUsuarios.adapter = adapter
   ```

> Sin `layoutManager` el RecyclerView no muestra nada (otra errata del tema: faltaba esa línea).

---

## Paso 7 – Probar

Ejecutar la App (▶). Debe verse «USUARIOS» arriba y 5 filas debajo: nombre y apellido en negrita y la edad debajo. Si hay muchos usuarios, la lista hace scroll.

---

## Cómo funciona (para la defensa)

1. La Activity crea la lista de usuarios y se la pasa al **Adapter**.
2. El RecyclerView le pregunta al Adapter cuántas filas hay (`getItemCount`).
3. Por cada fila que cabe en pantalla, el Adapter crea una vista con el molde (`onCreateViewHolder`) y la rellena con los datos (`onBindViewHolder`).
4. Al hacer scroll, el RecyclerView **reutiliza** las filas que salen de la pantalla en vez de crear otras nuevas: por eso se llama *Recycler* y es más eficiente que el antiguo ListView.

---

## Siguientes ejercicios (sobre este mismo proyecto)

- **Ejercicio 12:** añadir campos (nombre, apellido, edad) y los botones **Nuevo**, **Borrar** (por nombre) y **Modificar** (edad por nombre). Después de cambiar la lista hay que avisar al adapter con `notifyItemInserted`, `notifyItemRemoved` o `notifyItemChanged`. El `AdapterUsuario` no cambia.
- **Ejercicio 13:** en lugar de la edad, mostrar un icono de **mayor de edad** (18 o más) o de **menor**. Se cambia el `TextView` de la edad por un `ImageView` en `item_usuario.xml`, y el Adapter elige el icono en `onBindViewHolder`.
