# Profile — rediseño visual y verificación

![Referencia, antes, después y oscuro](comparison.png)

El cambio reproduce la composición de la referencia: fondo cálido, back aislado, avatar de 80 dp,
nombre Instrument Serif, edición outline, resumen de países, dos tarjetas pequeñas y Stamps en cuatro
columnas a 360 dp. La pantalla tiene un único scroll. No se modifican navegación, callbacks,
ViewModels, repositorios, autenticación, cálculo de logros, MapScreen, Gradle ni workflows.

## Comparación y medidas

- Referencia: [JPG original de 357 × 800 px](reference.jpg), aproximación **1 px = 1 dp**. No hay frame Figma.
- Antes: implementación de `9ac2242a22fc1490222034f9edd02ca179bad072`, renderizada con el mismo fixture
  antes de sustituir los composables. [Captura anterior](before.png).
- Después: [claro](light.png) y [oscuro](dark.png), **360 × 800 dp**. Layoutlib genera a 440 dpi
  (990 × 2200 px); las imágenes de esta carpeta se reducen a 1 px/dp con Lanczos. No se desplazan bloques
  para hacerlos coincidir. La referencia conserva sus 357 px, sin estirarla.
- Los hosts reservan 24 dp arriba y abajo porque layoutlib no dibuja barras del sistema ni entrega sus
  insets. La pantalla real sigue consumiendo `WindowInsets.systemBars`; el back tiene un target de 48 dp.
  El reloj, iconos y gesto de navegación de la referencia no se simulan.
- Los bounds proceden del árbol de componentes (`--component-tree`): [bounds.json](bounds.json).
  La tinta de nombre/Stamps se mide por umbral de luminancia dentro de sus recortes:
  [text-ink-bounds.json](text-ink-bounds.json). La compresión JPG introduce incertidumbre de 1–2 px.

| Elemento | Referencia aproximada: x, y, ancho, alto (px ≈ dp) | Render: x, y, ancho, alto (dp) |
| --- | --- | --- |
| Avatar, contorno exterior | 20, 100, 78, 79 | 20, 100, 80, 80 |
| Nombre, tinta | 24, 193, 142, 26 | 21, 193, 142, 27 |
| Edit profile, superficie visible | 23, 240, 119, 36 | 22, 241, 118, 36 |
| Tarjeta países | 16, 300, 326, 154 | 16, 300, 328, 155 |
| Barra de progreso | 37, 404, 285, 6 | 36, 404, 288, 6 |
| Tarjeta ciudades | 16, 466, 158, 96 | 16, 467, 158, 96 |
| Tarjeta continentes | 185, 466, 157, 111 | 186, 467, 158, 113 |
| Stamps, tinta | 24, 615, 74, 29 | 21, 616, 79, 30 |
| Primer sello, contorno exterior | 20, 662, 68, 68 | 20, 667, 68, 68 |

Radios de tarjetas: 20 dp. Fuentes: nombre 36 sp, países 76 sp, estadísticas pequeñas 48 sp,
Stamps 32 sp, labels 11–18 sp. Los números usan cajas de línea en **sp**, centradas sin clipping,
para compensar el espacio ascendente/descendente de Instrument Serif; los nombres y labels conservan
su altura natural y todas sus líneas. No se afirma igualdad pixel-perfect: quedan pequeñas diferencias
de espaciado, los tokens Atlas originales, el avatar neutro y los SVG provisionales.

## Datos reales y decisiones dentro del alcance

El fixture vive únicamente en `ProfileDesignPreviews.kt`: Lawtonbros, 13 países, 17 ciudades,
2 continentes, 5% mundial y 7 achievements obtenidos (primer país, 5/10 países, primera ciudad,
10 ciudades, primer continente y 5% mundial). Los previews de estados añaden **solo en QA** un octavo
achievement desconocido con descripción larga, para verificar el fallback. Producción utiliza
`ProfileScreenUiState` y todos sus callbacks originales.

El modelo actual **no tiene total de países ni nombres de continentes**. No se deduce un total desde
un porcentaje entero redondeado ni se inventan países/continentes. Se conserva la composición de los
textos laterales con «5% of the world / 95% to go» y la metadata «explored». Mostrar «237 to go» o
«Europe · Africa» requeriría ampliar el contrato de datos, expresamente fuera de este cambio.

Edit profile conserva el callback existente, cuyo cuerpo en `ProfileScreen` sigue siendo un TODO.
Logout, diálogo de borrado y back conservan su conexión anterior.

## Reutilización y assets

Se reutilizan `ProfileAvatar`, `StatItem`, `ProfileButtons`, Material Surface/OutlinedButton y los
roles `LocalAtlasColors` de `core/designsystem`. Profile usa los mismos archivos Instrument Serif,
Inter e IBM Plex Mono que MapScreen; los tamaños se definen en `ProfileTypography` para no alterar el
mapa ni la tipografía global. No se extrae un componente artificial: el avatar del mapa es un botón
con icono, mientras que Profile muestra una foto o placeholder sin acción.

- [30 fuentes SVG independientes](../../../app/src/main/stamps): 29 logros existentes y fallback genérico.
- [VectorDrawables correspondientes](../../../app/src/main/res/drawable): `stamp_*.xml`.
- [Contrato y sustitución desde Figma](../../../app/src/main/stamps/README.md).
- `ProfileStamps.kt` es un catálogo **visual**, sin umbrales ni reglas de logro. Earned viene de la lista
  existente; los no obtenidos aparecen pendientes. Se ordenan primero los obtenidos y se conserva la
  descripción original al pulsarlos.
