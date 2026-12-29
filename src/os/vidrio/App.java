package os.vidrio;

import android.content.ComponentName;

final class App {
    final ComponentName componente;
    final String clave, nombre;
    /** «notas», «fotos»… o null si es una app cualquiera. */
    String funcion;

    App(ComponentName c, String nombre) {
        componente = c;
        clave = c.getPackageName() + "/" + c.getClassName();
        this.nombre = nombre;
    }
}
