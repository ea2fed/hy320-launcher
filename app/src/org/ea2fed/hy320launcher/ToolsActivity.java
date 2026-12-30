package org.ea2fed.hy320launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Menú «Herramientas» (versión 0.3.0).
 *
 * Lista de accesos a pantallas legítimas de Android / Android TV, a los ajustes OEM del
 * fabricante (solo abrir, sin tocar interruptores) y a pantallas propias de solo lectura
 * (diagnóstico, acerca de). Esta actividad NUNCA escribe ajustes del sistema, propiedades
 * ni preferencias ajenas: solo abre pantallas y muestra información.
 *
 * Cada entrada comprueba con PackageManager.resolveActivity si su destino existe en este
 * firmware; si no existe (o el sistema lo deniega) se muestra un diálogo claro y no se
 * intenta nada más. Los textos de las filas que no están disponibles lo indican.
 */
public class ToolsActivity extends Activity implements View.OnClickListener {

    private static final int FLAGS_FRESH = Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK;
    private static final long INTERVALO_ANTIRREBOTE_MS = 500L;
    private static final long GUARDA_APERTURA_MS = 600L;

    private static final int ACC_DEV = 1;
    private static final int ACC_USB = 2;
    private static final int ACC_OEM = 3;
    private static final int ACC_APPS = 4;
    private static final int ACC_NETWORK = 5;
    private static final int ACC_SYSINFO = 6;
    private static final int ACC_DIAG = 7;
    private static final int ACC_ABOUT = 8;

