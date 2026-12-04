# Exámenes de práctica PMDM (3 horas) · resumen

Documento completo (Docs): https://claude.ai/artifact/P7En7oaezcqyYFXcN4VGHL · creado el 26/11/2026, actualizado el 2/12/2026.
Contexto: el profesor dijo que el examen será casi igual que el reto GymApp, pero pequeño y de 3 horas.

## Actualización 2/12/2026: examen el miércoles 9/12, sin Fragments
- **No entran**: UD1.3 Debuggear, UD1.4 Publicar Apps, UD2.6 Fragments, UD2.7 Unique Activity, UD3.1 Ciclo de vida (lo dijo el profesor) y UD5.1–5.3 Servicios, Notificaciones y Broadcast Receivers (no se trabajaron en clase).
- **Entran**: UD1.1, UD1.2, UD2.1–UD2.5, UD3.2, UD4.2 y UD4.4. Además se practican tres cosas del reto que no están en los temas (⚠️): tema e idioma, AlertDialog y permiso de cámara en tiempo de ejecución.
- La app del examen será con **varias Activities e Intents**. Soluciones adaptadas: **AcademiaApp_Activities.zip** y **VetApp_Activities.zip** (compiladas con kotlinc + stubs: 0 errores).
- Receta sin Fragments:
  - Crear cada pantalla con New › Activity › Empty Views Activity (la registra en el Manifest). La primera lleva MAIN + LAUNCHER.
  - Navegar con `Intent(this, X::class.java)` + `putExtra`; leer con `intent.getLongExtra(...)`.
  - Volver con `finish()`, nunca con un Intent hacia atrás.
  - Recargar una lista al volver: `registerForActivityResult(StartActivityForResult())` + `setResult(Activity.RESULT_OK)` en la otra pantalla (UD3.2). `onResume` sería UD3.1, que no entra.
  - Logo: `startActivity` + `finish()` (sustituye a popUpTo).
  - Gradle sin Navigation, Safe Args ni fragment-ktx.
  - Raíz de cada layout con `android:id="@+id/main"` y `layout_margin` (el `setPadding` de la plantilla borra el padding).
  - Dentro de una corrutina o de un `object`, el Context es `this@NombreActivity`.
- Los tres docs ya están al día (2/12): enunciados con el temario del examen, rúbricas y planes sin Fragments, preguntas nuevas y 2 ejercicios extra; las dos correcciones paso a paso, reescritas con Activities. El código de los docs coincide con los .zip (comprobado línea a línea).

## Correcciones paso a paso (creadas el 26/11, pasadas a Activities el 2/12)
- Corrección del Examen 1 – AcademiaApp: https://claude.ai/artifact/NviRGucxJuYcyTo5BgWTsJ · proyecto completo en AcademiaApp_Activities.zip (paquete es.elorrieta.academiaapp).
- Corrección del Examen 2 – VetApp: https://claude.ai/artifact/MJniapLPLNXrpMT5NB1CM7 · proyecto completo en VetApp_Activities.zip (paquete es.elorrieta.vetapp).
- Los .zip originales con Fragments (AcademiaApp.zip, VetApp.zip) ya no se usan.
- Estilo de las soluciones: findViewById, LinearLayout, lifecycleScope + Dispatchers.IO con launch(Dispatchers.Main), misma configuración de Gradle que GymApp (AGP 9.5.2, legacy-kapt, Room 2.8.5).

## Examen 1 – AcademiaApp (10 puntos)
- Pantallas: Login (ROOM + Recordarme) → Cursos (RecyclerView, % de lecciones completadas, filtro por categoría, vídeo con ACTION_VIEW, mensaje si está vacía) → Lecciones (completar marca las anteriores; desmarcar desmarca las siguientes; nivel del alumno = nivel más alto de los cursos completados).
- Versión con Activities: LoginActivity (arranque + datos iniciales) → CursosActivity → LeccionesActivity (`cursoId` por putExtra; RESULT_OK para que Cursos recalcule el %).
- ROOM: Alumno, Curso, Leccion (clave ajena cursoId), LeccionCompletada.
- Datos iniciales: ana/1234 y jon/1234; 6 cursos de nivel 1 a 3 con 3 lecciones cada uno; «Android avanzado» sin lecciones (prueba del mensaje vacío).
- Rúbrica: Configuración 1 · ROOM estructura 1 · ROOM consultas 0,5 · Login 1 · Recordarme 1 · Cabeceras 0,5 · Cursos lista 1,5 · Cursos filtro 0,5 · Cursos vídeo 0,5 · Lecciones lista 0,5 · Completar/desmarcar 1 · Nivel 0,5 · Idioma 0,5.

## Examen 2 – VetApp (10 puntos)
- Pantallas: Logo (ObjectAnimator) → Mascotas (RecyclerView con foto o silueta, filtro por especie, mensaje si está vacía) → Ficha (mascotaId, 0 = nueva; crear, modificar, eliminar con «¿Está seguro de que desea borrar?»; foto con cámara y permiso en tiempo de ejecución; llamar al dueño con ACTION_DIAL). Mascotas → Ajustes (tema e idioma guardados en SharedPreferences y aplicados al arrancar).
- Versión con Activities: LogoActivity (tema, idioma y datos iniciales antes de super.onCreate; startActivity + finish) → MascotasActivity → FichaActivity (RESULT_OK al guardar o borrar) y AjustesActivity.
- ROOM: Mascota (nombre, especie, edad, dueno, telefono?, observaciones?, foto ByteArray?).
- Rúbrica: Configuración 1 · ROOM 1,5 · Logo 0,5 · Lista 1,5 · Filtro 0,5 · Crear 1 · Modificar 0,5 · Eliminar 0,5 · Permiso 0,5 · Cámara 1 · Llamar 0,5 · Tema 0,5 · Idioma 0,5.

## Ejercicios extra (en el doc de enunciados)
- Extra 1 – UD2.5 Contenedores: botones creados desde Kotlin con `Button(this)`, `LinearLayout.LayoutParams`, `View.generateViewId()`, `addView` / `removeView`, y total recorriendo `childCount` + `getChildAt(i)` con `is Button`.
- Extra 2 – UD2.2 Pantallas: `res/layout-land/activity_login.xml` con los mismos ids (LoginActivity no cambia) y `<supports-screens>` opcional en el Manifest.

## Partes que no están en los temas (⚠️)
AlertDialog, petición del permiso de cámara en tiempo de ejecución, AppCompatDelegate (tema e idioma; UD2.3 solo enseña Locale en Java). popUpTo solo se usaba en la versión con Fragments.
Erratas de los temas: en UD2.3 la carpeta del inglés es values-en (el tema dice values-eng); en UD2.2 el atributo es smallScreens (el tema dice smallSreens).
