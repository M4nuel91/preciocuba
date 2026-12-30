# PrecioCuba

Aplicación Android (MVP) para **reportar y consultar precios de productos alimentarios básicos en Cuba**, con **mapa interactivo de OpenStreetMap** y funcionamiento **100 % offline**.

**APK ya compilada y firmada (2.0 MB)**: está en `apk/PrecioCuba-1.10.apk` (descárgala desde GitHub en la rama `vibe/preciocuba-8ec6f9` o desde el PR #1). También puedes compilarla desde el código (ver abajo).

## Stack elegido y justificación

- **Kotlin + Jetpack Compose (Material 3)**: el proyecto compiló de extremo a extremo en un entorno Linux sin Android Studio (JDK 17 + Gradle 8.9 + AGP 8.7.3). Con R8 y encogimiento de recursos la APK release pesa **~1.5 MB**.
- **Mapas: osmdroid + OpenStreetMap**: evita Google Maps por las restricciones de red en Cuba. Las teselas se cachean en el almacenamiento interno de la app.
- **Backend local-first**: SharedPreferences + JSON, sin Room ni dependencias extra. La app es 100 % funcional sin backend; la sincronización por API REST queda opcional y configurable (pendiente).
- **Tipografía display DM Serif Display** para títulos + fuente del sistema para el cuerpo (legible y ligera).
- **Navegación manual por estado** y **gráfico de líneas con Canvas**: menos dependencias, build más rápido y APK más pequeña.
- **Clustering propio del mapa**: agrupación por celdas geográficas según el zoom, sin librerías extra.

## Novedades v1.10
- **Arreglado el congelamiento**: la busqueda de localidades ya no se hace en el hilo principal (iba en segundo plano con un pequeño debounce) y el GPS del mapa ya no redibuja todos los iconos en cada actualizacion, que es lo que trababa la pantalla.
- **Indicadores de carga bonitos** con el estilo de la app: al sincronizar precios, buscar actualizaciones, buscar localidades, calcular ruta, descargar la Actualizacion y obtener tu GPS.
- La revision automatica de actualizaciones en GitHub ahora es como maximo **una vez cada 5 minutos** en vez de en cada cambio de seccion.
- **Cada producto tiene su propio color e icono** en el mapa (circulo con su color y inicial; el mas barato lleva anillo ambar) y los filtros muestran el mismo punto de color.
- **Al seleccionar un producto el mapa si muestra sus puntos**, incluso con el GPS activo: deja de seguirte automaticamente y ajusta el zoom a los puntos del producto (y a ti si estas localizado).
- En Acerca de debe figurar "1.10" (versionCode 11).

## Novedades v1.9
- **Arreglado el error "conflicto con un paquete" al actualizar**: la app ahora compara la firma de la APK descargada con la de la app instalada y, si son distintas, te explica con claridad que desinstales la versión anterior antes de instalar (antes mostraba solo el error genérico de Android).
- **Selector de ubicación nuevo en el Perfil**: ya no es un desplegable limitado. Al tocar "Mi ubicación" se abre un buscador con **todas las localidades de Cuba (16,067: municipios, ciudades, pueblos y barrios)**, que filtra mientras escribes sin importar acentos o mayúsculas.
- **Botón "Usar mi GPS"** en ese buscador: elige la localidad más cercana a ti sin tener que escribir nada.
- Tu ubicación preferida del perfil ahora se usa como **referencia de distancias en el mapa** cuando no usas el GPS.
- En Acerca de debe figurar "1.9" (versionCode 10).

## Novedades v1.8
- Interfaz más clara: adiós a los bloques verdes sólidos; ahora el encabezado, el splash y la tarjeta del precio más barato usan **degradados suaves** que se adaptan al modo claro y oscuro. Logo con insignia circular verde.
- **El mapa muestra los puntos del producto seleccionado**: al elegir un producto (por ejemplo "Frijoles") el mapa hace zoom al área de sus puntos en vez de quedarse en tu ubicación.
- **Seguimiento en vivo**: al pulsar el botón GPS, tu punto Y el mapa se mueven contigo como en Google Maps; si mover el mapa manualmente, el seguimiento se detiene y el botón se pone ámbar mientras está activo.
- **Icono de la app nuevo**: un pin de mapa ámbar con barras de precio.
- **Actualizaciones**: la app busca versín nuevas en GitHub al abrirla y al cambiar de sección, y en Configuración → Actualizaciones puedes pulsar "Buscar actualizaciones ahora".
- En Acerca de debe figurar "1.8" (versionCode 9).

## Novedades v1.7

- **Icono de la app rediseñado** (tarjeta de precio blanca con moneda ámbar), solo con
  fills para que se renderice igual en todos los dispositivos. Si al actualizar no
  ves el cambio, cierra y abre la app de nuevo; en Acerca de debe figurar "1.7".
- **Ruta en mapa cuadrado** con la tarjeta de cálculo siempre visible arriba; si no
  hay ruta por carreteras, muestra amablemente la **distancia en línea recta** y una
  linea ámbar en vez de error.
- **Iconos por producto en el mapa**: cada punto muestra un circulo con el color de
  su categoria y la inicial del producto (p. ej. "F" de frijoles); el más barato en
  verde. Al filtrar por producto, el mapa se centra en ti o en el punto más barato.

## Novedades v1.6

- **Precio en USD con conversion**: al reportar puedes elegir CUP o USD; si eliges
  USD se convierte a CUP con la **tasa de cambio de la calle** (editable en
  Configuración → Tasa de cambio, por defecto 970 CUP/USD) y el detalle muestra el
  precio original en USD. 2 tests nuevos (17 en total).
- **Icono de navegacion** para tu ubicacion en el mapa (ya no es un circulo).
- **Productos con espacio**: chips del mapa y rejilla de seleccion con mas aire.
- **Interfaz mas premium**: barra inferior con indicador ámbar.
- **Nube explicada**: Configuración → Nube ahora explica que Supabase es opcional y
  que, si lo dejas vacío, la app usa la nube de GitHub automáticamente.

## Novedades v1.5

- **Crash al publicar corregido**: con GPS la variacion era 0 y `Random.nextDouble`
  lanzaba excepcion; ahora existe el helper puro `aplicarJitter` (con tests) y la
  publicacion muestra el error en pantalla en vez de cerrarse.
- **Tu ubicacion en el mapa**: al dar al GPS aparece un **punto azul "Tu ubicación"**
  y el mapa se centra en ti.
- **Ver en el mapa desde Buscar**: icono de ubicacion junto al producto y junto a cada
  punto; el punto queda resaltado con una **estrella ambar**.
- **Filtros mas limpios**: provincia, municipio, distancia y precio viven en un
  dialogo "Filtros" con contador y boton de limpiar.
- **Visual profesional**: barra inferior flotante redondeada y cabecera con logo.
- 2 tests nuevos de jitter (15 en total).

## Novedades v1.4

- **Mapa en cuadrado** con bordes redondeados: el zoom ocurre **dentro** del cuadrado
  (pellizco o botones +/− propios), sin controles nativos que lo distorsionan. Los
  marcadores solo se redibujan cuando cambian los datos, no en cada zoom.
- **Filtros de provincia y municipio**: el mapa se centra en la ubicación elegida y
  filtra los puntos de precio.
- **GPS fiable** con Play Services Location (`getCurrentLocation`) y botón visible
  tipo FAB; si falla, usa la última ubicación conocida.
- **Splash de marca animado** al abrir la app, icono renovado y **formas redondeadas
  premium** en todo el tema.
- **Sincronización bidireccional del JSON único en la nube (Supabase)**: Configuración →
  Nube para pegar URL y anon key. La app decide **descargar / subir / fusionar** según
  los timestamps; si no configuras, usa GitHub de solo lectura. 2 tests nuevos (13 total).

## Novedades v1.3

- **Tarjeta de precio corregida**: el más barato ahora se calcula **por producto
  seleccionado**; con "Todos" se muestra el **punto de precio más cercano**
  (comparar CUP entre productos distintos no era significativo).
- **Semilla versionada**: al actualizar la app, los precios semilla se refrescan solos
  sin perder los reportes del usuario.
- **GPS mejorado**: busca fix por GPS y por red hasta 20 segundos y avisa si no puede
  obtener tu ubicación.
- **Sincronización en la nube de solo lectura**: al arrancar, la app descarga
  `datos/precios_compartidos.json` de GitHub y lo fusiona con los locales; Configuración
  muestra la última sincronización.
- 2 tests nuevos de fusión (11 tests en total).

## Novedades v1.2

- **Actualizaciones automáticas desde GitHub**: al abrir la app detecta si hay una versión
  nueva publicada (manifest `actualizacion.json`) y muestra un banner en el mapa.
- **Un solo toque**: toca "Actualizar" y la APK se descarga sola con **barra de progreso
  degradada** y el **listado de mejoras** de la versión mientras descarga.
- Al terminar la descarga se abre **el instalador de Android** automáticamente (este pide
  tu confirmación final; no se puede omitir por seguridad del sistema).
- 2 tests nuevos para el manifest de actualizaciones (9 tests en total).

## Sistema de actualizaciones (publicar una versión nueva)

1. Sube `versionCode` y `versionName` en `app/build.gradle.kts`.
2. Compila: `./gradlew assembleRelease` y copia el APK a `apk/PrecioCuba-X.apk`.
3. Actualiza `actualizacion.json` con el nuevo `versionCode`, `versionName`, `apkUrl` y
   `notas` (mejoras de la versión).
4. Commit y push: la app detectará la versión nueva en el siguiente arranque.

Manifest leído por la app: `URL_MANIFEST` en `data/Actualizacion.kt`
(cámbialo a la rama `main` después de fusionar el PR).

## Base de datos en la nube (análisis y estado actual)

**Implementado en v1.3 — nube de solo lectura vía GitHub:** la app descarga
`datos/precios_compartidos.json` al arrancar y lo fusiona con los puntos locales
(local-first: por id manda el remoto, confirmaciones = máximo; >3 días se purga).
Funciona offline con lo último sincronizado. Ideal para publicar precios de referencia
actualizados por el mantenedor.

**Para que los reportes de TODOS los usuarios se compartan (escritura bidireccional)
se necesita un backend con API de escritura.** Opciones analizadas:

- **A) Firebase Firestore**: tiempo real, persistencia offline incluida, plan gratis.
  Requiere crear un proyecto en console.firebase.google.com y bajar `google-services.json`.
