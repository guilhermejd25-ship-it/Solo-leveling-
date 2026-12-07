package com.guilherme.sololeveling;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.BitmapFactory;
import android.util.Base64;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity implements android.hardware.SensorEventListener {
    private static final int BG=0xFF070B16, PANEL=0xFF111B30, BLUE=0xFF65A8FF, PURPLE=0xFF9A75FF, GOLD=0xFFFFD477, MUTED=0xFFAFBDD5;
    private final String[] taskNames={"50 FLEXÕES","100 ABDOMINAIS","CORRER 1 KM"};
    private final String[] loot={"Poção de Energia","Pedra de Evolução","Anel do Caçador","Fragmento Sombrio","Moedas do Sistema"};
    private final String[] barukaAllies={"Batedor de Gelo","Arqueiro Élfico","Guerreiro Élfico"};
    private final String[] igrisAllies={"Escudeiro Vermelho","Cavaleiro da Guarda","Comandante da Tropa"};
    private final String[] monarchs={"Baran","Rakan","Sillad","Querehsha","Legia","Tarnak","Yogumunt","Antares"};
    private final String[] monarchTitles={"Monarca das Chamas Brancas","Monarca das Presas","Monarca da Geada","Monarca das Pragas","Monarca do Princípio","Monarca do Corpo de Ferro","Monarca da Transfiguração","Monarca da Destruição"};
    private final int[] monarchLevels={20,30,40,50,60,70,80,90};
    private final Random random=new Random();
    private SharedPreferences prefs;
    private android.hardware.SensorManager stepSensorManager;
    private android.hardware.Sensor stepCounterSensor;
    private TextView walkProgressText;
    private AlertDialog walkDialog;
    private static final float ESTIMATED_STEP_METERS=0.70f;
    private LinearLayout page;
    private final Handler cycleHandler=new Handler(Looper.getMainLooper());
    private final Runnable cycleCheck=new Runnable(){@Override public void run(){if(prefs!=null){if(refreshMissionCycle()&&page!=null)showHome();cycleHandler.postDelayed(this,15000);}}};
    private int level,xp,coins,castleFloor;
    private final boolean[] done=new boolean[3];
    private final ArrayList<String> inventory=new ArrayList<>();
    private final Set<String> shadows=new HashSet<>(), defeatedAllies=new HashSet<>(), defeatedMonarchs=new HashSet<>();
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    // Carrega a capa local do APK, sem depender de internet.
    private android.graphics.Bitmap loadCoverBitmap(){
        try(InputStream in=getAssets().open("sung_jin_woo_cover.b64");
            java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()){
            byte[] buffer=new byte[4096];int count;
            while((count=in.read(buffer))!=-1)out.write(buffer,0,count);
            String encoded=new String(out.toByteArray(),java.nio.charset.StandardCharsets.US_ASCII).replaceAll("\\s","");
            byte[] imageBytes=Base64.decode(encoded,Base64.DEFAULT);
            android.graphics.BitmapFactory.Options options=new android.graphics.BitmapFactory.Options();
            options.inPreferredConfig=android.graphics.Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeByteArray(imageBytes,0,imageBytes.length,options);
        }catch(Exception error){android.util.Log.e("SoloLeveling","Falha ao carregar a capa local",error);return null;}
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        prefs=getSharedPreferences("hunter_system",MODE_PRIVATE);
        refreshMissionCycle();
        level=prefs.getInt("level",1);xp=prefs.getInt("xp",0);coins=prefs.getInt("coins",0);castleFloor=prefs.getInt("castle_floor",1);
        for(int i=0;i<3;i++)done[i]=prefs.getBoolean("task"+i,false);
        inventory.addAll(prefs.getStringSet("inventory",new HashSet<>()));
        shadows.addAll(prefs.getStringSet("shadow_army",new HashSet<>()));
        defeatedAllies.addAll(prefs.getStringSet("defeated_allies",new HashSet<>()));
        defeatedMonarchs.addAll(prefs.getStringSet("defeated_monarchs",new HashSet<>()));
        showSplash(); maybeSecretMission(today()); configureDailyAlarm(false);
    }
    private void showSplash(){
        final int splashTop=0xFF080416, splashMid=0xFF1B1040, splashBottom=0xFF05030D;
        getWindow().setStatusBarColor(splashTop);
        getWindow().setNavigationBarColor(splashBottom);
        getWindow().getDecorView().setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{splashTop,splashMid,splashBottom}));

        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(22),dp(18),dp(22),dp(18));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{splashTop,splashMid,splashBottom}));

        // Attach the painted background immediately so the launch screen never
        // waits on image decoding before displaying its first frame.
        setContentView(root);

        TextView eyebrow=label("SISTEMA • DESPERTAR DETECTADO",11,0xFFBFA5FF,true);
        eyebrow.setGravity(Gravity.CENTER);
        eyebrow.setPadding(0,dp(4),0,dp(8));
        root.addView(eyebrow,new LinearLayout.LayoutParams(-1,-2));

        TextView title=label("SOLO LEVELING",29,Color.WHITE,true);
        title.setGravity(Gravity.CENTER);
        title.setLetterSpacing(0.08f);
        root.addView(title,new LinearLayout.LayoutParams(-1,-2));

        TextView subtitle=label("ULTIMATE  •  SHADOW MONARCH",12,0xFFFFD477,true);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0,dp(5),0,dp(12));
        root.addView(subtitle,new LinearLayout.LayoutParams(-1,-2));

        ImageView art=new ImageView(this);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        art.setBackground(bg(0xFF09051B,0xFF865BFF,18));
        art.setClipToOutline(true);
        art.setContentDescription("Arte de abertura do Solo Leveling");
        LinearLayout.LayoutParams artParams=new LinearLayout.LayoutParams(-1,0,1.0f);
        artParams.bottomMargin=dp(12);
        root.addView(art,artParams);

        android.graphics.Bitmap coverBitmap=loadCoverBitmap();
        if(coverBitmap!=null){
            art.setImageBitmap(coverBitmap);
            art.setVisibility(View.VISIBLE);
        }else{
            art.setImageDrawable(null);
            art.setBackground(bg(0xFF100A28,0xFF865BFF,18));
            TextView fallback=label("SISTEMA\\nARTE INDISPONÍVEL",22,0xFFBFA5FF,true);
            fallback.setGravity(Gravity.CENTER);
            fallback.setBackground(bg(0xFF100A28,0xFF865BFF,18));
            root.removeView(art);
            root.addView(fallback,artParams);
        }

        TextView creator=label("CRIADO POR GUILHERME MESSIAS CASTRO DOS SANTOS",10,Color.WHITE,true);
        creator.setGravity(Gravity.CENTER);
        creator.setPadding(dp(4),dp(4),dp(4),dp(12));
        root.addView(creator,new LinearLayout.LayoutParams(-1,-2));

        Button start=new Button(this);
        start.setText("INICIAR");
        start.setTextColor(Color.WHITE);
        start.setTextSize(18);
        start.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        start.setAllCaps(false);
        start.setBackground(bg(0xFF5526A8,0xFFB58BFF,16));
        root.addView(start,new LinearLayout.LayoutParams(-1,dp(56)));
        start.setOnClickListener(v->{
            getWindow().setStatusBarColor(BG);
            getWindow().setNavigationBarColor(BG);
            getWindow().getDecorView().setBackgroundColor(BG);
            showHome();
        });
    }
    private String today(){return new SimpleDateFormat("yyyyMMdd",Locale.US).format(new Date());}
    // O ciclo das missões muda às 11:00 no horário local do aparelho.
    private String missionCycle(){Calendar c=Calendar.getInstance();if(c.get(Calendar.HOUR_OF_DAY)<11)c.add(Calendar.DAY_OF_YEAR,-1);return new SimpleDateFormat("yyyyMMdd",Locale.US).format(c.getTime());}
    private boolean refreshMissionCycle(){String cycle=missionCycle();if(!cycle.equals(prefs.getString("date",""))){prefs.edit().putString("date",cycle).putBoolean("task0",false).putBoolean("task1",false).putBoolean("task2",false).apply();for(int i=0;i<3;i++)done[i]=false;return true;}return false;}
    private GradientDrawable bg(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private void init(String eyebrow,String title,String subtitle){
        ScrollView scroll=new ScrollView(this);page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(18),dp(18),dp(18),dp(26));page.setBackgroundColor(BG);scroll.addView(page);
        page.addView(label(eyebrow,11,BLUE,true));TextView h=label(title,27,Color.WHITE,true);h.setPadding(0,dp(5),0,dp(3));page.addView(h);TextView sub=label(subtitle,13,MUTED,false);sub.setPadding(0,0,0,dp(16));page.addView(sub);
        setContentView(scroll);
    }
    private LinearLayout card(){
        LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(15),dp(14),dp(15),dp(14));c.setBackground(bg(PANEL,0xFF293B5C,17));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);page.addView(c,p);return c;
    }
    private void section(String s){TextView t=label(s,12,BLUE,true);t.setPadding(dp(2),dp(12),0,dp(9));page.addView(t);}
    private Button action(LinearLayout parent,String s,Runnable r){
        Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setTextSize(12);b.setAllCaps(false);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackground(bg(0xFF254A82,0xFF477DC2,12));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(48));p.topMargin=dp(7);parent.addView(b,p);b.setOnClickListener(v->r.run());return b;
    }
    private void line(LinearLayout p,String s,int size,int color,boolean bold){TextView t=label(s,size,color,bold);p.addView(t);}
    private void save(){
        SharedPreferences.Editor e=prefs.edit().putInt("level",level).putInt("xp",xp).putInt("coins",coins).putInt("castle_floor",castleFloor)
            .putStringSet("inventory",new HashSet<>(inventory)).putStringSet("shadow_army",new HashSet<>(shadows))
            .putStringSet("defeated_allies",new HashSet<>(defeatedAllies)).putStringSet("defeated_monarchs",new HashSet<>(defeatedMonarchs));
        for(int i=0;i<3;i++)e.putBoolean("task"+i,done[i]);e.apply();
    }
    private String rank(){if(level>=100&&defeatedMonarchs.size()==8)return "MONARCA DAS SOMBRAS";if(level>=30)return "S";if(level>=20)return "A";if(level>=12)return "B";if(level>=7)return "C";if(level>=3)return "D";return "E";}
    private int xpRequired(){return 100+(Math.max(1,level)-1)*25;}
    private void addXp(int amount){
        xp+=amount;int levelsGained=0;
        while(xp>=xpRequired()){xp-=xpRequired();level++;levelsGained++;}
        if(levelsGained>0){
            new AlertDialog.Builder(this).setTitle("LEVEL UP! • +"+levelsGained+" NÍVEIS")
                .setMessage("Você avançou "+levelsGained+" nível(is)! Agora está no nível "+level+". Próximo nível: "+xpRequired()+" XP.")
                .setPositiveButton("CONTINUAR",null).show();
        }
        save();
    }
    private void reward(String source,int base){
        int gained=base,coinsWon=10+random.nextInt(21);addXp(gained);coins+=coinsWon;
        String item=loot[random.nextInt(loot.length)];if(item.equals("Moedas do Sistema"))coins+=20;else inventory.add(item);save();
        new AlertDialog.Builder(this).setTitle("RECOMPENSA DO SISTEMA").setMessage(source+"\n\n+"+gained+" XP\n+"+coinsWon+" moedas\n"+(item.equals("Moedas do Sistema")?"Bônus: +20 moedas": "Item: "+item)).setPositiveButton("COLETAR",null).show();
    }
    private void showHome(){
        init("SISTEMA • PORTAL DO CAÇADOR","SOLO LEVELING","Seu despertar começa aqui. Evolua no seu ritmo.");
        LinearLayout cover=card();
        ImageView artwork=new ImageView(this);
        android.graphics.Bitmap homeCover=loadCoverBitmap();
        if(homeCover!=null){
            artwork.setImageBitmap(homeCover);
            artwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
            artwork.setBackground(bg(0xFF080D1D,0xFF7655D9,14));
            artwork.setClipToOutline(true);
            artwork.setContentDescription("Sung Jin-Woo • Monarca das Sombras");
            LinearLayout.LayoutParams artParams=new LinearLayout.LayoutParams(-1,dp(172));
            artParams.bottomMargin=dp(12);
            cover.addView(artwork,artParams);
        }else{
            line(cover,"SISTEMA • CAPA INDISPONÍVEL",12,PURPLE,true);
        }
        line(cover,"BEM-VINDO AO SISTEMA, GUILHERME!",17,Color.WHITE,true);
        line(cover,"Caçador: Guilherme Messias Castro dos Santos",12,GOLD,true);
        line(cover,"Sua jornada começa agora.",12,MUTED,false);
        LinearLayout hero=card();line(hero,"CAÇADOR • PATENTE "+rank(),12,GOLD,true);line(hero,"NÍVEL "+level,28,Color.WHITE,true);
        line(hero,"EXPERIÊNCIA  "+xp+" / "+xpRequired()+" XP",12,MUTED,false);
        ProgressBar xpbar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);xpbar.setMax(xpRequired());xpbar.setProgress(xp);xpbar.setProgressTintList(android.content.res.ColorStateList.valueOf(BLUE));hero.addView(xpbar,new LinearLayout.LayoutParams(-1,dp(8)));
        line(hero,"◈  "+coins+" MOEDAS",14,GOLD,true);
        section("MISSÕES DIÁRIAS • DESAFIOS DO CAÇADOR");
        LinearLayout missionPanel=card();int completed=0;for(boolean v:done)if(v)completed++;
        line(missionPanel,"PROGRESSO DO DIA  •  "+completed+" / 3",16,Color.WHITE,true);
        ProgressBar missionBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);missionBar.setMax(3);missionBar.setProgress(completed);missionBar.setProgressTintList(android.content.res.ColorStateList.valueOf(PURPLE));missionPanel.addView(missionBar,new LinearLayout.LayoutParams(-1,dp(8)));
        line(missionPanel,"Toque em uma missão para abrir seu painel, acompanhar o progresso e registrar a atividade.",12,MUTED,false);
        for(int i=0;i<3;i++){
            final int task=i;
            LinearLayout mission=card();
            line(mission,"MISSÃO 0"+(i+1)+" • "+(i==2?"RESISTÊNCIA":"FORÇA"),11,BLUE,true);
            line(mission,taskNames[i],20,Color.WHITE,true);
            String progress=i==0?prefs.getInt("camera_reps_pushup_"+missionCycle(),0)+" / 50 repetições":i==1?prefs.getInt("camera_reps_situp_"+missionCycle(),0)+" / 100 repetições":(done[2]?"1,00 / 1,00 km":"Caminhada de 1 km");
            line(mission,progress,12,MUTED,false);
            line(mission,done[i]?"✦ CONCLUÍDA NESTE CICLO":"◇ DISPONÍVEL",12,done[i]?GOLD:BLUE,true);
            action(mission,done[i]?"VER MISSÃO":"INICIAR MISSÃO  →",()->startActivityForResult(new Intent(this,MissionDetailActivity.class).putExtra("mission_index",task),910+task));
        }
        action(missionPanel,"ABRIR CENTRAL COMPLETA DE MISSÕES  →",()->startActivityForResult(new Intent(this,MissionCenterActivity.class),800));
        section("MUNDO DO CAÇADOR");
        LinearLayout adventure=card();line(adventure,"EXPLORAÇÃO E COMBATE",13,GOLD,true);
        action(adventure,"PORTAIS E DUNGEONS",()->showDungeons());
        action(adventure,"CHEFES ESPECIAIS • BARUKA E IGRIS",()->showSpecialBosses());
        action(adventure,"CASTELO INFERNAL • "+castleFloor+"/100",()->showCastle());
        action(adventure,"CAMPANHA DOS 8 MONARCAS",()->showMonarchs());
        LinearLayout collection=card();line(collection,"COLEÇÃO E PROGRESSO",13,GOLD,true);
        action(collection,"EXÉRCITO DAS SOMBRAS",()->showArmy());
        action(collection,"INVENTÁRIO E BAÚS",()->showInventory());
        LinearLayout hunter=card();line(hunter,"PERSONAGEM E SISTEMA",13,GOLD,true);
        action(hunter,"STATUS E ATRIBUTOS",()->showStatus());
        action(hunter,"HUNTER ARCHIVE • CENTRAL DO CAÇADOR",()->startActivity(new Intent(this,HunterHubActivity.class)));
        action(hunter,"CÓDICE MONARCA • LOGIN E CONTRATOS",()->startActivity(new Intent(this,HunterCodexActivity.class)));
        action(hunter,"BIBLIOTECA DE MOVIMENTOS",()->startActivity(new Intent(this,ExerciseLibraryActivity.class)));
        section("LEMBRETE DO SISTEMA");
        LinearLayout alarm=card();line(alarm,"DESPERTADOR DIÁRIO • 11:00",15,Color.WHITE,true);line(alarm,"Um lembrete para conferir suas missões. Você pode desativar ou ignorar.",12,MUTED,false);
        action(alarm,"ATIVAR / REATIVAR DESPERTADOR",()->configureDailyAlarm(true));
        TextView foot=label("Missões são metas de jogo, não obrigações. Descanse, adapte e pare se sentir dor ou mal-estar.",11,MUTED,false);foot.setPadding(dp(3),dp(6),dp(3),0);page.addView(foot);
    }

    private void openWalkTracker(){
        if(done[2]){message("MISSÃO CONCLUÍDA","A caminhada deste ciclo já foi registrada.");return;}
        if(Build.VERSION.SDK_INT>=29&&checkSelfPermission("android.permission.ACTIVITY_RECOGNITION")!=android.content.pm.PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{"android.permission.ACTIVITY_RECOGNITION"},502);return;
        }
        stepSensorManager=(android.hardware.SensorManager)getSystemService(SENSOR_SERVICE);
        stepCounterSensor=stepSensorManager.getDefaultSensor(android.hardware.Sensor.TYPE_STEP_COUNTER);
        if(stepCounterSensor==null){message("SENSOR INDISPONÍVEL","Este aparelho não disponibilizou o sensor de passos. Você pode usar o Samsung Health para acompanhar a distância e depois voltar ao app.");return;}
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(20),dp(12),dp(20),dp(8));
        walkProgressText=label("Preparando contador de passos...",16,Color.WHITE,true);box.addView(walkProgressText);
        TextView note=label("Estimativa: cerca de 0,70 m por passo. Caminhe em ritmo confortável. A distância pode variar conforme sua passada.",12,MUTED,false);note.setPadding(0,dp(10),0,0);box.addView(note);
        walkDialog=new AlertDialog.Builder(this).setTitle("MISSÃO • CAMINHADA 1 KM").setView(box).setPositiveButton("CONTINUAR DEPOIS",null).setNeutralButton("REINICIAR CONTAGEM",(d,w)->{prefs.edit().putFloat("walk_baseline",-1f).putBoolean("walk_tracking",true).apply();refreshWalkSensor();}).create();
        walkDialog.show();
        if(!prefs.getBoolean("walk_tracking",false))prefs.edit().putBoolean("walk_tracking",true).putFloat("walk_baseline",-1f).apply();
        refreshWalkSensor();
    }
    private void refreshWalkSensor(){
        if(stepSensorManager==null)stepSensorManager=(android.hardware.SensorManager)getSystemService(SENSOR_SERVICE);
        if(stepCounterSensor==null)stepCounterSensor=stepSensorManager.getDefaultSensor(android.hardware.Sensor.TYPE_STEP_COUNTER);
        if(stepCounterSensor!=null&&prefs.getBoolean("walk_tracking",false))stepSensorManager.registerListener(this,stepCounterSensor,android.hardware.SensorManager.SENSOR_DELAY_NORMAL);
    }
    private void updateWalkProgress(float totalSteps){
        float baseline=prefs.getFloat("walk_baseline",-1f);
        if(baseline<0){prefs.edit().putFloat("walk_baseline",totalSteps).apply();baseline=totalSteps;}
        if(totalSteps<baseline){baseline=totalSteps;prefs.edit().putFloat("walk_baseline",baseline).apply();}
        int steps=Math.max(0,(int)(totalSteps-baseline));
        int meters=(int)(steps*ESTIMATED_STEP_METERS);
        if(walkProgressText!=null)walkProgressText.setText(String.format(Locale.getDefault(),"%.2f km de 1,00 km%n%d passos registrados",Math.min(1f,meters/1000f),steps));
        if(meters>=1000&&!done[2]){
            prefs.edit().putBoolean("walk_tracking",false).putFloat("walk_baseline",-1f).apply();
            if(stepSensorManager!=null)stepSensorManager.unregisterListener(this);
            if(walkDialog!=null)walkDialog.dismiss();
            completeTask(2);
        }
    }
    @Override public void onSensorChanged(android.hardware.SensorEvent event){
        if(event.sensor.getType()==android.hardware.Sensor.TYPE_STEP_COUNTER&&event.values.length>0)updateWalkProgress(event.values[0]);
    }
    @Override public void onAccuracyChanged(android.hardware.Sensor sensor,int accuracy){}
    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==502){
            if(grantResults.length>0&&grantResults[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)openWalkTracker();
            else message("PERMISSÃO NECESSÁRIA","Permita o acesso à atividade física para o celular contar seus passos.");
        }
    }
    private void completeTask(int i){if(done[i])return;done[i]=true;save();reward("MISSÃO CONCLUÍDA: "+taskNames[i],100);showHome();}
    private void openCamera(int task){Intent i=new Intent(this,ExerciseCameraActivity.class);i.putExtra("exercise_type",task==0?"pushup":"situp");i.putExtra("exercise_goal",task==0?50:100);startActivityForResult(i,700+task);}
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==800||(request>=910&&request<=912)){
            if(result!=RESULT_OK||data==null){showHome();return;}
            String action=data.getStringExtra("mission_action");int task=data.getIntExtra("task_index",-1);
            if("walk".equals(action)){openWalkTracker();return;}
            if("camera".equals(action)&&task>=0&&task<2){openCamera(task);return;}
            if("complete".equals(action)&&task>=0&&task<3){completeTask(task);return;}
            showHome();return;
        }
        if(result!=RESULT_OK||data==null)return;
        int task=request-700;if(task<0||task>1)return;
        int reps=data.getIntExtra("repetitions",0);
        new AlertDialog.Builder(this).setTitle("CONTAGEM REGISTRADA").setMessage(reps+" repetições detectadas.").setPositiveButton("OK",(d,w)->{if(reps>=(task==0?50:100))completeTask(task);else showHome();}).show();
    }
    private void showDungeons(){
        String[] names={"Dungeon Rank E","Dungeon Rank D","Dungeon Rank C","Dungeon Rank B","Dungeon Rank A","Dungeon Rank S"};
        String[] bosses={"Guerreiro Goblin","Cavaleiro de Pedra","Aranha Gigante","Guardião das Chamas","Comandante das Sombras","General do Portal"};
        int[] req={1,3,7,12,20,30};int[] xpRewards={150,200,250,325,400,600};String[] choices=new String[6];for(int i=0;i<6;i++)choices[i]=names[i]+" • "+(level>=req[i]?"DISPONÍVEL":"NÍVEL "+req[i]);
        new AlertDialog.Builder(this).setTitle("PORTAIS DETECTADOS").setItems(choices,(d,n)->{if(level<req[n]){message("PORTAL BLOQUEADO","Alcance o nível "+req[n]+" para desbloquear este portal.");return;}new AlertDialog.Builder(this).setTitle(names[n]).setMessage("Chefe detectado: "+bosses[n]+"\nDeseja entrar nesta dungeon de fantasia?").setNegativeButton("VOLTAR",null).setPositiveButton("ENTRAR",(a,b)->reward("DUNGEON CONCLUÍDA: "+names[n],xpRewards[n])).show();}).setNegativeButton("FECHAR",null).show();
    }
    private void showSpecialBosses(){String[] names={"Baruka • nível 5","Igris • nível 10"};new AlertDialog.Builder(this).setTitle("CHEFES ESPECIAIS").setItems(names,(d,n)->{String boss=n==0?"Baruka":"Igris";int req=n==0?5:10;if(level<req){message("AINDA NÃO","Alcance o nível "+req+" para encontrar "+boss+".");return;}if(shadows.contains(boss)){message(boss,"Esse chefe já faz parte do seu exército.");return;}fightSpecial(boss);}).setNegativeButton("FECHAR",null).show();}
    private String[] allies(String boss){return boss.equals("Baruka")?barukaAllies:igrisAllies;}
    private void fightSpecial(String boss){
        String next=null;for(String ally:allies(boss))if(!defeatedAllies.contains(boss+":"+ally)){next=ally;break;}
        if(next!=null){final String enemy=next;new AlertDialog.Builder(this).setTitle("TROPA DE "+boss.toUpperCase(Locale.ROOT)).setMessage("Antes do chefe, derrote os três aliados.\n\nPróximo inimigo: "+enemy+"\nAo vencer, ele será recrutado como sombra.").setNegativeButton("RECUAR",null).setPositiveButton("ENFRENTAR",(d,w)->{defeatedAllies.add(boss+":"+enemy);shadows.add(enemy);save();reward("ALIADO DERROTADO: "+enemy,100);fightSpecial(boss);}).show();}
        else new AlertDialog.Builder(this).setTitle("CHEFE: "+boss.toUpperCase(Locale.ROOT)).setMessage("Todos os aliados foram vencidos. Deseja enfrentar "+boss+"?").setNegativeButton("DEPOIS",null).setPositiveButton("ARISE!",(d,w)->{shadows.add(boss);save();reward(boss+" FOI RECRUTADO PARA O EXÉRCITO DAS SOMBRAS",800);}).show();
    }
    private void showArmy(){String s=shadows.isEmpty()?"Seu exército ainda está vazio. Derrote os aliados de Baruka e Igris e depois recrute os chefes.":String.join("\n",shadows);message("EXÉRCITO DAS SOMBRAS • "+shadows.size(),s);}
    private void showMonarchs(){
        String[] rows=new String[8];for(int i=0;i<8;i++)rows[i]=monarchs[i]+" • "+monarchTitles[i]+" • Nv. "+monarchLevels[i]+" • "+(defeatedMonarchs.contains(monarchs[i])?"DERROTADO":level>=monarchLevels[i]?"DISPONÍVEL":"BLOQUEADO");
        new AlertDialog.Builder(this).setTitle("CAMPANHA DOS MONARCAS").setItems(rows,(d,n)->{if(defeatedMonarchs.contains(monarchs[n])){message(monarchs[n],"Este Monarca já foi derrotado.");return;}if(level<monarchLevels[n]){message("NÍVEL INSUFICIENTE","Alcance o nível "+monarchLevels[n]+" para enfrentar "+monarchs[n]+".");return;}new AlertDialog.Builder(this).setTitle(monarchs[n].toUpperCase(Locale.ROOT)).setMessage(monarchTitles[n]+"\n\nDeseja iniciar a batalha de fantasia?").setNegativeButton("VOLTAR",null).setPositiveButton("ENFRENTAR",(a,b)->{defeatedMonarchs.add(monarchs[n]);save();reward("MONARCA DERROTADO: "+monarchs[n],1500);if(defeatedMonarchs.size()==8)message("CAMPANHA CONCLUÍDA","Todos os oito Monarcas foram derrotados. Alcance o nível 100 para desbloquear a patente secreta MONARCA DAS SOMBRAS.");}).show();}).setNegativeButton("FECHAR",null).show();
    }
    private void showCastle(){
        if(level<15){message("CASTELO BLOQUEADO","Alcance o nível 15 para acessar o Castelo Infernal.");return;}
        new AlertDialog.Builder(this).setTitle("CASTELO INFERNAL").setMessage("Andar atual: "+castleFloor+" / 100\nChefe final: Baran\n\nCada andar é uma etapa de fantasia. Deseja avançar?").setNegativeButton("SAIR",null).setPositiveButton("AVANÇAR",(d,w)->{if(castleFloor<100)castleFloor++;save();reward("ANDAR "+(castleFloor-1)+" DO CASTELO CONCLUÍDO",25);if(castleFloor==100)message("ÚLTIMO ANDAR","Baran aguarda no topo do Castelo Infernal.");}).show();
    }
    private void showInventory(){String s=inventory.isEmpty()?"Inventário vazio. Conclua missões e dungeons para receber itens.":String.join("\n",inventory);new AlertDialog.Builder(this).setTitle("INVENTÁRIO • "+inventory.size()+" ITENS").setMessage(s).setPositiveButton("FECHAR",null).setNeutralButton("ABRIR BAÚ",(d,w)->{String item=loot[random.nextInt(loot.length)];if(item.equals("Moedas do Sistema"))coins+=30;else inventory.add(item);save();message("BAÚ ABERTO",item);}).show();}
    private void showStatus(){message("STATUS DO CAÇADOR","Nível: "+level+"\nPatente: "+rank()+"\nXP: "+xp+"/"+xpRequired()+"\nPróximo nível exige: "+xpRequired()+" XP\nMoedas: "+coins+"\nForça: "+(10+level*2)+"\nResistência: "+(10+level*2)+"\nAgilidade: "+(10+level*2)+"\nVitalidade: "+(10+level*2)+"\n\nAtributos ilustrativos do jogo.");}
    private void message(String title,String body){new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("OK",null).show();}
    private void maybeSecretMission(String date){
        Calendar c=Calendar.getInstance();int day=c.get(Calendar.DAY_OF_WEEK);if(day!=Calendar.SATURDAY&&day!=Calendar.SUNDAY)return;if(prefs.getBoolean("secret_seen_"+date,false))return;
        Random r=new Random(date.hashCode()*31L+7);if(r.nextInt(3)!=0)return;prefs.edit().putBoolean("secret_seen_"+date,true).apply();
        String[] m={"DESAFIO DA SOMBRA: faça alguns movimentos leves de mobilidade, sem forçar.","MISSÃO SILENCIOSA: pratique equilíbrio por alguns instantes perto de um apoio seguro.","RECUPERAÇÃO DO CAÇADOR: alongue-se suavemente, sem dor.","PATRULHA TRANQUILA: caminhe um pouco em ritmo confortável."};
        new AlertDialog.Builder(this).setTitle("MISSÃO SECRETA DETECTADA").setMessage(m[r.nextInt(m.length)]+"\n\nMissão opcional de descanso. Sem cronômetro e sem punição.").setNegativeButton("IGNORAR",null).setPositiveButton("ACEITAR",(d,w)->message("MISSÃO ACEITA","Faça quando quiser, sem pressa. Você pode parar a qualquer momento.")).show();
    }
    private void configureDailyAlarm(boolean showToast){
        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},501);}
        AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);if(Build.VERSION.SDK_INT>=31&&!am.canScheduleExactAlarms()){if(showToast)new AlertDialog.Builder(this).setTitle("PERMISSÃO DO DESPERTADOR").setMessage("Permita alarmes exatos nas configurações do Android para ativar o lembrete das 11:00.").setNegativeButton("DEPOIS",null).setPositiveButton("ABRIR CONFIGURAÇÕES",(d,w)->startActivity(new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))).show();return;}
        AlarmReceiver.scheduleNext(this);if(showToast)Toast.makeText(this,"Lembrete diário das 11:00 ativado!",Toast.LENGTH_LONG).show();
    }
    @Override protected void onResume(){super.onResume();if(prefs!=null){if(prefs.getBoolean("walk_tracking",false))refreshWalkSensor();refreshMissionCycle();for(int i=0;i<3;i++)done[i]=prefs.getBoolean("task"+i,false);level=prefs.getInt("level",1);xp=prefs.getInt("xp",0);coins=prefs.getInt("coins",0);castleFloor=prefs.getInt("castle_floor",1);if(page!=null)showHome();cycleHandler.removeCallbacks(cycleCheck);cycleHandler.postDelayed(cycleCheck,1000);AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);if(Build.VERSION.SDK_INT<31||am.canScheduleExactAlarms())AlarmReceiver.scheduleNext(this);}}
    @Override protected void onPause(){super.onPause();cycleHandler.removeCallbacks(cycleCheck);if(stepSensorManager!=null)stepSensorManager.unregisterListener(this);}
}