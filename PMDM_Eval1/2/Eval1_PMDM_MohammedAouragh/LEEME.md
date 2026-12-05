# Modelo de proyecto PMDM (Activities + ROOM)

Proyecto base para los ejemplos de examen y para cada proyecto nuevo.
Solo usa lo que entra en el examen: los 10 temas (UD1.1, UD1.2, UD2.1–UD2.5, UD3.2, UD4.2 y UD4.4)
y cuatro cosas del reto que no están en los temas (⚠️): tema claro/oscuro, AlertDialog,
permiso de cámara en tiempo de ejecución e idioma (este último ya sale en UD2.3).

Paquete: `es.elorrieta.eval1_pmdm_mohammedaouragh` · AGP 9.5.3 · ROOM 2.8.5 con KSP 2.3.14 · minSdk 24.

> **Versión del 5/12/2026**: tabla `t_completados` (clave ajena), datos de vuelta con `setResult`,
> comprobación de la cámara, email, `maxLength` y validaciones de longitud.
> Las tablas han cambiado: si ya tenías la App en el emulador, **desinstálala** antes de ejecutarla.

## 1. Qué tiene

| Parte | Ficheros | Tema | Punto de rúbrica (exámenes de práctica) |
|---|---|---|---|
| Gradle: ROOM con KSP y RecyclerView | `gradle/libs.versions.toml`, `build.gradle.kts` (Project y :app) | UD4.2, UD2.7, UD2.4 | Configuración (1) |
| Manifest: 4 Activities, permisos de cámara e Internet, `supports-screens` | `AndroidManifest.xml` | UD1.2, UD3.2, UD2.2 | Configuración |
| Textos en castellano e inglés | `values/strings.xml`, `values-en/strings.xml` | UD2.3 | Idioma (0,5) |
| ROOM: 3 tablas, DAO, base de datos Singleton y datos de prueba | `bd/` | UD4.2 | ROOM (1,5) |
| Relación entre tablas: `t_completados` con `@ForeignKey` (CASCADE) e `@Index` | `Completado`, `CompletadoDao` | UD4.2 | ROOM (estructura) |
| Login contra ROOM + Recordarme | `LoginActivity`, `activity_login` (+ `layout-land`) | UD4.2, UD4.4, UD2.2 | Login (0,5), Recordarme (0,5) |
| Lista: RecyclerView, filtro, mensaje si está vacía | `ListaActivity`, `ElementoAdapter`, `activity_lista`, `item_elemento` | UD2.4, UD3.2 | Lista (1), Filtro (0,5) |
| Completar / desmarcar por usuario (CheckBox en cada fila) | `ListaActivity`, `ElementoAdapter` | UD4.2, UD2.4 | Completar/desmarcar (1) |
| Ficha: crear, modificar y eliminar | `FichaActivity`, `activity_ficha` | UD4.2, UD3.2 | Crear (1), Modificar (0,5), Eliminar (0,5) |
| Validaciones: vacíos, longitud del nombre, nivel, teléfono de 9 cifras, email con @; `maxLength` | `FichaActivity`, `activity_ficha` | UD2.1, UD1.1 | Crear |
| Devolver datos: `setResult(RESULT_OK, intent)` y `RESULT_CANCELED` | `FichaActivity` → `ListaActivity` | UD3.2 | Lista / CRUD |
| «¿Está seguro de que desea borrar?» | `FichaActivity` | ⚠️ AlertDialog | Eliminar |
| Foto con la cámara + permiso + ¿hay cámara? | `FichaActivity`, Manifest | UD3.2 + ⚠️ permiso | Cámara (1), Permiso (0,5) |
| Llamar (ACTION_DIAL), email (ACTION_SENDTO) y enlace o vídeo (ACTION_VIEW) | `FichaActivity` | UD3.2 | Llamar (0,5), Vídeo (0,5) |
| Tema e idioma guardados | `AjustesActivity`, `LoginActivity` | UD4.4, UD2.3 + ⚠️ tema | Tema (0,5), Idioma (0,5) |

