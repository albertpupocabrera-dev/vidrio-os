package os.vidrio;

import java.text.Normalizer;
import java.util.Locale;

final class Textos {
    private Textos() {}

    static String normal(String t) {
        return Normalizer.normalize(t, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).trim();
    }

    /** 0 si no coincide; más alto cuanto mejor es la coincidencia. */
    static int puntos(String nombre, String consulta) {
        String n = normal(nombre), c = normal(consulta);
        if (c.isEmpty()) return 1;
        if (n.equals(c)) return 100;
        if (n.startsWith(c)) return 80;
        if (n.contains(" " + c)) return 60;
        return n.contains(c) ? 40 : 0;
    }

    /** «ComponentInfo{paquete/clase}» → «paquete/clase completa»; null si no es válido. */
    static String componente(String t) {
        if (t == null) return null;
        int a = t.indexOf('{'), b = t.lastIndexOf('}'), m = t.indexOf('/');
        if (a < 0 || m <= a + 1 || b <= m + 1) return null;
        String p = t.substring(a + 1, m).trim(), c = t.substring(m + 1, b).trim();
        return p + "/" + (c.startsWith(".") ? p + c : c);
    }
}
