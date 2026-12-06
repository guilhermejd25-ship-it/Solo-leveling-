package com.guilherme.sololeveling;

import android.app.*;
import android.content.*;
import android.os.*;
import android.provider.Settings;
import android.net.Uri;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Color;
import java.util.Calendar;

public class AlarmReceiver extends BroadcastReceiver {
    static final int ALARM_ID = 1100;
    @Override public void onReceive(Context context, Intent intent) {
        Intent screen = new Intent(context, AlarmActivity.class);
        screen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent full = PendingIntent.getActivity(context, ALARM_ID, screen,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String channel = "solo_leveling_alarm";
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(channel, "Despertador do Sistema", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Alarme diário do Solo Leveling");
            ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            nm.createNotificationChannel(ch);
        }
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, channel) : new Notification.Builder(context);
        b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
         .setContentTitle("⚔️ O SISTEMA ESTÁ TE CHAMANDO!")
         .setContentText("Suas missões diárias estão esperando, Caçador!")
         .setCategory(Notification.CATEGORY_ALARM).setPriority(Notification.PRIORITY_MAX)
         .setOngoing(true).setAutoCancel(false).setContentIntent(full);
        if (Build.VERSION.SDK_INT >= 29) b.setFullScreenIntent(full, true);
        nm.notify(ALARM_ID, b.build());
        try { context.startActivity(screen); } catch (Exception ignored) { }
        scheduleNext(context);
    }
    static void scheduleNext(Context context) {
        AlarmManager am=(AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
        Intent i=new Intent(context, AlarmReceiver.class);
        PendingIntent pi=PendingIntent.getBroadcast(context, ALARM_ID, i, PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Calendar c=Calendar.getInstance(); c.set(Calendar.HOUR_OF_DAY,11); c.set(Calendar.MINUTE,0); c.set(Calendar.SECOND,0); c.set(Calendar.MILLISECOND,0);
        if(c.getTimeInMillis()<=System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR,1);
        if(Build.VERSION.SDK_INT>=23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),pi);
        else am.setExact(AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),pi);
    }
}