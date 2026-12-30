package org.ea2fed.hy320launcher;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.FileReader;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * «Diagnóstico e información» (versión 0.3.0): pantalla propia de solo lectura.
 *
 * Muestra datos que Android expone sin permisos: Build.*, kernel, tiempo de actividad,
 * RAM, almacenamiento, pantalla, launcher predeterminado, versión del launcher y las
 * interfaces de red locales (NetworkInterface). No solicita permisos, no usa
 * ConnectivityManager/WifiManager (evitar ACCESS_NETWORK_STATE y ubicación), no abre
 * sockets ni usa temporizadores: los datos se leen al abrir la pantalla y al pulsar
 * «Actualizar datos».
 */
public class DeviceInfoActivity extends Activity implements View.OnClickListener {

    private static final int FLAGS_FRESH = Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK;
    private static final int ACC_ACTUALIZAR = 1;
    private static final int ACC_ESTADO = 2;
    private static final int ACC_ACERCA = 3;

    private LinearLayout lista;
    private TextView estado;
    private View filaActualizar;
    private AlertDialog dialogo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deviceinfo);
        lista = findViewById(R.id.di_list);
        estado = findViewById(R.id.di_status);
        poblar();
    }

    @Override
    protected void onDestroy() {
        if (dialogo != null && dialogo.isShowing()) {
            dialogo.dismiss();
        }
        dialogo = null;
        super.onDestroy();
    }

    private void poblar() {
        lista.removeAllViews();
        // Acciones primero: accesibles con el D-pad en cuanto se abre la pantalla; al
        // final de las acciones, ABAJO lleva el foco al ScrollView y las flechas leen los datos.
        filaActualizar = addAccion(R.string.di_refresh, R.string.di_refresh_sub, ACC_ACTUALIZAR);
        addAccion(R.string.di_status_title, R.string.di_status_sub, ACC_ESTADO);
        addAccion(R.string.di_about_title, R.string.di_about_sub, ACC_ACERCA);

        // --- Dispositivo / hardware declarado ----------------------------------
        addSeccion(R.string.di_sec_device);
        addKV(R.string.di_mf, valor(Build.MANUFACTURER));
        addKV(R.string.di_model, valor(Build.MODEL));
        addKV(R.string.di_brand, valor(Build.BRAND));
        addKV(R.string.di_device, valor(Build.DEVICE));
        addKV(R.string.di_build, valor(Build.DISPLAY));
        addKV(R.string.di_android, valor(Build.VERSION.RELEASE));
        addKV(R.string.di_sdk, String.valueOf(Build.VERSION.SDK_INT));
        addKV(R.string.di_build_type, valor(Build.TYPE));
        addKV(R.string.di_hardware, valor(Build.HARDWARE));
        addKV(R.string.di_board, valor(Build.BOARD));
        addKV(R.string.di_soc, socDeclarado());
        addNota(R.string.di_note_declared);

        // --- Procesador --------------------------------------------------------
        addSeccion(R.string.di_sec_cpu);
        addKV(R.string.di_cores, String.valueOf(Runtime.getRuntime().availableProcessors()));
        addKV(R.string.di_arch, valor(System.getProperty("os.arch")));
        addKV(R.string.di_cpuinfo, cpuinfo());

        // --- Sistema -----------------------------------------------------------
        addSeccion(R.string.di_sec_system);
        addKV(R.string.di_kernel, valor(System.getProperty("os.version")));
        addKV(R.string.di_uptime, tiempoActividad());
        addKV(R.string.di_launcher, launcherPredeterminado());
        addKV(R.string.di_version, versionLauncher());

        // --- Memoria -----------------------------------------------------------
        addSeccion(R.string.di_sec_mem);
        long[] ram = memoria();
        addKV(R.string.di_ram_total, getString(R.string.di_mb, ram[0]));
        addKV(R.string.di_ram_avail, getString(R.string.di_mb, ram[1]));

        // --- Almacenamiento ----------------------------------------------------
        addSeccion(R.string.di_sec_storage);
        double[] disco = almacenamiento();
        addKV(R.string.di_storage_total, getString(R.string.di_gb, fmt1(disco[0])));
        addKV(R.string.di_storage_avail, getString(R.string.di_gb, fmt1(disco[1])));

        // --- Pantalla ----------------------------------------------------------
        addSeccion(R.string.di_sec_display);
        DisplayMetrics dm = new DisplayMetrics();
        getDisplay().getRealMetrics(dm);
        addKV(R.string.di_resolution, dm.widthPixels + "×" + dm.heightPixels);
        addKV(R.string.di_density, getString(R.string.di_density_value, dm.densityDpi, fmt2(dm.density)));

        // --- Red (sin permisos) ------------------------------------------------
        addSeccion(R.string.di_sec_network);
        addKV(R.string.di_ifaces, interfaces());
        addNota(R.string.di_net_note);

        estado.setText(getString(R.string.di_updated,
                new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date())));
        if (filaActualizar != null) {
            filaActualizar.requestFocus();
        }
    }

    // --- Formato ---------------------------------------------------------------

    private String valor(String s) {
        return (s == null || s.isEmpty()) ? getString(R.string.di_unknown) : s;
    }

    private String fmt1(double v) {
        return String.format(new Locale("es", "ES"), "%.1f", v);
    }

    private String fmt2(double v) {
        return String.format(new Locale("es", "ES"), "%.2f", v);
    }

    private String socDeclarado() {
        // Build.SOC_MANUFACTURER / SOC_MODEL existen desde API 31; este APK compila
        // contra Android 11 (API 30) y se muestra el aviso en su lugar.
        return getString(R.string.di_soc_na);
    }

    private String cpuinfo() {
        // Solo la primera línea «Hardware» y la primera «model name» (el resto de
        // procesadores repite el mismo modelo). /proc/cpuinfo puede no ser legible en
        // otros firmware: en ese caso se indica «No accesible».
        String hardware = null;
        String modelo = null;
        try (BufferedReader r = new BufferedReader(new FileReader("/proc/cpuinfo"))) {
            String linea;
            while ((linea = r.readLine()) != null && (hardware == null || modelo == null)) {
                String low = linea.toLowerCase(Locale.ROOT);
                if (hardware == null && low.startsWith("hardware")) {
                    hardware = linea.trim();
                } else if (modelo == null && low.startsWith("model name")) {
                    modelo = linea.trim();
                }
            }
        } catch (Exception e) {
            return getString(R.string.di_cpuinfo_na);
        }
        if (hardware == null && modelo == null) {
            return getString(R.string.di_cpuinfo_na);
        }
        if (hardware != null && modelo != null) {
            return hardware + " · " + modelo;
        }
        return hardware != null ? hardware : modelo;
    }

    private String tiempoActividad() {
        long s = SystemClock.elapsedRealtime() / 1000L;
        long d = s / 86400L;
        int h = (int) ((s % 86400L) / 3600L);
        int m = (int) ((s % 3600L) / 60L);
        int seg = (int) (s % 60L);
        if (d > 0) {
            return getString(R.string.di_uptime_days, (int) d, h, m, seg);
        }
        return getString(R.string.di_uptime_hms, h, m, seg);
    }

    private String launcherPredeterminado() {
        try {
            Intent home = new Intent(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            PackageManager pm = getPackageManager();
            ResolveInfo ri = pm.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY);
            if (ri == null || ri.activityInfo == null) {
                return getString(R.string.di_launcher_none);
            }
            String pkg = ri.activityInfo.packageName;
            String cls = ri.activityInfo.name;
            if (cls != null && cls.startsWith(pkg + ".")) {
                cls = cls.substring(pkg.length() + 1);
            }
            String comp = pkg + "/" + cls;
            CharSequence etiqueta = ri.loadLabel(pm);
            String nombre = etiqueta != null ? etiqueta.toString() : pkg;
            if (getPackageName().equals(pkg)) {
                return getString(R.string.di_launcher_this, nombre, comp);
            }
            return getString(R.string.di_launcher_other, nombre, comp);
        } catch (RuntimeException e) {
            return getString(R.string.di_unknown);
        }
    }

    private String versionLauncher() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return getString(R.string.di_version_value, pi.versionName, (int) pi.getLongVersionCode());
        } catch (PackageManager.NameNotFoundException e) {
            return getString(R.string.di_unknown);
        }
    }

    private long[] memoria() {
        long totalMb = 0;
        long availMb = 0;
        try {
            ActivityManager am = (ActivityManager) getSystemService(ActivityManager.class);
            if (am != null) {
                ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
                am.getMemoryInfo(mi);
                totalMb = mi.totalMem / 1048576L;
                availMb = mi.availMem / 1048576L;
            }
        } catch (RuntimeException e) {
            // quedan a cero
        }
        return new long[]{totalMb, availMb};
    }

    private double[] almacenamiento() {
        try {
            StatFs st = new StatFs(Environment.getDataDirectory().getPath());
            double total = st.getTotalBytes() / 1073741824.0;
            double libre = st.getAvailableBytes() / 1073741824.0;
            return new double[]{total, libre};
        } catch (RuntimeException e) {
            return new double[]{0.0, 0.0};
        }
    }

    private String interfaces() {
        List<String> lineas = new ArrayList<>();
        try {
            List<NetworkInterface> listaIf = Collections.list(NetworkInterface.getNetworkInterfaces());
            Collections.sort(listaIf, (a, b) -> a.getName().compareTo(b.getName()));
            for (NetworkInterface ni : listaIf) {
                try {
                    if (ni.isLoopback() || !ni.isUp()) {
                        continue;
                    }
                } catch (Exception e) {
                    continue;
                }
                List<String> ips = new ArrayList<>();
                for (InetAddress ia : Collections.list(ni.getInetAddresses())) {
                    if (ia.isLoopbackAddress()) {
                        continue;
                    }
                    if (ia instanceof Inet4Address) {
                        ips.add(ia.getHostAddress());
                    } else if (ia instanceof Inet6Address && !ia.isLinkLocalAddress()) {
                        ips.add(ia.getHostAddress());
                    }
                }
                if (ips.isEmpty()) {
                    lineas.add(ni.getName() + ": " + getString(R.string.di_unknown));
                } else {
                    StringBuilder sb = new StringBuilder(ni.getName()).append(": ");
                    for (int i = 0; i < ips.size(); i++) {
                        if (i > 0) {
                            sb.append(", ");
                        }
                        sb.append(ips.get(i));
                    }
                    lineas.add(sb.toString());
                }
            }
        } catch (Exception e) {
            return getString(R.string.di_no_ifaces);
        }
        if (lineas.isEmpty()) {
            return getString(R.string.di_no_ifaces);
        }
        StringBuilder all = new StringBuilder();
        for (int i = 0; i < lineas.size(); i++) {
            if (i > 0) {
                all.append('\n');
            }
            all.append(lineas.get(i));
        }
        return all.toString();
    }

    // --- Construcción de la lista ---------------------------------------------

    private void addSeccion(int textoRes) {
        TextView t = new TextView(this);
        t.setText(textoRes);
        t.setTextColor(getColor(R.color.accent));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        lp.bottomMargin = dp(2);
        lp.leftMargin = dp(22);
        lista.addView(t, lp);
    }

    private void addKV(int etiquetaRes, String texto) {
        View fila = getLayoutInflater().inflate(R.layout.view_kv, lista, false);
        ((TextView) fila.findViewById(R.id.kv_label)).setText(etiquetaRes);
        ((TextView) fila.findViewById(R.id.kv_value)).setText(texto);
        lista.addView(fila);
    }

    private void addNota(int textoRes) {
        TextView t = new TextView(this);
        t.setText(textoRes);
        t.setTextColor(getColor(R.color.dim));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(22);
        lp.rightMargin = dp(22);
        lp.topMargin = dp(2);
        lp.bottomMargin = dp(4);
        lista.addView(t, lp);
    }

    private View addAccion(int tituloRes, int subRes, int accion) {
        View fila = getLayoutInflater().inflate(R.layout.view_tool, lista, false);
        ((TextView) fila.findViewById(R.id.tool_title)).setText(tituloRes);
        ((TextView) fila.findViewById(R.id.tool_sub)).setText(subRes);
        fila.setContentDescription(getString(tituloRes) + ", " + getString(subRes));
        fila.setTag(accion);
        fila.setOnClickListener(this);
        lista.addView(fila);
        return fila;
    }

    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onClick(View view) {
        Object tag = view.getTag();
        if (!(tag instanceof Integer)) {
            return;
        }
        switch ((Integer) tag) {
            case ACC_ACTUALIZAR:
                poblar();
                break;
            case ACC_ESTADO:
                abrirExterno(R.string.di_status_title, Shortcuts.tvStatus(),
                        Shortcuts.tvMain(), Shortcuts.deviceInfo());
                break;
            case ACC_ACERCA:
                abrirExterno(R.string.di_about_title, Shortcuts.tvAbout(),
                        Shortcuts.deviceInfo(), Shortcuts.tvMain());
                break;
            default:
                break;
        }
    }

    private boolean disponible(Intent intent) {
        try {
            return getPackageManager().resolveActivity(intent, 0) != null;
        } catch (RuntimeException e) {
            return false;
        }
    }

    private void abrirExterno(int nombreRes, Intent... candidatos) {
        for (Intent intent : candidatos) {
            if (!disponible(intent)) {
                continue;
            }
            intent.addFlags(FLAGS_FRESH);
            try {
                startActivity(intent);
                return;
            } catch (ActivityNotFoundException e) {
                // siguiente
            } catch (SecurityException e) {
                // siguiente
            } catch (RuntimeException e) {
                // siguiente
            }
        }
        dialogo = new AlertDialog.Builder(this)
                .setTitle(R.string.tool_unavailable_title)
                .setMessage(getString(R.string.tool_unavailable_msg, getString(nombreRes)))
                .setPositiveButton(R.string.dev_ok, null)
                .create();
        dialogo.show();
    }
}