    private LinearLayout lista;
    private long creadaEn;
    private long ultimaAccion;
    private AlertDialog dialogo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        creadaEn = SystemClock.elapsedRealtime();
        setContentView(R.layout.activity_tools);
        lista = findViewById(R.id.tools_list);
        construirLista();
    }

    @Override
    protected void onDestroy() {
        if (dialogo != null && dialogo.isShowing()) {
            dialogo.dismiss();
        }
        dialogo = null;
        super.onDestroy();
    }

    private void construirLista() {
        lista.removeAllViews();
        View primero;

        addSeccion(R.string.tools_sec_dev);
        primero = addFila(ACC_DEV, R.string.tool_dev_title, R.string.tool_dev_sub,
                algunoDisponible(Shortcuts.developmentOptions(), Shortcuts.androidSettings()));
        addFila(ACC_USB, R.string.tool_usb_title, R.string.tool_usb_sub, true);

        addSeccion(R.string.tools_sec_system);
        addFila(ACC_OEM, R.string.tool_oem_title, R.string.tool_oem_sub,
                algunoDisponible(Shortcuts.otherSettings()));
        addFila(ACC_APPS, R.string.tool_apps_title, R.string.tool_apps_sub,
                algunoDisponible(Shortcuts.manageApps(), Shortcuts.tvApps(), Shortcuts.tvMain()));
        addFila(ACC_NETWORK, R.string.tool_network_title, R.string.tool_network_sub,
                algunoDisponible(Shortcuts.tvNetwork(), Shortcuts.wifiIntent()));
        addFila(ACC_SYSINFO, R.string.tool_sysinfo_title, R.string.tool_sysinfo_sub,
                algunoDisponible(Shortcuts.deviceInfo(), Shortcuts.tvAbout(), Shortcuts.tvMain()));

        addSeccion(R.string.tools_sec_diag);
        addFila(ACC_DIAG, R.string.tool_diag_title, R.string.tool_diag_sub, true);

        addSeccion(R.string.tools_sec_about);
        addFila(ACC_ABOUT, R.string.tool_about_title, R.string.tool_about_sub, true);

        if (primero != null) {
            primero.requestFocus();
        }
    }

    private void addSeccion(int textoRes) {
        TextView t = new TextView(this);
        t.setText(textoRes);
        t.setTextColor(getColor(R.color.accent));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        lp.bottomMargin = dp(4);
        lp.leftMargin = dp(22);
        lista.addView(t, lp);
    }

    private View addFila(int accion, int tituloRes, int subRes, boolean disponible) {
        View fila = getLayoutInflater().inflate(R.layout.view_tool, lista, false);
        String titulo = getString(tituloRes);
        String sub = getString(subRes);
        if (!disponible) {
            sub = getString(R.string.tool_sub_no_disponible, sub);
        }
        ((TextView) fila.findViewById(R.id.tool_title)).setText(titulo);
        ((TextView) fila.findViewById(R.id.tool_sub)).setText(sub);
        fila.setContentDescription(titulo + ", " + sub);
        fila.setTag(accion);
        fila.setOnClickListener(this);
        lista.addView(fila);
        return fila;
    }

    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }

    private boolean algunoDisponible(Intent... candidatos) {
        for (Intent i : candidatos) {
            if (disponible(i)) {
                return true;
            }
        }
        return false;
    }

    private boolean disponible(Intent intent) {
        try {
            return getPackageManager().resolveActivity(intent, 0) != null;
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Lee la bandera global de desarrollo (solo lectura, sin permisos). */
    private boolean desarrolloActivado() {
        try {
            return Settings.Global.getInt(getContentResolver(),
                    Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) != 0;
        } catch (RuntimeException e) {
            return true;
        }
    }

    @Override
    public void onClick(View view) {
        long ahora = SystemClock.elapsedRealtime();
        if (ahora - creadaEn < GUARDA_APERTURA_MS) {
            return;
        }
        if (ahora - ultimaAccion < INTERVALO_ANTIRREBOTE_MS) {
            return;
        }
        ultimaAccion = ahora;
        Object tag = view.getTag();
        if (!(tag instanceof Integer)) {
            return;
        }
        switch ((Integer) tag) {
            case ACC_DEV:
                accionDesarrollo();
                break;
            case ACC_USB:
                accionUsb();
                break;
            case ACC_OEM:
                abrirExterno(getString(R.string.tool_oem_title), Shortcuts.otherSettings());
                break;
            case ACC_APPS:
                abrirExterno(getString(R.string.tool_apps_title), Shortcuts.manageApps(),
                        Shortcuts.tvApps(), Shortcuts.tvMain());
                break;
            case ACC_NETWORK:
                abrirExterno(getString(R.string.tool_network_title), Shortcuts.tvNetwork(),
                        Shortcuts.wifiIntent(), Shortcuts.tvMain());
                break;
            case ACC_SYSINFO:
                abrirExterno(getString(R.string.tool_sysinfo_title), Shortcuts.deviceInfo(),
                        Shortcuts.tvAbout(), Shortcuts.tvMain());
                break;
            case ACC_DIAG:
                abrirPropio(DeviceInfoActivity.class, R.string.tool_diag_title);
                break;
            case ACC_ABOUT:
                abrirPropio(AboutActivity.class, R.string.tool_about_title);
                break;
            default:
                break;
        }
    }

    private void abrirPropio(Class<?> destino, int nombreRes) {
        try {
            startActivity(new Intent(this, destino));
        } catch (ActivityNotFoundException e) {
            mostrarAviso(R.string.tool_unavailable_title,
                    getString(R.string.tool_unavailable_msg, getString(nombreRes)));
        } catch (RuntimeException e) {
            mostrarAviso(R.string.tool_unavailable_title,
                    getString(R.string.tool_unavailable_msg, getString(nombreRes)));
        }
    }

    // --- Opciones para desarrolladores ---------------------------------------

    private void accionDesarrollo() {
        if (!desarrolloActivado()) {
            dialogo = new AlertDialog.Builder(this)
                    .setTitle(R.string.dev_disabled_title)
                    .setMessage(R.string.dev_disabled_msg)
                    .setPositiveButton(R.string.dev_open_settings, (d, w) -> abrirAjustes())
                    .setNegativeButton(R.string.dev_ok, null)
                    .create();
            dialogo.show();
            return;
        }
        Intent dev = Shortcuts.developmentOptions();
        if (!disponible(dev)) {
            mostrarSinPantallaDesarrollo();
            return;
        }
        dev.addFlags(FLAGS_FRESH);
        try {
            startActivity(dev);
        } catch (SecurityException e) {
            mostrarSinPantallaDesarrollo();
        } catch (ActivityNotFoundException e) {
            mostrarSinPantallaDesarrollo();
        } catch (RuntimeException e) {
            mostrarSinPantallaDesarrollo();
        }
    }

    private void abrirAjustes() {
        Intent ajustes = Shortcuts.androidSettings();
        Intent main = Shortcuts.tvMain();
        if (!disponible(ajustes) && !disponible(main)) {
            mostrarAviso(R.string.tool_unavailable_title,
                    getString(R.string.tool_unavailable_msg, getString(R.string.tool_dev_title)));
            return;
        }
        if (disponible(ajustes)) {
            ajustes.addFlags(FLAGS_FRESH);
            try {
                startActivity(ajustes);
                return;
            } catch (RuntimeException e) {
                // se intenta el componente de MainSettings
            }
        }
        main.addFlags(FLAGS_FRESH);
        try {
            startActivity(main);
        } catch (RuntimeException e) {
            mostrarAviso(R.string.tool_unavailable_title,
                    getString(R.string.tool_unavailable_msg, getString(R.string.tool_dev_title)));
        }
    }

    private void mostrarSinPantallaDesarrollo() {
        dialogo = new AlertDialog.Builder(this)
                .setTitle(R.string.dev_noscreen_title)
                .setMessage(R.string.dev_noscreen_msg)
                .setPositiveButton(R.string.dev_open_settings, (d, w) -> abrirAjustes())
                .setNegativeButton(R.string.dev_ok, null)
                .create();
        dialogo.show();
    }

    // --- USB (informativo + aviso, sin conmutador) ----------------------------

    private void accionUsb() {
        dialogo = new AlertDialog.Builder(this)
                .setTitle(R.string.usb_info_title)
                .setMessage(R.string.usb_info_msg)
                .setPositiveButton(R.string.usb_open_oem, (d, w) ->
                        abrirExterno(getString(R.string.tool_oem_title), Shortcuts.otherSettings()))
                .setNegativeButton(R.string.usb_close, null)
                .create();
        dialogo.show();
    }

    // --- Lanzamiento seguro de pantallas externas -----------------------------

    private void abrirExterno(String nombre, Intent... candidatos) {
        boolean denegado = false;
        boolean alguno = false;
        for (Intent intent : candidatos) {
            if (!disponible(intent)) {
                continue;
            }
            alguno = true;
            intent.addFlags(FLAGS_FRESH);
            try {
                startActivity(intent);
                return;
            } catch (SecurityException e) {
                denegado = true;
            } catch (ActivityNotFoundException e) {
                // siguiente candidato
            } catch (RuntimeException e) {
                // siguiente candidato
            }
        }
        if (!alguno) {
            mostrarAviso(R.string.tool_unavailable_title,
                    getString(R.string.tool_unavailable_msg, nombre));
        } else if (denegado) {
            mostrarAviso(R.string.tool_unavailable_title, getString(R.string.err_denied, nombre));
        } else {
            mostrarAviso(R.string.tool_unavailable_title,
                    getString(R.string.tool_unavailable_msg, nombre));
        }
    }

    private void mostrarAviso(int tituloRes, String mensaje) {
        dialogo = new AlertDialog.Builder(this)
                .setTitle(tituloRes)
                .setMessage(mensaje)
                .setPositiveButton(R.string.dev_ok, null)
                .create();
        dialogo.show();
    }
}