Navegación (UD3.2): Login → Lista (`putExtra` con el nombre y el id del usuario) → Ficha (`putExtra` con el id
del elemento, 0 = nuevo; vuelve con `RESULT_OK` + un mensaje, o con `RESULT_CANCELED`) y Lista → Ajustes.
Volver siempre con `finish()`.

## 2. Prueba rápida: comprobar que todo funciona

1. Si ya tenías la App en el emulador, **desinstálala**. Abre el proyecto, pulsa **Sync Now** y después **Run ▶**.
2. **Login**: entra con `ana` / `1234` (o `jon` / `1234`). Prueba también una contraseña mala y los campos vacíos: salen mensajes.
3. **Recordarme**: márcalo, entra, pulsa Volver y cierra la App. Al abrirla, los campos salen rellenos. Si lo desmarcas, se vacían.
4. **Lista**: salen 5 elementos y «Hola, Ana». Elige *Música* en el filtro: salen 2.
5. **Completado**: con Ana, marca *Yoga* y *Piano*. Pulsa Volver y entra con `jon`: no tiene ninguno marcado. Vuelve con Ana: siguen marcados.
6. **Ficha de Yoga**: se ven *Llamar* (abre el marcador con 600111222), *Enviar email* (abre el correo con yoga@example.com) y *Abrir enlace* (abre YouTube). En *Fútbol* no se ve ninguno de los tres.
7. **Volver sin guardar**: en la lista sale «Sin cambios» (`RESULT_CANCELED`). Al guardar sale «Elemento guardado: …» (el dato que devuelve la Ficha).
8. **Hacer foto**: la primera vez pide el permiso. Di que no (sale un aviso) y luego que sí; haz la foto y pulsa Guardar: la foto sale en la lista. (Si el móvil no tuviera cámara, el botón no saldría.)
9. **Añadir**: prueba a guardar con campos vacíos, un nombre de 1 letra, nivel 0, un teléfono de 5 cifras y un email sin @: cada uno da su mensaje. Fíjate en que el nivel no deja escribir más de 2 cifras ni el teléfono más de 9 (`maxLength`). Luego crea uno bien.
10. **Eliminar**: sale «¿Está seguro de que desea borrar?». *Cancelar* no borra; *Sí* borra, vuelve a la lista y sale «Elemento eliminado: …». Si estaba completado, su fila de `t_completados` también se borra (CASCADE).
11. **Ajustes**: *Oscuro* e *Inglés* cambian todas las pantallas. Cierra la App y ábrela: se mantienen.
12. **Gira el móvil** en el Login: sale la versión horizontal (`layout-land`).

Si compila y pasa todo esto, funcionan ROOM con KSP y claves ajenas, los Intents, la cámara y SharedPreferences.

> Si cambias una tabla (una entidad), **desinstala la App del emulador** antes de volver a ejecutarla.

## 3. Cómo usarlo en un proyecto nuevo

1. Crea el proyecto: *Empty Views Activity*, lenguaje Kotlin, *Build configuration language* Kotlin DSL. Apunta su paquete.
2. **Gradle**: copia las líneas de ROOM, KSP y RecyclerView en `libs.versions.toml`, `build.gradle.kts (Project)` y `build.gradle.kts (:app)`. Pulsa Sync Now.
3. **Ficheros**: copia `bd/`, `adapters/` y las 4 Activities; `res/layout`, `res/layout-land`, `res/drawable/ic_logo.xml` e `ic_sin_foto.xml`, `res/values-en`. En `strings.xml` y `colors.xml` añade lo que falte, pero deja el `app_name` del proyecto nuevo.
4. **Paquete**: *Edit › Find › Replace in Files* (Ctrl+Mayús+R): cambia `es.elorrieta.eval1_pmdm_mohammedaouragh` por el paquete nuevo.
5. **Manifest**: copia los permisos, `uses-feature`, `supports-screens` y las 4 `<activity>` (no el `android:theme`: deja el del proyecto nuevo). Borra `MainActivity` y `activity_main.xml`.
6. **Adapta al enunciado**: renombra `Elemento` con *Refactor › Rename* (Mayús+F6), cambia sus columnas, las consultas del DAO, los campos de la Ficha y `DatosIniciales`. `Completado` sirve para cualquier "X completado por cada usuario" (workouts, ejercicios, lecciones…).
7. En el examen, crea cada pantalla nueva con **New › Activity › Empty Views Activity** (lo piden UD1.2 y UD3.2) y luego pega el código.

