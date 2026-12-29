package os.vidrio;

import java.util.*;

/** Pruebas de la lógica sin Android. Se ejecutan desde compilar.sh. */
public class Pruebas {
    static int fallos = 0, total = 0;

    static void igual(String que, Object esperado, Object real) {
        total++;
        if (!Objects.equals(esperado, real)) {
            fallos++;
            System.out.println("FALLO " + que + ": esperaba <" + esperado + "> y salió <" + real + ">");
        }
    }

    static class Registro implements Trazo.Pluma {
        final StringBuilder s = new StringBuilder();
        float minX = 99, minY = 99, maxX = -99, maxY = -99;
        private void p(float x, float y) {
            minX = Math.min(minX, x); maxX = Math.max(maxX, x);
            minY = Math.min(minY, y); maxY = Math.max(maxY, y);
        }
        public void mover(float x, float y) { p(x, y); s.append("M").append(x).append(",").append(y).append(" "); }
        public void linea(float x, float y) { p(x, y); s.append("L").append(x).append(",").append(y).append(" "); }
        public void curva(float a, float b, float c, float d, float x, float y) { p(x, y); s.append("C "); }
        public void cerrar() { s.append("Z"); }
    }

    public static void main(String[] args) {
        // Trazo
        Registro r = new Registro();
        Trazo.leer("M2 3h4v5L1 1.5-2-3Z", r);
        igual("trazo básico", "M2.0,3.0 L6.0,3.0 L6.0,8.0 L1.0,1.5 L-2.0,-3.0 Z", r.s.toString());
        r = new Registro();
        Trazo.leer("M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18Z", r);
        igual("círculo izquierda", true, Math.abs(r.minX - 3) < 0.05);
        igual("círculo derecha", true, Math.abs(r.maxX - 21) < 0.05);
        igual("círculo abajo", true, Math.abs(r.maxY - 21) < 0.05);
        for (Glifos g : Glifos.TODOS.values()) {
            for (String d : new String[]{g.capa, g.trazo}) {
                r = new Registro();
                Trazo.leer(d, r);
                igual("glifo dentro del lienzo: " + g.clave, true,
                        r.minX >= 0 && r.minY >= 0 && r.maxX <= 24 && r.maxY <= 24);
            }
        }

        // Textos: riesgo 3
        igual("normal", "camara", Textos.normal("  CÁmara "));
        igual("sin tilde", true, Textos.puntos("Cámara", "camara") > 0);
        igual("segunda palabra", true, Textos.puntos("Google Maps", "map") > 0);
        igual("sin relación", 0, Textos.puntos("Notas", "xyz"));
        igual("prefijo gana", true, Textos.puntos("Mapas", "ma") > Textos.puntos("Alarma", "ma"));
        igual("consulta vacía", true, Textos.puntos("Notas", "  ") > 0);

        // Funciones
        igual("archivos", "archivos", Funciones.porPaquete("com.android.documentsui"));
        igual("grabadora", "grabadora", Funciones.porPaquete("org.lineageos.recorder"));
        igual("tienda", "tienda", Funciones.porPaquete("org.fdroid.fdroid"));
        igual("desconocida", null, Funciones.porPaquete("com.ejemplo.banco"));

        // Reparto
        Map<String, String> f = new HashMap<String, String>();
        f.put("navegador", "n/N"); f.put("notas", "t/T"); f.put("musica", "m/M");
        List<String> todas = new ArrayList<String>(Arrays.asList("a/A", "b/B", "m/M", "n/N", "t/T"));
        Reparto x = Reparto.inicial(f, todas);
        igual("inicio empieza por funciones", "n/N", x.lista(Reparto.INICIO).get(0));
        igual("ocio", Arrays.asList("m/M"), x.lista(Reparto.OCIO));
        igual("inicio rellena", true, x.lista(Reparto.INICIO).contains("a/A"));
        Set<String> vistos = new HashSet<String>(); boolean repe = false;
        for (String z : new String[]{Reparto.INICIO, Reparto.UTILIDADES, Reparto.OCIO})
            for (String c : x.lista(z)) repe |= !vistos.add(c);
        igual("sin repetidas fuera del dock", false, repe);
        // Riesgo 2
        igual("sin apps", 0, Reparto.inicial(new HashMap<String, String>(), new ArrayList<String>()).lista(Reparto.INICIO).size());
        List<String> muchas = new ArrayList<String>();
        for (int i = 0; i < 60; i++) muchas.add("p" + i + "/A");
        x = Reparto.inicial(new HashMap<String, String>(), muchas);
        igual("tope inicio", 8, x.lista(Reparto.INICIO).size());
        igual("tope dock", 4, x.lista(Reparto.DOCK).size());
        igual("tope carpeta", 6, x.lista(Reparto.OCIO).size());
        igual("llena no admite más", false, x.poner(Reparto.INICIO, "p59/A"));
        // Riesgo 1
        String borrada = x.lista(Reparto.INICIO).get(0);
        muchas.remove(borrada);
        x.limpiar(new HashSet<String>(muchas));
        igual("desinstalada fuera", false, x.lista(Reparto.INICIO).contains(borrada));
        igual("ahora cabe", true, x.poner(Reparto.INICIO, "p59/A"));
        igual("no se duplica", false, x.poner(Reparto.INICIO, "p59/A"));
        x.quitar(Reparto.INICIO, "p59/A");
        igual("quitar", false, x.lista(Reparto.INICIO).contains("p59/A"));
        igual("guardar y leer", x.texto(), Reparto.leer(x.texto()).texto());
        igual("texto dañado", 0, Reparto.leer("###").lista(Reparto.DOCK).size());

        // Paquetes de iconos: riesgo 4
        igual("componente", "com.a/com.a.Main", Textos.componente("ComponentInfo{com.a/com.a.Main}"));
        igual("componente corto", "com.a/com.a.Main", Textos.componente("ComponentInfo{com.a/.Main}"));
        igual("componente malo", null, Textos.componente("com.a"));
        igual("componente nulo", null, Textos.componente(null));

        System.out.println(total + " pruebas, " + fallos + " fallos");
        if (fallos > 0) System.exit(1);
    }
}
