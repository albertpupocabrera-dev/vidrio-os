package os.vidrio;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Fondo de colores difuminado. Se dibuja una vez en pequeño y se amplía, así casi no usa memoria. */
final class Fondo extends Drawable {
    private static final Object[][] MANCHAS = {
        {"M-80 60 C200 -60 420 120 380 330 S120 560 -80 480Z", 0xFFFF8A3D},
        {"M-80 470 C160 560 420 480 470 260 S640 -80 760 -80 L600 -80 C420 -40 430 260 330 380 S60 470 -80 420Z", 0xFFF2386B},
        {"M480 853 C520 600 760 640 900 480 S1120 120 1360 160 V420 C1160 420 1080 640 940 760 S700 860 660 940Z", 0xFF6A2BD9},
        {"M880 940 C940 720 1160 700 1360 520 V940Z", 0xFF0E63D6},
        {"M-80 700 C160 640 300 760 420 940 H-80Z", 0xFF8A1C86}};
    private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
    private Bitmap b;

    @Override protected void onBoundsChange(Rect r) {
        if (r.isEmpty()) return;
        int w = Math.max(1, r.width() / 8), h = Math.max(1, r.height() / 8);
        b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas l = new Canvas(b);
        l.drawColor(0xFF1A1145);
        Matrix m = new Matrix();
        m.setScale(w / 1280f, h / 853f);
        Paint q = new Paint(Paint.ANTI_ALIAS_FLAG);
        q.setMaskFilter(new BlurMaskFilter(Math.max(1f, Math.max(w, h) * 0.06f), BlurMaskFilter.Blur.NORMAL));
        for (Object[] x : MANCHAS) {
            Path c = Linea.camino((String) x[0], 1);
            c.transform(m);
            q.setColor((Integer) x[1]);
            l.drawPath(c, q);
        }
    }

    @Override public void draw(Canvas l) { if (b != null) l.drawBitmap(b, null, getBounds(), p); }
    @Override public void setAlpha(int a) { }
    @Override public void setColorFilter(ColorFilter f) { }
    @Override public int getOpacity() { return PixelFormat.OPAQUE; }
}
