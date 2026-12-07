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
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

public class HunterHubActivity extends Activity {
    private static final int BG=0xFF070B16, PANEL=0xFF111B30, BLUE=0xFF65A8FF, PURPLE=0xFF9A75FF, GOLD=0xFFFFD477, MUTED=0xFFAFBDD5;
    private SharedPreferences p;
    private LinearLayout root;
    private int level, xp, coins, spent;
    private final String[] stats={"Força","Agilidade","Vitalidade","Inteligência","Percepção"};
    private final String[] keys={"str","agi","vit","int","per"};
    private final String[] skillNames={"Passo Sombrio","Percepção Aguçada","Corte Sombrio","Comando das Sombras","Domínio do Campo","Ressonância Sombria","Exército de Elite","Autoridade do Monarca"};
    private final int[] skillLevels={3,7,12,20,30,40,60,100};
    private final String[] titles={"Caçador Recém-Desperto","Lobo Solitário","Comandante das Sombras","Monarca das Sombras"};
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    @Override public void onCreate(Bundle b){super.onCreate(b);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);p=getSharedPreferences("hunter_system",MODE_PRIVATE);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);render();}
    @Override protected void onResume(){super.onResume();if(p!=null)render();}
    private GradientDrawable shape(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private void addLine(LinearLayout box,String s,int size,int color,boolean bold){box.addView(text(s,size,color,bold));}
    private LinearLayout card(String title){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(15),dp(14),dp(15),dp(14));c.setBackground(shape(PANEL,0xFF293B5C,16));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(12);root.addView(c,lp);if(title!=null){TextView h=text(title,13,BLUE,true);h.setPadding(0,0,0,dp(9));c.addView(h);}return c;}
    private void button(LinearLayout box,String label,Runnable action){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setTextSize(12);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackground(shape(0xFF254A82,0xFF477DC2,12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(46));lp.topMargin=dp(7);box.addView(b,lp);b.setOnClickListener(v->action.run());}
    private void render(){
        level=p.getInt("level",1);xp=p.getInt("xp",0);coins=p.getInt("coins",0);spent=p.getInt("stat_points_spent",0);
        ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(18),dp(18),dp(30));root.setBackgroundColor(BG);scroll.addView(root);
        addLine(root,"SISTEMA • CENTRAL DO CAÇADOR",11,BLUE,true);TextView heading=text("HUNTER'S ARCHIVE",27,Color.WHITE,true);heading.setPadding(0,dp(5),0,dp(3));root.addView(heading);root.addView(text("Seu progresso, habilidades e legado.",13,MUTED,false));
        LinearLayout profile=card("IDENTIDADE DO CAÇADOR");
        String name=p.getString("hunter_name","Guilherme");String title=p.getString("hunter_title",titles[0]);
        TextView emblem=text("影",44,0xFFBFA5FF,true);emblem.setGravity(Gravity.CENTER);emblem.setBackground(shape(0xFF21133F,0xFF7655D9,50));LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(dp(82),dp(82));ep.bottomMargin=dp(10);profile.addView(emblem,ep);
        addLine(profile,name.toUpperCase(Locale.ROOT),22,Color.WHITE,true);addLine(profile,title,12,GOLD,true);addLine(profile,"PATENTE "+rank()+"  •  NÍVEL "+level,13,MUTED,true);
        button(profile,"EDITAR PERFIL",()->editProfile());
        LinearLayout progress=card("PROGRESSÃO");
        int requiredXp=xpRequired(level);addLine(progress,xp+" / "+requiredXp+" XP • PRÓXIMO NÍVEL",15,Color.WHITE,true);ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(requiredXp);bar.setProgress(xp);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(PURPLE));progress.addView(bar,new LinearLayout.LayoutParams(-1,dp(9)));addLine(progress,"◈ "+coins+" MOEDAS DO SISTEMA",14,GOLD,true);
        LinearLayout statsBox=card("ATRIBUTOS E PONTOS DE STATUS");int points=Math.max(0,(level-1)*3-spent);addLine(statsBox,"PONTOS DISPONÍVEIS: "+points,14,GOLD,true);
        for(int i=0;i<stats.length;i++){final int index=i;int value=p.getInt("stat_"+keys[i],5);LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);TextView label=text(stats[i]+"  •  "+value,14,Color.WHITE,true);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));Button plus=new Button(this);plus.setText("+1");plus.setTextSize(12);plus.setTextColor(Color.WHITE);plus.setEnabled(points>0);plus.setOnClickListener(v->{if(pointsLeft()<=0)return;p.edit().putInt("stat_"+keys[index],p.getInt("stat_"+keys[index],5)+1).putInt("stat_points_spent",p.getInt("stat_points_spent",0)+1).apply();render();});row.addView(plus,new LinearLayout.LayoutParams(dp(58),dp(42)));statsBox.addView(row);}
        addLine(statsBox,"Os atributos são estatísticas fictícias do jogo.",11,MUTED,false);
        LinearLayout skills=card("ÁRVORE DE HABILIDADES");for(int i=0;i<skillNames.length;i++){String status=level>=skillLevels[i]?"DESBLOQUEADA":"NÍVEL "+skillLevels[i];addLine(skills,skillNames[i]+"  •  "+status,14,level>=skillLevels[i]?GOLD:MUTED,true);addLine(skills,skillDescription(i),11,MUTED,false);}
        LinearLayout quests=card("MISSÕES SECUNDÁRIAS • SEM PRESSÃO");String[] quest={"Ler algumas páginas ou aprender algo novo","Organizar um pequeno espaço","Beber água ao longo do dia","Reservar um momento para descansar"};String date=new SimpleDateFormat("yyyyMMdd",Locale.US).format(new Date());for(int i=0;i<quest.length;i++){final int idx=i;final String key="side_"+date+"_"+idx;CheckBox cb=new CheckBox(this);cb.setText(quest[idx]);cb.setTextColor(Color.WHITE);cb.setTextSize(13);cb.setChecked(p.getBoolean(key,false));cb.setEnabled(!p.getBoolean(key,false));cb.setOnCheckedChangeListener((v,checked)->{if(checked&&!p.getBoolean(key,false)){p.edit().putBoolean(key,true).apply();addSideXp(10);Toast.makeText(this,"+10 XP • Missão registrada!",Toast.LENGTH_SHORT).show();render();}});quests.addView(cb);}
        LinearLayout achievements=card("CONQUISTAS");String[] ach={"Primeiro Despertar • nível 2","Primeira evolução • nível 5","Patente C • nível 7","Patente B • nível 12","Patente A • nível 20","Patente S • nível 30","Lenda do Sistema • nível 50","Centenário • nível 100","Recrutar uma sombra","Derrotar um Monarca","Conquistar o Castelo • andar 100","Colecionar 10 itens"};int shadowsCount=p.getStringSet("shadow_army",new HashSet<>()).size();int monarchCount=p.getStringSet("defeated_monarchs",new HashSet<>()).size();int inventoryCount=p.getStringSet("inventory",new HashSet<>()).size();boolean[] unlocked={level>=2,level>=5,level>=7,level>=12,level>=20,level>=30,level>=50,level>=100,shadowsCount>0,monarchCount>0,p.getInt("castle_floor",1)>=100,inventoryCount>=10};for(int i=0;i<ach.length;i++)addLine(achievements,(unlocked[i]?"✦ ":"◇ ")+ach[i],13,unlocked[i]?GOLD:MUTED,unlocked[i]);
        LinearLayout legacy=card("REGISTRO DO CAÇADOR");addLine(legacy,"Andar atual do Castelo: "+p.getInt("castle_floor",1)+"/100",13,Color.WHITE,false);addLine(legacy,"Sombras recrutadas: "+p.getStringSet("shadow_army",new HashSet<>()).size(),13,Color.WHITE,false);addLine(legacy,"Monarcas derrotados: "+p.getStringSet("defeated_monarchs",new HashSet<>()).size()+"/8",13,Color.WHITE,false);addLine(legacy,"Itens no inventário: "+p.getStringSet("inventory",new HashSet<>()).size(),13,Color.WHITE,false);
        LinearLayout tools=card("FERRAMENTAS");button(tools,"LOJA DE TÍTULOS",()->showTitleShop());button(tools,"DIÁRIO DE MISSÕES",()->showJournal());button(tools,"EXPORTAR BACKUP DO CAÇADOR",()->exportBackup());button(tools,"IMPORTAR BACKUP DO CAÇADOR",()->importBackupPicker());button(tools,"VOLTAR AO SISTEMA PRINCIPAL",()->finish());
        TextView footer=text("Seu ritmo importa. Missões secundárias são opcionais e podem ser ignoradas sem perder progresso.",11,MUTED,false);footer.setPadding(dp(4),dp(3),dp(4),0);root.addView(footer);setContentView(scroll);
    }
    private int xpRequired(int currentLevel){return 100+(Math.max(1,currentLevel)-1)*25;}
    private void addSideXp(int amount){int x=p.getInt("xp",0)+amount;int l=p.getInt("level",1);while(x>=xpRequired(l)){x-=xpRequired(l);l++;}p.edit().putInt("xp",x).putInt("level",l).apply();}
    private int pointsLeft(){return Math.max(0,(p.getInt("level",1)-1)*3-p.getInt("stat_points_spent",0));}
    private String rank(){if(level>=100&&p.getStringSet("defeated_monarchs",new HashSet<>()).size()==8)return "MONARCA DAS SOMBRAS";if(level>=30)return "S";if(level>=20)return "A";if(level>=12)return "B";if(level>=7)return "C";if(level>=3)return "D";return "E";}
    private String skillDescription(int i){String[] d={"Movimentação silenciosa no universo do jogo.","Aumenta a percepção do seu personagem.","Técnica fictícia de combate das sombras.","Permite comandar mais sombras na história.","Amplia o domínio do personagem no campo de batalha.","Conecta o caçador ao seu exército sombrio.","Desbloqueia o título de comandante de elite.","A habilidade suprema do Monarca das Sombras."};return d[i];}
    private void editProfile(){EditText input=new EditText(this);input.setSingleLine(true);input.setText(p.getString("hunter_name","Guilherme"));new AlertDialog.Builder(this).setTitle("NOME DO CAÇADOR").setView(input).setNegativeButton("CANCELAR",null).setPositiveButton("SALVAR",(d,w)->{String n=input.getText().toString().trim();if(!n.isEmpty())p.edit().putString("hunter_name",n.substring(0,Math.min(22,n.length()))).apply();render();}).show();}
    private void showTitleShop(){String[] options={"Caçador Recém-Desperto • grátis","Lobo Solitário • 100 moedas","Comandante das Sombras • 250 moedas","Monarca das Sombras • 500 moedas"};new AlertDialog.Builder(this).setTitle("LOJA DE TÍTULOS").setItems(options,(d,n)->{int[] costs={0,100,250,500};if(n==3&&level<20){message("BLOQUEADO","Alcance o nível 20 para comprar este título.");return;}if(coins<costs[n]){message("MOEDAS INSUFICIENTES","Você precisa de "+costs[n]+" moedas.");return;}String[] owned=p.getString("owned_titles","Caçador Recém-Desperto").split("\\|");String chosen=titles[n];boolean has=false;for(String x:owned)if(x.equals(chosen))has=true;if(!has){coins-=costs[n];String all=p.getString("owned_titles","Caçador Recém-Desperto");p.edit().putString("owned_titles",all+"|"+chosen).putInt("coins",coins).apply();}p.edit().putString("hunter_title",chosen).apply();message("TÍTULO EQUIPADO",chosen);render();}).show();}
    private void importBackupPicker(){
        Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);pick.addCategory(Intent.CATEGORY_OPENABLE);pick.setType("text/*");
        try{startActivityForResult(pick,902);}catch(Exception e){message("ARQUIVOS INDISPONÍVEIS","Não foi possível abrir o seletor de arquivos.");}
    }
    private HashSet<String> jsonSet(JSONArray array){
        HashSet<String> set=new HashSet<>();if(array!=null)for(int i=0;i<array.length();i++){String value=array.optString(i,null);if(value!=null)set.add(value);}return set;
    }
    private void restoreBackup(Intent data){
        try{
            InputStream in=getContentResolver().openInputStream(data.getData());if(in==null)throw new Exception("Arquivo indisponível");
            ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buffer=new byte[4096];int n;while((n=in.read(buffer))!=-1)out.write(buffer,0,n);in.close();
            JSONObject backup=new JSONObject(new String(out.toByteArray(),java.nio.charset.StandardCharsets.UTF_8));
            if(!"SoloLevelingUltimate".equals(backup.optString("format","")))throw new Exception("Formato de backup inválido");
            SharedPreferences.Editor e=p.edit();
            e.putString("hunter_name",backup.optString("hunter_name","Guilherme")).putString("hunter_title",backup.optString("hunter_title","Caçador Recém-Desperto"));
            e.putInt("level",Math.max(1,backup.optInt("level",1))).putInt("xp",Math.max(0,backup.optInt("xp",0))).putInt("coins",Math.max(0,backup.optInt("coins",0)));
            e.putInt("castle_floor",Math.max(1,backup.optInt("castle_floor",1))).putInt("stat_points_spent",Math.max(0,backup.optInt("stat_points_spent",0)));
            e.putStringSet("inventory",jsonSet(backup.optJSONArray("inventory"))).putStringSet("shadow_army",jsonSet(backup.optJSONArray("shadows")));
            e.putStringSet("defeated_monarchs",jsonSet(backup.optJSONArray("defeated_monarchs"))).putStringSet("defeated_allies",jsonSet(backup.optJSONArray("defeated_allies")));
            JSONArray tasks=backup.optJSONArray("daily_missions");if(tasks!=null)for(int i=0;i<Math.min(3,tasks.length());i++)e.putBoolean("task"+i,tasks.optBoolean(i,false));
            JSONObject stats=backup.optJSONObject("attributes");if(stats!=null)for(String key:new String[]{"str","agi","vit","int","per"})e.putInt("stat_"+key,stats.optInt(key,5));
            e.putString("date",backup.optString("mission_cycle","")).putBoolean("walk_tracking",false).putFloat("walk_baseline",-1f).apply();
            render();message("BACKUP RESTAURADO","O progresso foi importado. Feche e abra o jogo principal para atualizar todos os painéis.");
        }catch(Exception ex){message("NÃO FOI POSSÍVEL IMPORTAR","Confira se você selecionou um backup válido do Solo Leveling ULTIMATE.");}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);if(request==902&&result==RESULT_OK&&data!=null)restoreBackup(data);
    }
    private void exportBackup(){
        try{
            JSONObject backup=new JSONObject();backup.put("format","SoloLevelingUltimate");backup.put("backup_version",1);
            backup.put("hunter_name",p.getString("hunter_name","Guilherme"));backup.put("hunter_title",p.getString("hunter_title","Caçador Recém-Desperto"));
            backup.put("level",p.getInt("level",1));backup.put("xp",p.getInt("xp",0));backup.put("coins",p.getInt("coins",0));
            backup.put("castle_floor",p.getInt("castle_floor",1));backup.put("stat_points_spent",p.getInt("stat_points_spent",0));
            JSONArray tasks=new JSONArray();for(int i=0;i<3;i++)tasks.put(p.getBoolean("task"+i,false));backup.put("daily_missions",tasks);
            JSONArray inventory=new JSONArray();for(String item:p.getStringSet("inventory",new HashSet<>()))inventory.put(item);backup.put("inventory",inventory);
            JSONArray shadows=new JSONArray();for(String item:p.getStringSet("shadow_army",new HashSet<>()))shadows.put(item);backup.put("shadows",shadows);
            JSONArray monarchs=new JSONArray();for(String item:p.getStringSet("defeated_monarchs",new HashSet<>()))monarchs.put(item);backup.put("defeated_monarchs",monarchs);
            JSONArray allies=new JSONArray();for(String item:p.getStringSet("defeated_allies",new HashSet<>()))allies.put(item);backup.put("defeated_allies",allies);backup.put("mission_cycle",p.getString("date",""));
            JSONObject stats=new JSONObject();for(String key:new String[]{"str","agi","vit","int","per"})stats.put(key,p.getInt("stat_"+key,5));backup.put("attributes",stats);
            Intent share=new Intent(Intent.ACTION_SEND);share.setType("text/plain");share.putExtra(Intent.EXTRA_SUBJECT,"Backup do Solo Leveling ULTIMATE");share.putExtra(Intent.EXTRA_TEXT,backup.toString(2));
            startActivity(Intent.createChooser(share,"Salvar ou enviar backup"));
        }catch(JSONException e){message("ERRO NO BACKUP","Não foi possível preparar o arquivo de progresso.");}
    }
    private void showJournal(){StringBuilder s=new StringBuilder();String[] names={"Movimento no seu ritmo","Mobilidade e recuperação","Caminhada tranquila"};for(int i=0;i<3;i++)s.append(names[i]).append(": ").append(p.getBoolean("task"+i,false)?"registrada":"ainda não registrada").append("\n");s.append("\nXP atual: ").append(p.getInt("xp",0)).append("/").append(xpRequired(p.getInt("level",1)));s.append("\nNível: ").append(p.getInt("level",1));message("DIÁRIO DO SISTEMA",s.toString());}
    private void message(String title,String body){new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("OK",null).show();}
}
