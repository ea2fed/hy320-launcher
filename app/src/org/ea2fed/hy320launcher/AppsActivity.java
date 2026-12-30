package org.ea2fed.hy320launcher;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Lista de aplicaciones lanzables instaladas (LAUNCHER y LEANBACK_LAUNCHER).
 * Una entrada por paquete; se prefiere la actividad de TV (LEANBACK) cuando existe.
 * Sin iconos para mantener el consumo mínimo y porque no se usan recursos ajenos.
 */
public class AppsActivity extends Activity {

    private static final class Entry {
        final CharSequence label;
        final String pkg;
        final ComponentName component;

        Entry(CharSequence label, String pkg, ComponentName component) {
            this.label = label;
            this.pkg = pkg;
            this.component = component;
        }
    }

    private final List<Entry> entries = new ArrayList<>();
    private ListView list;
    private long ultimaApertura;
    private long creadaEn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        creadaEn = SystemClock.elapsedRealtime();
        setContentView(R.layout.activity_apps);
        list = findViewById(R.id.apps_list);
        loadApps();
        if (entries.isEmpty()) {
            list.setVisibility(View.GONE);
            ((TextView) findViewById(R.id.apps_hint)).setText(R.string.apps_empty);
            return;
        }
        list.setAdapter(new AppAdapter());
        list.setOnItemClickListener((parent, view, position, id) -> open(entries.get(position)));
        list.requestFocus();
    }

    private void loadApps() {
        PackageManager pm = getPackageManager();
        Map<String, Entry> byPackage = new LinkedHashMap<>();

        Intent leanback = new Intent(Intent.ACTION_MAIN);
        leanback.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> tv = pm.queryIntentActivities(leanback, 0);
        for (ResolveInfo ri : tv) {
            addEntry(byPackage, ri, false);
        }

        Intent launcher = new Intent(Intent.ACTION_MAIN);
        launcher.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> normal = pm.queryIntentActivities(launcher, 0);
        for (ResolveInfo ri : normal) {
            addEntry(byPackage, ri, true);
        }

        entries.addAll(byPackage.values());
        final Collator collator = Collator.getInstance(new Locale("es", "ES"));
        Collections.sort(entries, (a, b) -> collator.compare(
                a.label.toString(), b.label.toString()));
    }

    private void addEntry(Map<String, Entry> map, ResolveInfo ri, boolean onlyIfAbsent) {
        if (ri == null || ri.activityInfo == null || ri.activityInfo.packageName == null
                || ri.activityInfo.name == null) {
            return;
        }
        String pkg = ri.activityInfo.packageName;
        if (getPackageName().equals(pkg)) {
            return;
        }
        if (onlyIfAbsent && map.containsKey(pkg)) {
            return;
        }
        CharSequence label = ri.loadLabel(getPackageManager());
        ComponentName cn = new ComponentName(pkg, ri.activityInfo.name);
        map.put(pkg, new Entry(label, pkg, cn));
    }

    private void open(Entry entry) {
        // Antirrebote: evita lanzar dos veces la misma app por dobles pulsaciones.
        long ahora = SystemClock.elapsedRealtime();
        // Al abrir la lista, un OK repetido de la pulsación anterior no debe iniciar apps.
        if (ahora - creadaEn < 600L) {
            return;
        }
        if (ahora - ultimaApertura < 500L) {
            return;
        }
        ultimaApertura = ahora;
        Intent intent = new Intent().setComponent(entry.component)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            toast(getString(R.string.err_generic, entry.label));
        } catch (SecurityException e) {
            toast(getString(R.string.err_denied, entry.label));
        } catch (RuntimeException e) {
            toast(getString(R.string.err_generic, entry.label));
        }
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    private final class AppAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return entries.size();
        }

        @Override
        public Object getItem(int position) {
            return entries.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View row = convertView;
            if (row == null) {
                row = LayoutInflater.from(AppsActivity.this)
                        .inflate(R.layout.view_app, parent, false);
            }
            Entry entry = entries.get(position);
            ((TextView) row.findViewById(R.id.app_label)).setText(entry.label);
            ((TextView) row.findViewById(R.id.app_pkg)).setText(entry.pkg);
            return row;
        }
    }
}
