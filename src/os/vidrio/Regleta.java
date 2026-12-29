package os.vidrio;

import android.content.Context;
import android.graphics.*;
import android.view.*;

/** Control ancho que se arrastra con el dedo: brillo y volumen. */
final class Regleta extends View {
    interface Cambio { boolean nuevo(float valor); }

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path forma = new Path();
    private final Linea icono;
    private final String nombre;
    private final Cambio cambio;
    private final float u;
    private float valor;

    Regleta(Context c, String nombre, String dibujo, float u, Cambio cambio) {
        super(c);
        this.nombre = nombre; this.cambio = cambio; this.u = u;
        icono = new Linea(dibujo, Color.WHITE, false);
        p.setTypeface(Vistas.MEDIA);
        p.setTextSize(18 * u);
    }

    void valor(float v) {
        valor = Math.max(0, Math.min(1, v));
        setContentDescription(nombre + ", " + Math.round(valor * 100) + " %");
        invalidate();
    }

    @Override protected void onSizeChanged(int w, int h, int a, int b) {
        forma.reset();
        forma.addRoundRect(new RectF(0, 0, w, h), 30 * u, 30 * u, Path.Direction.CW);
        int l = Math.round(26 * u), x = Math.round(24 * u);
        icono.setBounds(x, (h - l) / 2, x + l, (h + l) / 2);
    }

    @Override protected void onDraw(Canvas l) {
        l.save();
        l.clipPath(forma);
        l.drawColor(Vistas.CRISTAL);
        p.setColor(0x4DFFFFFF);
        l.drawRect(0, 0, getWidth() * valor, getHeight(), p);
        l.restore();
        icono.draw(l);
        p.setColor(Color.WHITE);
        float y = getHeight() / 2f - (p.ascent() + p.descent()) / 2;
        p.setTextAlign(Paint.Align.LEFT);
        l.drawText(nombre, 66 * u, y, p);
        p.setTextAlign(Paint.Align.RIGHT);
        l.drawText(Math.round(valor * 100) + " %", getWidth() - 24 * u, y, p);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        int a = e.getActionMasked();
        if (a == MotionEvent.ACTION_DOWN) getParent().requestDisallowInterceptTouchEvent(true);
        if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_MOVE) {
            float v = Math.max(0, Math.min(1, e.getX() / Math.max(1, getWidth())));
            if (!cambio.nuevo(v)) return false;
            valor(v);
        }
        return true;
    }
}
