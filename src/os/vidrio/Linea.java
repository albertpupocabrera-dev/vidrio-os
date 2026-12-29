package os.vidrio;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Un dibujo de línea o relleno en un lienzo de 24, a cualquier tamaño. */
final class Linea extends Drawable {
    static final String LUPA = "M10.5 4a6.5 6.5 0 1 0 0 13 6.5 6.5 0 0 0 0-13ZM15.5 15.500L20 20",
        CONTROLES = "M4 8h7M17 8h3M4 16h3M13 16h7M14 5.500a2.500 2.500 0 1 0 0 5 2.500 2.500 0 0 0 0-5ZM10 13.500a2.500 2.500 0 1 0 0 5 2.500 2.500 0 0 0 0-5Z",
        CERRAR = "M6 6l12 12M18 6L6 18",
        WIFI = "M3 9a14 14 0 0 1 18 0M6.500 13a9 9 0 0 1 11 0M10 17a3.500 3.500 0 0 1 4 0",
        BLUETOOTH = "M7 7.500l10 9L12 21V3l5 4.500-10 9",
        GIRO = "M4 12a8 8 0 0 1 14-5.300L20 9M20 4v5h-5M20 12a8 8 0 0 1-14 5.300L4 15M4 20v-5h5",
        AHORRO = "M3 8h15v8H3ZM21 11v2M6.500 12h4",
        LUNA = "M20 14.500A8.500 8.500 0 1 1 9.500 4 7 7 0 0 0 20 14.500Z",
        AVION = "M12 3v18M12 9l9 5M12 9l-9 5M12 18l3.500 2.500M12 18l-3.500 2.500",
        SOL = "M12 8a4 4 0 1 0 0 8 4 4 0 0 0 0-8ZM12 2.500v2M12 19.500v2M2.500 12h2M19.500 12h2M5.300 5.300l1.400 1.400M17.300 17.300l1.400 1.400M5.300 18.700l1.400-1.400M17.300 6.700l1.400-1.400",
        VOLUMEN = "M4 9.500v5h3.500L12 18.500v-13L7.500 9.500ZM15.500 9a4.200 4.200 0 0 1 0 6M18 6.500a8 8 0 0 1 0 11",
        PAUSA = "M7 5h3.500v14H7ZM13.500 5H17v14h-3.500Z",
        SEGUIR = "M8 5l11 7-11 7Z",
        SIGUIENTE = "M5 5l9 7-9 7ZM16 5h3v14h-3Z",
        ANTERIOR = "M19 5l-9 7 9 7ZM5 5h3v14H5Z";

    private final String d;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Path camino;

    Linea(String d, int color, boolean relleno) {
        this.d = d;
        p.setColor(color);
        if (!relleno) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
        }
    }

    static Path camino(String d, final float e) {
        final Path r = new Path();
        r.setFillType(Path.FillType.EVEN_ODD);
        Trazo.leer(d, new Trazo.Pluma() {
            @Override public void mover(float x, float y) { r.moveTo(x * e, y * e); }
            @Override public void linea(float x, float y) { r.lineTo(x * e, y * e); }
            @Override public void curva(float a, float b, float c, float d, float x, float y) {
                r.cubicTo(a * e, b * e, c * e, d * e, x * e, y * e);
            }
            @Override public void cerrar() { r.close(); }
        });
        return r;
    }

    @Override protected void onBoundsChange(Rect b) {
        float lado = Math.min(b.width(), b.height());
        camino = camino(d, lado / 24);
        camino.offset(b.left + (b.width() - lado) / 2, b.top + (b.height() - lado) / 2);
        p.setStrokeWidth(lado / 12);
    }

    @Override public void draw(Canvas l) { if (camino != null) l.drawPath(camino, p); }
    @Override public void setAlpha(int a) { p.setAlpha(a); }
    @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
