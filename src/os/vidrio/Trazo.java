package os.vidrio;

/** Lee trazos SVG (M L H V C S A Z, absolutos y relativos) y los pasa a una pluma. */
final class Trazo {
    interface Pluma {
        void mover(float x, float y);
        void linea(float x, float y);
        void curva(float x1, float y1, float x2, float y2, float x, float y);
        void cerrar();
    }

    private final String s;
    private int i = 0;

    private Trazo(String s) { this.s = s; }

    static void leer(String d, Pluma p) { new Trazo(d).recorrer(p); }

    private void saltar() {
        while (i < s.length() && (s.charAt(i) == ' ' || s.charAt(i) == ',' || s.charAt(i) == '\n')) i++;
    }

    private boolean hayNumero() {
        saltar();
        if (i >= s.length()) return false;
        char c = s.charAt(i);
        return c == '-' || c == '.' || c == '+' || (c >= '0' && c <= '9');
    }

    private float num() {
        saltar();
        int ini = i;
        boolean punto = false;
        if (i < s.length() && (s.charAt(i) == '-' || s.charAt(i) == '+')) i++;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '.') { if (punto) break; punto = true; }
            else if (c < '0' || c > '9') break;
            i++;
        }
        return Float.parseFloat(s.substring(ini, i));
    }

    private boolean marca() {
        saltar();
        return s.charAt(i++) == '1';
    }

    private void recorrer(Pluma p) {
        float x = 0, y = 0, x0 = 0, y0 = 0, cx = 0, cy = 0;
        char orden = 'M';
        while (true) {
            saltar();
            if (i >= s.length()) return;
            char c = s.charAt(i);
            if (Character.isLetter(c)) { orden = c; i++; }
            else if (!hayNumero()) throw new IllegalArgumentException("Trazo no válido: " + s);
            boolean rel = Character.isLowerCase(orden);
            float bx = rel ? x : 0, by = rel ? y : 0;
            char o = Character.toUpperCase(orden);
            boolean curva = false;
            switch (o) {
                case 'M':
                    x = bx + num(); y = by + num(); x0 = x; y0 = y;
                    p.mover(x, y);
                    orden = rel ? 'l' : 'L';
                    break;
                case 'L': x = bx + num(); y = by + num(); p.linea(x, y); break;
                case 'H': x = bx + num(); p.linea(x, y); break;
                case 'V': y = by + num(); p.linea(x, y); break;
                case 'C':
                case 'S': {
                    float x1 = 2 * x - cx, y1 = 2 * y - cy;
                    if (o == 'C') { x1 = bx + num(); y1 = by + num(); }
                    float x2 = bx + num(), y2 = by + num();
                    x = bx + num(); y = by + num();
                    p.curva(x1, y1, x2, y2, x, y);
                    cx = x2; cy = y2; curva = true;
                    break;
                }
                case 'A': {
                    float rx = num(), ry = num(), giro = num();
                    boolean grande = marca(), horario = marca();
                    float nx = bx + num(), ny = by + num();
                    arco(p, x, y, rx, ry, giro, grande, horario, nx, ny);
                    x = nx; y = ny;
                    break;
                }
                case 'Z': p.cerrar(); x = x0; y = y0; break;
                default: throw new IllegalArgumentException("Orden desconocida: " + orden);
            }
            if (!curva) { cx = x; cy = y; }
        }
    }

    /** Arco elíptico convertido en curvas de Bézier de 90 grados como máximo. */
    private static void arco(Pluma p, double x1, double y1, double rx, double ry, double giro,
                             boolean grande, boolean horario, double x2, double y2) {
        if (rx == 0 || ry == 0) { p.linea((float) x2, (float) y2); return; }
        if (x1 == x2 && y1 == y2) return;
        rx = Math.abs(rx); ry = Math.abs(ry);
        double f = Math.toRadians(giro), cos = Math.cos(f), sen = Math.sin(f);
        double dx = (x1 - x2) / 2, dy = (y1 - y2) / 2;
        double xp = cos * dx + sen * dy, yp = -sen * dx + cos * dy;
        double l = xp * xp / (rx * rx) + yp * yp / (ry * ry);
        if (l > 1) { rx *= Math.sqrt(l); ry *= Math.sqrt(l); }
        double num = rx * rx * ry * ry - rx * rx * yp * yp - ry * ry * xp * xp;
        double k = Math.sqrt(Math.max(0, num / (rx * rx * yp * yp + ry * ry * xp * xp)));
        if (grande == horario) k = -k;
        double cxp = k * rx * yp / ry, cyp = -k * ry * xp / rx;
        double cx = cos * cxp - sen * cyp + (x1 + x2) / 2, cy = sen * cxp + cos * cyp + (y1 + y2) / 2;
        double a = Math.atan2((yp - cyp) / ry, (xp - cxp) / rx);
        double b = Math.atan2((-yp - cyp) / ry, (-xp - cxp) / rx);
        double d = b - a;
        if (horario && d < 0) d += 2 * Math.PI;
        if (!horario && d > 0) d -= 2 * Math.PI;
        int n = Math.max(1, (int) Math.ceil(Math.abs(d) / (Math.PI / 2) - 1e-6));
        double paso = d / n, t = 4.0 / 3 * Math.tan(paso / 4);
        for (int j = 0; j < n; j++) {
            double u = a + j * paso, v = u + paso;
            double ax = Math.cos(u) - t * Math.sin(u), ay = Math.sin(u) + t * Math.cos(u);
            double ex = Math.cos(v) + t * Math.sin(v), ey = Math.sin(v) - t * Math.cos(v);
            double fx = Math.cos(v), fy = Math.sin(v);
            p.curva(px(cx, rx, ry, cos, sen, ax, ay), py(cy, rx, ry, cos, sen, ax, ay),
                    px(cx, rx, ry, cos, sen, ex, ey), py(cy, rx, ry, cos, sen, ex, ey),
                    px(cx, rx, ry, cos, sen, fx, fy), py(cy, rx, ry, cos, sen, fx, fy));
        }
    }

    private static float px(double c, double rx, double ry, double cos, double sen, double x, double y) {
        return (float) (c + cos * rx * x - sen * ry * y);
    }

    private static float py(double c, double rx, double ry, double cos, double sen, double x, double y) {
        return (float) (c + sen * rx * x + cos * ry * y);
    }
}
