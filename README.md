# Emergent Tetris 3D (Android)

Juego Tetris clásico 10x20 con estética 3D ligera, desarrollado en Kotlin + Jetpack Compose y preparado para publicación en Google Play Store (Android 9+).

## Funcionalidades

- Tablero clásico 10x20.
- Tetrominós I, O, T, S, Z, J, L.
- Controles táctiles:
  - Deslizar izquierda/derecha: mover.
  - Tap: rotar.
  - Deslizar hacia abajo: caída rápida.
- Sistema Hold con booster por anuncio simulado.
- Niveles con incremento de dificultad cada 30 líneas.
- Confeti al subir de nivel.
- Feedback háptico para acciones clave.
- Sistema de anuncios simulados:
  - Continuar partida (máx. 3 usos por sesión).
  - Duplicar score en game over.
  - Activar hold booster por recompensa.
- Banner inferior persistente (placeholder no invasivo).
- Persistencia local de mejor puntuación y ajustes de audio.
- Política de privacidad editable dentro del menú.

## Arquitectura

- `core/`: lógica del juego, motor, ViewModel y estado.
- `ui/`: pantallas y renderizado visual del tablero con acabado 3D.
- `ads/`: interfaz simulada para rewarded ads/banner (lista para reemplazo por AdMob).
- `data/`: persistencia local con DataStore.
- `audio/`: feedback háptico y hooks para audio.

## Integración futura de Ads reales

El archivo `ads/SimulatedAdsManager.kt` abstrae el flujo de anuncios. Para integrar AdMob:

1. Reemplazar `showRewardedAd` por llamada real al SDK.
2. Sustituir `BannerPlaceholder()` por un contenedor `AdView`.
3. Mantener la misma API pública para no romper la UI ni la lógica de recompensas.

## Compilar

```bash
./gradlew assembleDebug
```

Para generar bundle Play Store:

```bash
./gradlew bundleRelease
```
