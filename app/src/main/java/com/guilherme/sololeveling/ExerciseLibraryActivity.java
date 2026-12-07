package com.guilherme.sololeveling;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import java.util.*;

public class ExerciseLibraryActivity extends Activity {
    private static final int BG=0xFF070B16,PANEL=0xFF111B30,BLUE=0xFF65A8FF,MUTED=0xFFAFBDD5,GOLD=0xFFFFD477,PURPLE=0xFF9A75FF;
    private final String[][] exercises={
        {"Aquecimento leve","PREPARAÇÃO","Movimentos confortáveis dos braços, ombros, quadris e tornozelos. Prepare o corpo sem pressa."},
        {"Flexão na parede","FORÇA COM APOIO","Fique de frente para uma parede, apoie as mãos e dobre os cotovelos aproximando o peito. Afaste-se da parede para facilitar."},
        {"Sentar e levantar da cadeira","FORÇA COM APOIO","Use uma cadeira firme encostada na parede. Sente e levante devagar, mantendo o movimento confortável."},
        {"Elevação de panturrilha","FORÇA COM APOIO","Segure em um apoio estável e eleve os calcanhares suavemente. Desça devagar, sem balançar."},
        {"Ponte de glúteos","MOVIMENTO NO SOLO","Deite de costas com os joelhos dobrados e os pés apoiados. Eleve o quadril suavemente e retorne."},
        {"Bird dog","EQUILÍBRIO E CONTROLE","Em quatro apoios, estenda um braço e a perna oposta apenas até onde consiga manter o equilíbrio. Alterne os lados."},
        {"Equilíbrio com apoio","EQUILÍBRIO E CONTROLE","Perto de uma parede ou cadeira firme, transfira o peso de um pé para o outro. Evite superfícies escorregadias."},
        {"Caminhada tranquila","CARDIO LEVE","Caminhe em ritmo confortável, em local seguro. Pode ser curta e sem meta de distância."},
        {"Mobilidade suave","MOBILIDADE","Faça movimentos lentos e leves para ombros, coluna e quadris, sem forçar a amplitude."},
        {"Dia de recuperação","RECUPERAÇÃO","Descansar também faz parte do progresso. Você pode simplesmente relaxar e deixar o corpo recuperar."}
    };
    private SharedPreferences prefs;
    private LinearLayout root;
    private boolean favoritesOnly=false;
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private void button(LinearLayout box,String title,Runnable run,boolean primary){Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextSize(12);b.setTextColor(Color.WHITE);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackground(bg(primary?0xFF254A82:0xFF202B42,primary?0xFF477DC2:0xFF40516D,11));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(43));lp.topMargin=dp(7);box.addView(b,lp);b.setOnClickListener(v->run.run());}
    private LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(14),dp(13),dp(14),dp(13));c.setBackground(bg(PANEL,0xFF293B5C,15));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);root.addView(c,lp);return c;}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);prefs=getSharedPreferences("hunter_system",MODE_PRIVATE);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);render();}
    @Override protected void onResume(){super.onResume();if(prefs!=null)render();}
    private void render(){
        ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(20),dp(18),dp(28));root.setBackgroundColor(BG);scroll.addView(root);
        root.addView(label("SISTEMA • TREINAMENTO E BEM-ESTAR",11,BLUE,true));
        TextView title=label("BIBLIOTECA DE MOVIMENTOS",25,Color.WHITE,true);title.setPadding(0,dp(6),0,dp(4));root.addView(title);
        root.addView(label("Escolha uma opção adequada ao seu dia. Não é necessário fazer todas.",13,MUTED,false));
        Set<String> favorites=new HashSet<>(prefs.getStringSet("exercise_favorites",new HashSet<>()));
        LinearLayout summary=card();summary.addView(label("SEU ARQUIVO DE MOVIMENTOS",12,GOLD,true));summary.addView(label(exercises.length+" opções • "+favorites.size()+" favoritas",16,Color.WHITE,true));summary.addView(label("Última consultada: "+prefs.getString("last_exercise","Nenhuma"),11,MUTED,false));
        button(summary,favoritesOnly?"MOSTRAR TODAS AS OPÇÕES":"MOSTRAR APENAS FAVORITAS",()->{favoritesOnly=!favoritesOnly;render();},false);
        LinearLayout safety=card();safety.addView(label("PROTOCOLO DE SEGURANÇA",12,GOLD,true));TextView safetyText=label("Faça pausas, alterne atividades e não tente compensar dias parados. Não treine até a exaustão. Pare se sentir dor, tontura ou mal-estar. Recuperação também conta.",12,Color.WHITE,false);safetyText.setPadding(0,dp(6),0,0);safety.addView(safetyText);
        String current="";
        int shown=0;
        for(int i=0;i<exercises.length;i++){
            final int index=i;boolean favorite=favorites.contains(String.valueOf(i));if(favoritesOnly&&!favorite)continue;
            if(!exercises[i][1].equals(current)){current=exercises[i][1];TextView section=label(current,11,BLUE,true);section.setPadding(dp(2),dp(10),0,dp(8));root.addView(section);}
            LinearLayout c=card();c.addView(label(String.format(Locale.ROOT,"%02d  •  %s",i+1,exercises[i][0]),16,Color.WHITE,true));c.addView(label(exercises[i][1],10,GOLD,true));
            TextView description=label(exercises[i][2],12,MUTED,false);description.setPadding(0,dp(6),0,dp(4));c.addView(description);
            button(c,favorite?"★ REMOVER DOS FAVORITOS":"☆ SALVAR COMO FAVORITO",()->{Set<String> next=new HashSet<>(prefs.getStringSet("exercise_favorites",new HashSet<>()));String key=String.valueOf(index);if(next.contains(key))next.remove(key);else next.add(key);prefs.edit().putStringSet("exercise_favorites",next).apply();render();},false);
            button(c,"ABRIR GUIA COMPLETO",()->{prefs.edit().putString("last_exercise",exercises[index][0]).apply();new AlertDialog.Builder(this).setTitle(exercises[index][0]).setMessage(exercises[index][2]+"\n\nFaça apenas se estiver confortável. Não há quantidade obrigatória. Se houver dor ou mal-estar, pare.").setPositiveButton("ENTENDI",null).show();},true);
            shown++;
        }
        if(shown==0)root.addView(label("Você ainda não salvou favoritos. Marque uma estrela em qualquer movimento para guardar aqui.",13,MUTED,false));
        LinearLayout footer=card();footer.addView(label("LEMBRETE DO SISTEMA",12,GOLD,true));footer.addView(label("Esta biblioteca oferece opções, não obrigações. Um dia de descanso pode ser a melhor escolha.",12,Color.WHITE,false));button(footer,"VOLTAR",()->finish(),false);
        setContentView(scroll);
    }
}