package org.ea2fed.hy320launcher;

import android.content.ComponentName;
import android.content.Intent;
import android.provider.Settings;

/**
 * Componentes e intents OEM del HY320 utilizados por el launcher.
 *
 * Todos los accesos son mecanismos legítimos del firmware (actividades exportadas sin
 * permiso, acciones estándar de Android o el receptor exportado de htcsettings),
 * identificados por ingeniería inversa en la fase previa 2D. No se escribe en sysfs,
 * no se modifican propiedades persistentes ni se acciona ningún motor.
 */
final class Shortcuts {

    private Shortcuts() {
    }

    // --- Paquetes OEM ---------------------------------------------------------
    static final String PKG_LIVE = "com.softwinner.awlivetv";
    static final String CLS_LIVE = "com.softwinner.awlivetv.MainActivity";
    static final String PKG_SOURCE = "com.softwinner.awsource";
    static final String CLS_SOURCE = "com.softwinner.awsource.MainActivity";
    static final String PKG_TV_SETTINGS = "com.android.tv.settings";
    static final String CLS_TV_INPUTS = "com.android.tv.settings.system.InputsActivity";
    static final String PKG_SETTINGS = "com.htc.htcsettings";
    static final String CLS_START_RECEIVER = "com.htc.receiver.StartActionReceiver";
    static final String PKG_HTC_LAUNCHER = "com.htc.htclauncherhighenglishd08";
    static final String CLS_HTC_HOME = "com.htc.activity.HomeActivity";

    // --- Clases de com.htc.htcsettings ---------------------------------------
    static final String CLS_SETTINGS_HOME = "com.htc.activity.HomeActivity";
    static final String CLS_PROJECTION_3 = "com.htc.activity.ProjectionActivity3";
    static final String CLS_PROJECTION_4 = "com.htc.activity.ProjectionActivity4";
    static final String CLS_PICTURE_MODE = "com.htc.activity.PictureModeActivity";
    static final String CLS_BRIGHTNESS = "com.htc.activity.BrightnessActivity";
    static final String CLS_SOUND_CHANNEL = "com.htc.activity.SoundChannelActivity";
    static final String CLS_WIFI = "com.htc.activity.WIFIActivity";
    static final String CLS_BLUETOOTH = "com.htc.activity.BluetoothSettingActivity";
    static final String CLS_SIGNAL = "com.htc.activity.SignalActivity";
    static final String CLS_OTHER_SETTINGS = "com.htc.activity.OtherSettingsActivity";

    // --- Clases de com.android.tv.settings (pantallas estándar de Android TV) --
    static final String CLS_TV_MAIN = "com.android.tv.settings.MainSettings";
    static final String CLS_TV_STATUS = "com.android.tv.settings.about.StatusActivity";
    static final String CLS_TV_ABOUT = "com.android.tv.settings.about.AboutActivity";
    static final String CLS_TV_NETWORK = "com.android.tv.settings.connectivity.NetworkActivity";
    static final String CLS_TV_APPS = "com.android.tv.settings.device.apps.AppsActivity";

    // --- Parámetro que espera awlivetv ---------------------------------------
    static final String TV_DATA_NAME = "input_source";
    static final String HDMI_SOURCE = "HDMI2";

    // --- Intents --------------------------------------------------------------
    static Intent liveHdmi() {
        return new Intent()
                .setComponent(new ComponentName(PKG_LIVE, CLS_LIVE))
                .putExtra(TV_DATA_NAME, HDMI_SOURCE);
    }

    static Intent awsource() {
        return new Intent().setComponent(new ComponentName(PKG_SOURCE, CLS_SOURCE));
    }

    static Intent tvInputs() {
        return new Intent().setComponent(new ComponentName(PKG_TV_SETTINGS, CLS_TV_INPUTS));
    }

    static Intent settings(String cls) {
        return new Intent().setComponent(new ComponentName(PKG_SETTINGS, cls));
    }

    static Intent projection() {
        return settings(CLS_PROJECTION_3);
    }

    static Intent wifiIntent() {
        return new Intent(Settings.ACTION_WIFI_SETTINGS);
    }

    static Intent bluetoothIntent() {
        return new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
    }

    static Intent htcLauncher() {
        return new Intent().setComponent(new ComponentName(PKG_HTC_LAUNCHER, CLS_HTC_HOME));
    }

    /** Broadcast explícito al receptor exportado de htcsettings (sin permiso). */
    static Intent startReceiver(String action) {
        return new Intent(action).setComponent(new ComponentName(PKG_SETTINGS, CLS_START_RECEIVER));
    }

    // --- Pantallas de Ajustes de Android / Android TV (intents estándar) --------

    static Intent androidSettings() {
        return new Intent(Settings.ACTION_SETTINGS);
    }

    /** Opciones para desarrolladores (acción estándar; sin permiso). */
    static Intent developmentOptions() {
        return new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS);
    }

    /** Información del dispositivo (Acerca de del sistema). */
    static Intent deviceInfo() {
        return new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS);
    }

    /** Administración de aplicaciones (lista de apps instaladas). */
    static Intent manageApps() {
        return new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS);
    }

    /** Pantalla estándar de Android TV por componente (tv.settings). */
    static Intent tvSettings(String cls) {
        return new Intent().setComponent(new ComponentName(PKG_TV_SETTINGS, cls));
    }

    static Intent tvStatus() {
        return tvSettings(CLS_TV_STATUS);
    }

    static Intent tvAbout() {
        return tvSettings(CLS_TV_ABOUT);
    }

    static Intent tvNetwork() {
        return tvSettings(CLS_TV_NETWORK);
    }

    static Intent tvApps() {
        return tvSettings(CLS_TV_APPS);
    }

    static Intent tvMain() {
        return tvSettings(CLS_TV_MAIN);
    }

    static Intent otherSettings() {
        return settings(CLS_OTHER_SETTINGS);
    }
}
