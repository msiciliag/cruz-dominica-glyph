# Cruz dominica

Un Glyph Toy para el **Nothing Phone (3)**. Elige entre la cruz de la Orden de Predicadores y una versión con la hora. Mantén pulsado el botón Glyph para ver *El sueño de Juana de Aza*. Funciona sin conexión.

[**Descargar el APK firmado**](https://github.com/msiciliag/cruz-dominica-glyph/releases/latest/download/CruzDominica.apk) · [Versiones y suma SHA-256](https://github.com/msiciliag/cruz-dominica-glyph/releases/latest)

<p align="center">
  <img src="app/src/main/res/drawable-nodpi/cross.png" width="29%" alt="Cruz dominica con las cuatro flores de lis separadas">
  &nbsp;
  <img src="docs/clock.png" width="29%" alt="Cruz con reloj de 24 horas debajo">
  &nbsp;
  <img src="docs/sueno.gif" width="29%" alt="La Tierra gira, el fuego se extiende y se apaga de abajo arriba hasta descubrir la cruz">
</p>

## Activarla en el teléfono

1. Descarga y abre `CruzDominica.apk` en el Phone (3). Si ya tienes la versión 1.0, pulsa **Actualizar**. Si Android pide permiso para instalar desde el navegador, puedes retirarlo después.
2. Abre **Cruz dominica** y elige **Cruz** o **Cruz + hora**. La app recuerda tu elección y usa el tema claro u oscuro del teléfono. Toca **Ver animación** o la propia cruz para probarla. Otro toque detiene la vista previa.
3. Pulsa **Abrir Glyph Toys** y añade **Cruz dominica** a los activos. Pulsa brevemente el botón trasero hasta que aparezca la cruz.
4. Con la cruz activa, mantén pulsado el botón Glyph. Cada pulsación larga reproduce la animación una vez. Si el gesto no responde en reposo, selecciona primero la cruz con una pulsación corta.

### Sustituir el reloj en reposo

En **Ajustes → Interfaz Glyph → Flip to Glyph**, busca **Glyph Toy siempre activo**. Toca el texto donde aparece el reloj y elige **Cruz dominica**. Algunas versiones tienen [el selector en Glyph Toys → ⚙](https://nothing.community/d/45626/52). Nothing OS decide cuándo permanece encendida la matriz.

### El sueño de Juana de Aza

La animación se inspira en el [relato de los dominicos](https://www.dominicos.org/quienes-somos/santo-domingo-de-guzman/vida/biografia-amplia/) sobre el sueño de la madre de santo Domingo. Una chispa prende en el globo mientras gira. El fuego se extiende hasta cubrir los 489 LED. Primero asoma el pie de la cruz. Las tres llamas que siguen ardiendo en los brazos y la punta se apagan una a una. En **Cruz + hora**, la cruz grande permanece un instante y después vuelve el reloj. El GIF de arriba se repite solo para ilustrar la secuencia.

## Dibujo y funcionamiento

En el brazo superior, el blanco queda a la izquierda. Esa distribución gira un cuarto de vuelta en cada brazo. Los LED del interior negro se quedan apagados y una línea de menor intensidad perfila el borde. Las cuatro diagonales quedan libres para separar las flores.

El [dibujo original](app/src/main/java/io/github/msiciliag/cruzdominica/DominicanCross.java) ocupa 25 × 25 puntos. El [reloj](app/src/main/java/io/github/msiciliag/cruzdominica/CrossClock.java) usa una cruz de 17 × 17 y muestra la hora local en formato de 24 horas. Se actualiza al cambiar de minuto y cuando Nothing OS solicita un refresco. La [animación](app/src/main/java/io/github/msiciliag/cruzdominica/Dream.java) se calcula directamente sobre la matriz, con un fotograma cada 80 ms.

Las [llamas](app/src/main/java/io/github/msiciliag/cruzdominica/PixelFire.java) están dibujadas a mano con tres niveles de brillo. La llama grande cambia de pose cada 160 ms. Cada punto de la Tierra se enciende al tocar la llama o una brasa vecina. En el [tramo final](app/src/main/java/io/github/msiciliag/cruzdominica/Embers.java), cada zona conserva el calor un tiempo distinto. Las llamas pequeñas se desprenden de la cruz y se deshacen en chispas.

La vista previa utiliza los mismos fotogramas que el servicio. El brillo en pantalla es aproximado. La app solo declara el permiso de Nothing para controlar la matriz. No solicita acceso a Internet ni recoge datos.

## Compilación

Usa JDK 17 y el SDK de Android con la plataforma 36 y Build Tools 36.0.0. Configura `ANDROID_HOME` o abre el proyecto en Android Studio. La instalación requiere Android 15 o posterior. El diseño es específico del Phone (3).

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

El APK de desarrollo queda en `app/build/outputs/apk/debug/app-debug.apk`. Gradle obtiene el [SDK oficial de Nothing 2.0](https://github.com/Nothing-Developer-Programme/GlyphMatrix-Developer-Kit/tree/999b1143a6bff0dd79db11d21b92c15c56a346b1) desde una revisión fija. El SDK tiene su [propia licencia](https://github.com/Nothing-Developer-Programme/GlyphMatrix-Developer-Kit/blob/999b1143a6bff0dd79db11d21b92c15c56a346b1/LICENSE.md).

- Si cambias el dibujo, ejecuta `./tools/preview.sh` para regenerar el icono y la miniatura. Con FFmpeg instalado, `./tools/demo.sh` también actualiza las vistas previas de este documento.
- Con un emulador Android conectado, `./gradlew connectedDebugAndroidTest` comprueba el registro del servicio, la vista previa y la recepción de mensajes. Hace falta un Phone (3) para comprobar los LED físicos.
- Para firmar con una clave propia, ejecuta `./tools/release.sh /ruta/privada/clave.p12 /ruta/privada/contraseña`. El script espera un almacén PKCS#12 con una sola clave y la misma contraseña para ambos. Guarda estos ficheros fuera del repositorio. Genera el APK y su suma SHA-256 en `app/build/outputs/apk/release/`.

Proyecto independiente, sin afiliación con Nothing.
