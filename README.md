# FIME Vóley Pro

App Android para llevar el marcador de voleibol en vivo, consultar estadísticas de partidos y administrar rutinas y jugadores. Usa Kotlin, Jetpack Compose y Room.

## Instalar en Android

Descarga el [APK de FIME Vóley Pro](https://github.com/AlejoReyna/FIMEVoleyApp/releases/download/app-v1.0.0/FIME-Voley-Pro-v1.0.0.apk) en un dispositivo con Android 8.0 o posterior y abre el archivo para instalarlo.

## Compilar desde el código

Abre el proyecto en Android Studio e instala Android SDK 36. Para compilar el APK de depuración y correr las pruebas, ejecuta:

```sh
./gradlew assembleDebug testDebugUnitTest
```

Gradle genera el APK en `app/build/outputs/apk/debug/app-debug.apk`. La app inicia con datos de ejemplo y los guarda localmente en SQLite.
