# LoginScreen — verificación del diseño

La pantalla «Welcome back» se ajusta a la referencia entregada, con los tokens Atlas y las fuentes Instrument Serif, Inter e IBM Plex Mono ya incluidos y licenciados en el repositorio. No se añaden fuentes, dependencias ni componentes compartidos. La tipografía de `GoogleButton` se adapta únicamente dentro de Login.

![Referencia, Login claro y Login oscuro](comparison.png)

## Escala y alineación

- Referencia original: [309 × 682 px](reference.jpg), pantalla completa. Escala por ancho: `360 / 309 = 1,16504854 dp/px`; altura resultante 794,56 dp, redondeada a 795 para comparar.
- Renders headless de Compose a **360 × 795 dp**, densidad 440 dpi (2,75 px/dp): [claro](light.png) y [oscuro](dark.png), 990 × 2186 px.
- Comparación de marcos completos, sin desplazar ni alinear bloques individualmente. Layoutlib no dibuja las barras del sistema ni proporciona sus insets: el host de diseño reserva explícitamente **24 dp arriba y abajo**, usando `Scaffold` y el mismo consumo de insets que la ruta real. No se simulan reloj ni iconos del sistema.
- Los bordes de la referencia se midieron sobre el JPG; la compresión y el redondeo introducen aproximadamente 1 px de incertidumbre. Los bounds de Compose proceden de `--component-tree`, no de estimaciones visuales. Datos completos: [bounds.json](bounds.json).

| Elemento | Referencia: x / y / derecha / abajo (dp) | Render (dp) | Mayor diferencia por borde |
|---|---|---|---|
| Google | 24,47 / 205,05 / 334,37 / 257,48 | 24 / 204,73 / 336 / 256,73 | 1,63 dp |
| Email | 24,47 / 323,88 / 334,37 / 376,31 | 24 / 325,09 / 336 / 377,09 | 1,63 dp |
| Password | 24,47 / 413,59 / 334,37 / 464,85 | 24 / 414,18 / 336 / 466,18 | 1,63 dp |
| Sign in | 24,47 / 674,56 / 334,37 / 730,49 | 24 / 674,18 / 336 / 730,18 | 1,63 dp |

Los campos miden 52 dp de alto, con radio 12 dp; el botón principal mide 56 dp y tiene radio 16 dp, sin sombra. La separación entre campos, las etiquetas externas, «Forgot?» subrayado, el ojo, el separador monoespaciado y el pie centrado se muestran en la comparación. El título tiene 200 dp de ancho de layout (tinta de la referencia: aproximadamente 198 dp).

Se conserva el logotipo multicolor y el borde del `GoogleButton` existente; la referencia representa una marca monocroma. Es una diferencia visual deliberada para reutilizar el componente sin alterar registro/bienvenida. Los colores proceden de los tokens existentes, no de muestras del JPG comprimido.

## Comportamiento y tamaños reducidos

`LoginScreen.kt` cambia exclusivamente el color del Scaffold y el consumo de su padding de sistema. Se mantienen los callbacks, Google One Tap, ViewModel, sanitización, validación, mensajes, reenvío, estado de contraseña, botones habilitados y acciones IME Next/Done. «Forgot?» mantiene la descripción accesible **Forgot password?**, que utiliza la regresión existente.

El formulario y el pie comparten una columna desplazable, con altura mínima igual al área disponible y `Arrangement.SpaceBetween`: el pie se ancla abajo cuando cabe y pasa a formar parte del scroll cuando no cabe. `imePadding()` sigue activo y los insets del Scaffold se consumen una sola vez. No se fija la altura de los campos al ampliar fuentes; la etiqueta «Forgot?» también crece con la escala.

Previews adicionales: [360 × 480 dp con email inválido y reenvío](compact.png), [320 × 480 dp con escala de fuente 2](large-text.png), y el host de la ruta `LoginScreenPreview` con verificación pendiente. Los árboles de ambas previews compactas exponen la acción vertical `ScrollBy`; el formulario, reenvío y pie quedan ordenados sin superposición. Las imágenes muestran el inicio del scroll. Esto comprueba el layout con espacio reducido; no equivale a una prueba interactiva de un teclado real.

