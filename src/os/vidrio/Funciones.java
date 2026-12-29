package os.vidrio;

/** Deduce para qué sirve una app por el nombre de su paquete. */
final class Funciones {
    private Funciones() {}

    private static final String[][] PISTAS = {
        {"archivos", "documentsui", "filemanager", "fileexplorer", "file.manager", ".files"},
        {"notas", ".notes", ".notepad", ".keep", ".miui.notes"},
        {"grabadora", "recorder"},
        {"descargas", ".downloads", "providers.downloads.ui"},
        {"tiempo", "weather"},
        {"tienda", "fdroid", "com.android.vending", "aurora.store", "mipicks"},
        {"calculadora", "calculator"},
        {"reloj", "deskclock", ".clock"},
        {"calendario", "calendar"},
        {"fotos", ".gallery", ".photos"},
        {"camara", ".camera"},
        {"correo", ".gm", ".email", "k9"},
        {"musica", ".music", "miui.player"},
        {"video", "videoplayer", ".miui.video", "videolan"},
        {"mapas", ".maps", "osmand"},
        {"libros", ".books", "ebook"},
        {"contactos", ".contacts"},
        {"ajustes", "com.android.settings"},
    };

    static String porPaquete(String paquete) {
        for (String[] f : PISTAS) {
            for (int i = 1; i < f.length; i++) {
                String p = f[i];
                boolean final_ = p.equals(".gm") || p.equals(".files") || p.equals(".keep");
                if (final_ ? paquete.endsWith(p) : paquete.contains(p)) return f[0];
            }
        }
        return null;
    }
}
