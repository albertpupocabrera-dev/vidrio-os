# Vidrio, pantalla de inicio: plan

**Objetivo:** app Android instalable que funciona como pantalla de inicio con el aspecto aprobado.

**Arquitectura:** una sola `Activity` sin bibliotecas externas. La lógica pura (trazos, búsqueda, reparto, funciones) va en clases sin Android, con pruebas en la JVM. Las vistas se crean por código y se recolocan según la pantalla.

**Herramientas:** Java 8, plataforma Android 23 de Ubuntu, `aapt`, `dalvik-exchange`, `zipalign`, `apksigner`.

**Diseño:** https://claude.ai/artifact/6XZbhpJn11a59TgoKMzrfu y https://claude.ai/artifact/NNCXujPtYBzy2LYRPt5h9u

**Cambio respecto al diseño:** Java en vez de Kotlin, y compilación local en vez de GitHub. No hacen falta descargas y la app ocupa menos.

## Restricciones

- `minSdk 26`, `targetSdk 33`, sin permiso de internet, licencia Apache 2.0.
- Menos de 120 MB de RAM en reposo; nada trabajando con la pantalla apagada.
- Sin desenfoque en vivo. Iconos propios, sin marcas ajenas.
- Vertical y horizontal: se prueba en un móvil antes que en la Surface.

## Riesgos que hay que cubrir

1. App desinstalada que sigue guardada en inicio: desaparece sin fallar.
2. Tableta con muy pocas apps: huecos vacíos sin fallar.
3. Búsqueda con tildes o mayúsculas: «camara» encuentra «Cámara».
4. Paquete de iconos dañado o desinstalado: vuelven los iconos propios.
5. Permiso de brillo denegado: se abre el ajuste, no se cierra la app.

## Tareas

- [x] **1. Lógica pura y pruebas.** `Trazo.leer(String, Pluma)`, `Textos.normal(String)`, `Textos.puntos(String nombre, String consulta)`, `Funciones.porPaquete(String)`, `Reparto.inicial(...)`, `Reparto.limpiar(...)`, `Paquete.componente(String)`. Pruebas de los riesgos 1 a 3.
- [x] **2. Apps e iconos.** `Apps.cargar(Context)`, `Iconos.de(App)`, `Paquete.abrir(Context, String)`, `Glifos`.
- [x] **3. Inicio.** Reloj, batería, memoria, buscador, ocho apps, dos carpetas, dock, menús al mantener pulsado.
- [x] **4. Todas las apps y buscador.** Cuadrícula alfabética con búsqueda.
- [x] **5. Panel de control.** Ajustes rápidos, brillo, volumen y música.
- [x] **6. Compilación.** `./compilar.sh` ejecuta las pruebas y deja `salida/Vidrio.apk` firmado y verificado.

Queda para después: widgets de otras apps y el asistente Claude (fases 3 y 4).
