package io.github.alcallata.midiapasos;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.*;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private static final String WEB = "https://alcallata.github.io/Salud-app/";
    private WebView web;
    private ValueCallback<Uri[]> archivo;
    private String copia;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setFitsSystemWindows(true);
        setContentView(web);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(new Puente(), "AndroidPasos");
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (r.getUrl().toString().startsWith(WEB)) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl())); } catch (Exception ignored) { }
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params) {
                if (archivo != null) archivo.onReceiveValue(null);
                archivo = cb;
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                startActivityForResult(i, 1);
                return true;
            }
        });
        web.loadUrl(WEB);

        ArrayList<String> permisos = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= 29) permisos.add(Manifest.permission.ACTIVITY_RECOGNITION);
        if (Build.VERSION.SDK_INT >= 33) permisos.add(Manifest.permission.POST_NOTIFICATIONS);
        if (!permisos.isEmpty()) requestPermissions(permisos.toArray(new String[0]), 1);
    }

    @Override protected void onResume() { super.onResume(); PasosService.arrancar(this); }

    @Override public void onRequestPermissionsResult(int code, String[] p, int[] r) { PasosService.arrancar(this); }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        Uri uri = result == RESULT_OK && data != null ? data.getData() : null;
        if (code == 1 && archivo != null) {
            archivo.onReceiveValue(uri == null ? null : new Uri[]{uri});
            archivo = null;
        } else if (code == 2 && uri != null && copia != null) {
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                out.write(copia.getBytes(StandardCharsets.UTF_8));
                Toast.makeText(this, "Copia guardada", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "No se pudo guardar la copia", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }

    class Puente {
        @JavascriptInterface public String leer() { return PasosService.datos(MainActivity.this).getString("dias", "{}"); }

        @JavascriptInterface public void guardar(String nombre, String texto) {
            runOnUiThread(() -> {
                copia = texto;
                startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("application/json").putExtra(Intent.EXTRA_TITLE, nombre), 2);
            });
        }
    }
}
