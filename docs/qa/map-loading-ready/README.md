# Apertura de mapa: datos, cámara y renderizado

El loading permanece opaco mientras carga el catálogo, Google Maps dibuja el primer frame, se aplica el encuadre inicial y se termina de renderizar ese viewport. El canvas permanece montado debajo del overlay. La hoja de carga se retira junto con él y los gestos no alcanzan el mapa cubierto.

## Decisiones

- **Señal de éxito:** `GoogleMap.OnMapLoadedCallback`, no un delay ni `camera idle` por sí solo. Es una callback de un solo uso: tras el primer render se mueve la cámara, se espera a que Compose vea la posición final en reposo y se registra otra callback para el viewport encuadrado. Si no hace falta mover la cámara, basta la primera. Si el mapa ya está renderizado, el SDK la invoca de inmediato. [Contrato del SDK](https://developers.google.com/android/reference/com/google/android/gms/maps/GoogleMap#setOnMapLoadedCallback(com.google.android.gms.maps.GoogleMap.OnMapLoadedCallback)).
- **Propiedad del listener:** `MapEffect` es dueño de esa callback durante la apertura y no reemplaza los listeners de cámara de Maps Compose. Cada espera limpia su listener al completarse o cancelarse. Salir de la pantalla o cambiar el encuadre cancela el trabajo anterior. Tras el éxito, un latch impide que cambios de visitas o filtros vuelvan a encuadrar.
- **Bounds iniciales:** se obtienen del snapshot de geometrías y visitas ya cargado, no del flujo asíncrono `visitedUnionBounds`. Un país sin geometría es un caso válido sin movimiento. La selección inicial tiene prioridad y una cámara guardada se conserva.
- **Sin segunda animación:** el encuadre de una selección inicial se registra como aplicado, así que el efecto de selección no la anima otra vez al retirar el overlay. Las selecciones, expansiones y gestos posteriores siguen igual.
- **Sin bloqueo indefinido:** el SDK documenta que la callback no llega si los tiles no cargan (sin conectividad). A los 15 s la apertura termina en modo degradado: la cámara se encuadra igualmente (como máximo 3 s más) y se revela el mapa, igual que antes de esta PR, cuando el mapa se mostraba sin tiles. Se descartó un estado de error con «Reintentar» porque, sin red, entraría en un bucle sin salida y sería un estado nuevo que el producto no ha pedido.
- Sin dependencias nuevas, cambios de datos, persistencia, backend, credenciales ni políticas de CI. Las variantes offline y Preview mantienen su recorrido local.

## Evidencia

| Criterio | Prueba |
|---|---|
| El loading sigue durante datos, primer render, encuadre y render final | JVM `InitialMapViewportTest` (orden de señales: no termina tras mover la cámara ni con la cámara en movimiento). Instrumentado `visitedBoundsAreFinalWhenLoadingDisappearsAndGesturesRemainAvailable`: loading visible al abrir y `map-ready` ausente hasta el final. [01](screenshots/01-data-loading.png) |
| Al retirarse, el mapa está dibujado en su viewport final, sin relocation posterior | Mismo test, SDK real: la cámara ya está sobre Japón al desaparecer el loading y sigue idéntica 1,5 s después. [02](screenshots/02-japan-ready.png), [03](screenshots/03-japan-still-ready.png). Selección inicial: `initialSelectedCountryHasNoSecondAnimationAfterReveal`, [06](screenshots/06-selected-ready.png) |
| Sin relocation, termina con el primer render válido | `emptyAtlasUsesRenderedDefaultViewportWithoutRelocation` (estable tras revelar), [05](screenshots/05-empty-ready.png); `visitedCountryWithoutGeometryDoesNotWaitForBoundsForever`; `restoredCameraSurvivesOpeningWithVisitedCountries`; JVM `no relocation needs only the initial valid viewport render` |
| No bloquea y no altera gestos ni navegación posteriores | JVM: timeouts antes y después de encuadrar, encuadre de respaldo que no se asienta o falla, cancelación y callbacks atrasadas. Instrumentado: gesto de arrastre, cambio de visitas sin mover la cámara y selección posterior, [04](screenshots/04-selection-after-gesture.png); `MapOpeningCoverTest`: el cover bloquea taps y arrastres |

Resultados locales:

- Unit tests (`testDevDebugUnitTest`): **117 tests, 0 fallos** ([JUnit](unit-tests.xml)).
- Instrumentados con el SDK real (emulador API 37 ya encendido): **OK (6 tests)** ([salida](instrumentation.txt)).
- `assembleDevDebug`, `assembleDevScreenshots` y `assembleDevDebugAndroidTest`: correctos.

## Reproducir los tests instrumentados

`MapOpeningTest` usa el **SDK real**, datos en memoria y `MapScreenContent` de producción, sin autenticación ni backend. Necesita la clave local de Maps.

La instrumentación general del repositorio tiene scaffolding que no compila (`fakes/` usa MockK no declarado para androidTest y `di/` llama a constructores antiguos), y Espresso 3.6.1 usa `InputManager.getInstance`, que ya no existe en API 37. Para ejecutar solo esta verificación se usa un init script local, sin cambiar dependencias, CI ni el APK de producción:

```groovy
// build/map-opening.init.gradle
gradle.projectsEvaluated {
    def app = gradle.rootProject.project(':app')
    app.tasks.named('compileDevDebugAndroidTestKotlin').configure {
        exclude '**/fakes/**', '**/di/**'
    }
    app.configurations.matching { it.name.toLowerCase().contains('androidtest') }.configureEach {
        resolutionStrategy.eachDependency { dependency ->
            if (dependency.requested.group == 'androidx.test.espresso') dependency.useVersion '3.7.0'
        }
    }
}
```

```sh
./gradlew :app:assembleDevDebug :app:assembleDevDebugAndroidTest --init-script build/map-opening.init.gradle
adb install -r app/build/outputs/apk/dev/debug/app-dev-debug.apk
adb install -r app/build/outputs/apk/androidTest/dev/debug/app-dev-debug-androidTest.apk
adb shell am instrument -w -e package com.carlosjimz87.wandertrack.ui.screens.map \
  com.carlosjimz87.wandertrack.test/androidx.test.runner.AndroidJUnitRunner
```

Las capturas se guardan en `files/map-opening-evidence/` de la app (`adb exec-out run-as com.carlosjimz87.wandertrack cat …`).
