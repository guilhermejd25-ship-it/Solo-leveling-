package com.guilherme.sololeveling;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.*;

public class MissionCenterActivity extends Activity {
    private static final int BG=0xFF070B16,PANEL=0xFF111B30,BLUE=0xFF65A8FF,GOLD=0xFFFFD477,MUTED=0xFFAFBDD5,PURPLE=0xFF9A75FF;
    private SharedPreferences p;private LinearLayout root;
    private final String[] names={"50 FLEXÕES","100 ABDOMINAIS","CORRER 1 KM"};
    private final String[] subtitles={"Contador de repetições com câmera e opção de registro manual","Contador de repetições com câmera e opção de registro manual","Acompanhe a caminhada pelo sensor de passos ou registre pelo app de saúde"};
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(16),dp(15),dp(16),dp(15));c.setBackground(shape(PANEL,0xFF293B5C,17));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(13);root.addView(c,lp);return c;}
    private void button(LinearLayout box,String title,Runnable run){Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setTextSize(13);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackground(shape(0xFF254A82,0xFF477DC2,12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48));lp.topMargin=dp(10);box.addView(b,lp);b.setOnClickListener(v->run.run());}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);p=getSharedPreferences("hunter_system",MODE_PRIVATE);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);render();}
    @Override protected void onResume(){super.onResume();if(p!=null)render();}
    private void render(){
        ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(20),dp(18),dp(28));root.setBackgroundColor(BG);scroll.addView(root);
        root.addView(text("SISTEMA • PAINEL DE OPERAÇÕES",11,BLUE,true));
        TextView title=text("CENTRAL DE MISSÕES",27,Color.WHITE,true);title.setPadding(0,dp(5),0,dp(4));root.addView(title);
        root.addView(text("Cada missão tem sua própria página e progresso. As quantidades são metas do jogo, não obrigações: adapte, faça pausas e escolha descansar quando precisar.",13,MUTED,false));
        int completed=0;for(int i=0;i<3;i++)if(p.getBoolean("task"+i,false))completed++;
        LinearLayout progress=card();progress.addView(text("CICLO DIÁRIO  •  "+completed+" / 3 CONCLUÍDAS",15,GOLD,true));
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(3);bar.setProgress(completed);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(PURPLE));progress.addView(bar,new LinearLayout.LayoutParams(-1,dp(9)));
        progress.addView(text("As missões renovam às 11:00 no horário do aparelho.",11,MUTED,false));
        for(int i=0;i<3;i++){final int index=i;boolean done=p.getBoolean("task"+i,false);LinearLayout c=card();c.addView(text("MISSÃO 0"+(i+1),11,BLUE,true));TextView h=text(names[i],18,Color.WHITE,true);h.setPadding(0,dp(5),0,dp(5));c.addView(h);c.addView(text(subtitles[i],13,MUTED,false));TextView status=text(done?"✦ CONCLUÍDA NESTE CICLO":"◇ DISPONÍVEL",12,done?GOLD:BLUE,true);status.setPadding(0,dp(9),0,0);c.addView(status);c.addView(text("RECOMPENSA: 100 XP + moedas do sistema",11,GOLD,true));button(c,done?"VER DETALHES":"ABRIR MISSÃO  →",()->{Intent it=new Intent(this,MissionDetailActivity.class);it.putExtra("mission_index",index);startActivityForResult(it,910+index);});}
        LinearLayout footer=card();footer.addView(text("LEMBRETE DO SISTEMA",12,GOLD,true));footer.addView(text("Movimento leve, mobilidade, caminhada e descanso são opções. Se sentir dor, tontura ou mal-estar, pare. Não precisa compensar missões perdidas.",12,Color.WHITE,false));button(footer,"VOLTAR AO SISTEMA PRINCIPAL",()->finish());setContentView(scroll);
    }
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(result!=RESULT_OK||data==null){render();return;}setResult(RESULT_OK,data);finish();}
}