- **B) Supabase (Postgres + REST + RLS)**: plan gratis, consumo sencillo desde Kotlin.
  Requiere crear proyecto en supabase.com.
- **C) Backend propio mínimo** (Node.js en Cloud Run o un VPS) con API REST; la capa
  local-first de la app ya permite conectar un adaptador REST configurable.

Recomendación: Firebase o Supabase. No se guardan tokens ni credenciales en la app;
la clave de API vive en el cliente junto con reglas de seguridad (RLS) del lado servidor.

## Configuración de Supabase (JSON único en la nube)

1. Crea un proyecto gratis en supabase.com.
2. En el editor SQL ejecuta:

   ```sql
   create table if not exists precios_cuba (id int primary key, doc jsonb not null);
   alter table precios_cuba enable row level security;
   create policy "lectura publica" on precios_cuba for select using (true);
   create policy "insersion publica" on precios_cuba for insert with check (true);
   create policy "actualizacion publica" on precios_cuba for update using (true) with check (true);
   ```

3. En Project Settings → API copia la **URL** y la **anon key** (publica por diseño).
4. En la app: Perfil → Configuración → Nube, pega ambos valores, pulsa **Guardar** y
   **Sincronizar ahora**.

La app guarda el JSON completo en la fila `id=1` de `precios_cuba` y en cada sync decide:
**descargar** (nube más nueva), **subir** (local más nuevo) o **fusionar** (ambos cambiaron).

