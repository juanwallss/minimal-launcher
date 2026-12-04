# Minimal

Launcher de Android minimalista: un reloj, una barra de letras y tus apps. Tipografía fina, sin cajón de apps ni anuncios, con temas, fondos y notificaciones que puedes responder desde el inicio.

<p>
  <img src="docs/home.png" width="190" alt="Inicio con el tema olas: reloj apilado, favoritos con iconos en círculos, una carpeta">
  <img src="docs/folder.png" width="190" alt="Carpeta abierta entre los favoritos">
  <img src="docs/menu.png" width="190" alt="Menú de una app: atajos y opciones">
  <img src="docs/letter.png" width="190" alt="Apps de la letra c, centradas">
</p>
<p>
  <img src="docs/theme_dusk.png" width="190" alt="Tema ocaso: montañas, reloj partido">
  <img src="docs/theme_street.png" width="190" alt="Tema calle: atardecer, iconos en pastillas rosas">
  <img src="docs/theme_stars.png" width="190" alt="Tema estrellas: cielo nocturno, reloj fino">
  <img src="docs/theme_paper.png" width="190" alt="Tema papel: sin fondo, reloj día, fuente Fraunces">
</p>

## Descargar e instalar

1. En el teléfono, abre **[Releases](../../releases/latest)** y descarga `minimal-x.y.z.apk`.
2. Ábrelo. Android pedirá permitir instalar apps de esa fuente (navegador o Archivos) → **Permitir**.
3. Si aparece Play Protect ("app desconocida"), toca **Más detalles → Instalar de todas formas**. Es normal en apps que no vienen de Play Store.
4. Abre **Minimal**: una introducción corta te ayuda a ponerlo como pantalla de inicio.

Requiere Android 8.0 o superior. Las actualizaciones se instalan igual, encima de la versión anterior, sin perder tus ajustes.

Para volver a tu launcher anterior: Ajustes → Aplicaciones → Aplicaciones predeterminadas → Aplicación de inicio.

## Qué tiene

- **Barra de letras** a la derecha, izquierda (zurdos) o abajo, con burbuja y vibración ajustable. La **★** arriba muestra tus favoritos.
- **12 estilos de reloj**: fino, grueso, día, partido, analógico, apilado, progreso del día, binario y cuatro abstractos (anillos, órbita, puntos, horizonte).
- **10 fuentes**: Jost, Fraunces, JetBrains Mono, Space Grotesk, Outfit, Urbanist, Manrope, Montserrat, Raleway y Comfortaa.
- **Temas**: 10 incluidos (5 con fondos dibujados: ocaso, estrellas, dunas, olas y calle) y los tuyos, guardados con un toque. Color de acento (ámbar, salvia, mar, rosa, lila o del fondo), **color de letras**, y sigue el modo claro/oscuro del sistema.
- **Fondos**: ninguno, el del sistema, una foto, un degradado o el **explorador de fondos** (Wallhaven) con encuadre. Desenfoque, oscurecido opcional, "más oscuro detrás del texto", y la opción de ponerlo también como fondo de inicio y bloqueo del teléfono.
- **Iconos**: gris, color, temáticos (en pastilla del color del tema) o ninguno; forma círculo o redondeada; **paquetes de iconos** instalados; foto propia por app.
- **Bajo la hora**, lo que elijas: fecha, clima, modo de sonido, wifi/datos, batería, próxima alarma, próximo evento, notificaciones.
- **Notificaciones en cada app**: bajo su nombre; desliza a la izquierda para descartar todas las de esa app, toca para abrir la conversación y **responder desde el inicio** (WhatsApp, Telegram, SMS…) con respuestas sugeridas.
- **Mini reproductor** cuando suena música, y tus **apps de música** al conectar audífonos.
- **Carpetas** entre los favoritos, **reordenar** favoritos arrastrando, **renombrar** apps.
- **Atajos** de cada app (desliza a la derecha o mantén pulsada), apps del **perfil de trabajo / Private space / apps duplicadas**.
- **Búsqueda** sin acentos, en la web y con sugerencias (opcional).
- **Copia de seguridad** de los ajustes en un archivo (ajustes → inicio).
- **Recientes**, **apps ocultas**, fondo propio (foto en blanco y negro o el del sistema), widgets opcionales y barra de estado opcional.

## Cómo se usa

