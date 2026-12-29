package os.vidrio;

import java.util.*;

/** Qué app va en cada zona de la pantalla de inicio. Cada app se guarda como «paquete/clase». */
final class Reparto {
    static final String INICIO = "inicio", UTILIDADES = "utilidades", OCIO = "ocio", DOCK = "dock";
    static final String[] ZONAS = {INICIO, UTILIDADES, OCIO, DOCK};

    private final Map<String, List<String>> zonas = new LinkedHashMap<String, List<String>>();

    private Reparto() { for (String z : ZONAS) zonas.put(z, new ArrayList<String>()); }

    static int tope(String zona) { return zona.equals(INICIO) ? 8 : zona.equals(DOCK) ? 4 : 6; }

    List<String> lista(String zona) { return zonas.get(zona); }

    boolean poner(String zona, String clave) {
        List<String> l = zonas.get(zona);
        if (l.size() >= tope(zona) || l.contains(clave)) return false;
        return l.add(clave);
    }

    void quitar(String zona, String clave) { zonas.get(zona).remove(clave); }

    void limpiar(Set<String> instaladas) { for (List<String> l : zonas.values()) l.retainAll(instaladas); }

    static Reparto inicial(Map<String, String> funciones, List<String> todas) {
        Reparto r = new Reparto();
        Set<String> usadas = new HashSet<String>();
        r.reservar(INICIO, funciones, usadas, "archivos", "navegador", "notas", "fotos", "calendario", "camara", "correo", "ajustes");
        r.reservar(UTILIDADES, funciones, usadas, "reloj", "calculadora", "contactos", "grabadora", "descargas", "tiempo");
        r.reservar(OCIO, funciones, usadas, "musica", "video", "mapas", "tienda", "libros", "juegos");
        for (String c : todas) {
            if (usadas.contains(c)) continue;
            if (r.poner(INICIO, c) || (todas.size() > 24 && (r.poner(UTILIDADES, c) || r.poner(OCIO, c)))) usadas.add(c);
        }
        for (String f : new String[]{"telefono", "mensajes", "navegador", "musica", "archivos", "notas"}) {
            String c = funciones.get(f);
            if (c != null) r.poner(DOCK, c);
        }
        for (String c : todas) r.poner(DOCK, c);
        return r;
    }

    private void reservar(String zona, Map<String, String> f, Set<String> usadas, String... nombres) {
        for (String n : nombres) {
            String c = f.get(n);
            if (c != null && !usadas.contains(c) && poner(zona, c)) usadas.add(c);
        }
    }

    String texto() {
        StringBuilder s = new StringBuilder();
        for (Map.Entry<String, List<String>> e : zonas.entrySet())
            for (String c : e.getValue()) s.append(e.getKey()).append('|').append(c).append('\n');
        return s.toString();
    }

    static Reparto leer(String t) {
        Reparto r = new Reparto();
        for (String l : t.split("\n")) {
            int i = l.indexOf('|');
            if (i > 0 && r.zonas.containsKey(l.substring(0, i))) r.poner(l.substring(0, i), l.substring(i + 1));
        }
        return r;
    }
}