## Novedades v1.1

- **Visual mejorado**: cabecera de marca con degradado verde en cada sección, tarjetas de
  producto con avatar de color, clusters del mapa con el contador dentro del círculo y
  tarjetas de estadísticas de colores.
- **Selector de productos visual**: rejilla de tarjetas en Buscar y Reportar, con opción
  **Agregar producto** (nombre, categoría y unidad; se guardan en el dispositivo).
- **Precios de referencia actualizados** con investigación web (nov–dic 2026); fuentes abajo.
  Para refrescar una instalación existente: Configuración → Borrar caché y restaurar semilla.
- **Variación de precio sube/baja**: compara el último reporte con el anterior
  (▲ sube en rojo, ▼ baja en verde, con CUP y porcentaje) en Buscar y en el Detalle.
- **Cómo llegar dentro de la app**: la ruta se dibuja sobre el mapa de OpenStreetMap (OSRM),
  sin abrir Google Maps; si no hay conexión muestra una línea recta aproximada.
- **Geolocalización mejorada**: permisos fine/coarse declarados, solicitud en tiempo de
  ejecución desde el botón GPS y desde Configuración → Ubicación, y petición de una
  actualización única (máx. 10 s) si no hay última ubicación conocida.
- **Tests unitarios** (7) para estadísticas, tendencia, variación y formato:
  `./gradlew testDebugUnitTest`.

## Fuentes de los precios de referencia (nov–dic 2026)

- Reporte de mercados del 20 sep 2026: arroz 220–360 CUP/libra, pollo 720–780 CUP/libra,
  aceite 3.800 CUP/litro, cartón de huevos 4.300 CUP, leche en polvo 3.800 CUP/kg
  (directoriocubano.info/actualidad/precios-alimentos-cuba-septiembre-2026/).
- Medianas de anuncios Guani hasta el 4 nov 2026: arroz 384 CUP/libra, pollo 815 CUP/libra,
  aceite 2.721 CUP/litro (moneyexchange.es/blog/costo-vida-cuba-2026/).
- Aceite hasta 4.000–6.000 CUP/litro y cartones de huevos de 6.600–9.000 CUP
  (periodicocubano.com); frijoles 700–850 CUP/libra en informal (Cuballama, nov 2026) y
  280–285 CUP/libra en bodegas.
- Azúcar 1.300–1.500 CUP/kg en establecimientos privados (2 dic 2026,
  directoriocubano.info), equivalente a ~600–700 CUP/libra.
- Leche en polvo hasta 4.800–5.000 CUP/kg (14ymedio/Asere, 29 nov 2026).
- Café: paquete de 125 g a 300 CUP (BioCubaCafé), equivalente a ~1.090 CUP/libra.

Estos son rangos observados en reportes de consumidores y prensa, **no** precios oficiales
únicos. La comunidad puede actualizarlos con sus propios reportes desde la app.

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
2. Entra al archivo **`apk/PrecioCuba-1.10.apk`** y pulsa el botón **Download** de GitHub.
3. Transfiérelo a tu teléfono y ábrelo para instalar (activa "orígenes desconocidos" si Android lo solicita).

> La APK incluida está firmada con un **keystore de demostración**. Para publicar en Play Store genera tu propio keystore y recompila.

## Lista de verificación

- [x] APK **< 5 MB** (2.0 MB, release minificada y firmada, v1.10)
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