- El contrato actual carece de ID estable y reutiliza emoji: el adaptador identifica los conocidos por
  descripción exacta. Los desconocidos siguen visibles con SVG genérico y texto original. Si cambia
  la identidad del dominio, deberá migrarse este adaptador; nunca se ocultan logros nuevos.
- Las imágenes son decorativas. Texto, acción y `stateDescription` («Earned» / «Not yet earned») están
  en Compose, fuera del SVG. Los estados no dependen únicamente del color para accesibilidad.

## Tamaños, scroll y accesibilidad

| Caso | Evidencia inspeccionada |
| --- | --- |
| 320 dp, tres columnas | [compact.png](compact.png) |
| 360 dp claro/oscuro, cuatro columnas | [light.png](light.png), [dark.png](dark.png) |
| 411 dp, cuatro columnas | [wide.png](wide.png) |
| 320 dp, fuente 2×, nombre largo | [large-text.png](large-text.png) |
| Obtenidos, pendientes y logro desconocido | [stamps.png](stamps.png) |
| Fuente 2×, dos columnas, descripción larga completa | [stamps-large-text.png](stamps-large-text.png) |
| Sin logros: contador cero y catálogo pendiente | [empty.png](empty.png) |
| Scroll al final, acciones de cuenta | [actions.png](actions.png) |
| Scroll al final, 320 dp oscuro y fuente 2× | [actions-dark-large-text.png](actions-dark-large-text.png) |

Con fuente mayor de 1,3×, países/label y las tarjetas pequeñas se apilan para evitar partir palabras
entre columnas estrechas. Las filas de sellos crecen con sus labels; no hay ellipsis ni grid de altura
fija. Todos los árboles exponen `ScrollBy` y no presentan overflow horizontal de bounds de texto.
En el preview oscuro 2×, «Delete account» ocupa dos líneas completas y acaba en y=744 dp, antes del
inset inferior. Estos renders comprueban layout y semántica, no equivalen a interacción real con TalkBack.
No se arrancó, creó ni borró ningún emulador/AVD local.

## Reproducir

Configurar SDK/JDK 17 y cachés escribibles; generar la configuración sintética existente si no hay
configuración local (`bash .github/scripts/create-ci-android-config.sh`, archivos ignorados).

```sh
python3 scripts/check-compose-previews.py
python3 app/src/main/stamps/sync_vectors.py --check
./gradlew :app:testDevDebugUnitTest :app:assembleDevDebug --no-daemon
android --no-metrics preview render '?app@devDebug' \
  --fqn com.carlosjimz87.wandertrack.ui.composables.profile.ProfileDesignPreviewsKt.ProfileDesignPreview \
  --fqn com.carlosjimz87.wandertrack.ui.composables.profile.ProfileDesignPreviewsKt.ProfileLargeTextPreview \
  --fqn com.carlosjimz87.wandertrack.ui.composables.profile.ProfileDesignPreviewsKt.ProfileScrolledPreview \
  --fqn com.carlosjimz87.wandertrack.ui.composables.profile.ProfileDesignPreviewsKt.ProfileEmptyDesignPreview \
  --fqn com.carlosjimz87.wandertrack.ui.composables.profile.ProfileDesignPreviewsKt.ProfileStampStatesPreview \
  --component-tree --output build/evidence/profile/after \
  -- -Pkotlin.compiler.execution.strategy=in-process
python3 docs/design/profile-screen/collect_evidence.py build/evidence/profile
```

La última orden conserva `before.png` si no existe el render histórico en `build/evidence/profile/before`.
Pillow se usa solo para preparar la evidencia; no se añade ninguna dependencia Android.

En este sandbox, cachés de Android/Gradle y temporales se ubicaron en `.openclaw/` dentro del worktree.
Se usó JDK 17 (el JDK por defecto era 25, incompatible con Gradle 8.11.1), Kotlin `in-process` y el agente
Byte Buddy **1.14.6 ya presente en las dependencias** mediante `JAVA_TOOL_OPTIONS=-javaagent:…`, para
que MockK no necesite auto-attach. No cambia la configuración de build del repositorio ni se omiten tests.

## Verificación y límites

- **121 tests, cero fallos, errores u omitidos**, incluido el nuevo `ProfileStampsTest`: catálogo completo,
  recursos independientes, estado vacío, emoji ambiguos y logros desconocidos.
- `assembleDevDebug`: **BUILD SUCCESSFUL**. [Resumen local](verification.txt).
- Previews: **71 composables, 77 hosts, 71 cubiertos, cero ausentes**; diez renders finales más el anterior.
- SVG: **30 fuentes válidas y sincronizadas** con los recursos de render.
- `git diff --check`: correcto. Revisión de alcance: sin cambios en rutas de política ni capas funcionales.
- `.maestro/screenshots/profile.yaml` conserva el recorrido y número de aserciones; «Stats» se sustituye
  por «countries» y «Achievements» por «Stamps», de acuerdo con los títulos del nuevo diseño.
- Lint **no pasa por dos errores preexistentes**: `NotificationPermission` en `AndroidManifest.xml`
  (Glide NotificationTarget) y `ContextCastToActivity` en `navigation/ScreenshotNavigation.kt:30`.
  Ambos archivos y las dependencias son idénticos a la base; no se silencian diagnósticos ni se añaden permisos.
- No existe `ci/kit` en este repositorio. Adoptarlo sería una tarea de política aparte; aquí se conserva
  el contrato aprobado `android-regression.yml`, job **Unit tests (DevDebug)** y artefacto **unit-test-reports**.
  El resultado del workflow, Maestro y revisión automática sobre el SHA publicado se enlaza en la PR.
