package org.ea2fed.hy320launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Pantalla principal de HY320 Launcher.
 *
 * Rejilla fija de accesos directos a las funciones OEM del proyector HY320. El mosaico
 * HDMI es el principal y recibe el foco inicial. Sin permisos, sin servicios, sin
 * temporizadores ni animaciones: el proceso solo trabaja mientras la actividad está en
 * primer plano.
 *
 * Versión 0.3.0 (fase 2D.3): añade el mosaico «Herramientas» (franja inferior derecha)
 * con acceso a Opciones para desarrolladores, ajustes OEM, diagnóstico, información del
 * dispositivo y acerca de, sin quitar protagonismo a HDMI ni cambiar la rejilla 5×2.
 *
 * Versión 0.2.0 (fase 2D.1): antirrebote de pulsaciones, guarda frente a dobles
 * aperturas, BACK bloqueado solo si la app es el HOME predeterminado (evita bucles),
 * onNewIntent que reajusta el foco, cierre limpio de diálogos en onDestroy y
 * descripción accesible de cada mosaico.
 */
public class MainActivity extends Activity implements View.OnClickListener {

    /** Tarea nueva y limpia: al volver con Atrás se regresa a este launcher. */
    private static final int FLAGS_FRESH = Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK;
    /** Sin CLEAR_TASK para el home original del sistema. */
    private static final int FLAGS_NEW_TASK = Intent.FLAG_ACTIVITY_NEW_TASK;
    /** Ventana mínima entre lanzamientos para absorber dobles pulsaciones. */
    private static final long INTERVALO_ANTIRREBOTE_MS = 500L;

    private TextView status;
    private int colorDim;
    private int colorError;
    private long ultimoLanzamiento;
    private AlertDialog dialogo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        status = findViewById(R.id.status);
        colorDim = getColor(R.color.dim);
        colorError = getColor(R.color.error);

        LinearLayout left = findViewById(R.id.left_tiles);
        LinearLayout row1 = findViewById(R.id.row1);
        LinearLayout row2 = findViewById(R.id.row2);

        View hdmi = addTile(left, true, R.drawable.ic_hdmi, R.string.tile_hdmi,
                R.string.tile_hdmi_sub, R.id.tile_hdmi);
        addTile(left, true, R.drawable.ic_apps, R.string.tile_apps,
                R.string.tile_apps_sub, R.id.tile_apps);

        addTile(row1, false, R.drawable.ic_projection, R.string.tile_projection,
                R.string.tile_projection_sub, R.id.tile_projection);
        addTile(row1, false, R.drawable.ic_keystone, R.string.tile_keystone,
                R.string.tile_keystone_sub, R.id.tile_keystone);
        addTile(row1, false, R.drawable.ic_focus, R.string.tile_focus,
                R.string.tile_focus_sub, R.id.tile_focus);
        addTile(row1, false, R.drawable.ic_image, R.string.tile_image,
                R.string.tile_image_sub, R.id.tile_image);
        addTile(row1, false, R.drawable.ic_sound, R.string.tile_sound,
                R.string.tile_sound_sub, R.id.tile_sound);

        addTile(row2, false, R.drawable.ic_wifi, R.string.tile_wifi,
                R.string.tile_wifi_sub, R.id.tile_wifi);
        addTile(row2, false, R.drawable.ic_bluetooth, R.string.tile_bt,
                R.string.tile_bt_sub, R.id.tile_bt);
        addTile(row2, false, R.drawable.ic_boot, R.string.tile_boot,
                R.string.tile_boot_sub, R.id.tile_boot);
        addTile(row2, false, R.drawable.ic_settings, R.string.tile_settings,
                R.string.tile_settings_sub, R.id.tile_settings);
        addTile(row2, false, R.drawable.ic_house, R.string.tile_launcher,
                R.string.tile_launcher_sub, R.id.tile_launcher);

        LinearLayout toolsRow = findViewById(R.id.tools_row);
        addStripTile(toolsRow, R.drawable.ic_tools, R.string.tile_tools,
                R.string.tile_tools_sub, R.id.tile_tools);

        hdmi.requestFocus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (getCurrentFocus() == null) {
            enfocarHdmi();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        // Al reabrir la app (icono, HOME siendo launcher) se parte de HDMI y del pie normal.
        if (status != null) {
            setStatus(getString(R.string.hint_footer), false);
        }
        enfocarHdmi();
    }

    @Override
    public void onBackPressed() {
        // Si somos el HOME predeterminado, Atrás en la raíz no debe cerrar la actividad
        // (el sistema la relanzaría: posible bucle). Si no lo somos, comportamiento normal.
        if (esHomePredeterminado()) {
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (dialogo != null && dialogo.isShowing()) {
            dialogo.dismiss();
        }
        dialogo = null;
        super.onDestroy();
    }

    private boolean esHomePredeterminado() {
        Intent home = new Intent(Intent.ACTION_MAIN);
        home.addCategory(Intent.CATEGORY_HOME);
        ResolveInfo ri = getPackageManager().resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY);
        return ri != null && ri.activityInfo != null
                && getPackageName().equals(ri.activityInfo.packageName);
    }

