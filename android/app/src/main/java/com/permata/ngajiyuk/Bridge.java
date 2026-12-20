package com.permata.ngajiyuk;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;

import java.util.Locale;

/** Jembatan JavaScript → Android, dipanggil dari halaman lewat window.Native. */
public class Bridge implements SensorEventListener {
    private final Context ctx;
    private float heading;
    private final float[] rot = new float[9];
    private final float[] ori = new float[3];
    private TextToSpeech tts;
    private volatile boolean ttsReady;

    Bridge(Context c) {
        ctx = c.getApplicationContext();
    }

    private PendingIntent pending(int id, Intent i) {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
        return PendingIntent.getBroadcast(ctx, id, i, flags);
    }

    /** Jadwalkan notifikasi adzan. */
    @JavascriptInterface
    public void alarm(int id, long time, String title, String text) {
        alarm2(id, time, title, text, null);
    }

    /** Sama seperti alarm(), dengan kanal notifikasi: null = adzan, "pengingat" = pengingat sebelum waktu sholat. */
    @JavascriptInterface
    public void alarm2(int id, long time, String title, String text, String channel) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(ctx, Receiver.class);
        i.putExtra("t", title);
        i.putExtra("m", text);
        if (channel != null) i.putExtra("c", channel);
        PendingIntent pi = pending(id, i);
        boolean exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms();
        if (Build.VERSION.SDK_INT >= 23) {
            if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi);
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi);
        } else {
            am.setExact(AlarmManager.RTC_WAKEUP, time, pi);
        }
    }

    @JavascriptInterface
    public void cancel(int id) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(pending(id, new Intent(ctx, Receiver.class)));
    }

    /** true bila jam adzan bisa tepat waktu (izin "Alarm & pengingat"). */
    @JavascriptInterface
    public boolean exactOk() {
        if (Build.VERSION.SDK_INT < 31) return true;
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        return am != null && am.canScheduleExactAlarms();
    }

    @JavascriptInterface
    public void compass(boolean on) {
        SensorManager sm = (SensorManager) ctx.getSystemService(Context.SENSOR_SERVICE);
        if (sm == null) return;
        if (on) {
            Sensor s = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
            if (s != null) sm.registerListener(this, s, SensorManager.SENSOR_DELAY_UI);
        } else {
            sm.unregisterListener(this);
        }
    }

    @JavascriptInterface
    public float heading() {
        return heading;
    }

    @JavascriptInterface
    public void setup() {
        Receiver.channel(ctx);
        initTts();
    }

    private void initTts() {
        if (tts == null) tts = new TextToSpeech(ctx, status -> ttsReady = status == TextToSpeech.SUCCESS);
    }

    /** Ucapkan teks Arab. -3 = mesin suara sedang disiapkan; nilai negatif lain = bahasa Arab tidak tersedia. */
    @JavascriptInterface
    public int speak(String text) {
        if (tts == null || !ttsReady) {
            initTts();
            return -3;
        }
        int lang = tts.setLanguage(new Locale("ar"));
        tts.setSpeechRate(0.75f);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ngaji");
        return lang;
    }

    @JavascriptInterface
    public void stopSpeak() {
        if (tts != null) tts.stop();
    }

    /** Layanan latar agar murottal tetap berbunyi saat layar mati. */
    @JavascriptInterface
    public void open(String url) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Exception e) { /* tidak ada aplikasi yang bisa membuka */ }
    }

    @JavascriptInterface
    public void bg(boolean on, String text) {
        Intent i = new Intent(ctx, PlayService.class);
        try {
            if (on) {
                i.putExtra("m", text);
                if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i);
                else ctx.startService(i);
            } else {
                ctx.stopService(i);
            }
        } catch (Exception ignored) {
            // Android 12+ bisa menolak bila aplikasi tidak sedang terbuka.
        }
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        SensorManager.getRotationMatrixFromVector(rot, e.values);
        SensorManager.getOrientation(rot, ori);
        heading = (float) Math.toDegrees(ori[0]);
    }

    @Override
    public void onAccuracyChanged(Sensor s, int accuracy) {
    }
}
