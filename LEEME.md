# Black Wolf OS y Vidrio

Vidrio es la interfaz de Black Wolf OS.

Pantalla de inicio ligera para tabletas y móviles Android (8.0 o posterior), con aspecto de cristal. Licencia Apache 2.0.

- Deslizar hacia arriba: todas las apps. Hacia abajo: buscador.
- Mantener pulsada una app: moverla, quitarla o desinstalarla.
- Mantener pulsado el fondo: paquetes de iconos y usar Vidrio como inicio.
- Mantener pulsado el nombre de una carpeta: cambiarlo.

Compilar en Ubuntu 24.04:

    sudo apt install default-jdk zip android-sdk-platform-23 libandroid-23-java aapt dalvik-exchange zipalign apksigner
    ./compilar.sh

La clave de firma se guarda en `~/.vidrio/clave.jks`, fuera del código. Con otra clave hay que desinstalar la versión anterior antes de actualizar.

## Black Wolf OS (ISO)

`iso/crear-iso.sh` toma un ISO de Bliss OS Go (Android 13 para PC), pone Vidrio como inicio, quita apps que sobran, cambia el arranque y crea un ISO nuevo. `iso/surface3.sh` comprueba los controladores de la Surface 3 y `iso/probar.sh` arranca el resultado en un PC virtual con 2 GB.

En GitHub: pestaña **Actions**, «Crear el ISO de Black Wolf OS», **Run workflow**. Al terminar, el ISO y las capturas del arranque quedan en la misma página. El repositorio debe ser público, porque el ISO supera el espacio gratuito de los privados.

Black Wolf OS se basa en Bliss OS y en el Android Open Source Project; no está afiliado a ellos. Código de la base: https://github.com/BlissRoms-x86/manifest
