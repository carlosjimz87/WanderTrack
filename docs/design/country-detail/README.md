# Detalle del país seleccionado

La hoja de `MapScreen` usa los tokens Atlas y las fuentes Instrument Serif e Inter ya incluidas. Se conservan Google Maps, el mapa offline, geometrías, rellenos, catálogo, cuentas, persistencia y callbacks de visitas. No se modifica Gradle, dependencias, workflows ni política de CI.

## Estados y evidencia visual

| Estado determinista | Captura |
|---|---|
| Contraído, país no visitado, seis ciudades | [Argelia](collapsed-not-visited.png) |
| Expandido, diez ciudades, dos visitadas y ocho pendientes | [Claro](expanded-light.png) · [Oscuro](expanded-dark.png) |
| Solo ciudades visitadas | [Visited 2](filter-visited.png) |
| Solo ciudades pendientes; los dos marcadores siguen visibles | [Not yet 8](filter-not-yet.png) |
| Contraído, país visitado, tema oscuro | [Contraído oscuro](collapsed-visited-dark.png) |
| País sin ciudades | [Vacío](empty.png) |
| 320 × 480 dp, escala de fuente 2 | [Texto grande](large-text.png) |

Las previews son renders reales de Compose a **360 × 800 dp**, densidad **440 dpi**, sin cuentas, red ni emulador. El host reserva 24 dp arriba y abajo porque Layoutlib no aporta insets de sistema. Se utiliza el mismo `MapScreenContent` que la ruta real, con datos exclusivamente locales en `CountryDetailPreviews.kt`. La geometría simplificada ya existente en `PreviewData` no pretende reproducir las fronteras de las referencias. Los rellenos de selección se conservan: el atlas offline tiene una superposición gris y Google Maps mantiene su relleno transparente sobre el color visitado.

La lista completa está en un contenedor desplazable; en pantallas bajas o con texto grande los controles y filas que no caben se alcanzan desplazando. Los filtros se distribuyen en varias líneas si es necesario. Los nombres próximos en el mapa pueden superponerse al ampliar mucho el texto; las filas conservan los nombres completos y su selección accesible.

## Medidas

Referencia recibida: dos paneles de aproximadamente 306 × 680 px. Escala de comparación por ancho: `360 / 306 = 1,176 dp/px`. Las medidas de la referencia son aproximadas; no se exige reproducir datos ni contornos. [measurements.json](measurements.json) conserva las dimensiones de los componentes extraídas del árbol de Layoutlib en cada estado.

| Elemento | Implementación | Relación con la referencia |
|---|---|---|
| Hoja | Ancho 360 dp; radio superior 28 dp; fondo `surfaceRaised`; sin tinte tonal de Material | Papel continuo entre asa y contenido; desaparece la franja lila anterior |
| Contorno de hoja | 1 dp; `textPrimary` al 10 %; sombra 8 dp | Borde discreto y sombra suave en ambos temas |
| Asa | 36 × 4 dp; `textTertiary` al 35 % | Aproximadamente 35 × 4 dp en referencia |
| Espaciado lateral | 20 dp; filas con 16 dp interiores adicionales | Aproximadamente 20 dp para acciones, 32 dp para texto de filas |
| Título / resumen | Instrument Serif 34/38 sp; Inter 14/18 sp | Jerarquía serif sobre resumen secundario |
| Acciones | 52 dp de altura mínima; radio 16 dp; hueco 8 dp; Inter semibold 14/20 sp; iconos 16 dp | Aproximadamente 52 dp de altura y 16 dp de radio |
| Dropdown | Altura mínima 48 dp; radio 14 dp | Aproximadamente 48 dp en estado contraído |
| Filtros | Pastilla de 32 dp, área táctil Material de 48 dp; hueco 8 dp; Inter semibold 13/18 sp | `All`, `Visited`, `Not yet`, con recuentos reales |
| Filas | 56 dp de altura mínima; Inter 16/22 sp; círculo 24 dp; check 16 dp | Aproximadamente 56 dp de alto y círculo 24 dp |
| Separadores | 1 dp; `textPrimary` al 8 % | Líneas sutiles entre filas |
| Fronteras | Blanco; 0,75 dp en atlas y polígonos visitados, 1 dp en selección Google; estilo base blanco en ambos temas | Solo cambia el trazo, no los rellenos ni los datos |
| Marcador | Punto de 6 dp con aro blanco de 1,5 dp; etiqueta de 11 sp | Punto y nombre de la ciudad visitada, por encima de los polígonos |

## Decisiones de comportamiento y límites de alcance

