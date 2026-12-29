package os.vidrio;

import android.app.NotificationManager;
import android.content.*;
import android.graphics.Color;
import android.media.AudioManager;
import android.net.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

/** Panel de control: ajustes rápidos, brillo, volumen y música. */
final class Panel extends ScrollView {
    private static final String[][] BOTONES = {
        {"Wifi", Linea.WIFI}, {"Bluetooth", Linea.BLUETOOTH}, {"Giro automático", Linea.GIRO},
        {"Ahorro", Linea.AHORRO}, {"No molestar", Linea.LUNA}, {"Modo avión", Linea.AVION}};

    private final Inicio in;
    private final float u;
    private final LinearLayout[] boton = new LinearLayout[6];
    private final Regleta brillo, volumen;
    private final ImageView seguir;
    private final TextView estadoMusica;
    private final AudioManager audio;
    private final Handler h = new Handler(Looper.getMainLooper());

    Panel(final Inicio in, final float u, int ancho) {
        super(in);
        this.in = in; this.u = u;
        audio = (AudioManager) in.getSystemService(Context.AUDIO_SERVICE);
        setBackgroundColor(0xA80E0826);
        setFillViewport(true);
        setVerticalScrollBarEnabled(false);
        FrameLayout marco = new FrameLayout(in);
        marco.setOnClickListener(new OnClickListener() { @Override public void onClick(View v) { in.cerrar(); } });
        addView(marco, new LayoutParams(-1, -1));
        LinearLayout l = Vistas.caja(in, true);
        boolean ancha = ancho > 700 * u;
        int m = Math.round(16 * u);
        l.setPadding(m, m, m, m);
        marco.addView(l, new FrameLayout.LayoutParams(ancha ? Math.round(1000 * u) : -1, -2, Gravity.CENTER_HORIZONTAL));

        LinearLayout f = Vistas.caja(in, false);
        f.setGravity(Gravity.CENTER_VERTICAL);
        f.addView(Vistas.texto(in, "Panel de control", 26 * u, Color.WHITE, true), Vistas.peso(-2));
        int b = Math.round(48 * u);
        ImageView x = Vistas.boton(in, Linea.CERRAR, Color.WHITE, false, Vistas.cristal(Vistas.CRISTAL, b, Vistas.BORDE), Math.round(13 * u), "Cerrar");
        x.setOnClickListener(new OnClickListener() { @Override public void onClick(View v) { in.cerrar(); } });
        f.addView(x, Vistas.lp(b, b));
        l.addView(f, Vistas.lp(-1, -2));

        int columnas = ancha ? 3 : 2;
        for (int i = 0; i < 6; i++) {
            if (i % columnas == 0) { f = Vistas.caja(in, false); l.addView(f, Vistas.arriba(Vistas.lp(-1, -2), m)); }
            boton[i] = Vistas.caja(in, false);
            boton[i].setGravity(Gravity.CENTER_VERTICAL);
            boton[i].setPadding(Math.round(18 * u), 0, Math.round(10 * u), 0);
            Vistas.pulsable(boton[i]);
            final int n = i;
            boton[i].setOnClickListener(new OnClickListener() { @Override public void onClick(View v) { tocar(n); } });
            f.addView(boton[i], Vistas.izq(Vistas.peso(Math.round((ancha ? 104 : 80) * u)), i % columnas == 0 ? 0 : m));
        }

        brillo = new Regleta(in, "Brillo", Linea.SOL, u, new Regleta.Cambio() {
            @Override public boolean nuevo(float v) { return ponerBrillo(v); }
        });
        volumen = new Regleta(in, "Volumen", Linea.VOLUMEN, u, new Regleta.Cambio() {
            @Override public boolean nuevo(float v) {
                try {
                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, Math.round(v * audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)), 0);
                } catch (SecurityException e) { in.aviso("«No molestar» impide cambiar el volumen"); return false; }
                return true;
            }
        });
        int alto = Math.round(72 * u);
        if (ancha) {
            f = Vistas.caja(in, false);
            f.addView(brillo, Vistas.peso(alto));
            f.addView(volumen, Vistas.izq(Vistas.peso(alto), m));
            l.addView(f, Vistas.arriba(Vistas.lp(-1, -2), m));
        } else {
            l.addView(brillo, Vistas.arriba(Vistas.lp(-1, alto), m));
            l.addView(volumen, Vistas.arriba(Vistas.lp(-1, alto), m));
        }

        f = Vistas.caja(in, false);
        f.setGravity(Gravity.CENTER_VERTICAL);
        f.setPadding(Math.round(22 * u), m, m, m);
        f.setBackground(Vistas.cristal(Vistas.CRISTAL, 30 * u, Vistas.BORDE));
        LinearLayout t = Vistas.caja(in, true);
        t.addView(Vistas.texto(in, "Música", 18 * u, Color.WHITE, true));
        estadoMusica = Vistas.texto(in, "", 15 * u, Color.WHITE, false);
        t.addView(estadoMusica, Vistas.arriba(Vistas.lp(-2, -2), Math.round(4 * u)));
        f.addView(t, Vistas.peso(-2));
        f.addView(musica(Linea.ANTERIOR, "Anterior", KeyEvent.KEYCODE_MEDIA_PREVIOUS), Vistas.lp(b, b));
        seguir = musica(Linea.SEGUIR, "Reproducir o pausar", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
        f.addView(seguir, Vistas.izq(Vistas.lp(b, b), m / 2));
        f.addView(musica(Linea.SIGUIENTE, "Siguiente", KeyEvent.KEYCODE_MEDIA_NEXT), Vistas.izq(Vistas.lp(b, b), m / 2));
        l.addView(f, Vistas.arriba(Vistas.lp(-1, -2), m));
        refrescar();
    }

    private ImageView musica(String dibujo, String nombre, final int tecla) {
        ImageView v = Vistas.boton(in, dibujo, Color.WHITE, true, Vistas.cristal(0x33FFFFFF, 30 * u, 0), Math.round(13 * u), nombre);
        v.setOnClickListener(new OnClickListener() {
            @Override public void onClick(View x) {
                audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, tecla));
                audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, tecla));
                h.postDelayed(new Runnable() { @Override public void run() { refrescar(); } }, 400);
            }
        });
        return v;
    }

    private int global(String clave) { return Settings.Global.getInt(in.getContentResolver(), clave, 0); }

    private NotificationManager avisos() { return (NotificationManager) in.getSystemService(Context.NOTIFICATION_SERVICE); }

    void refrescar() {
        ConnectivityManager cm = (ConnectivityManager) in.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkCapabilities red = cm.getNetworkCapabilities(cm.getActiveNetwork());
        boolean wifi = red != null && red.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        int filtro = avisos().getCurrentInterruptionFilter();
        boolean[] on = {wifi, global("bluetooth_on") > 0, giro(),
            ((PowerManager) in.getSystemService(Context.POWER_SERVICE)).isPowerSaveMode(),
            filtro > NotificationManager.INTERRUPTION_FILTER_ALL, global("airplane_mode_on") > 0};
        for (int i = 0; i < 6; i++) {
            int color = on[i] ? Vistas.TINTA : Color.WHITE;
            String estado = i == 0 ? (on[0] ? "Conectado" : "Sin conexión") : on[i] ? "Activado" : "Desactivado";
            boton[i].removeAllViews();
            boton[i].setBackground(Vistas.cristal(on[i] ? 0xE0FFFFFF : Vistas.CRISTAL, 30 * u, Vistas.BORDE));
            ImageView ic = new ImageView(in);
            ic.setImageDrawable(new Linea(BOTONES[i][1], color, false));
            ic.setScaleType(ImageView.ScaleType.FIT_XY);
            int t = Math.round(28 * u);
            boton[i].addView(ic, Vistas.lp(t, t));
            LinearLayout x = Vistas.caja(in, true);
            x.addView(Vistas.unaLinea(Vistas.texto(in, BOTONES[i][0], 16 * u, color, true)));
            x.addView(Vistas.unaLinea(Vistas.texto(in, estado, 14 * u, color, false)), Vistas.arriba(Vistas.lp(-2, -2), Math.round(4 * u)));
            boton[i].addView(x, Vistas.izq(Vistas.peso(-2), Math.round(12 * u)));
            boton[i].setContentDescription(BOTONES[i][0] + ", " + estado);
        }
        brillo.valor(Settings.System.getInt(in.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, 128) / 255f);
        volumen.valor(audio.getStreamVolume(AudioManager.STREAM_MUSIC) / (float) Math.max(1, audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)));
        boolean suena = audio.isMusicActive();
        seguir.setImageDrawable(new Linea(suena ? Linea.PAUSA : Linea.SEGUIR, Color.WHITE, true));
        estadoMusica.setText(suena ? "Sonando" : "En pausa");
    }

    private boolean giro() {
        return Settings.System.getInt(in.getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 0) == 1;
    }

    private void tocar(int i) {
        switch (i) {
            case 0: in.ajuste("android.settings.panel.action.WIFI", Settings.ACTION_WIFI_SETTINGS); break;
            case 1: in.ajuste(Settings.ACTION_BLUETOOTH_SETTINGS); break;
            case 2:
                if (puedeEscribir()) {
                    try { Settings.System.putInt(in.getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, giro() ? 0 : 1); }
                    catch (RuntimeException e) { in.aviso("El sistema no deja cambiar el giro"); }
                }
                break;
            case 3: in.ajuste(Settings.ACTION_BATTERY_SAVER_SETTINGS); break;
            case 4:
                if (!avisos().isNotificationPolicyAccessGranted()) {
                    in.aviso("Permite a Vidrio usar «No molestar» y vuelve");
                    in.ajuste(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
                } else avisos().setInterruptionFilter(avisos().getCurrentInterruptionFilter() > NotificationManager.INTERRUPTION_FILTER_ALL
                        ? NotificationManager.INTERRUPTION_FILTER_ALL : NotificationManager.INTERRUPTION_FILTER_PRIORITY);
                break;
            default: in.ajuste(Settings.ACTION_AIRPLANE_MODE_SETTINGS);
        }
        h.postDelayed(new Runnable() { @Override public void run() { refrescar(); } }, 250);
    }

    /** Si falta el permiso, abre el ajuste para darlo. */
    private boolean puedeEscribir() {
        if (Settings.System.canWrite(in)) return true;
        in.aviso("Permite a Vidrio cambiar los ajustes y vuelve");
        in.lanzar(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + in.getPackageName())));
        return false;
    }

    private boolean ponerBrillo(float v) {
        if (!puedeEscribir()) return false;
        try {
            Settings.System.putInt(in.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
            Settings.System.putInt(in.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, Math.max(5, Math.round(v * 255)));
            return true;
        } catch (RuntimeException e) { in.aviso("El sistema no deja cambiar el brillo"); return false; }
    }

    @Override protected void onDetachedFromWindow() { h.removeCallbacksAndMessages(null); super.onDetachedFromWindow(); }
}