| Gesto | Qué hace |
|---|---|
| Tocar o deslizar por la **barra de letras** | Apps que empiezan por esa letra |
| Tocar la **★** de la barra | Tus favoritos |
| **Deslizar hacia arriba** | Buscar (la tecla → abre el primer resultado). Con el buscador vacío aparecen las categorías (banca · compras · social · juegos…); toca una para ver sus apps. Si una app cae en la equivocada, cámbiala desde su menú → categoría |
| **Deslizar hacia abajo** | Panel de notificaciones |
| **Doble toque** | Bloquear la pantalla |
| Tocar la **hora** / la **fecha** | Alarmas / calendario |
| **Deslizar a la derecha** una app | Su notificación para responder, o sus atajos |
| **Mantener pulsada** una app | Atajos y `favorito · mover · carpeta · renombrar · icono · info · ocultar · desinstalar` |
| **Mantener pulsada** la hora | Ajustes del launcher |
| **Atrás** o **Inicio** | Vuelve a la vista limpia |

Los gestos se pueden cambiar en ajustes → gestos.

<p>
  <img src="docs/search.png" width="190" alt="Búsqueda con resultado en la web">
  <img src="docs/settings.png" width="190" alt="Ajustes de apariencia: temas, fondo, reloj">
  <img src="docs/onboarding.png" width="190" alt="Introducción: cómo se usa">
</p>

## Permisos (todos opcionales)

Cada uno activa una sola función; sin ellos el launcher funciona igual. Se pueden dar en la introducción o en ajustes → permisos.

| Permiso | Para qué |
|---|---|
| Acceso a notificaciones | Puntos •, contador y responder mensajes desde el inicio |
| Accesibilidad | Solo bloquear la pantalla con doble toque; no lee nada |
| Datos de uso | La fila de apps recientes |
| Calendario | Tu próximo evento bajo la hora |
| Ubicación aproximada | El clima |

En Samsung, si un ajuste sale como restringido: Ajustes → Aplicaciones → Minimal → ⋮ → *Permitir ajustes restringidos*.

**Privacidad**: no hay cuentas, anuncios ni analíticas. Las conexiones a internet son el clima ([Open-Meteo](https://open-meteo.com), con tu ubicación aproximada); si está activado (ajustes → inicio), las sugerencias de búsqueda de Google con lo que escribes en el buscador; y al usar ajustes → apariencia → fondo → explorar, las búsquedas e imágenes de [Wallhaven](https://wallhaven.cc). Los mensajes y notificaciones se quedan en memoria, nunca se guardan ni se envían.

## Compilar

Necesitas Android Studio (trae el JDK y el SDK).

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew installDebug       # compila e instala en el teléfono conectado
./gradlew assembleRelease    # APK firmado (necesita keystore.properties, ver abajo)
```

Para firmar el release, crea `keystore.properties` en la raíz (está en `.gitignore`):

```properties
storeFile=/ruta/a/tu-keystore.jks
storePassword=…
keyAlias=…
keyPassword=…
```

Kotlin + Jetpack Compose, una sola Activity, sin más dependencias que `activity-compose` y `compose-foundation`.

## Licencia

Código bajo [MIT](LICENSE).

## Créditos

Fuentes bajo SIL Open Font License: [Jost](https://github.com/indestructible-type/Jost) ([licencia](FONT-LICENSE-Jost.txt)), [Fraunces](https://github.com/undercasetype/Fraunces) ([licencia](FONT-LICENSE-Fraunces.txt)), [JetBrains Mono](https://github.com/JetBrains/JetBrainsMono) ([licencia](FONT-LICENSE-JetBrainsMono.txt)), [Space Grotesk](https://github.com/floriankarsten/space-grotesk) ([licencia](FONT-LICENSE-SpaceGrotesk.txt)), [Outfit](https://fonts.google.com/specimen/Outfit) ([licencia](FONT-LICENSE-Outfit.txt)), [Urbanist](https://fonts.google.com/specimen/Urbanist) ([licencia](FONT-LICENSE-Urbanist.txt)), [Manrope](https://fonts.google.com/specimen/Manrope) ([licencia](FONT-LICENSE-Manrope.txt)), [Montserrat](https://fonts.google.com/specimen/Montserrat) ([licencia](FONT-LICENSE-Montserrat.txt)), [Raleway](https://fonts.google.com/specimen/Raleway) ([licencia](FONT-LICENSE-Raleway.txt)), [Comfortaa](https://fonts.google.com/specimen/Comfortaa) ([licencia](FONT-LICENSE-Comfortaa.txt)). Clima de [Open-Meteo](https://open-meteo.com); fondos del explorador de [Wallhaven](https://wallhaven.cc) (cada imagen es de su autor).
