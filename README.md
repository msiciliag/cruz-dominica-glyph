# Cruz dominica

Un Glyph Toy para el **Nothing Phone (3)**. Muestra una cruz de la Orden de Predicadores con cuatro flores de lis en la matriz trasera. La imagen es fija y funciona sin conexión.

[**Descargar el APK firmado**](https://github.com/msiciliag/cruz-dominica-glyph/releases/latest/download/CruzDominica.apk) · [Versiones y suma SHA-256](https://github.com/msiciliag/cruz-dominica-glyph/releases/latest)

<p align="center">
  <img src="app/src/main/res/drawable-nodpi/cross.png" width="270" alt="Vista previa de la cruz dominica con los cuatro remates separados y el blanco y el negro alternados">
</p>

## Activarla en el teléfono

1. Descarga y abre `CruzDominica.apk` en el Phone (3). Si Android pide permiso para instalar desde el navegador, puedes retirarlo después.
2. Abre **Cruz dominica** y toca **Abrir Glyph Toys**. También puedes ir a **Ajustes → Interfaz Glyph → Glyph Toys**.
3. Añade **Cruz dominica** a los activos. Pulsa brevemente el botón Glyph de la parte trasera hasta que aparezca la cruz.

Para verla en reposo, elige la cruz como **Glyph Toy siempre activo** si tu versión de Nothing OS ofrece esa opción. El sistema decide cuándo se enciende y se apaga la matriz. La app solo envía la imagen al seleccionar el juguete o cuando el sistema pide actualizarla.

## Dibujo y funcionamiento

En el brazo superior, el blanco queda a la izquierda. Esa distribución gira un cuarto de vuelta en cada brazo. Los LED del interior negro se quedan apagados y una línea de menor intensidad perfila el borde. Las cuatro diagonales quedan libres para separar las flores.

El [dibujo de 25 × 25](app/src/main/java/io/github/msiciliag/cruzdominica/DominicanCross.java) es la fuente de la imagen del teléfono, del icono y de la vista previa. El brillo en pantalla es aproximado. La app solo declara el permiso de Nothing para controlar la matriz. No solicita acceso a Internet ni recoge datos.

## Compilación

Usa JDK 17 y el SDK de Android con la plataforma 36 y Build Tools 36.0.0. Configura `ANDROID_HOME` o abre el proyecto en Android Studio. La instalación requiere Android 15 o posterior. El diseño es específico del Phone (3).

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

El APK de desarrollo queda en `app/build/outputs/apk/debug/app-debug.apk`. Gradle obtiene el [SDK oficial de Nothing 2.0](https://github.com/Nothing-Developer-Programme/GlyphMatrix-Developer-Kit/tree/999b1143a6bff0dd79db11d21b92c15c56a346b1) desde una revisión fija. El SDK tiene su [propia licencia](https://github.com/Nothing-Developer-Programme/GlyphMatrix-Developer-Kit/blob/999b1143a6bff0dd79db11d21b92c15c56a346b1/LICENSE.md).

- Si cambias el dibujo, ejecuta `./tools/preview.sh` para regenerar los dos PNG.
- Con un emulador Android conectado, `./gradlew connectedDebugAndroidTest` comprueba el registro del servicio, la vista previa y la recepción de mensajes. Hace falta un Phone (3) para comprobar los LED físicos.
- Para firmar con una clave propia, ejecuta `./tools/release.sh /ruta/privada/clave.p12 /ruta/privada/contraseña`. El script espera un almacén PKCS#12 con una sola clave y la misma contraseña para ambos. Guarda estos ficheros fuera del repositorio. Genera el APK y su suma SHA-256 en `app/build/outputs/apk/release/`.

Proyecto independiente, sin afiliación con Nothing.
