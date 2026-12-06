package com.guilherme.sololeveling;

import android.app.*;
import android.os.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class AlarmActivity extends Activity {
    private Ringtone ringtone;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags( android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        LinearLayout box=new LinearLayout(this); box.setOrientation(1); box.setGravity(Gravity.CENTER);
        box.setPadding(32,32,32,32); box.setBackgroundColor(Color.rgb(5,8,20));
        TextView title=new TextView(this); title.setText("⚔️ O SISTEMA ESTÁ TE CHAMANDO!"); title.setTextColor(Color.WHITE); title.setTextSize(25); title.setGravity(Gravity.CENTER);
        TextView sub=new TextView(this); sub.setText("São 11:00, Caçador! Suas missões diárias aguardam."); sub.setTextColor(Color.LTGRAY); sub.setTextSize(17); sub.setGravity(Gravity.CENTER); sub.setPadding(0,28,0,40);
        Button stop=new Button(this); stop.setText("DESLIGAR ALARME"); stop.setOnClickListener(v->finishAlarm());
        box.addView(title); box.addView(sub); box.addView(stop); setContentView(box);
        try {
            Uri sound=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if(sound==null) sound=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            ringtone=RingtoneManager.getRingtone(this,sound);
            if(Build.VERSION.SDK_INT>=28) ringtone.setLooping(true);
            ringtone.play();
        } catch(Exception ignored) {}
    }
    private void finishAlarm() {
        if(ringtone!=null && ringtone.isPlaying()) ringtone.stop();
        ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).cancel(AlarmReceiver.ALARM_ID);
        finish();
    }
    @Override protected void onDestroy() {
        if(ringtone!=null && ringtone.isPlaying()) ringtone.stop();
        super.onDestroy();
    }
}