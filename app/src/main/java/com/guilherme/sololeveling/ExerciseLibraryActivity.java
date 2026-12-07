package com.guilherme.sololeveling;

import android.app.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public class ExerciseLibraryActivity extends Activity {
    private static final int BG=0xFF070B16, PANEL=0xFF111B30, BLUE=0xFF65A8FF, MUTED=0xFFAFBDD5, GOLD=0xFFFFD477;
    private final String[][] exercises={
        {"Aquecimento leve","Comece com movimentos confortáveis dos braços, ombros, quadris e tornozelos. A ideia é preparar o corpo, sem pressa."},
        {"Flexão na parede","Fique de frente para uma parede, apoie as mãos e dobre os cotovelos aproximando o peito. Afaste-se da parede para facilitar ainda mais."},
        {"Sentar e levantar da cadeira","Use uma cadeira firme encostada na parede. Sente e levante devagar, mantendo o movimento confortável."},
        {"Elevação de panturrilha","Segure em um apoio estável e eleve os calcanhares suavemente. Desça devagar, sem balançar."},
        {"Ponte de glúteos","Deite de costas com os joelhos dobrados e os pés apoiados. Eleve o quadril suavemente e retorne."},
        {"Bird dog","Em quatro apoios, estenda um braço e a perna oposta apenas até onde consiga manter o equilíbrio. Alterne os lados."},
        {"Equilíbrio com apoio","Perto de uma parede ou cadeira firme, transfira o peso de um pé para o outro. Não faça em local escorregadio."},
        {"Caminhada tranquila","Caminhe em ritmo confortável, em local seguro. Pode ser uma caminhada curta e sem meta de distância."},
        {"Mobilidade suave","Faça movimentos lentos e leves para ombros, coluna e quadris, sem forçar a amplitude e sem sentir dor."},
        {"Dia de recuperação","Descansar também faz parte do progresso. Você pode simplesmente relaxar e deixar o corpo recuperar."}
    };
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    @Override public void onCreate(Bundle b){super.onCreate(b);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        ScrollView scroll=new ScrollView(this);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(20),dp(18),dp(28));root.setBackgroundColor(BG);scroll.addView(root);
        root.addView(label("SISTEMA • TREINAMENTO",11,BLUE,true));TextView title=label("BIBLIOTECA DE MOVIMENTOS",25,Color.WHITE,true);title.setPadding(0,dp(6),0,dp(4));root.addView(title);root.addView(label("Escolha movimentos que sejam confortáveis para você. Não precisa fazer todos.",13,MUTED,false));
        LinearLayout note=new LinearLayout(this);note.setOrientation(1);note.setPadding(dp(14),dp(13),dp(14),dp(13));note.setBackground(bg(0xFF202039,0xFF6D5A9D,14));LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2);np.topMargin=dp(14);np.bottomMargin=dp(14);root.addView(note,np);
        note.addView(label("PROTOCOLO DE SEGURANÇA",12,GOLD,true));TextView safety=label("Faça pausas e alterne os grupos musculares. Não tente compensar dias parados nem treine até a exaustão. Pare se sentir dor, tontura ou mal-estar. Se estiver cansado, escolha recuperação.",12,Color.WHITE,false);safety.setPadding(0,dp(6),0,0);note.addView(safety);
        for(int i=0;i<exercises.length;i++){final int index=i;LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(14),dp(12),dp(14),dp(12));card.setBackground(bg(PANEL,0xFF293B5C,14));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(9);root.addView(card,lp);card.addView(label(String.format("%02d  •  %s",i+1,exercises[i][0]),15,Color.WHITE,true));Button details=new Button(this);details.setText("VER COMO FAZER");details.setAllCaps(false);details.setTextSize(12);details.setTextColor(Color.WHITE);details.setBackground(bg(0xFF254A82,0xFF477DC2,10));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(43));bp.topMargin=dp(7);card.addView(details,bp);details.setOnClickListener(v->new AlertDialog.Builder(this).setTitle(exercises[index][0]).setMessage(exercises[index][1]+"\n\nFaça apenas se estiver confortável. Se houver dor ou mal-estar, pare.").setPositiveButton("ENTENDI",null).show());}
        TextView footer=label("Lembrete: esta biblioteca é uma coleção de opções, não uma lista de tarefas obrigatórias.",11,MUTED,false);footer.setPadding(dp(3),dp(4),dp(3),0);root.addView(footer);setContentView(scroll);
    }
}