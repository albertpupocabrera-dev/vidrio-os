package os.vidrio;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.*;
import android.util.LruCache;
import android.widget.ImageView;
import java.util.concurrent.*;

/** Dibuja los iconos con acabado de cristal y los guarda en una memoria limitada. */
final class Iconos {
    private final Context c;
    private volatile Paquete paquete;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private final LruCache<String, Bitmap> cache = new LruCache<String, Bitmap>(12 * 1024) {
        @Override protected int sizeOf(String k, Bitmap b) { return b.getByteCount() / 1024; }
    };

    Iconos(Context c) { this.c = c.getApplicationContext(); }

    void usar(Paquete p) { paquete = p; cache.evictAll(); }
    void vaciar() { cache.evictAll(); }
    void cerrar() { hilo.shutdownNow(); }

    /** Pone el icono en la vista; si no está listo, lo dibuja en segundo plano. */
    void poner(final App a, final int px, final ImageView v) {
        final String k = a.clave + "@" + px;
        v.setTag(k);
        Bitmap b = cache.get(k);
        v.setImageBitmap(b);
        if (b != null || hilo.isShutdown()) return;
        hilo.execute(new Runnable() {
            @Override public void run() {
                Bitmap ya = cache.get(k);
                final Bitmap n = ya != null ? ya : dibujar(a, px);
                cache.put(k, n);
                ui.post(new Runnable() {
                    @Override public void run() { if (k.equals(v.getTag())) v.setImageBitmap(n); }
                });
            }
        });
    }

    private Bitmap dibujar(App a, int px) {
        Bitmap b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas l = new Canvas(b);
        Paquete p = paquete;
        Drawable d = p == null ? null : p.de(a);
        if (d != null) { d.setBounds(0, 0, px, px); d.draw(l); return b; }
        Glifos g = a.funcion == null ? null : Glifos.TODOS.get(a.funcion);
        if (g != null) glifo(l, g, px);
        else {
            try { d = c.getPackageManager().getActivityIcon(a.componente); }
            catch (Exception e) { d = c.getPackageManager().getDefaultActivityIcon(); }
            recortado(l, d, px);
        }
        brillo(l, px);
        return b;
    }

    private static float radio(int px) { return px * 0.31f; }

    private static void glifo(Canvas l, Glifos g, int px) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        p.setShader(new LinearGradient(px * 0.4f, 0, px * 0.6f, px, g.claro, g.oscuro, Shader.TileMode.CLAMP));
        l.drawRoundRect(new RectF(0, 0, px, px), radio(px), radio(px), p);
        p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.WHITE);
        float lado = px * 0.64f;
        l.save();
        l.translate((px - lado) / 2, (px - lado) / 2);
        p.setAlpha(140);
        l.drawPath(Linea.camino(g.capa, lado / 24), p);
        p.setAlpha(255);
        p.setShadowLayer(px * 0.02f, 0, px * 0.015f, 0x4D0E0826);
        l.drawPath(Linea.camino(g.trazo, lado / 24), p);
        l.restore();
    }

    /** Icono de otra app, recortado a la misma forma que los propios. */
    private static void recortado(Canvas l, Drawable d, int px) {
        Bitmap t = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas q = new Canvas(t);
        Drawable fondo = capa(d, "getBackground"), frente = capa(d, "getForeground");
        if (fondo != null || frente != null) {
            int m = px / 4;
            for (Drawable x : new Drawable[]{fondo, frente})
                if (x != null) { x.setBounds(-m, -m, px + m, px + m); x.draw(q); }
        } else {
            q.drawColor(0xFFF1EEF8);
            int m = Math.round(px * 0.14f);
            d.setBounds(m, m, px - m, px - m);
            d.draw(q);
        }
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        p.setShader(new BitmapShader(t, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        l.drawRoundRect(new RectF(0, 0, px, px), radio(px), radio(px), p);
    }

    /** Capas de los iconos adaptables (Android 8 o posterior). */
    private static Drawable capa(Drawable d, String metodo) {
        if (!d.getClass().getName().equals("android.graphics.drawable.AdaptiveIconDrawable")) return null;
        try { return (Drawable) d.getClass().getMethod(metodo).invoke(d); }
        catch (Exception e) { return null; }
    }

    private static void brillo(Canvas l, int px) {
        float g = Math.max(1.5f, px * 0.02f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(g);
        p.setShader(new LinearGradient(0, 0, 0, px, new int[]{0x99FFFFFF, 0x1AFFFFFF, 0x26000000}, null, Shader.TileMode.CLAMP));
        l.drawRoundRect(new RectF(g / 2, g / 2, px - g / 2, px - g / 2), radio(px) - g / 2, radio(px) - g / 2, p);
    }
}
