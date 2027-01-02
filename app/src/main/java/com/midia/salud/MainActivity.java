package com.midia.salud;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity implements SensorEventListener {
    private static final int REQUEST_FILE = 10;
    private static final int REQUEST_SAVE_BACKUP = 11;
    private static final int REQUEST_ACTIVITY_PERMISSION = 12;
    private static final String ACTIVITY_PERMISSION = "android.permission.ACTIVITY_RECOGNITION";
    private static final String STEP_PREFS = "step_counter";
    private static final String STEP_DATA = "steps_by_date";

    private WebView webView;
    private ValueCallback<Uri[]> fileCallback;
    private String pendingBackupName;
    private String pendingBackupContent;
    private SensorManager sensorManager;
    private Sensor stepCounter;
    private SharedPreferences stepPreferences;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(getColor(R.color.brand_teal));

        stepPreferences = getSharedPreferences(STEP_PREFS, MODE_PRIVATE);
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        stepCounter = sensorManager == null ? null : sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        webView = new WebView(this);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setDatabaseEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowContentAccess(true);
        webView.getSettings().setSupportZoom(false);
        webView.addJavascriptInterface(new AndroidPasos(), "AndroidPasos");
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                return !"file".equals(uri.getScheme())
                        || uri.getPath() == null
                        || !uri.getPath().startsWith("/android_asset/");
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(
                    WebView view,
                    ValueCallback<Uri[]> callback,
                    FileChooserParams params
            ) {
                if (fileCallback != null) {
                    fileCallback.onReceiveValue(null);
                }
                fileCallback = callback;
                try {
                    startActivityForResult(params.createIntent(), REQUEST_FILE);
                    return true;
                } catch (Exception error) {
                    fileCallback = null;
                    callback.onReceiveValue(null);
                    return false;
                }
            }
        });

        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
        requestStepPermissionIfNeeded();
    }

    @Override
    protected void onResume() {
        super.onResume();
        startStepCounterIfAllowed();
    }

    @Override
    protected void onPause() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.removeJavascriptInterface("AndroidPasos");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    private void requestStepPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                && checkSelfPermission(ACTIVITY_PERMISSION) != PackageManager.PERMISSION_GRANTED
                && !stepPreferences.getBoolean("permission_prompted", false)) {
            stepPreferences.edit().putBoolean("permission_prompted", true).apply();
            requestPermissions(new String[]{ACTIVITY_PERMISSION}, REQUEST_ACTIVITY_PERMISSION);
        } else {
            startStepCounterIfAllowed();
        }
    }

    private boolean hasStepPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                || checkSelfPermission(ACTIVITY_PERMISSION) == PackageManager.PERMISSION_GRANTED;
    }

    private void startStepCounterIfAllowed() {
        if (hasStepPermission() && sensorManager != null && stepCounter != null) {
            sensorManager.registerListener(this, stepCounter, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_STEP_COUNTER || event.values.length == 0) {
            return;
        }

        float currentCounter = event.values[0];
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String lastDate = stepPreferences.getString("last_date", null);
        float lastCounter = stepPreferences.getFloat("last_counter", currentCounter);
        float baseline;

        if (lastDate == null) {
            baseline = currentCounter;
        } else if (currentCounter < lastCounter) {
            baseline = currentCounter;
        } else if (!today.equals(lastDate)) {
            baseline = lastCounter;
        } else {
            baseline = stepPreferences.getFloat("baseline_" + today, currentCounter);
        }

        int stepsToday = Math.max(0, Math.round(currentCounter - baseline));
        JSONObject days;
        try {
            days = new JSONObject(stepPreferences.getString(STEP_DATA, "{}"));
            days.put(today, stepsToday);
        } catch (JSONException error) {
            Log.e("MiDia", "No se pudieron guardar los pasos del día.", error);
            return;
        }

        stepPreferences.edit()
                .putString(STEP_DATA, days.toString())
                .putString("last_date", today)
                .putFloat("last_counter", currentCounter)
                .putFloat("baseline_" + today, baseline)
                .apply();
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_ACTIVITY_PERMISSION
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startStepCounterIfAllowed();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_FILE && fileCallback != null) {
            Uri[] result = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
            fileCallback.onReceiveValue(result);
            fileCallback = null;
            return;
        }

        if (requestCode == REQUEST_SAVE_BACKUP) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                writeBackup(data.getData());
            } else {
                pendingBackupContent = null;
                Toast.makeText(this, "Guardado cancelado.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void writeBackup(Uri destination) {
        ContentResolver resolver = getContentResolver();
        try (OutputStream output = resolver.openOutputStream(destination)) {
            if (output == null || pendingBackupContent == null) {
                throw new IOException("No se pudo abrir el archivo de destino.");
            }
            output.write(pendingBackupContent.getBytes(StandardCharsets.UTF_8));
            Toast.makeText(this, "Copia guardada.", Toast.LENGTH_SHORT).show();
        } catch (IOException error) {
            Toast.makeText(this, "No se pudo guardar la copia.", Toast.LENGTH_LONG).show();
        } finally {
            pendingBackupContent = null;
            pendingBackupName = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    private final class AndroidPasos {
        @JavascriptInterface
        public String leer() {
            return stepPreferences.getString(STEP_DATA, "{}");
        }

        @JavascriptInterface
        public boolean disponible() {
            return stepCounter != null && hasStepPermission();
        }

        @JavascriptInterface
        public String estado() {
            if (stepCounter == null) {
                return "Este móvil no dispone de sensor de pasos; puedes anotarlos manualmente.";
            }
            if (!hasStepPermission()) {
                return "Concede el permiso de actividad física para contar pasos.";
            }
            return "Se cuentan los pasos mientras Mi día está abierta.";
        }

        @JavascriptInterface
        public void guardar(String name, String content) {
            runOnUiThread(() -> {
                pendingBackupName = safeFileName(name);
                pendingBackupContent = content;
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/json");
                intent.putExtra(Intent.EXTRA_TITLE, pendingBackupName);
                startActivityForResult(intent, REQUEST_SAVE_BACKUP);
            });
        }
    }

    private String safeFileName(String requestedName) {
        if (requestedName == null || !requestedName.matches("[A-Za-z0-9._-]+\\.json")) {
            return "mi-dia-respaldo.json";
        }
        return requestedName;
    }
}