**El pie «New here? Create an account» es texto sin acción.** Login no disponía de callback de registro y el encargo prohíbe cambiar navegación/callbacks. No se ha conectado artificialmente a «Back» ni se ha añadido una ruta. El recorrido existente sigue siendo Bienvenida → Login → Atrás → Bienvenida → Registro. «Forgot?» conserva el callback existente, cuyo cuerpo sigue siendo un TODO.

## Verificación local

- `:app:testDevDebugUnitTest`: **79 tests, 0 fallos, 0 errores, 0 omitidos**.
- `:app:assembleDevDebug`: **BUILD SUCCESSFUL** junto con la suite anterior.
- `python3 scripts/check-compose-previews.py`: **61 composables, 56 hosts, 61 cubiertos, 0 ausentes**.
- `git diff --check`: correcto.
- Render headless: claro, oscuro, compacto, fuente grande y host de ruta, todos generados correctamente sin arrancar emuladores.
- Revisión del diff: sin cambios en navegación, ViewModel, autenticación, registro, bienvenida, Gradle, dependencias, `.github/` o `ci/`.
- `:app:lintDevDebug`: **no pasa** por un error fuera del alcance, `NotificationPermission` en `AndroidManifest.xml`, atribuido a `com.bumptech.glide.request.target.NotificationTarget`. El manifest y las dependencias están sin cambios frente a la base; no se ha silenciado el diagnóstico ni añadido permisos.

El sandbox impide escribir en las cachés globales y el auto-attach de MockK. Para la ejecución local se usaron copias de caché dentro de `build/tool-home`, `JAVA_TOOL_OPTIONS=-Djava.io.tmpdir=…`, compilación Kotlin `in-process` y el **byte-buddy-agent 1.14.6 ya presente en las dependencias**, cargado al arrancar con `-javaagent:…`. La primera ejecución sin ese parámetro falló al inicializar MockK; la repetición completa pasó. No se cambió la configuración Gradle del repositorio ni se excluyeron tests. La CI conserva su comando original y valida el SHA de la PR.

Comando de render (con Android SDK, JDK y cachés escribibles configurados):

```sh
android preview render '?app@devDebug' \
  --fqn com.carlosjimz87.wandertrack.ui.composables.auth.LoginScreenContentKt.LoginScreenContentPreviewLight \
  --fqn com.carlosjimz87.wandertrack.ui.composables.auth.LoginScreenContentKt.LoginScreenContentPreviewDark \
  --fqn com.carlosjimz87.wandertrack.ui.composables.auth.LoginScreenContentKt.LoginScreenContentPreviewCompact \
  --fqn com.carlosjimz87.wandertrack.ui.screens.auth.LoginScreenKt.LoginScreenPreview \
  --component-tree --output build/evidence/render-final \
  -- -Pkotlin.compiler.execution.strategy=in-process
```

La aprobación final se apoya además en `android-regression.yml` / `Unit tests (DevDebug)` y la revisión automática sobre el mismo SHA. Los enlaces y su resultado se registran en la PR y en el cierre de la tarea. No se verifica Google con un proveedor real. La PR queda pendiente de decisión del propietario.

## Corrección E2E (Maestro `auth-validation`)

**Causa.** En la PR, `tapOn: "Email"` pulsaba la etiqueta visible «Email» (TextView no editable) en lugar del campo: con `BasicTextField` el nombre accesible del campo queda en un nodo hijo no clicable, y Maestro elegía la etiqueta. El texto no llegaba al campo y `hideKeyboard` (sin teclado abierto) volvía a Bienvenida. En `main`, el `EditText` clicable exponía «Email» y Maestro lo prefería.

**Corrección.** Las etiquetas visibles «Email» y «Password» se excluyen de la semántica (`clearAndSetSemantics {}`); el campo sigue anunciándose con ese nombre, sin duplicado en TalkBack. `LoginTextField` añade además la semántica de error que `OutlinedTextField` aplicaba por defecto. El aspecto visual no cambia.

**Verificación local** (APK `ciDebug` instalada en el emulador ya en marcha; no se arrancó ni creó ningún AVD): Maestro pulsa ahora el campo, escribe y muestra «Invalid email» en tema claro y oscuro, y ENTER pasa el foco de Email a Password como en `map-login`. El paso `hideKeyboard` no es reproducible en ese emulador (tiene teclado físico y Maestro envía «Atrás»): con el código de `main` falla igual. La validación de ese paso queda en la CI de la PR.