- **`Been here`** mantiene el check y texto en ambos estados: naranja cuando está seleccionado y contorno cuando no. Su estado seleccionado es accesible y sigue llamando a `toggleCountryVisited` con el código original. Las filas siguen llamando a `toggleCityVisited` con el código y nombre originales.
- **`Want to go`** está deshabilitado y muestra bookmark y contorno. No se crea wishlist ni se conecta un callback. La referencia de Argelia muestra una wishlist activa; no se simula ese dato ni el texto “On your list”. El resumen muestra las visitas realmente disponibles.
- La referencia incluye una **X**, pero no existe callback de cierre de selección y el encargo conserva navegación y callbacks. Se usa una **flecha para contraer la lista** en la hoja expandida, con la descripción “Hide cities”; no se inventa una acción de cierre de país. El desplegable vuelve a abrirla. Esta es una diferencia visual deliberada.
- El filtro y expansión se conservan al actualizar visitas y se reinician al seleccionar otro país. Los recuentos y marcadores proceden siempre de todas las ciudades del país; un filtro no borra marcadores.
- `MapScreenUiState` proyecta los conjuntos de visitas ya existentes sobre la selección. Evita que las banderas antiguas del catálogo reaparezcan tras desmarcar un país y volver a seleccionarlo, y mantiene el control del país sincronizado cuando una ciudad lo marca automáticamente. No cambia el ViewModel, los casos de uso ni la persistencia.
- Las coordenadas existentes pasan al modelo de presentación. Solo se dibujan ciudades visitadas con coordenadas válidas. Google Maps y el atlas usan el mismo dibujo de punto y etiqueta. No se inventan coordenadas para datos incompletos.
- La altura de la hoja reserva el espacio visible del mapa y el encuadre se adapta al desplegable. Al expandir se ocultan el resumen superior, perfil y zoom, como en la referencia; al contraer vuelven a estar disponibles. No se cambia ninguna ruta.

## Verificación

- `:app:testDevDebugUnitTest`: **86 tests, 0 fallos, 0 errores, 0 omitidos**. Incluye partición de filtros, recuentos, coordenadas inválidas, aparición/desaparición de marcadores y regresión de los callbacks con reselección. Se verifica también el país visitado sin ciudades visitadas.
- `:app:assembleDevDebug` y `:app:assembleDevScreenshots`: **BUILD SUCCESSFUL**.
- `python3 scripts/check-compose-previews.py`: **64 composables, 64 hosts, 64 cubiertos, 0 ausentes**.
- `git diff --check`: correcto.
- `:app:lintDevDebug`: falla por el error preexistente `NotificationPermission` en `AndroidManifest.xml`, atribuido a `com.bumptech.glide.request.target.NotificationTarget`. Manifest y dependencias sin cambios; no se suprime el diagnóstico ni se añaden permisos.
- Maestro en el **emulador que ya estaba encendido**, Pixel 10 Pro, 1280 × 2856 px a 480 dpi. No se arranca, crea ni borra ningún AVD. APK `devScreenshots`, repositorio en memoria y geometría offline, sin Firebase ni cuentas reales. [Visitas/filtros/expansión](city-visit.xml) y [marcar/desmarcar país](mark-visited.xml): pasan. La suite completa de screenshots pasa en ambos temas: **5/5 flujos en claro** ([JUnit](maestro-light.xml)) y **5/5 en oscuro** ([JUnit](maestro-dark.xml)) y [ciudad marcada en oscuro](live-city-visited-dark.png).
- Evidencia del recorrido: [ciudad marcada y marcador Kyiv](live-city-visited.png), [filtro Not yet](live-filter-not-yet.png), [filtro Visited](live-filter-visited.png), [lista contraída después de desmarcar](live-collapsed.png). Las capturas son de la app, sin reconstrucción ni retoques.

La compilación local usa copias de las cachés dentro de `build/tool-home` por los permisos del sandbox, Kotlin `in-process`, dos workers y `-Dorg.gradle.jvmargs=-Xmx4g` (el primer ensamblado con 2 GB agotó el heap en D8). MockK usa el agente Byte Buddy 1.14.6 ya presente en las dependencias, cargado al arrancar porque el sandbox impide auto-attach. Para renderizar se omite ese agente, que interfería con el comando auxiliar `runfiles` del CLI. La firma de depuración local se copia del keystore existente para instalar sobre el emulador sin desinstalar la app. Ninguno de estos ajustes modifica Gradle ni la configuración de CI.

Comando de render reproducible, con SDK/JDK y cachés escribibles configurados:

```sh
android --no-metrics preview render '?app@devDebug' \
  --fqn com.carlosjimz87.wandertrack.ui.preview.CountryDetailPreviewsKt.CountryCollapsedPreview \
  --fqn com.carlosjimz87.wandertrack.ui.preview.CountryDetailPreviewsKt.CountryExpandedLightPreview \
  --fqn com.carlosjimz87.wandertrack.ui.preview.CountryDetailPreviewsKt.CountryExpandedDarkPreview \
  --fqn com.carlosjimz87.wandertrack.ui.preview.CountryDetailPreviewsKt.CountryVisitedFilterPreview \
  --fqn com.carlosjimz87.wandertrack.ui.preview.CountryDetailPreviewsKt.CountryNotYetFilterPreview \
  --component-tree --output build/evidence/previews \
  -- -Pkotlin.compiler.execution.strategy=in-process
```

La autoridad para el SHA publicado es `android-regression.yml`, job requerido `Unit tests (DevDebug)`, más la revisión automática configurada. La CI ejecuta además la suite Maestro en claro y oscuro. Los resultados remotos y la decisión pendiente se registran en la PR y en el checkpoint de la tarea.
