package os.vidrio;

import android.content.*;
import android.content.pm.*;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import java.io.InputStream;
import java.util.*;
import org.xmlpull.v1.*;

/** Lee paquetes de iconos con «appfilter.xml», el formato habitual en Android. */
final class Paquete {
    private final Resources res;
    private final String paquete;
    private final Map<String, String> iconos = new HashMap<String, String>();

    private Paquete(Resources r, String p) { res = r; paquete = p; }

    static Map<String, String> instalados(PackageManager pm) {
        Map<String, String> m = new TreeMap<String, String>();
        for (String a : new String[]{"org.adw.launcher.THEMES", "com.novalauncher.THEME"})
            for (ResolveInfo ri : pm.queryIntentActivities(new Intent(a), 0))
                m.put(String.valueOf(ri.loadLabel(pm)), ri.activityInfo.packageName);
        return m;
    }

    /** null si el paquete no existe o está dañado: entonces se usan los iconos propios. */
    static Paquete abrir(Context c, String nombre) {
        if (nombre == null) return null;
        try {
            Resources r = c.getPackageManager().getResourcesForApplication(nombre);
            Paquete p = new Paquete(r, nombre);
            int id = r.getIdentifier("appfilter", "xml", nombre);
            if (id != 0) p.leer(r.getXml(id));
            else {
                InputStream in = r.getAssets().open("appfilter.xml");
                try {
                    XmlPullParser x = XmlPullParserFactory.newInstance().newPullParser();
                    x.setInput(in, "UTF-8");
                    p.leer(x);
                } finally { in.close(); }
            }
            return p.iconos.isEmpty() ? null : p;
        } catch (Exception e) { return null; }
    }

    private void leer(XmlPullParser x) throws Exception {
        for (int e = x.getEventType(); e != XmlPullParser.END_DOCUMENT; e = x.next()) {
            if (e != XmlPullParser.START_TAG || !"item".equals(x.getName())) continue;
            String c = Textos.componente(x.getAttributeValue(null, "component"));
            String d = x.getAttributeValue(null, "drawable");
            if (c != null && d != null) iconos.put(c, d);
        }
    }

    Drawable de(App a) {
        String n = iconos.get(a.clave);
        if (n == null) return null;
        try {
            int id = res.getIdentifier(n, "drawable", paquete);
            return id == 0 ? null : res.getDrawable(id, null);
        } catch (Exception e) { return null; }
    }
}
