package os.vidrio;

import android.content.Context;
import android.graphics.Color;
import android.text.*;
import android.util.TypedValue;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.*;

/** Todas las apps, con buscador. */
final class Cajon extends LinearLayout {
    private final Inicio in;
    private final EditText campo;
    private final GridView rejilla;
    private final TextView vacio;
    private List<App> lista;

    Cajon(final Inicio in, final float u, int ancho) {
        super(in);
        this.in = in;
        lista = in.apps.todas;
        setOrientation(VERTICAL);
        setBackgroundColor(0xE6120C2E);
        setClickable(true);
        campo = new EditText(in);
        campo.setHint("Buscar apps");
        campo.setHintTextColor(0xB3FFFFFF);
        campo.setTextColor(Color.WHITE);
        campo.setTextSize(TypedValue.COMPLEX_UNIT_PX, 18 * u);
        campo.setSingleLine(true);
        campo.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        campo.setImeOptions(EditorInfo.IME_ACTION_GO | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        campo.setBackground(Vistas.cristal(Vistas.CRISTAL, 28 * u, Vistas.BORDE));
        int m = Math.round(24 * u);
        campo.setPadding(m, 0, m, 0);
        LayoutParams p = new LayoutParams(Math.min(ancho - 2 * m, Math.round(640 * u)), Math.round(56 * u));
        p.gravity = Gravity.CENTER_HORIZONTAL;
        p.topMargin = p.bottomMargin = Math.round(18 * u);
        addView(campo, p);
        vacio = Vistas.texto(in, "No hay ninguna app con ese nombre", 17 * u, Color.WHITE, false);
        vacio.setGravity(Gravity.CENTER);
        vacio.setVisibility(GONE);
        addView(vacio, new LayoutParams(-1, Math.round(80 * u)));

        rejilla = new GridView(in);
        rejilla.setNumColumns(Math.max(4, (int) (ancho / (150 * u))));
        if (ancho < 600 * u) rejilla.setNumColumns(4);
        rejilla.setPadding(m / 2, 0, m / 2, m);
        rejilla.setClipToPadding(false);
        rejilla.setVerticalSpacing(Math.round(18 * u));
        rejilla.setSelector(android.R.color.transparent);
        rejilla.setVerticalScrollBarEnabled(false);
        final int tam = Math.round((ancho < 600 * u ? 58 : 80) * u);
        final BaseAdapter ad = new BaseAdapter() {
            @Override public int getCount() { return lista.size(); }
            @Override public Object getItem(int i) { return lista.get(i); }
            @Override public long getItemId(int i) { return i; }
            @Override public View getView(int i, View v, ViewGroup g) {
                LinearLayout l = (LinearLayout) v;
                if (l == null) {
                    l = Vistas.caja(in, true);
                    l.setGravity(Gravity.CENTER_HORIZONTAL);
                    l.addView(new ImageView(in), Vistas.lp(tam, tam));
                    TextView t = Vistas.unaLinea(Vistas.texto(in, "", 14 * u, Color.WHITE, false));
                    t.setGravity(Gravity.CENTER);
                    l.addView(t, Vistas.arriba(Vistas.lp(-1, -2), Math.round(8 * u)));
                }
                App a = lista.get(i);
                in.iconos.poner(a, tam, (ImageView) l.getChildAt(0));
                ((TextView) l.getChildAt(1)).setText(a.nombre);
                return l;
            }
        };
        rejilla.setAdapter(ad);
        rejilla.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> g, View v, int i, long id) { in.abrir(lista.get(i)); }
        });
        rejilla.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override public boolean onItemLongClick(AdapterView<?> g, View v, int i, long id) {
                in.menuApp(lista.get(i), null);
                return true;
            }
        });
        addView(rejilla, new LayoutParams(-1, 0, 1));

        campo.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                String q = s.toString();
                lista = q.trim().isEmpty() ? in.apps.todas : in.apps.buscar(q);
                vacio.setVisibility(lista.isEmpty() ? VISIBLE : GONE);
                ad.notifyDataSetChanged();
                rejilla.setSelection(0);
            }
        });
        campo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int id, KeyEvent e) {
                if (e != null && e.getAction() != KeyEvent.ACTION_DOWN) return true;
                if (!lista.isEmpty() && !campo.getText().toString().trim().isEmpty()) in.abrir(lista.get(0));
                return true;
            }
        });
    }

    boolean arribaDelTodo() { return !rejilla.canScrollVertically(-1); }

    void escribir() {
        campo.requestFocus();
        campo.postDelayed(new Runnable() {
            @Override public void run() {
                if (isAttachedToWindow()) teclado().showSoftInput(campo, 0);
            }
        }, 120);
    }

    void ocultarTeclado() { teclado().hideSoftInputFromWindow(campo.getWindowToken(), 0); }

    private InputMethodManager teclado() {
        return (InputMethodManager) in.getSystemService(Context.INPUT_METHOD_SERVICE);
    }
}