## 4. Lo que no está en los temas (⚠️) y erratas

- ⚠️ `AppCompatDelegate.setDefaultNightMode`: tema claro/oscuro (Login y Ajustes).
- ⚠️ `AlertDialog`: confirmar antes de borrar (Ficha).
- ⚠️ `ActivityResultContracts.RequestPermission`: pedir el permiso de cámara en tiempo de ejecución (Ficha).
- Pequeños añadidos: `exportSchema = false` (quita un aviso de ROOM) y el plugin KSP en el Gradle del proyecto con `apply false` (como Safe Args en UD2.7).
- Erratas corregidas: carpeta `values-en` (no `values-eng`), `smallScreens` (no `smallSreens`), y en AGP 9 se usa KSP en lugar de `kotlin-kapt`.
- Ojo con UD4.4: dice «Nunca guardes contraseñas». Recordarme guarda la contraseña porque lo pedía el reto GymApp; si el enunciado solo pide recordar el usuario, guarda solo el login.

## 5. Para la defensa oral

- **Gradle**: las versiones están en `libs.versions.toml` y se usan con `libs.…`. ROOM necesita `room-runtime`, `room-ktx` y `room-compiler`; este último lo ejecuta KSP al compilar. Después de tocar Gradle hay que pulsar Sync Now.
- **ROOM**: cada `@Entity` es una tabla, cada `@Dao` tiene las consultas (`@Query`, `@Insert`, `@Update`, `@Delete`) y `@Database` las une. La base de datos es un Singleton: `AppDatabase(this)` siempre devuelve la misma instancia. Se usa dentro de `lifecycleScope.launch(Dispatchers.IO)` y se vuelve a `Dispatchers.Main` para tocar la pantalla.
- **Relación (claves ajenas)**: `t_completados` guarda pares (usuario, elemento). Cada columna es una `@ForeignKey` hacia el `id` de otra tabla, con `onDelete = CASCADE`: si se borra el elemento, sus filas se borran solas. Las `@Index` hacen rápidas las búsquedas por esas columnas. Marcar = `insert`; desmarcar = buscar la fila y `delete`.
- **Intents**: explícitos para cambiar de pantalla (`putExtra` / `getLongExtra` / `getStringExtra`) y para recibir una respuesta (`registerForActivityResult`): la Ficha devuelve un dato con `setResult(RESULT_OK, intent)` y la lista lo lee con `resultado.data?.getStringExtra(...)`; si se vuelve sin guardar, llega `RESULT_CANCELED`. Implícitos para que otra App haga algo: llamar (ACTION_DIAL), email (ACTION_SENDTO con `mailto:`), enlace o vídeo (ACTION_VIEW) y foto (ACTION_IMAGE_CAPTURE). Un mapa sería ACTION_VIEW con `geo:latitud,longitud`.
- **Cámara**: el permiso va en el Manifest y además se pide al usuario; si lo niega, la App avisa y sigue funcionando. Como la cámara es `required="false"`, antes comprobamos con `hasSystemFeature(FEATURE_CAMERA_ANY)` si el móvil tiene cámara. La foto llega como Bitmap, se pasa a bytes y se guarda en ROOM.
- **CRUD**: la Ficha recibe el id (0 = nuevo). Guardar valida los campos (vacíos, longitudes, número, teléfono, email) y hace `insert` o `update`; Eliminar pide confirmación y hace `delete`. Al terminar devuelve `RESULT_OK` con el mensaje y la lista se recarga.
