# Sign-up follow-ups

The SignUpScreen redesign PR only changed the design. These behaviour changes come
from the design and are still pending.

PRs de seguimiento (una por punto, fuera de esta PR):

- [ ] Eliminar de verdad «Confirm password»: parámetro, estado, validación en `SignUpScreen`, string `confirm_password`, `passwords_do_not_match` si queda sin uso, y tests.
  - Hoy `SignUpScreen` copia la contraseña en `confirmPassword` al teclear para que la comprobación de coincidencia de `SignUpScreenContent` siempre pase, y `onConfirmPasswordChange` no se usa.
- [ ] Conectar «Continue with Google» al mismo flujo que `LoginScreen` (callback, ViewModel, errores, tests).
  - El botón se muestra con `GoogleButton` y el callback `onGoogleSignInClick` de `SignUpScreenContent` (por defecto `{}`); `SignUpScreen` no lo pasa, así que el botón aún no hace nada.
- [ ] Alinear la regla de contraseña con el indicador: 8+ caracteres y un número, en `SignUpScreenContent`, mensajes de error, `password_minimum_hint` y tests; revisar Maestro y reglas de Firebase Auth.
  - El indicador lo calcula `signUpPasswordRequirements()`; el formulario sigue aceptando 6+ caracteres. `password_minimum_hint` ya no se muestra en esta pantalla.
- [ ] Rediseño de `LoginScreen` (tarea aparte).
- [ ] Extraer a `core/designsystem` los componentes compartidos entre pantallas de auth (campos, botón principal, divisor) si se repiten.
  - Candidatos de `SignUpScreenContent`: `AtlasTextField` (52 dp), etiqueta de campo, divisor «OR WITH EMAIL» y botón principal. `GoogleButton` mantiene radio 16 dp, el logo de Google y su tipografía `bodyLarge` (la pantalla la sobrescribe localmente con Inter); el diseño pide radio ~12 dp y, a escala de fuente 2x y 320 dp, el texto se recorta.

Strings que quedan sin uso en la UI tras el rediseño (borrarlos con el punto correspondiente):
`confirm_password`, `password_minimum_hint` y `already_have_account` (sustituido por
`already_have_account_prompt` + `sign_in_link`).