    private void enfocarHdmi() {
        View hdmi = findViewById(R.id.tile_hdmi);
        if (hdmi != null) {
            hdmi.requestFocus();
        }
    }

    private View addTile(LinearLayout parent, boolean primary, int iconRes, int titleRes,
                         int subtitleRes, int id) {
        int layoutRes = primary ? R.layout.view_tile_primary : R.layout.view_tile;
        View tile = getLayoutInflater().inflate(layoutRes, parent, false);
        ((ImageView) tile.findViewById(R.id.tile_icon)).setImageResource(iconRes);
        ((TextView) tile.findViewById(R.id.tile_title)).setText(titleRes);
        ((TextView) tile.findViewById(R.id.tile_subtitle)).setText(subtitleRes);
        tile.setId(id);
        tile.setContentDescription(getString(titleRes) + ", " + getString(subtitleRes));
        tile.setOnClickListener(this);
        LinearLayout.LayoutParams lp;
        int margin = dp(6);
        if (parent.getOrientation() == LinearLayout.VERTICAL) {
            lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        } else {
            lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
        }
        lp.setMargins(margin, margin, margin, margin);
        parent.addView(tile, lp);
        return tile;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    /** Franja horizontal (fila «Herramientas») con el mismo estilo que los mosaicos. */
    private View addStripTile(LinearLayout parent, int iconRes, int titleRes,
                              int subtitleRes, int id) {
        View tile = getLayoutInflater().inflate(R.layout.view_tile_strip, parent, false);
        ((ImageView) tile.findViewById(R.id.tile_icon)).setImageResource(iconRes);
        ((TextView) tile.findViewById(R.id.tile_title)).setText(titleRes);
        ((TextView) tile.findViewById(R.id.tile_subtitle)).setText(subtitleRes);
        tile.setId(id);
        tile.setContentDescription(getString(titleRes) + ", " + getString(subtitleRes));
        tile.setOnClickListener(this);
        int margin = dp(6);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
        lp.setMargins(margin, margin, margin, margin);
        parent.addView(tile, lp);
        return tile;
    }

    @Override
    public void onClick(View view) {
        if (!lanzamientoPermitido()) {
            return;
        }
        switch (view.getId()) {
            case R.id.tile_hdmi:
                openHdmi();
                break;
            case R.id.tile_apps:
                openApps();
                break;
            case R.id.tile_projection:
                openProjection();
                break;
            case R.id.tile_keystone:
                Toast.makeText(this, R.string.hint_keystone, Toast.LENGTH_SHORT).show();
                openProjection();
                break;
            case R.id.tile_focus:
                showFocusDialog();
                break;
            case R.id.tile_image:
                openImage();
                break;
            case R.id.tile_sound:
                showSoundDialog();
                break;
            case R.id.tile_wifi:
                openWifi();
                break;
            case R.id.tile_bt:
                openBluetooth();
                break;
            case R.id.tile_boot:
                openBootSource();
                break;
            case R.id.tile_settings:
                openSettingsHome();
                break;
            case R.id.tile_launcher:
                openOriginalLauncher();
                break;
            case R.id.tile_tools:
                openTools();
                break;
            default:
                break;
        }
    }

    /** Absorbe dobles pulsaciones rápidas (evita actividades duplicadas y tareas apiladas). */
    private boolean lanzamientoPermitido() {
        long ahora = SystemClock.elapsedRealtime();
        if (ahora - ultimoLanzamiento < INTERVALO_ANTIRREBOTE_MS) {
            return false;
        }
        ultimoLanzamiento = ahora;
        return true;
    }

    // --- Acciones de los mosaicos --------------------------------------------

    private void openHdmi() {
        // Cadena de respaldo: visor awlivetv (HDMI2) -> selector awsource -> Entradas de Android TV
        tryStart(R.string.tile_hdmi, FLAGS_FRESH,
                Shortcuts.liveHdmi(), Shortcuts.awsource(), Shortcuts.tvInputs());
    }

    private void openApps() {
        try {
            startActivity(new Intent(this, AppsActivity.class));
            setStatus(getString(R.string.hint_footer), false);
        } catch (ActivityNotFoundException e) {
            fail(R.string.tile_apps, false);
        } catch (SecurityException e) {
            fail(R.string.tile_apps, true);
        } catch (RuntimeException e) {
            fail(R.string.tile_apps, false);
        }
    }

    private void openTools() {
        try {
            startActivity(new Intent(this, ToolsActivity.class));
            setStatus(getString(R.string.hint_footer), false);
        } catch (ActivityNotFoundException e) {
            fail(R.string.tile_tools, false);
        } catch (SecurityException e) {
            fail(R.string.tile_tools, true);
        } catch (RuntimeException e) {
            fail(R.string.tile_tools, false);
        }
    }

    private void openProjection() {
        // Menú OEM «Configuración de proyección»: zoom, modo, corrección trapezoidal y efectos.
        tryStart(R.string.tile_projection, FLAGS_FRESH,
                Shortcuts.projection(), Shortcuts.settings(Shortcuts.CLS_PROJECTION_4));
    }

    private void openImage() {
        tryStart(R.string.tile_image, FLAGS_FRESH,
                Shortcuts.settings(Shortcuts.CLS_PICTURE_MODE),
                Shortcuts.settings(Shortcuts.CLS_BRIGHTNESS));
    }

    private void openWifi() {
        tryStart(R.string.tile_wifi, FLAGS_FRESH,
                Shortcuts.wifiIntent(),
                Shortcuts.settings(Shortcuts.CLS_WIFI));
    }

    private void openBluetooth() {
        tryStart(R.string.tile_bt, FLAGS_FRESH,
                Shortcuts.bluetoothIntent(),
                Shortcuts.settings(Shortcuts.CLS_BLUETOOTH));
    }

    private void openBootSource() {
        // Menú OEM «Customize boot source» (Cerrar / HDMI); no se cambia su valor aquí.
        tryStart(R.string.tile_boot, FLAGS_FRESH,
                Shortcuts.settings(Shortcuts.CLS_SIGNAL),
                Shortcuts.settings(Shortcuts.CLS_OTHER_SETTINGS));
    }

    private void openSettingsHome() {
        tryStart(R.string.tile_settings, FLAGS_FRESH,
                Shortcuts.settings(Shortcuts.CLS_SETTINGS_HOME));
    }

    private void openOriginalLauncher() {
        Intent intent = Shortcuts.htcLauncher().addFlags(FLAGS_NEW_TASK);
        try {
            startActivity(intent);
            setStatus(getString(R.string.hint_footer), false);
        } catch (ActivityNotFoundException e) {
            fail(R.string.tile_launcher, false);
        } catch (SecurityException e) {
            fail(R.string.tile_launcher, true);
        } catch (RuntimeException e) {
            fail(R.string.tile_launcher, false);
        }
    }

    private void openVolume() {
        try {
            sendBroadcast(Shortcuts.startReceiver("intent.start.volume"));
            setStatus(getString(R.string.hint_footer), false);
        } catch (SecurityException e) {
            // Si el broadcast estuviera protegido en otro firmware, se indica la vía del mando.
            failMensaje(getString(R.string.err_volume));
        } catch (RuntimeException e) {
            failMensaje(getString(R.string.err_volume));
        }
    }

    private void openSoundOutput() {
        tryStart(R.string.sound_title, FLAGS_FRESH, Shortcuts.settings(Shortcuts.CLS_SOUND_CHANNEL));
    }

    private void showFocusDialog() {
        dialogo = new AlertDialog.Builder(this)
                .setTitle(R.string.focus_title)
                .setMessage(R.string.focus_msg)
                .setPositiveButton(R.string.focus_ok, null)
                .create();
        dialogo.show();
    }

    private void showSoundDialog() {
        CharSequence[] items = new CharSequence[]{
                getString(R.string.sound_volume),
                getString(R.string.sound_output)
        };
        dialogo = new AlertDialog.Builder(this)
                .setTitle(R.string.sound_title)
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        openVolume();
                    } else {
                        openSoundOutput();
                    }
                })
                .setNegativeButton(R.string.sound_cancel, null)
                .create();
        dialogo.show();
    }

    // --- Lanzamiento seguro ---------------------------------------------------

    /**
     * Prueba los intents en orden; si la actividad no existe o el sistema la deniega,
     * pasa al siguiente y, si todos fallan, informa en pantalla sin perder la
     * navegación (el foco permanece en el launcher).
     */
    private void tryStart(int nameRes, int flags, Intent... candidates) {
        boolean denied = false;
        for (Intent intent : candidates) {
            intent.addFlags(flags);
            try {
                startActivity(intent);
                setStatus(getString(R.string.hint_footer), false);
                return;
            } catch (ActivityNotFoundException e) {
                // siguiente candidato
            } catch (SecurityException e) {
                denied = true;
            } catch (RuntimeException e) {
                // siguiente candidato
            }
        }
        fail(nameRes, denied);
    }

    private void fail(int nameRes, boolean denied) {
        failMensaje(getString(denied ? R.string.err_denied : R.string.err_generic,
                getString(nameRes)));
    }

    private void failMensaje(String msg) {
        setStatus(msg, true);
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private void setStatus(String text, boolean error) {
        status.setText(text);
        status.setTextColor(error ? colorError : colorDim);
    }
}
