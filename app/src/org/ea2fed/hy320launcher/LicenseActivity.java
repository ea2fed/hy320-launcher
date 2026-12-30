package org.ea2fed.hy320launcher;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Texto completo de la licencia GPL-3.0 incluido en los assets del APK.
 * Solo lectura; sin red ni permisos.
 */
public class LicenseActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_license);
        TextView texto = findViewById(R.id.license_text);
        texto.setText(leerLicencia());
        texto.setTextIsSelectable(true);
    }

    private String leerLicencia() {
        try (InputStream in = getAssets().open("gpl-3.0.txt")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            return out.toString("UTF-8");
        } catch (IOException e) {
            return getString(R.string.license_error);
        }
    }
}
