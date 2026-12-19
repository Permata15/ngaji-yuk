package com.permata.ngajiyuk;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;

/** Menampilkan notifikasi adzan saat waktu sholat tiba. */
public class Receiver extends BroadcastReceiver {
    static final String CHANNEL = "adzan_v2";
    static final String REMIND = "pengingat";

    static Uri sound(Context c) {
        return Uri.parse("android.resource://" + c.getPackageName() + "/" + R.raw.adzan);
    }

    static NotificationManager channel(Context c) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null && Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "Adzan", NotificationManager.IMPORTANCE_HIGH);
            AudioAttributes aa = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            ch.setSound(sound(c), aa);
            nm.createNotificationChannel(ch);
            nm.createNotificationChannel(new NotificationChannel(REMIND, "Pengingat sholat", NotificationManager.IMPORTANCE_DEFAULT));
        }
        return nm;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onReceive(Context c, Intent i) {
        NotificationManager nm = channel(c);
        if (nm == null) return;
        String chan = i.getStringExtra("c");
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            b = new Notification.Builder(c, chan != null ? chan : CHANNEL);
        } else if (chan == null) {
            b = new Notification.Builder(c).setSound(sound(c)).setPriority(Notification.PRIORITY_HIGH);
        } else {
            b = new Notification.Builder(c).setDefaults(Notification.DEFAULT_SOUND).setPriority(Notification.PRIORITY_HIGH);
        }
        Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        int flags = Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0;
        b.setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(i.getStringExtra("t"))
                .setContentText(i.getStringExtra("m"))
                .setAutoCancel(true)
                .setContentIntent(PendingIntent.getActivity(c, 0, open, flags));
        try {
            nm.notify(7, b.build());
        } catch (SecurityException ignored) {
            // izin notifikasi belum diberikan
        }
    }
}
