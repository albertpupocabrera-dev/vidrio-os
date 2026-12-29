package os.vidrio;

import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.provider.*;
import java.text.Collator;
import java.util.*;

/** Apps instaladas que se pueden abrir, en orden alfabético y con su función. */
final class Apps {
    final List<App> todas = new ArrayList<App>();
    final Map<String, App> porClave = new HashMap<String, App>();
    /** función → clave de la app que la cumple. */
    final Map<String, String> funciones = new HashMap<String, String>();

    static Apps cargar(Context c) {
        Apps r = new Apps();
        PackageManager pm = c.getPackageManager();
        Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo ri : pm.queryIntentActivities(i, 0)) {
            ActivityInfo a = ri.activityInfo;
            if (a == null || a.packageName.equals(c.getPackageName())) continue;
            CharSequence n = ri.loadLabel(pm);
            App app = new App(new ComponentName(a.packageName, a.name), n == null ? a.packageName : n.toString());
            if (r.porClave.put(app.clave, app) == null) r.todas.add(app);
        }
        final Collator orden = Collator.getInstance();
        Collections.sort(r.todas, new Comparator<App>() {
            @Override public int compare(App x, App y) { return orden.compare(x.nombre, y.nombre); }
        });
        r.asignar(pm);
        return r;
    }

    private void asignar(PackageManager pm) {
        Map<String, Intent> m = new LinkedHashMap<String, Intent>();
        m.put("navegador", new Intent(Intent.ACTION_VIEW, Uri.parse("http://example.com")));
        m.put("ajustes", new Intent(Settings.ACTION_SETTINGS));
        m.put("camara", new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA));
        m.put("reloj", new Intent(AlarmClock.ACTION_SHOW_ALARMS));
        m.put("telefono", new Intent(Intent.ACTION_DIAL));
        String[][] cat = {{"mensajes", Intent.CATEGORY_APP_MESSAGING}, {"contactos", Intent.CATEGORY_APP_CONTACTS},
            {"calendario", Intent.CATEGORY_APP_CALENDAR}, {"correo", Intent.CATEGORY_APP_EMAIL},
            {"fotos", Intent.CATEGORY_APP_GALLERY}, {"musica", Intent.CATEGORY_APP_MUSIC},
            {"mapas", Intent.CATEGORY_APP_MAPS}, {"tienda", Intent.CATEGORY_APP_MARKET},
            {"calculadora", Intent.CATEGORY_APP_CALCULATOR}};
        for (String[] k : cat) m.put(k[0], new Intent(Intent.ACTION_MAIN).addCategory(k[1]));
        for (Map.Entry<String, Intent> e : m.entrySet()) {
            ResolveInfo ri = pm.resolveActivity(e.getValue(), PackageManager.MATCH_DEFAULT_ONLY);
            if (ri == null) ri = pm.resolveActivity(e.getValue(), 0);
            if (ri == null || ri.activityInfo == null) continue;
            App a = porClave.get(ri.activityInfo.packageName + "/" + ri.activityInfo.name);
            if (a == null || a.funcion != null) a = primeraLibre(ri.activityInfo.packageName);
            dar(a, e.getKey());
        }
        for (App a : todas) if (a.funcion == null) dar(a, Funciones.porPaquete(a.componente.getPackageName()));
    }

    private App primeraLibre(String paquete) {
        for (App a : todas) if (a.funcion == null && a.componente.getPackageName().equals(paquete)) return a;
        return null;
    }

    private void dar(App a, String funcion) {
        if (a == null || funcion == null || funciones.containsKey(funcion)) return;
        a.funcion = funcion;
        funciones.put(funcion, a.clave);
    }

    List<String> claves() {
        List<String> l = new ArrayList<String>();
        for (App a : todas) l.add(a.clave);
        return l;
    }

    List<App> buscar(final String consulta) {
        final Map<App, Integer> p = new HashMap<App, Integer>();
        List<App> l = new ArrayList<App>();
        for (App a : todas) {
            int n = Textos.puntos(a.nombre, consulta);
            if (n > 0) { p.put(a, n); l.add(a); }
        }
        Collections.sort(l, new Comparator<App>() {
            @Override public int compare(App x, App y) { return p.get(y) - p.get(x); }
        });
        return l;
    }
}
