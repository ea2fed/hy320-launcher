package org.ea2fed.hy320launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * «Acerca de HY320 Launcher» (versión 0.3.0): versión, licencia GPL-3.0, aviso de no
 * afiliación y acceso al texto completo de la licencia incluido en la aplicación.
 */
public class AboutActivity extends Activity implements View.OnClickListener {

    private LinearLayout lista;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        lista = findViewById(R.id.about_list);

        TextView nombre = new TextView(this);
        nombre.setText(R.string.app_name);
        nombre.setTextColor(getColor(R.color.text));
        nombre.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30f);
        nombre.setTypeface(Typeface.DEFAULT_BOLD);
        lista.addView(nombre, margen(22, 4, 22, 0));

        TextView version = new TextView(this);
        version.setText(versionTexto());
        version.setTextColor(getColor(R.color.dim));
        version.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        lista.addView(version, margen(22, 0, 22, 10));

        addTexto(R.string.about_desc);

        addSeccion(R.string.about_license_h);
        addTexto(R.string.about_license);

        addSeccion(R.string.about_affil_h);
        addTexto(R.string.about_affil);

        addSeccion(R.string.about_source_h);
        addTexto(R.string.about_source);

        View fila = getLayoutInflater().inflate(R.layout.view_tool, lista, false);
        ((TextView) fila.findViewById(R.id.tool_title)).setText(R.string.about_license_open);
        ((TextView) fila.findViewById(R.id.tool_sub)).setText(R.string.about_license_sub);
        fila.setContentDescription(getString(R.string.about_license_open) + ", "
                + getString(R.string.about_license_sub));
        fila.setOnClickListener(this);
        LinearLayout.LayoutParams lp = margen(0, 14, 0, 0);
        lista.addView(fila, lp);
        fila.requestFocus();
    }

    private String versionTexto() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return getString(R.string.about_version, pi.versionName, (int) pi.getLongVersionCode());
        } catch (PackageManager.NameNotFoundException e) {
            return getString(R.string.app_name);
        }
    }

    private void addSeccion(int textoRes) {
        TextView t = new TextView(this);
        t.setText(textoRes);
        t.setTextColor(getColor(R.color.accent));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setLetterSpacing(0.06f);
        LinearLayout.LayoutParams lp = margen(22, 14, 22, 2);
        lista.addView(t, lp);
    }

    private void addTexto(int textoRes) {
        TextView t = new TextView(this);
        t.setText(textoRes);
        t.setTextColor(getColor(R.color.text));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        t.setLineSpacing(0f, 1.15f);
        LinearLayout.LayoutParams lp = margen(22, 2, 22, 2);
        lista.addView(t, lp);
    }

    private LinearLayout.LayoutParams margen(int izq, int arriba, int der, int abajo) {
        float d = getResources().getDisplayMetrics().density;
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = Math.round(izq * d);
        lp.topMargin = Math.round(arriba * d);
        lp.rightMargin = Math.round(der * d);
        lp.bottomMargin = Math.round(abajo * d);
        return lp;
    }

    @Override
    public void onClick(View view) {
        startActivity(new Intent(this, LicenseActivity.class));
    }
}
