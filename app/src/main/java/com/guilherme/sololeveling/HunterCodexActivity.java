package com.guilherme.sololeveling;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class HunterCodexActivity extends Activity {
    private static final int BG=0xFF070B16, PANEL=0xFF111B30, BLUE=0xFF65A8FF, GOLD=0xFFFFD477, MUTED=0xFFAFBDD5;
    private SharedPreferences p;
    private LinearLayout root;
    private int level,xp,coins;
    private final String[] monarchs={"Baran • Monarca das Chamas","Rakan • Monarca das Presas","Sillad • Monarca da Geada","Querehsha • Monarca das Pragas","Legia • Monarca do Princípio","Tarnak • Monarca do Corpo de Ferro","Yogumunt • Monarca da Transfiguração","Antares • Monarca da Destruição"};
    private final String[] lore={"Um soberano ligado a chamas e batalhas lendárias. Registro de arquivo desbloqueado para caçadores experientes.","Uma força feroz cujo nome ficou marcado nas antigas histórias dos portais.","O frio e a paciência definem este registro de um dos grandes soberanos.","Uma presença associada a pragas e criaturas de outro mundo.","Um monarca ligado à origem e aos mistérios dos portais.","Uma entidade de resistência extraordinária, descrita nos registros como corpo de ferro.","Um soberano associado a transformação e legiões monstruosas.","O grande inimigo no topo dos registros. Seu arquivo exige a patente máxima de acesso."};
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout card(String heading){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(15),dp(14),dp(15),dp(14));c.setBackground(shape(PANEL,0xFF293B5C,16));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(12);root.addView(c,lp);if(heading!=null)c.addView(text(heading,13,BLUE,true));return c;}
    private void button(LinearLayout box,String title,Runnable run){Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setTextSize(12);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackground(shape(0xFF254A82,0xFF477DC2,12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(46));lp.topMargin=dp(8);box.addView(b,lp);b.setOnClickListener(v->run.run());}
    private String today(){return new SimpleDateFormat("yyyyMMdd",Locale.US).format(new Date());}
    private int required(int l){return 100+(Math.max(1,l)-1)*25;}
    private void gainXp(int amount){int l=p.getInt("level",1),x=p.getInt("xp",0)+amount;int gained=0;while(x>=required(l)){x-=required(l);l++;gained++;}coins=p.getInt("coins",0);p.edit().putInt("level",l).putInt("xp",x).apply();if(gained>0)new AlertDialog.Builder(this).setTitle("LEVEL UP! +"+gained).setMessage("Você alcançou o nível "+l+". O próximo nível exige "+required(l)+" XP.").setPositiveButton("CONTINUAR",null).show();}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);p=getSharedPreferences("hunter_system",MODE_PRIVATE);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);render();}
    @Override protected void onResume(){super.onResume();if(p!=null)render();}
    private void render(){
        level=p.getInt("level",1);xp=p.getInt("xp",0);coins=p.getInt("coins",0);
        ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(20),dp(18),dp(30));root.setBackgroundColor(BG);scroll.addView(root);
        root.addView(text("SISTEMA • ARQUIVO CLASSIFICADO",11,BLUE,true));
        TextView title=text("SHADOW MONARCH",28,Color.WHITE,true);title.setPadding(0,dp(5),0,dp(3));root.addView(title);
        root.addView(text("Códice, recompensas de presença e contratos opcionais.",13,MUTED,false));
        LinearLayout profile=card("REGISTRO DO CAÇADOR");profile.addView(text("NÍVEL "+level+"  •  "+xp+" / "+required(level)+" XP",18,Color.WHITE,true));profile.addView(text("A curva de experiência aumenta em 25 XP a cada nível.",12,MUTED,false));
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(required(level));bar.setProgress(xp);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(BLUE));profile.addView(bar,new LinearLayout.LayoutParams(-1,dp(9)));
        LinearLayout daily=card("RECOMPENSA DE PRESENÇA");
        String claimed=p.getString("login_claim_date","");int streak=p.getInt("login_streak",0);
        daily.addView(text("SEQUÊNCIA ATUAL: "+streak+" dia(s)",16,GOLD,true));
        daily.addView(text("Bônus de entrada: 40 XP + 5 XP por dia consecutivo (máximo 100 XP) e 25 moedas. É opcional, sem punição por faltar.",12,MUTED,false));
        Button claim=new Button(this);claim.setAllCaps(false);claim.setTextColor(Color.WHITE);claim.setTextSize(13);claim.setBackground(shape(0xFF254A82,0xFF477DC2,12));
        boolean already=claimed.equals(today());claim.setText(already?"RECOMPENSA DE HOJE COLETADA":"COLETAR RECOMPENSA DE HOJE");claim.setEnabled(!already);daily.addView(claim,new LinearLayout.LayoutParams(-1,dp(48)));
        claim.setOnClickListener(v->{String now=today();Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_YEAR,-1);String yesterday=new SimpleDateFormat("yyyyMMdd",Locale.US).format(c.getTime());String last=p.getString("login_claim_date","");int nextStreak=last.equals(yesterday)?p.getInt("login_streak",0)+1:1;int bonus=Math.min(100,40+Math.max(0,nextStreak-1)*5);coins=p.getInt("coins",0)+25;p.edit().putString("login_claim_date",now).putInt("login_streak",nextStreak).putInt("coins",coins).apply();gainXp(bonus);new AlertDialog.Builder(this).setTitle("RECOMPENSA COLETADA").setMessage("+"+bonus+" XP\n+25 moedas\nSequência: "+nextStreak+" dia(s)").setPositiveButton("ÓTIMO",(d,w)->render()).show();});
        LinearLayout weekly=card("CONTRATOS SEMANAIS • OPCIONAIS");
        weekly.addView(text("Pequenas missões fora do treino. Marque apenas quando realmente concluir. Cada contrato rende 30 XP, uma vez por semana.",12,MUTED,false));
        String[] tasks={"Aprender algo novo ou ler por alguns minutos","Organizar um pequeno espaço","Reservar um momento de descanso e recuperação"};
        Calendar monday=Calendar.getInstance();monday.setFirstDayOfWeek(Calendar.MONDAY);monday.set(Calendar.DAY_OF_WEEK,Calendar.MONDAY);String week=new SimpleDateFormat("yyyyMMdd",Locale.US).format(monday.getTime());
        for(int i=0;i<tasks.length;i++){final int index=i;String key="codex_week_"+week+"_"+i;CheckBox cb=new CheckBox(this);cb.setText(tasks[i]);cb.setTextColor(Color.WHITE);cb.setTextSize(13);cb.setChecked(p.getBoolean(key,false));cb.setEnabled(!p.getBoolean(key,false));weekly.addView(cb);cb.setOnCheckedChangeListener((v,checked)->{if(checked&&!p.getBoolean(key,false)){p.edit().putBoolean(key,true).apply();gainXp(30);Toast.makeText(this,"Contrato registrado • +30 XP",Toast.LENGTH_SHORT).show();cb.setEnabled(false);render();}});}
        LinearLayout archive=card("CÓDICE DOS OITO MONARCAS");
        archive.addView(text("Os registros são textos originais resumidos para o universo do jogo. Desbloqueie as fichas ao evoluir.",12,MUTED,false));
        int[] unlock={20,25,30,35,40,45,50,60};
        for(int i=0;i<monarchs.length;i++){final int index=i;String status=level>=unlock[i]?"ARQUIVO ABERTO":"BLOQUEADO • NÍVEL "+unlock[i];button(archive,monarchs[i]+"  •  "+status,()->{if(level<unlock[index]){message("ACESSO NEGADO","Alcance o nível "+unlock[index]+" para abrir este arquivo.");return;}message(monarchs[index],lore[index]);});}
        LinearLayout achievements=card("MARCOS DE PROGRESSÃO");
        int[] marks={2,5,10,20,30,50,75,100};String[] names={"Primeiro despertar","Caçador em evolução","Caçador veterano","Classe de elite","Patente S","Lenda do Sistema","Além dos limites","Monarca das Sombras"};
        for(int i=0;i<marks.length;i++)achievements.addView(text((level>=marks[i]?"✦ CONQUISTADO  ":"◇ BLOQUEADO  ")+names[i]+" • Nv. "+marks[i],13,level>=marks[i]?GOLD:MUTED,true));
        LinearLayout tools=card("SISTEMA");button(tools,"ATUALIZAR ARQUIVO",()->render());button(tools,"VOLTAR AO JOGO",()->finish());
        root.addView(text("O sistema é uma experiência de jogo. Desafios são opcionais e descanso também conta como progresso.",11,MUTED,false));setContentView(scroll);
    }
    private void message(String title,String body){new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("FECHAR",null).show();}
}
