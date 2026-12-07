package com.guilherme.sololeveling;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.*;

public class MissionDetailActivity extends Activity {
    private static final int BG=0xFF070B16,PANEL=0xFF111B30,BLUE=0xFF65A8FF,GOLD=0xFFFFD477,MUTED=0xFFAFBDD5;
    private int index;private SharedPreferences p;
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private void button(LinearLayout box,String title,Runnable run){Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setTextSize(13);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackground(shape(0xFF254A82,0xFF477DC2,12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(50));lp.topMargin=dp(11);box.addView(b,lp);b.setOnClickListener(v->run.run());}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);p=getSharedPreferences("hunter_system",MODE_PRIVATE);index=getIntent().getIntExtra("mission_index",0);if(index<0||index>2)index=0;getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);render();}
    private void send(String action){Intent data=new Intent();data.putExtra("mission_action",action);data.putExtra("task_index",index);setResult(RESULT_OK,data);finish();}
    private void render(){
        String[] names={"50 FLEXÕES","100 ABDOMINAIS","CORRER 1 KM"};
        String[] desc={"Meta do sistema: 50 flexões. O contador usa a câmera para reconhecer as repetições e salva o progresso do dia. Você pode dividir em séries, adaptar o movimento ou parar quando precisar.","Meta do sistema: 100 abdominais. O contador usa a câmera para reconhecer as repetições e salva o progresso do dia. Faça apenas movimentos confortáveis, com pausas, e não force para alcançar o número.","Meta do sistema: caminhar 1 km. O sensor estima a distância a partir dos passos, então o valor pode variar. Caminhe em ritmo confortável e encerre quando quiser."};
        ScrollView scroll=new ScrollView(this);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(22),dp(20),dp(30));root.setBackgroundColor(BG);scroll.addView(root);
        root.addView(text("SISTEMA • MISSÃO INDIVIDUAL 0"+(index+1),11,BLUE,true));TextView title=text(names[index],26,Color.WHITE,true);title.setPadding(0,dp(7),0,dp(9));root.addView(title);
        LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(17),dp(16),dp(17),dp(16));c.setBackground(shape(PANEL,0xFF293B5C,17));root.addView(c);
        c.addView(text("OBJETIVO",12,GOLD,true));TextView body=text(desc[index],15,Color.WHITE,false);body.setPadding(0,dp(9),0,dp(13));c.addView(body);c.addView(text("RECOMPENSA AO REGISTRAR: 100 XP + moedas do sistema",12,GOLD,true));
        boolean done=p.getBoolean("task"+index,false);c.addView(text(done?"STATUS: CONCLUÍDA NESTE CICLO":"STATUS: AGUARDANDO REGISTRO",12,done?GOLD:BLUE,true));
        if(index==0||index==1){
            String type=index==0?"pushup":"situp";int goal=index==0?50:100;
            java.util.Calendar cycle=java.util.Calendar.getInstance();if(cycle.get(java.util.Calendar.HOUR_OF_DAY)<11)cycle.add(java.util.Calendar.DAY_OF_YEAR,-1);String cycleDate=new java.text.SimpleDateFormat("yyyyMMdd",java.util.Locale.US).format(cycle.getTime());int saved=p.getInt("camera_reps_"+type+"_"+cycleDate,0);
            c.addView(text("PROGRESSO DA CÂMERA: "+Math.min(saved,goal)+" / "+goal,13,BLUE,true));
            button(root,"ABRIR CONTADOR COM CÂMERA",()->{if(done){send("back");return;}send("camera");});
            button(root,"REGISTRAR META CONCLUÍDA MANUALMENTE",()->{if(done){send("back");return;}send("complete");});
        } else {
            button(root,"INICIAR CONTADOR DE CAMINHADA",()->{if(done){send("back");return;}send("walk");});
            button(root,"REGISTRAR 1 KM PELO APP DE SAÚDE",()->{if(done){send("back");return;}send("complete");});
        }
        button(root,"ABRIR BIBLIOTECA DE MOVIMENTOS",()->startActivity(new Intent(this,ExerciseLibraryActivity.class)));
        button(root,"VOLTAR À CENTRAL DE MISSÕES",()->{setResult(RESULT_CANCELED);finish();});
        TextView note=text("As metas são opcionais e podem ser adaptadas. Divida em séries, faça pausas e não tente compensar dias perdidos. Pare se sentir dor, tontura ou mal-estar.",11,MUTED,false);note.setPadding(0,dp(17),0,0);root.addView(note);setContentView(scroll);
    }
}
