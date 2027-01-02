package io.github.alcallata.midiapasos;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.hardware.*;
import android.os.*;
import android.provider.Settings;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONObject;

/** Cuenta los pasos con el sensor del móvil mientras muestra una notificación fija. */
public class PasosService extends Service implements SensorEventListener {
    private static final String CANAL = "pasos";
    private boolean escuchando;

    static boolean permitido(Context c) {
        return Build.VERSION.SDK_INT < 29
            || c.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED;
    }

    static void arrancar(Context c) {
        if (!permitido(c)) return;
        try { c.startForegroundService(new Intent(c, PasosService.class)); } catch (Exception ignored) { }
    }

    static SharedPreferences datos(Context c) { return c.getSharedPreferences("pasos", MODE_PRIVATE); }

    static String hoy() { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }

    private Notification aviso(int pasos) {
        PendingIntent abrir = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this, CANAL).setSmallIcon(R.drawable.ic_paso)
            .setContentTitle("Mi día").setContentText("Hoy: " + pasos + " pasos")
            .setContentIntent(abrir).setOnlyAlertOnce(true).setOngoing(true).build();
    }

    private int pasosDeHoy() {
        try { return new JSONObject(datos(this).getString("dias", "{}")).optInt(hoy()); } catch (Exception e) { return 0; }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (!permitido(this)) { stopSelf(); return START_NOT_STICKY; }
        getSystemService(NotificationManager.class).createNotificationChannel(
            new NotificationChannel(CANAL, "Contador de pasos", NotificationManager.IMPORTANCE_LOW));
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, aviso(pasosDeHoy()), ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH);
        else startForeground(1, aviso(pasosDeHoy()));
        if (!escuchando) {
            SensorManager sm = getSystemService(SensorManager.class);
            Sensor sensor = sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
            if (sensor == null) { stopSelf(); return START_NOT_STICKY; }
            escuchando = sm.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL, 60_000_000);
        }
        return START_STICKY;
    }

    /** El sensor da el total desde el último reinicio: se suma la diferencia al día actual. */
    @Override public void onSensorChanged(SensorEvent event) {
        SharedPreferences p = datos(this);
        long total = (long) event.values[0];
        long anterior = p.getLong("ultimo", -1);
        int arranque = Settings.Global.getInt(getContentResolver(), Settings.Global.BOOT_COUNT, 0);
        long nuevos = anterior < 0 ? 0 : (arranque != p.getInt("arranque", arranque) || total < anterior) ? total : total - anterior;
        try {
            JSONObject dias = new JSONObject(p.getString("dias", "{}"));
            String k = hoy();
            dias.put(k, dias.optInt(k) + (int) nuevos);
            p.edit().putLong("ultimo", total).putInt("arranque", arranque).putString("dias", dias.toString()).apply();
            getSystemService(NotificationManager.class).notify(1, aviso(dias.optInt(k)));
        } catch (Exception ignored) { }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    @Override public void onDestroy() {
        getSystemService(SensorManager.class).unregisterListener(this);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
