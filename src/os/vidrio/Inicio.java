package os.vidrio;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

/** Pantalla de inicio. */
public class Inicio extends Activity {
    Apps apps = new Apps();
    Iconos iconos;
    private Reparto reparto = Reparto.leer("");
    private SharedPreferences datos;
    private Raiz raiz;
    private Cajon cajon;
    private Panel panel;
    private TextView hora, fecha, bateria, memoria;
    private View barraBateria, barraMemoria;
    private int nivel = -1, tinta, tarjeta;
    private float u = 1;
    private int margenArriba, margenAbajo, margenIzq, margenDer;
    private boolean cargado, viva;
    private final Handler ui = new Handler(Looper.getMainLooper());

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        datos = getSharedPreferences("vidrio", MODE_PRIVATE);
        guardarFallos();
        viva = true;
        iconos = new Iconos(this);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        raiz = new Raiz();
        raiz.setBackground(new Fondo());
        setContentView(raiz);
        IntentFilter f = new IntentFilter(Intent.ACTION_PACKAGE_ADDED);
        f.addAction(Intent.ACTION_PACKAGE_REMOVED);
        f.addAction(Intent.ACTION_PACKAGE_CHANGED);
        f.addDataScheme("package");
        registerReceiver(cambios, f);
        cargar();
        contarFallo();
    }

    @Override protected void onDestroy() {
        viva = false;
        unregisterReceiver(cambios);
        ui.removeCallbacksAndMessages(null);
        iconos.cerrar();
        super.onDestroy();
    }

    @Override protected void onStart() {
        super.onStart();
        IntentFilter f = new IntentFilter(Intent.ACTION_TIME_TICK);
        f.addAction(Intent.ACTION_TIME_CHANGED);
        f.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        f.addAction(Intent.ACTION_BATTERY_CHANGED);
        registerReceiver(pulso, f);
        actualizar();
    }

    /** Con la pantalla apagada no queda nada trabajando. */
    @Override protected void onStop() { unregisterReceiver(pulso); super.onStop(); }

    @Override protected void onResume() { super.onResume(); if (panel != null) panel.refrescar(); }

    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); cerrar(); }

    @Override public void onBackPressed() { cerrar(); }

    @Override public void onConfigurationChanged(Configuration c) { super.onConfigurationChanged(c); reconstruir(); }

    @Override public void onTrimMemory(int n) { super.onTrimMemory(n); if (n >= TRIM_MEMORY_BACKGROUND) iconos.vaciar(); }

    private final BroadcastReceiver pulso = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            if (Intent.ACTION_BATTERY_CHANGED.equals(i.getAction())) {
                int max = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                nivel = max <= 0 ? -1 : 100 * i.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) / max;
            }
            actualizar();
        }
    };

    private final BroadcastReceiver cambios = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            if (!i.getBooleanExtra(Intent.EXTRA_REPLACING, false)) cargar();
        }
    };

    // ---- Apps ----

    private void cargar() {
        final String nombrePaquete = datos.getString("paquete", null);
        new Thread(new Runnable() {
            @Override public void run() {
                final Apps a = Apps.cargar(getApplicationContext());
                final Paquete p = Paquete.abrir(getApplicationContext(), nombrePaquete);
                ui.post(new Runnable() {
                    @Override public void run() {
                        if (!viva) return;
                        apps = a;
                        iconos.usar(p);
                        String t = datos.getString("reparto", null);
                        reparto = t == null ? Reparto.inicial(a.funciones, a.claves()) : Reparto.leer(t);
                        if (!a.todas.isEmpty()) { reparto.limpiar(a.porClave.keySet()); guardar(); }
                        cargado = true;
                        construir();
                    }
                });
            }
        }, "apps").start();
    }

    private void guardar() { datos.edit().putString("reparto", reparto.texto()).apply(); }

    void abrir(App a) {
        lanzar(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(a.componente)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
        cerrar();
    }

    boolean lanzar(Intent i) {
        try { startActivity(i); return true; }
        catch (Exception e) { aviso("No se puede abrir"); return false; }
    }

    /** Abre la primera de estas pantallas de ajustes que exista. */
    void ajuste(String... acciones) {
        for (String a : acciones) {
            try { startActivity(new Intent(a)); return; } catch (Exception e) { /* probar la siguiente */ }
        }
        lanzar(new Intent(Settings.ACTION_SETTINGS));
    }

    void aviso(String t) { Toast.makeText(this, t, Toast.LENGTH_LONG).show(); }

    // ---- Menús ----

    void menuApp(final App a, final String zona) {
        final List<String> n = new ArrayList<String>();
        if (zona != null) n.add("Quitar de aquí");
        for (String z : Reparto.ZONAS) if (!z.equals(zona) && !reparto.lista(z).contains(a.clave)) n.add("Añadir a " + nombre(z));
        n.add("Información de la app");
        n.add("Desinstalar");
        new AlertDialog.Builder(this).setTitle(a.nombre).setItems(n.toArray(new String[0]), new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                String e = n.get(i);
                Uri p = Uri.parse("package:" + a.componente.getPackageName());
                if (e.startsWith("Quitar")) reparto.quitar(zona, a.clave);
                else if (e.startsWith("Info")) { lanzar(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, p)); return; }
                else if (e.startsWith("Desin")) { lanzar(new Intent(Intent.ACTION_DELETE, p)); return; }
                else for (String z : Reparto.ZONAS) if (e.equals("Añadir a " + nombre(z))) {
                    if (!reparto.poner(z, a.clave)) { aviso("No cabe en " + nombre(z) + ". Quita antes otra app"); return; }
                    aviso("Añadida a " + nombre(z));
                }
                guardar();
                construirDetras();
            }
        }).show();
    }

    private String nombre(String z) {
        String base = z.equals(Reparto.INICIO) ? "Inicio" : z.equals(Reparto.DOCK) ? "Dock"
                : z.equals(Reparto.OCIO) ? "Ocio" : "Utilidades";
        return datos.getString("nombre_" + z, base);
    }

    private void menuFondo() {
        new AlertDialog.Builder(this).setTitle("Vidrio").setItems(new String[]{"Paquete de iconos", "Usar Vidrio como inicio",
                "Ajustes del sistema", "Restaurar la pantalla de inicio"}, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                if (i == 0) menuPaquetes();
                else if (i == 1) ajuste(Settings.ACTION_HOME_SETTINGS);
                else if (i == 2) ajuste(Settings.ACTION_SETTINGS);
                else confirmarRestaurar();
            }
        }).show();
    }

    private void confirmarRestaurar() {
        new AlertDialog.Builder(this).setMessage("¿Volver a la distribución inicial? Se pierden tus cambios en inicio, dock y carpetas.")
                .setNegativeButton("Cancelar", null).setPositiveButton("Restaurar", new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                datos.edit().remove("reparto").remove("nombre_" + Reparto.UTILIDADES).remove("nombre_" + Reparto.OCIO).apply();
                cargar();
            }
        }).show();
    }

    private void menuPaquetes() {
        final Map<String, String> m = Paquete.instalados(getPackageManager());
        final List<String> n = new ArrayList<String>(m.keySet());
        n.add(0, "Iconos de Vidrio");
        if (m.isEmpty()) aviso("No hay paquetes de iconos instalados");
        new AlertDialog.Builder(this).setTitle("Paquete de iconos").setItems(n.toArray(new String[0]), new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                datos.edit().putString("paquete", i == 0 ? null : m.get(n.get(i))).apply();
                cargar();
            }
        }).show();
    }

    private void cambiarNombre(final String z) {
        final EditText e = new EditText(this);
        e.setText(nombre(z));
        e.setSingleLine(true);
        new AlertDialog.Builder(this).setTitle("Nombre de la carpeta").setView(e).setNegativeButton("Cancelar", null)
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                String t = e.getText().toString().trim();
                if (!t.isEmpty()) { datos.edit().putString("nombre_" + z, t).apply(); construirDetras(); }
            }
        }).show();
    }

    private void claude() {
        Intent i = getPackageManager().getLaunchIntentForPackage("com.anthropic.claude");
        if (i != null) { lanzar(i); return; }
        new AlertDialog.Builder(this).setTitle("Claude")
                .setMessage("El asistente integrado llega en la próxima fase. Si instalas la app de Claude, este botón la abrirá.")
                .setPositiveButton("Entendido", null).show();
    }

    // ---- Capas ----

    private void entrar(final View v, boolean desdeArriba) {
        v.setPadding(margenIzq, margenArriba, margenDer, margenAbajo);
        raiz.addView(v, new FrameLayout.LayoutParams(-1, -1));
        View c = raiz.getChildAt(0);
        if (c != v) c.setVisibility(View.INVISIBLE);
        v.setAlpha(0);
        v.setTranslationY((desdeArriba ? -36 : 60) * u);
        v.animate().alpha(1).translationY(0).setDuration(280).setInterpolator(new android.view.animation.DecelerateInterpolator(2)).start();
    }

    private void abrirCajon(boolean buscar) {
        if (!cargado || cajon != null || panel != null) return;
        cajon = new Cajon(this, u, raiz.getWidth() - margenIzq - margenDer);
        entrar(cajon, buscar);
        if (buscar) cajon.escribir();
    }

    private void abrirPanel() {
        if (cajon != null || panel != null) return;
        panel = new Panel(this, u, raiz.getWidth() - margenIzq - margenDer);
        entrar(panel, true);
    }

    void cerrar() {
        if (cajon != null) { cajon.ocultarTeclado(); raiz.removeView(cajon); cajon = null; }
        if (panel != null) { raiz.removeView(panel); panel = null; }
        if (raiz.getChildCount() > 0) raiz.getChildAt(0).setVisibility(View.VISIBLE);
        if (pendiente) { pendiente = false; reconstruir(); }
    }

    // ---- Construcción ----

    private final Runnable construccion = new Runnable() { @Override public void run() { construir(); } };

    private void reconstruir() { ui.removeCallbacks(construccion); ui.post(construccion); }

    /** Rehace el inicio sin cerrar la lista de apps. */
    private void construirDetras() { if (cajon == null) construir(); else pendiente = true; }

    private boolean pendiente;

    private int e(float v) { return Math.round(v * u); }

    private void construir() {
        int w = raiz.getWidth() - margenIzq - margenDer, h = raiz.getHeight() - margenArriba - margenAbajo;
        if (w <= 0 || h <= 0) return;
        cerrarSinReconstruir();
        boolean noche = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        tinta = noche ? Color.WHITE : Vistas.TINTA;
        tarjeta = noche ? 0x99201848 : 0xC7FFFFFF;
        raiz.removeAllViews();
        FrameLayout c = new FrameLayout(this);
        c.setPadding(margenIzq, margenArriba, margenDer, margenAbajo);
        c.setClipChildren(false);
        c.setClipToPadding(false);
        raiz.addView(c, new FrameLayout.LayoutParams(-1, -1));
        if (w > h) apaisado(c, w, h); else vertical(c, w, h);
        actualizar();
    }

    private void cerrarSinReconstruir() { pendiente = false; cerrar(); }

    private void apaisado(FrameLayout c, int w, int h) {
        u = Math.min(w / 1280f, h / 805f);
        int x = Math.round((w - 1280 * u) / 2);
        LinearLayout l = Vistas.caja(this, true);
        l.addView(reloj(104, 28), Vistas.lp(-1, -2));
        LinearLayout f = Vistas.caja(this, false);
        f.addView(medidor(true, 40), Vistas.peso(e(166)));
        f.addView(medidor(false, 40), Vistas.izq(Vistas.peso(e(166)), e(20)));
        l.addView(f, Vistas.arriba(Vistas.lp(-1, -2), e(20)));
        l.addView(buscador(), Vistas.arriba(Vistas.lp(-1, e(72)), e(20)));
        c.addView(l, lugar(e(400), x + e(56), e(32)));
        c.addView(zonaApps(96, 74, 17, 24), lugar(e(680), x + e(540), e(26)));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        p.bottomMargin = e(24);
        c.addView(dock(72, 16, 14), p);
    }

    private void vertical(FrameLayout c, int w, int h) {
        u = Math.min(w / 412f, h / 760f);
        int ancho = Math.min(w, e(412));
        LinearLayout l = Vistas.caja(this, true);
        l.setPadding(e(18), e(10), e(18), e(12));
        l.addView(reloj(72, 18), Vistas.lp(-1, -2));
        LinearLayout f = Vistas.caja(this, false);
        f.addView(medidor(true, 26), Vistas.peso(e(104)));
        f.addView(medidor(false, 26), Vistas.izq(Vistas.peso(e(104)), e(12)));
        l.addView(f, Vistas.arriba(Vistas.lp(-1, -2), e(12)));
        l.addView(buscador(), Vistas.arriba(Vistas.lp(-1, e(54)), e(12)));
        l.addView(zonaApps(58, 42, 13, 12), Vistas.arriba(Vistas.lp(-1, -2), e(16)));
        ScrollView s = new ScrollView(this);
        s.setVerticalScrollBarEnabled(false);
        s.setClipToPadding(false);
        s.setPadding(0, 0, 0, e(88));
        s.addView(l);
        c.addView(s, new FrameLayout.LayoutParams(ancho, -1, Gravity.CENTER_HORIZONTAL));
        raiz.rollo = s;
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        p.bottomMargin = e(10);
        c.addView(dock(48, 9, 10), p);
    }

    private static FrameLayout.LayoutParams lugar(int w, int x, int y) {
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(w, -2);
        p.leftMargin = x; p.topMargin = y;
        return p;
    }

    private View reloj(float tam, float margen) {
        LinearLayout l = Vistas.caja(this, true);
        l.setPadding(e(margen), e(margen), e(margen), e(margen));
        l.setBackground(Vistas.cristal(tarjeta, e(34), 0x8CFFFFFF));
        hora = Vistas.unaLinea(Vistas.texto(this, "", e(tam), tinta, true));
        hora.setLetterSpacing(-0.04f);
        l.addView(hora);
        fecha = Vistas.unaLinea(Vistas.texto(this, "", e(tam > 90 ? 20 : 16), tinta, false));
        l.addView(fecha, Vistas.arriba(Vistas.lp(-1, -2), e(8)));
        return l;
    }

    private View medidor(boolean esBateria, float tam) {
        LinearLayout l = Vistas.caja(this, true);
        l.setGravity(Gravity.CENTER_VERTICAL);
        int m = e(tam > 30 ? 24 : 16);
        l.setPadding(m, 0, m, 0);
        int color = esBateria ? tinta : Color.WHITE;
        l.setBackground(Vistas.cristal(esBateria ? tarjeta : 0xB81B1440, e(tam > 30 ? 34 : 28), esBateria ? 0x8CFFFFFF : 0x47FFFFFF));
        l.addView(Vistas.texto(this, esBateria ? "Batería" : "Memoria libre", e(tam > 30 ? 16 : 14), color, true));
        TextView v = Vistas.unaLinea(Vistas.texto(this, "–", e(tam), color, true));
        l.addView(v, Vistas.arriba(Vistas.lp(-1, -2), e(tam / 3)));
        FrameLayout b = new FrameLayout(this);
        b.setBackground(Vistas.cristal(esBateria ? 0x2E17122E : 0x40FFFFFF, e(6), 0));
        View lleno = new View(this);
        lleno.setPivotX(0);
        lleno.setBackground(Vistas.cristal(esBateria ? (tinta == Color.WHITE ? Vistas.AMBAR : 0xFF4331A8) : Vistas.AMBAR, e(6), 0));
        b.addView(lleno, new FrameLayout.LayoutParams(-1, -1));
        l.addView(b, Vistas.arriba(Vistas.lp(-1, e(tam > 30 ? 12 : 8)), e(tam / 3)));
        if (esBateria) { bateria = v; barraBateria = lleno; } else { memoria = v; barraMemoria = lleno; }
        return l;
    }

    private View buscador() {
        LinearLayout l = Vistas.caja(this, false);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setPadding(e(22), 0, e(22), 0);
        l.setBackground(Vistas.cristal(tarjeta, e(36), 0x8CFFFFFF));
        l.addView(Vistas.texto(this, "Buscar apps", e(17), tinta, false), Vistas.peso(-2));
        ImageView v = new ImageView(this);
        v.setImageDrawable(new Linea(Linea.LUPA, tinta, false));
        v.setScaleType(ImageView.ScaleType.FIT_XY);
        l.addView(v, Vistas.lp(e(24), e(24)));
        Vistas.pulsable(l);
        l.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View x) { abrirCajon(true); } });
        return l;
    }

    private View zonaApps(float grande, float chico, float letra, float hueco) {
        LinearLayout l = Vistas.caja(this, true);
        List<String> n = reparto.lista(Reparto.INICIO);
        for (int i = 0; i < n.size(); i += 4) {
            LinearLayout f = Vistas.caja(this, false);
            for (int j = i; j < i + 4; j++)
                f.addView(j < n.size() ? conNombre(n.get(j), grande, letra) : new View(this), Vistas.peso(j < n.size() ? -2 : 1));
            l.addView(f, Vistas.arriba(Vistas.lp(-1, -2), i == 0 ? 0 : e(hueco)));
        }
        LinearLayout f = Vistas.caja(this, false);
        f.addView(carpeta(Reparto.UTILIDADES, chico, letra), Vistas.peso(-2));
        f.addView(carpeta(Reparto.OCIO, chico, letra), Vistas.izq(Vistas.peso(-2), e(hueco)));
        l.addView(f, Vistas.arriba(Vistas.lp(-1, -2), e(hueco)));
        return l;
    }

    private View conNombre(String clave, float tam, float letra) {
        LinearLayout l = Vistas.caja(this, true);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        l.addView(icono(clave, tam, Reparto.INICIO), Vistas.lp(e(tam), e(tam)));
        App a = apps.porClave.get(clave);
        l.addView(rotulo(a == null ? "" : a.nombre, letra), Vistas.arriba(Vistas.lp(-1, -2), e(8)));
        return l;
    }

    private TextView rotulo(String t, float letra) {
        TextView v = Vistas.unaLinea(Vistas.texto(this, t, e(letra), Color.WHITE, true));
        v.setGravity(Gravity.CENTER);
        v.setPadding(e(3), 0, e(3), 0);
        v.setShadowLayer(e(4), 0, e(1), 0x660E0826);
        return v;
    }

    private View icono(String clave, float tam, final String zona) {
        ImageView v = new ImageView(this);
        final App a = apps.porClave.get(clave);
        if (a == null) return v;
        iconos.poner(a, e(tam), v);
        v.setContentDescription(a.nombre);
        Vistas.pulsable(v);
        v.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View x) { abrir(a); } });
        v.setOnLongClickListener(new View.OnLongClickListener() {
            @Override public boolean onLongClick(View x) { menuApp(a, zona); return true; }
        });
        return v;
    }

    private View carpeta(final String zona, float tam, float letra) {
        LinearLayout l = Vistas.caja(this, true);
        LinearLayout c = Vistas.caja(this, true);
        int m = e(tam > 60 ? 20 : 14), hueco = e(tam > 60 ? 16 : 10);
        c.setPadding(m, m, m, m);
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.setMinimumHeight(2 * m + 2 * e(tam) + hueco);
        c.setBackground(Vistas.cristal(0x3DFFFFFF, e(tam > 60 ? 38 : 28), 0x66FFFFFF));
        List<String> n = reparto.lista(zona);
        if (n.isEmpty()) {
            TextView t = Vistas.texto(this, "Carpeta vacía", e(letra), Color.WHITE, false);
            t.setGravity(Gravity.CENTER);
            c.addView(t, Vistas.lp(-1, -2));
        }
        for (int i = 0; i < n.size(); i += 3) {
            LinearLayout f = Vistas.caja(this, false);
            for (int j = i; j < i + 3; j++) {
                FrameLayout q = new FrameLayout(this);
                q.setClipChildren(false);
                if (j < n.size()) q.addView(icono(n.get(j), tam, zona), new FrameLayout.LayoutParams(e(tam), e(tam), Gravity.CENTER));
                f.addView(q, Vistas.peso(e(tam)));
            }
            c.addView(f, Vistas.arriba(Vistas.lp(-1, -2), i == 0 ? 0 : hueco));
        }
        l.addView(c, Vistas.lp(-1, -2));
        TextView t = rotulo(nombre(zona), letra);
        t.setPadding(0, e(8), 0, e(6));
        t.setOnLongClickListener(new View.OnLongClickListener() {
            @Override public boolean onLongClick(View x) { cambiarNombre(zona); return true; }
        });
        l.addView(t, Vistas.lp(-1, -2));
        return l;
    }

    private View dock(float tam, float hueco, float margen) {
        LinearLayout l = Vistas.caja(this, false);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setPadding(e(margen), e(margen), e(margen), e(margen));
        l.setBackground(Vistas.cristal(0x4DFFFFFF, e(tam * 0.31f + margen), 0x80FFFFFF));
        for (String c : reparto.lista(Reparto.DOCK)) {
            LinearLayout.LayoutParams p = Vistas.lp(e(tam), e(tam));
            p.rightMargin = e(hueco);
            l.addView(icono(c, tam, Reparto.DOCK), p);
        }
        TextView t = Vistas.texto(this, "Claude", e(tam > 60 ? 19 : 15), Vistas.TINTA, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(e(tam > 60 ? 24 : 12), 0, e(tam > 60 ? 24 : 12), 0);
        t.setBackground(Vistas.cristal(Vistas.AMBAR, e(tam * 0.34f), 0));
        Vistas.pulsable(t);
        t.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View x) { claude(); } });
        l.addView(t, Vistas.lp(-2, e(tam)));
        View b = Vistas.boton(this, Linea.CONTROLES, Color.WHITE, false, Vistas.cristal(Vistas.NOCHE, e(tam * 0.34f), 0), e(tam * 0.26f), "Panel de control");
        b.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View x) { abrirPanel(); } });
        l.addView(b, Vistas.izq(Vistas.lp(e(tam), e(tam)), e(hueco)));
        return l;
    }

    private void actualizar() {
        if (hora == null) return;
        Date d = new Date();
        Locale es = new Locale("es");
        hora.setText(DateFormat.format(DateFormat.is24HourFormat(this) ? "H:mm" : "h:mm", d));
        String f = new java.text.SimpleDateFormat("EEEE, d 'de' MMMM", es).format(d);
        fecha.setText(f.substring(0, 1).toUpperCase(es) + f.substring(1));
        bateria.setText(nivel < 0 ? "–" : nivel + " %");
        barraBateria.setScaleX(Math.max(0, nivel) / 100f);
        ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo();
        ((ActivityManager) getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(m);
        float libre = m.availMem / (float) Math.max(1, m.totalMem);
        memoria.setText(m.availMem >= 1L << 30 ? String.format(es, "%.1f GB", m.availMem / (float) (1 << 30)) : (m.availMem >> 20) + " MB");
        barraMemoria.setScaleX(Math.min(1, libre));
    }

    // ---- Gestos ----

    private final class Raiz extends FrameLayout {
        ScrollView rollo;
        private float x0, y0;
        private final int umbral = ViewConfiguration.get(Inicio.this).getScaledTouchSlop();
        private final GestureDetector largo = new GestureDetector(Inicio.this, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDown(MotionEvent e) { return true; }
            @Override public void onLongPress(MotionEvent e) { if (cajon == null && panel == null) menuFondo(); }
        });

        Raiz() { super(Inicio.this); }

        @Override public WindowInsets onApplyWindowInsets(WindowInsets i) {
            int a = i.getStableInsetTop(), b = i.getStableInsetBottom(), l = i.getStableInsetLeft(), r = i.getStableInsetRight();
            if (a != margenArriba || b != margenAbajo || l != margenIzq || r != margenDer) {
                margenArriba = a; margenAbajo = b; margenIzq = l; margenDer = r;
                reconstruir();
            }
            if (cajon != null) cajon.setPadding(l, a, r, Math.max(b, i.getSystemWindowInsetBottom()));
            return i;
        }

        @Override protected void onSizeChanged(int w, int h, int a, int b) { super.onSizeChanged(w, h, a, b); reconstruir(); }

        @Override public boolean onInterceptTouchEvent(MotionEvent e) {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) { x0 = e.getX(); y0 = e.getY(); return false; }
            if (e.getActionMasked() != MotionEvent.ACTION_MOVE || panel != null) return false;
            float dx = e.getX() - x0, dy = e.getY() - y0;
            if (Math.abs(dy) < umbral * 2 || Math.abs(dy) < Math.abs(dx) * 1.5f) return false;
            if (cajon != null) return dy > 0 && cajon.arribaDelTodo();
            return rollo == null || !rollo.isAttachedToWindow() || !rollo.canScrollVertically(dy < 0 ? 1 : -1);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            largo.onTouchEvent(e);
            if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                float dx = e.getX() - x0, dy = e.getY() - y0;
                if (Math.abs(dy) > e(48) && Math.abs(dy) > Math.abs(dx) * 1.5f) {
                    if (cajon != null) { if (dy > 0) cerrar(); }
                    else if (panel == null) abrirCajon(dy > 0);
                }
            }
            return true;
        }

        private int e(float v) { return Inicio.this.e(v); }
    }

    // ---- Fallos ----

    private void guardarFallos() {
        final Thread.UncaughtExceptionHandler antes = Thread.getDefaultUncaughtExceptionHandler();
        if (antes instanceof Vigia) return;
        Thread.setDefaultUncaughtExceptionHandler(new Vigia(datos, antes));
    }

    private static final class Vigia implements Thread.UncaughtExceptionHandler {
        private final SharedPreferences datos;
        private final Thread.UncaughtExceptionHandler antes;
        Vigia(SharedPreferences d, Thread.UncaughtExceptionHandler a) { datos = d; antes = a; }
        @Override public void uncaughtException(Thread t, Throwable e) {
            StringWriter s = new StringWriter();
            e.printStackTrace(new PrintWriter(s));
            String x = "Vidrio 0.1, Android " + Build.VERSION.RELEASE + ", " + Build.MODEL + "\n" + s;
            datos.edit().putString("fallo", x.substring(0, Math.min(6000, x.length()))).commit();
            if (antes != null) antes.uncaughtException(t, e);
        }
    }

    private void contarFallo() {
        final String f = datos.getString("fallo", null);
        if (f == null) return;
        datos.edit().remove("fallo").apply();
        new AlertDialog.Builder(this).setTitle("Vidrio se cerró la última vez")
                .setMessage("Copia el informe y pégalo en el chat para arreglarlo.")
                .setNegativeButton("Ahora no", null).setPositiveButton("Copiar informe", new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Vidrio", f));
                aviso("Informe copiado");
            }
        }).show();
    }
}
