package os.vidrio;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;

/** Piezas comunes de la interfaz. */
final class Vistas {
    static final int TINTA = 0xFF17122E, AMBAR = 0xFFF0A45C, NOCHE = 0xFF1B1440;
    static final int CRISTAL = 0x2BFFFFFF, BORDE = 0x57FFFFFF;
    static final Typeface MEDIA = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    private Vistas() {}

    static GradientDrawable cristal(int color, float radio, int borde) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radio);
        if (borde != 0) g.setStroke(2, borde);
        return g;
    }

    static TextView texto(Context c, String t, float px, int color, boolean fuerte) {
        TextView v = new TextView(c);
        v.setText(t);
        v.setTextSize(TypedValue.COMPLEX_UNIT_PX, px);
        v.setTextColor(color);
        v.setIncludeFontPadding(false);
        if (fuerte) v.setTypeface(MEDIA);
        return v;
    }

    static TextView unaLinea(TextView v) {
        v.setSingleLine(true);
        v.setEllipsize(TextUtils.TruncateAt.END);
        return v;
    }

    static LinearLayout caja(Context c, boolean vertical) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        l.setClipChildren(false);
        l.setClipToPadding(false);
        return l;
    }

    static LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }

    static LinearLayout.LayoutParams peso(int h) { return new LinearLayout.LayoutParams(0, h, 1); }

    static LinearLayout.LayoutParams izq(LinearLayout.LayoutParams p, int m) { p.leftMargin = m; return p; }

    static LinearLayout.LayoutParams arriba(LinearLayout.LayoutParams p, int m) { p.topMargin = m; return p; }

    static ImageView boton(Context c, String dibujo, int color, boolean relleno, Drawable fondo, int margen, String nombre) {
        ImageView v = new ImageView(c);
        v.setImageDrawable(new Linea(dibujo, color, relleno));
        v.setScaleType(ImageView.ScaleType.FIT_XY);
        v.setPadding(margen, margen, margen, margen);
        v.setBackground(fondo);
        v.setContentDescription(nombre);
        pulsable(v);
        return v;
    }

    /** Se encoge un poco al tocar. */
    static void pulsable(View v) {
        v.setClickable(true);
        v.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View x, MotionEvent e) {
                int a = e.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) x.animate().scaleX(0.92f).scaleY(0.92f).setDuration(90).start();
                else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL)
                    x.animate().scaleX(1).scaleY(1).setDuration(160).start();
                return false;
            }
        });
    }
}
