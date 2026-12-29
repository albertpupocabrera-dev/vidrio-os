# Vidrio

Pantalla de inicio ligera para tabletas y móviles Android (8.0 o posterior), con aspecto de cristal. Licencia Apache 2.0.

- Deslizar hacia arriba: todas las apps. Hacia abajo: buscador.
- Mantener pulsada una app: moverla, quitarla o desinstalarla.
- Mantener pulsado el fondo: paquetes de iconos y usar Vidrio como inicio.
- Mantener pulsado el nombre de una carpeta: cambiarlo.

Compilar en Ubuntu 24.04:

    sudo apt install default-jdk zip android-sdk-platform-23 libandroid-23-java aapt dalvik-exchange zipalign apksigner
    ./compilar.sh

La clave de firma se guarda en `~/.vidrio/clave.jks`, fuera del código. Con otra clave hay que desinstalar la versión anterior antes de actualizar.
