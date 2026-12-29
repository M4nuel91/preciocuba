# PrecioCuba

Aplicación Android (MVP) para **reportar y consultar precios de productos alimentarios básicos en Cuba**, con **mapa interactivo de OpenStreetMap** y funcionamiento **100 % offline**.

**APK ya compilada y firmada (1.5 MB)**: está en `apk/PrecioCuba-1.0.apk` (descárgala desde GitHub en la rama `vibe/preciocuba-8ec6f9` o desde el PR #1). También puedes compilarla desde el código (ver abajo).

## Stack elegido y justificación

- **Kotlin + Jetpack Compose (Material 3)**: el proyecto compiló de extremo a extremo en un entorno Linux sin Android Studio (JDK 17 + Gradle 8.9 + AGP 8.7.3). Con R8 y encogimiento de recursos la APK release pesa **~1.5 MB**.
- **Mapas: osmdroid + OpenStreetMap**: evita Google Maps por las restricciones de red en Cuba. Las teselas se cachean en el almacenamiento interno de la app.
- **Backend local-first**: SharedPreferences + JSON, sin Room ni dependencias extra. La app es 100 % funcional sin backend; la sincronización por API REST queda opcional y configurable (pendiente).
- **Tipografía display DM Serif Display** para títulos + fuente del sistema para el cuerpo (legible y ligera).
- **Navegación manual por estado** y **gráfico de líneas con Canvas**: menos dependencias, build más rápido y APK más pequeña.
- **Clustering propio del mapa**: agrupación por celdas geográficas según el zoom, sin librerías extra.

## Estructura de carpetas

```
├── app/src/main/java/com/preciocuba/app/
│   ├── MainActivity.kt          # Activity, tema claro/oscuro y configuración de osmdroid
│   ├── data/                    # Modelos, catálogo de Cuba, datos semilla, repositorio offline
│   └── ui/
│       ├── App.kt               # Navegación: 4 pestañas + detalle, ayuda, config, acerca de
│       ├── components/          # Componentes compartidos y gráfico de tendencia
│       ├── screens/             # Mapa, Buscar, Reportar, Perfil, Detalle, Ayuda, Config, Acerca
│       └── theme/               # Paleta verde/ámbar/crema y tipografía
├── app/src/main/res/            # Iconos vectoriales, fuente, temas claro/oscuro
├── build.sh                     # Script de compilación
└── gradle/                      # Wrapper Gradle 8.9
```

## Decisiones de diseño

- Paleta: verde profundo `#1B5E20`, ámbar `#FFB300`, fondo crema `#FAF7F2`; **modo oscuro** con los mismos acentos (Perfil → Configuración → Apariencia).
- Reporte en **3 pasos**, sin registro, sin fotos y sin texto libre (selección provincia → municipio → zona).
- Actualidad de datos: **< 24 h** opacidad completa; **24 h – 3 días** en gris con "puede estar desactualizado"; **> 3 días** se eliminan solas del mapa.
- **GPS opcional** (última ubicación conocida); sin GPS se usa el centro aproximado del municipio.
- **Premium con paywall simulado** y local: alertas de precio, tendencias 30/90 días, seguir ubicaciones, sin anuncios.
- Accesibilidad: toques ≥ 48 dp, contraste alto y soporte para fuentes grandes del sistema.
- Datos semilla: **14 productos** básicos y **15 puntos de precio** de ejemplo en La Habana.

## Compilación de la APK

Requisitos: **JDK 17** y **Android SDK** con platform 35 y build-tools 35.0.0.

```bash
# Opción A: script de compilación
./build.sh

# Opción B: Gradle directo
./gradlew assembleRelease

# Para instalar de inmediato en un teléfono (firma debug):
./gradlew assembleDebug
```

La APK release queda en **`app/build/outputs/apk/release/app-release.apk`**.

Para una APK **release firmada con tu keystore**, define en `~/.gradle/gradle.properties`:

```
PCK_STORE_FILE=/ruta/mi-keystore.jks
PCK_STORE_PASSWORD=tu_password
PCK_KEY_ALIAS=tu_alias
PCK_KEY_PASSWORD=tu_password
```

o firma el APK resultante con `apksigner`. En **Android Studio** puedes abrir la carpeta del proyecto y ejecutar la configuración `app`.

## Cómo obtener la APK ya compilada

1. Abre el **PR #1** o la rama `vibe/preciocuba-8ec6f9` del repositorio en GitHub.
2. Entra al archivo **`apk/PrecioCuba-1.0.apk`** y pulsa el botón **Download** de GitHub.
3. Transfiérelo a tu teléfono y ábrelo para instalar (activa "orígenes desconocidos" si Android lo solicita).

> La APK incluida está firmada con un **keystore de demostración**. Para publicar en Play Store genera tu propio keystore y recompila.

## Lista de verificación

- [x] APK **< 5 MB** (1.5 MB, release minificada y firmada)
- [x] **Offline funcional** (caché local + datos semilla; teselas ya vistas quedan cacheadas)
- [x] **Mapa con clustering** y marcador más barato en verde con precio visible
- [x] **4 pantallas principales**: Mapa, Buscar, Reportar, Perfil
- [x] **Modo oscuro** obligatorio (manual o siguiendo el sistema)
- [x] **Ayuda integrada** (tutorial de 3 pasos + preguntas frecuentes)
- [x] **Datos semilla** poblan la app al primer arranque
- [x] Filtros de distancia (500 m / 1 km / 3 km) y precio máximo
- [x] Tendencia de 7 días con gráfico de líneas; 30/90 días al activar Premium (demo)
- [x] Hápticos al publicar y confirmar precios
- [ ] Pendientes: notificaciones locales programadas para alertas, sincronización REST opcional, skeletons de carga (los datos locales son instantáneos) y glassmorphism en headers.
