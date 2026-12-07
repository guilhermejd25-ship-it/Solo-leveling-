package com.guilherme.sololeveling;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.os.CountDownTimer;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.BitmapFactory;
import android.view.Gravity;
import android.widget.*;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private final String[] titles = {"100 flexões", "100 abdominais", "Correr 1 km"};
    private final String[] details = {"Divida em séries e respeite seus limites.", "Faça com calma e mantenha a técnica.", "Caminhar também é uma opção para adaptar a meta."};
    private final String[] loot = {"Poção de Energia", "Pedra de Evolução", "Anel do Caçador", "Fragmento Sombrio", "Moedas do Sistema"};
    private final Random random = new Random();
    private SharedPreferences prefs;
    private LinearLayout root, statsCard;
    private TextView levelText, xpText, coinText, rankText, inventoryText, progressText;
    private ProgressBar xpBar, dailyBar;
    private int xp, coins, level;
    private final boolean[] completed = new boolean[3];
    private final ArrayList<String> inventory = new ArrayList<>();
    private final Set<String> defeatedMonarchs = new HashSet<>();
    private final Set<String> shadows = new HashSet<>();
    private final Set<String> defeatedAllies = new HashSet<>();
    private final String[] barukaAllies = {"Batedor de Gelo","Arqueiro Élfico","Guerreiro Élfico"};
    private final String[] igrisAllies = {"Escudeiro Vermelho","Cavaleiro da Guarda","Comandante da Tropa"};
    private final String[] monarchNames = {"Baran","Rakan","Sillad","Querehsha","Legia","Tarnak","Yogumunt","Antares"};
    private final String[] monarchTitles = {"Monarca das Chamas Brancas","Monarca das Presas","Monarca da Geada","Monarca das Pragas","Monarca do Princípio","Monarca do Corpo de Ferro","Monarca da Transfiguração","Monarca da Destruição"};
    private final int[] monarchLevels = {20,30,40,50,60,70,80,90};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(5, 8, 20));
        getWindow().setNavigationBarColor(Color.rgb(5, 8, 20));
        prefs = getSharedPreferences("hunter_system", MODE_PRIVATE);
        String today = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        if (!today.equals(prefs.getString("date", ""))) {
            prefs.edit().putString("date", today).putBoolean("task0", false).putBoolean("task1", false).putBoolean("task2", false).apply();
        }
        xp = prefs.getInt("xp", 0);
        coins = prefs.getInt("coins", 0);
        level = prefs.getInt("level", 1);
        for (int i=0;i<3;i++) completed[i] = prefs.getBoolean("task"+i, false);
        Set<String> saved = prefs.getStringSet("inventory", new HashSet<>());
        inventory.addAll(saved);
        defeatedMonarchs.addAll(prefs.getStringSet("defeated_monarchs", new HashSet<>()));
        shadows.addAll(prefs.getStringSet("shadow_army", new HashSet<>()));
        defeatedAllies.addAll(prefs.getStringSet("defeated_allies", new HashSet<>()));
        buildScreen();
        maybeShowSecretMission(today);
        configureDailyAlarm();
    }


    @Override protected void onResume() {
        super.onResume();
        AlarmManager manager=(AlarmManager)getSystemService(ALARM_SERVICE);
        if (Build.VERSION.SDK_INT < 31 || manager.canScheduleExactAlarms()) AlarmReceiver.scheduleNext(this);
    }

    private void maybeShowSecretMission(String today) {
        if (prefs.getBoolean("secret_seen_"+today,false)) return;
        // Evento surpresa em alguns dias, sem obrigação nem penalidade.
        Random dailyRandom = new Random(today.hashCode() * 31L + 7L);
        if (dailyRandom.nextInt(3) != 0) return;
        prefs.edit().putBoolean("secret_seen_"+today,true).apply();
        String[] missions = {
            "PAUSA DO CAÇADOR: faça uma caminhada tranquila e curta, no seu ritmo.",
            "RECUPERAÇÃO SOMBRIA: experimente alguns movimentos leves de mobilidade, sem forçar.",
            "RESET DO SISTEMA: faça uma pausa, respire com calma e alongue suavemente apenas se for confortável."
        };
        String mission = missions[dailyRandom.nextInt(missions.length)];
        new AlertDialog.Builder(this).setTitle("⚠ MISSÃO SECRETA DETECTADA")
            .setMessage(mission+"\\n\\nVocê tem 20 minutos a partir do momento em que aceitar. É opcional: pode ignorar ou encerrar quando quiser. Dia de descanso continua sendo descanso.")
            .setNegativeButton("IGNORAR",null)
            .setPositiveButton("ACEITAR MISSÃO",(d,w)->startSecretTimer(mission)).show();
    }

    private void startSecretTimer(String mission) {
        final TextView timerText = text("20:00",32,Color.rgb(112,174,255),true);
        timerText.setGravity(Gravity.CENTER);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(18),dp(12),dp(18),dp(8));
        panel.addView(text(mission,15,Color.WHITE,false));
        panel.addView(timerText,new LinearLayout.LayoutParams(-1,dp(64)));
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle("MISSÃO SECRETA • 20 MIN")
            .setView(panel).setNegativeButton("ENCERRAR", (x,y)->{}).create();
        CountDownTimer timer = new CountDownTimer(20*60*1000L,1000L) {
            @Override public void onTick(long millis) {
                long seconds=millis/1000;
                timerText.setText(String.format(Locale.US,"%02d:%02d",seconds/60,seconds%60));
            }
            @Override public void onFinish() {
                if(dialog.isShowing()) dialog.dismiss();
                new AlertDialog.Builder(MainActivity.this).setTitle("MISSÃO ENCERRADA")
                    .setMessage("Tempo concluído. Valeu por reservar um momento para recuperação! Se não fez a atividade, tudo bem também.")
                    .setPositiveButton("OK",null).show();
            }
        };
        dialog.setOnDismissListener(v->timer.cancel());
        dialog.setOnShowListener(v->timer.start());
        dialog.show();
    }

    private void configureDailyAlarm() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 501);
        }
        AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            new AlertDialog.Builder(this).setTitle("PERMISSÃO DO DESPERTADOR")
                .setMessage("Permita alarmes e lembretes exatos para o Sistema tocar às 11:00.")
                .setNegativeButton("DEPOIS",null)
                .setPositiveButton("PERMITIR",(d,w)->{
                    Intent i=new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    startActivity(i);
                }).show();
            return;
        }
        AlarmReceiver.scheduleNext(this);
        Toast.makeText(this,"Despertador ativado para todos os dias às 11:00! ⚔️",Toast.LENGTH_LONG).show();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private GradientDrawable shape(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16),dp(14),dp(16),dp(14));
        c.setBackground(shape(Color.rgb(16,25,49),16,Color.rgb(48,78,135)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(12);
        root.addView(c,p); return c;
    }
    private void heading(String s) {
        TextView t=text(s,13,Color.rgb(119,165,255),true);
        t.setPadding(dp(2),dp(12),0,dp(10)); root.addView(t);
    }
    private void buildScreen() {
        ScrollView scroll=new ScrollView(this);
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(24),dp(20),dp(24)); root.setBackgroundColor(Color.rgb(5,8,20));
        scroll.addView(root);
        ImageView cover = new ImageView(this);
        cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        cover.setBackground(shape(Color.rgb(16,25,49),16,Color.rgb(48,78,135)));
        cover.setClipToOutline(true);
        try {
            cover.setImageResource(R.drawable.sung_jin_woo_cover);
        } catch (Exception imageError) {
            cover.setImageDrawable(null);
        }
        cover.setVisibility(android.view.View.VISIBLE);
        LinearLayout.LayoutParams coverParams = new LinearLayout.LayoutParams(-1,dp(205));
        coverParams.bottomMargin = dp(16);
        root.addView(cover, coverParams);
        root.addView(text("JANELA DO SISTEMA  •  CAÇADOR",11,Color.rgb(111,160,255),true));
        TextView title=text("SOLO LEVELING",29,Color.WHITE,true); title.setPadding(0,dp(6),0,dp(2)); root.addView(title);
        root.addView(text("O despertar começa com suas escolhas.",13,Color.rgb(164,180,211),false));
        heading("STATUS DO CAÇADOR");
        LinearLayout status=card();
        levelText=text("",23,Color.WHITE,true); status.addView(levelText);
        rankText=text("",13,Color.rgb(255,205,105),true); rankText.setPadding(0,dp(4),0,dp(12)); status.addView(rankText);
        xpText=text("",12,Color.rgb(180,198,230),false); status.addView(xpText);
        xpBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        xpBar.setMax(100); xpBar.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.rgb(76,139,255)));
        status.addView(xpBar,new LinearLayout.LayoutParams(-1,dp(7)));
        coinText=text("",14,Color.rgb(255,211,111),true); coinText.setPadding(0,dp(12),0,0); status.addView(coinText);
        heading("MISSÕES DIÁRIAS");
        LinearLayout daily=card();
        progressText=text("",17,Color.WHITE,true); daily.addView(progressText);
        dailyBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        dailyBar.setMax(3); dailyBar.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.rgb(73,190,145)));
        daily.addView(dailyBar,new LinearLayout.LayoutParams(-1,dp(7)));
        for(int i=0;i<3;i++) addTask(i);
        heading("LEMBRETE DO SISTEMA");
        LinearLayout alarmCard=card();
        alarmCard.addView(text("DESPERTADOR DIÁRIO • 11:00",17,Color.WHITE,true));
        alarmCard.addView(text("O Sistema vai tocar todos os dias para convocar você.",12,Color.rgb(164,180,211),false));
        Button alarmBtn=button("ATIVAR / REATIVAR DESPERTADOR");
        alarmBtn.setOnClickListener(v -> configureDailyAlarm());
        heading("PORTAIS E DUNGEONS");
        LinearLayout dungeonCard=card();
        TextView dungeonInfo=text("Entre em portais, enfrente chefes e conquiste recompensas. Dungeons de rank mais alto exigem mais experiência.",13,Color.rgb(180,198,230),false);
        dungeonCard.addView(dungeonInfo);
        Button dungeonBtn=button("EXPLORAR DUNGEONS");
        dungeonBtn.setOnClickListener(v -> showDungeons());
        Button specialBtn=button("CHEFES ESPECIAIS");
        specialBtn.setOnClickListener(v -> showSpecialBosses());
        Button castleBtn=button("CASTELO INFERNAL");
        castleBtn.setOnClickListener(v -> showInfernalCastle());
        Button monarchBtn=button("CAMPANHA DOS MONARCAS");
        monarchBtn.setOnClickListener(v -> showMonarchs());
        Button armyBtn=button("EXÉRCITO DAS SOMBRAS");
        armyBtn.setOnClickListener(v -> showShadowArmy());
        heading("INVENTÁRIO");
        LinearLayout inv=card();
        inventoryText=text("",13,Color.rgb(213,224,245),false); inv.addView(inventoryText);
        Button statusBtn=button("VER STATUS E ATRIBUTOS");
        statusBtn.setOnClickListener(v -> showStatus());
        Button invBtn=button("ABRIR INVENTÁRIO");
        invBtn.setOnClickListener(v -> showInventory());
        TextView note=text("As missões são metas de referência. Adapte ao seu nível, faça pausas e pare se sentir dor ou mal-estar.",11,Color.rgb(143,158,187),false);
        note.setPadding(0,dp(16),0,0); root.addView(note);
        refresh(); setContentView(scroll);
    }
    private Button button(String label) {
        Button b=new Button(this); b.setText(label); b.setTextColor(Color.WHITE);
        b.setTextSize(12); b.setAllCaps(false); b.setBackground(shape(Color.rgb(34,67,125),12,Color.rgb(84,139,235)));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(48)); p.bottomMargin=dp(10); root.addView(b,p); return b;
    }
    private void addTask(int i) {
        LinearLayout c=card();
        CheckBox check=new CheckBox(this); check.setText(titles[i]); check.setTextSize(16);
        check.setTypeface(Typeface.DEFAULT,Typeface.BOLD); check.setTextColor(Color.WHITE);
        check.setButtonTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{Color.rgb(73,190,145),Color.LTGRAY}));
        check.setChecked(completed[i]); check.setEnabled(!completed[i]); c.addView(check);
        TextView d=text(details[i],12,Color.rgb(164,180,211),false); d.setPadding(dp(34),0,0,0); c.addView(d);
        final int task=i;
        if(i<2) {
            Button cameraBtn=button("CONTAR COM CÂMERA");
            cameraBtn.setEnabled(!completed[i]);
            cameraBtn.setOnClickListener(v -> {
                Intent intent=new Intent(this,ExerciseCameraActivity.class);
                intent.putExtra("exercise_type",task==0?"pushup":"situp");
                intent.putExtra("exercise_goal",100);
                startActivityForResult(intent,700+task);
            });
        }
        check.setOnCheckedChangeListener((b,value)->{ if(value) completeTask(task); });
    }
    private void completeTask(int task) {
        if(completed[task]) return;
        completed[task]=true;
        int gained=25+random.nextInt(26);
        xp+=gained; coins+=10+random.nextInt(16);
        String item=loot[random.nextInt(loot.length)];
        if(!item.equals("Moedas do Sistema")) inventory.add(item);
        while(xp>=100){xp-=100;level++; new AlertDialog.Builder(this).setTitle("LEVEL UP!").setMessage("Você alcançou o nível "+level+"! Continue evoluindo com descanso e consistência.").setPositiveButton("Continuar",null).show();}
        prefs.edit().putBoolean("task"+task,true).putInt("xp",xp).putInt("coins",coins).putInt("level",level).putStringSet("inventory",new HashSet<>(inventory)).apply();
        refresh();
        String reward="+"+gained+" XP\\n"+(10)+"+ moedas\\n"+(item.equals("Moedas do Sistema")?"Bônus de moedas!":"Item: "+item);
        new AlertDialog.Builder(this).setTitle("BAÚ DESBLOQUEADO!").setMessage("Missão concluída: "+titles[task]+"\\n\\n"+reward).setPositiveButton("Coletar",null).show();
    }

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(resultCode!=RESULT_OK || data==null) return;
        int task=requestCode-700;
        if(task<0 || task>1) return;
        int reps=data.getIntExtra("repetitions",0);
        Toast.makeText(this,"Sistema contou "+reps+" repetições.",Toast.LENGTH_LONG).show();
        if(reps>=100) completeTask(task);
        else new AlertDialog.Builder(this).setTitle("PROGRESSO REGISTRADO")
            .setMessage(reps+" / 100 repetições. Continue no seu ritmo; a missão só será concluída ao atingir 100.")
            .setPositiveButton("OK",null).show();
    }

    private void showDungeons() {
        String[] names={"Dungeon Rank E","Dungeon Rank D","Dungeon Rank C","Dungeon Rank B","Dungeon Rank A","Dungeon Rank S"};
        int[] required={1,3,7,12,20,30};
        String[] bosses={"Guerreiro Goblin","Cavaleiro de Pedra","Aranha Gigante","Guardião das Chamas","Comandante das Sombras","Monarca das Sombras"};
        int selected=-1;
        for(int i=0;i<required.length;i++) if(level>=required[i]) selected=i;
        String[] options=new String[names.length];
        for(int i=0;i<names.length;i++) options[i]=names[i]+"  •  "+(level>=required[i]?"DISPONÍVEL":"Bloqueada (nível "+required[i]+")");
        new AlertDialog.Builder(this).setTitle("PORTAIS DE DUNGEON")
            .setItems(options,(dialog,which)->{
                if(level<required[which]) {
                    new AlertDialog.Builder(this).setTitle("PORTAL BLOQUEADO")
                        .setMessage("Alcance o nível "+required[which]+" para entrar nesta dungeon. Continue no seu ritmo!")
                        .setPositiveButton("Entendi",null).show();
                } else enterDungeon(names[which],bosses[which],which);
            }).setNegativeButton("Fechar",null).show();
    }

    private void enterDungeon(String dungeon,String boss,int rankIndex) {
        new AlertDialog.Builder(this).setTitle(dungeon)
            .setMessage("Portal aberto!\nChefe detectado: "+boss+"\n\nDeseja iniciar esta missão de fantasia?")
            .setNegativeButton("Voltar",null)
            .setPositiveButton("ENFRENTAR CHEFE",(d,w)->{
                int gained=35+rankIndex*15+random.nextInt(16);
                int earned=15+rankIndex*10;
                xp+=gained; coins+=earned;
                String item=loot[random.nextInt(loot.length)];
                if(!item.equals("Moedas do Sistema")) inventory.add(item);
                while(xp>=100){xp-=100;level++;}
                prefs.edit().putInt("xp",xp).putInt("coins",coins).putInt("level",level)
                    .putStringSet("inventory",new HashSet<>(inventory)).apply();
                refresh();
                String reward="+"+gained+" XP\n+"+earned+" moedas\n"+(item.equals("Moedas do Sistema")?"Bônus de moedas!":"Item encontrado: "+item);
                new AlertDialog.Builder(this).setTitle("CHEFE DERROTADO!")
                    .setMessage("Dungeon concluída!\n\n"+reward)
                    .setPositiveButton("Coletar",null).show();
            }).show();
    }


    private void showSpecialBosses() {
        String[] names={"Baruka • nível 5","Igris • nível 10"};
        new AlertDialog.Builder(this).setTitle("CHEFES ESPECIAIS").setItems(names,(d,which)->{
            String name=which==0?"Baruka":"Igris"; int req=which==0?5:10;
            if(level<req) new AlertDialog.Builder(this).setTitle("AINDA NÃO").setMessage("Alcance o nível "+req+" para encontrar "+name+".").setPositiveButton("OK",null).show();
            else if(shadows.contains(name)) new AlertDialog.Builder(this).setTitle(name).setMessage("Esse guerreiro já está no seu Exército das Sombras!").setPositiveButton("ARISE!",null).show();
            else startSpecialEncounter(name,req);
        }).setNegativeButton("FECHAR",null).show();
    }

    private String[] alliesFor(String boss) {
        return boss.equals("Baruka") ? barukaAllies : igrisAllies;
    }

    private void startSpecialEncounter(String boss,int req) {
        String[] allies=alliesFor(boss);
        ArrayList<String> remaining=new ArrayList<>();
        for(String ally:allies) if(!defeatedAllies.contains(boss+":"+ally)) remaining.add(ally);
        if(!remaining.isEmpty()) {
            String next=remaining.get(0);
            new AlertDialog.Builder(this).setTitle("TROPA DE "+boss.toUpperCase(Locale.ROOT))
                .setMessage("Antes de enfrentar "+boss+", você precisa derrotar "+remaining.size()+" aliado(s).\n\nPróximo inimigo: "+next+"\n\nAo vencer, poderá recrutar essa sombra!")
                .setNegativeButton("RECUAR",null)
                .setPositiveButton("ENFRENTAR ALIADO",(d,w)->fightAlly(boss,next,req)).show();
        } else {
            new AlertDialog.Builder(this).setTitle("CHEFE ISOLADO!")
                .setMessage("Todos os aliados foram derrotados e recrutados. "+boss+" está esperando por você!")
                .setNegativeButton("DEPOIS",null)
                .setPositiveButton("ENFRENTAR "+boss.toUpperCase(Locale.ROOT),(d,w)->fightBoss(boss,boss.equals("Baruka")?"Elfo de Gelo":"Cavaleiro Vermelho",req,false)).show();
        }
    }

    private void fightAlly(String boss,String ally,int req) {
        if(defeatedAllies.contains(boss+":"+ally)) { startSpecialEncounter(boss,req); return; }
        int gained=25+random.nextInt(26), earned=10+random.nextInt(16);
        xp+=gained; coins+=earned;
        defeatedAllies.add(boss+":"+ally);
        shadows.add(ally);
        while(xp>=100) { xp-=100; level++; }
        prefs.edit().putInt("xp",xp).putInt("coins",coins).putInt("level",level)
            .putStringSet("defeated_allies",new HashSet<>(defeatedAllies))
            .putStringSet("shadow_army",new HashSet<>(shadows))
            .putStringSet("defeated_allies",new HashSet<>(defeatedAllies)).apply();
        refresh();
        new AlertDialog.Builder(this).setTitle("ALIADO DERROTADO!")
            .setMessage(ally+" foi derrotado e agora faz parte do seu Exército das Sombras!\n\n+"+gained+" XP\n+"+earned+" moedas\n\nAliados restantes: "+(alliesFor(boss).length-countDefeatedAllies(boss)))
            .setPositiveButton("ARISE!",(d,w)->startSpecialEncounter(boss,req)).show();
    }

    private int countDefeatedAllies(String boss) {
        int count=0;
        for(String ally:alliesFor(boss)) if(defeatedAllies.contains(boss+":"+ally)) count++;
        return count;
    }

    private void showInfernalCastle() {
        if(level<20) { new AlertDialog.Builder(this).setTitle("CASTELO INFERNAL").setMessage("Portão selado! Alcance o nível 20 para entrar. Dica do Sistema: leve um lanchinho, são muitos andares!").setPositiveButton("OK",null).show(); return; }
        new AlertDialog.Builder(this).setTitle("CASTELO INFERNAL").setMessage("Uma dungeon especial com 100 andares. No topo está Baran, Monarca das Chamas Brancas!").setNegativeButton("DEPOIS",null).setPositiveButton("SUBIR AO TOPO",(d,w)->fightBoss("Baran","Monarca das Chamas Brancas",20,true)).show();
    }

    private void showMonarchs() {
        String[] options=new String[monarchNames.length];
        for(int i=0;i<monarchNames.length;i++) {
            String state=defeatedMonarchs.contains(monarchNames[i])?"DERROTADO ✓":(level>=monarchLevels[i]?"DISPONÍVEL":"Nível "+monarchLevels[i]);
            options[i]=monarchNames[i]+" • "+state;
        }
        new AlertDialog.Builder(this).setTitle("OS OITO MONARCAS").setItems(options,(dialog,which)->{
            String name=monarchNames[which];
            if(defeatedMonarchs.contains(name)) new AlertDialog.Builder(this).setTitle(name).setMessage("Esse Monarca já foi derrotado!").setPositiveButton("OK",null).show();
            else if(level<monarchLevels[which]) new AlertDialog.Builder(this).setTitle("PODER INSUFICIENTE").setMessage("Alcance o nível "+monarchLevels[which]+" para desafiar "+name+".").setPositiveButton("VOLTAR",null).show();
            else new AlertDialog.Builder(this).setTitle(name).setMessage(monarchTitles[which]+"\n\nAceita o desafio?").setNegativeButton("AINDA NÃO",null).setPositiveButton("ACEITAR",(d,w)->fightBoss(name,monarchTitles[which],monarchLevels[which],true)).show();
        }).setNegativeButton("FECHAR",null).show();
    }

    private void fightBoss(String name,String title,int requiredLevel,boolean monarch) {
        if(level<requiredLevel || (monarch && defeatedMonarchs.contains(name))) return;
        int gained=100+requiredLevel*3+random.nextInt(51), earned=80+requiredLevel*2;
        xp+=gained; coins+=earned;
        String item=loot[random.nextInt(loot.length)]; if(!item.equals("Moedas do Sistema")) inventory.add(item);
        while(xp>=100) { xp-=100; level++; }
        if(monarch) defeatedMonarchs.add(name);
        if(name.equals("Baruka") || name.equals("Igris")) shadows.add(name);
        prefs.edit().putInt("xp",xp).putInt("coins",coins).putInt("level",level)
            .putStringSet("inventory",new HashSet<>(inventory))
            .putStringSet("defeated_monarchs",new HashSet<>(defeatedMonarchs))
            .putStringSet("shadow_army",new HashSet<>(shadows)).apply();
        refresh();
        String extra=(name.equals("Baruka") || name.equals("Igris"))?"\n\n"+name+" agora faz parte do Exército das Sombras!":(monarch?"\n\nMonarca derrotado! Mais um passo rumo ao trono.":"");
        if(allMonarchsDefeated() && level>=100) extra+="\n\nNÍVEL SECRETO DESBLOQUEADO: MONARCA DAS SOMBRAS!";
        new AlertDialog.Builder(this).setTitle("VITÓRIA!").setMessage(title+" foi derrotado!\n\n+"+gained+" XP\n+"+earned+" moedas\n"+(item.equals("Moedas do Sistema")?"Bônus de moedas!":"Item: "+item)+extra)
            .setPositiveButton("ARISE!",(d,w)->{if(name.equals("Baruka")||name.equals("Igris"))showShadowArmy();}).show();
    }

    private boolean allMonarchsDefeated() {
        for(String name:monarchNames) if(!defeatedMonarchs.contains(name)) return false;
        return true;
    }

    private void showShadowArmy() {
        String army=shadows.isEmpty()?"Seu exército está vazio. Derrote Baruka e Igris para recrutá-los!":"Soldados sombrios:\n\n"+String.join("\n",shadows);
        new AlertDialog.Builder(this).setTitle("EXÉRCITO DAS SOMBRAS").setMessage(army+"\n\nTotal: "+shadows.size()).setPositiveButton("ARISE!",null).show();
    }

    private String rank(){ if(level>=100 && allMonarchsDefeated())return "MONARCA DAS SOMBRAS"; if(level>=30)return "S"; if(level>=20)return "A"; if(level>=12)return "B"; if(level>=7)return "C"; if(level>=3)return "D"; return "E"; }
    private void refresh(){
        if(levelText==null)return;
        levelText.setText("NÍVEL "+level); rankText.setText(level>=100 && allMonarchsDefeated() ? "MONARCA DAS SOMBRAS" : "PATENTE "+rank()+"  •  CAÇADOR");
        xpText.setText("EXPERIÊNCIA  "+xp+" / 100 XP"); xpBar.setProgress(xp);
        coinText.setText("◈  "+coins+" MOEDAS");
        int count=0; for(boolean b:completed)if(b)count++;
        progressText.setText("PROGRESSO: "+count+" / 3"); dailyBar.setProgress(count);
        inventoryText.setText(inventory.isEmpty()?"Nenhum item encontrado. Conclua missões para abrir baús.": "Itens coletados: "+inventory.size()+"\n"+String.join("\n",inventory));
    }
    private void showStatus(){
        new AlertDialog.Builder(this).setTitle("STATUS DO CAÇADOR")
        .setMessage("Nível: "+level+"\nPatente: "+rank()+"\nForça: "+(10+level*2)+"\nResistência: "+(10+level*2)+"\nAgilidade: "+(10+level*2)+"\nVitalidade: "+(10+level*2)+"\n\nAtributos ilustrativos, para progressão no jogo.")
        .setPositiveButton("Fechar",null).show();
    }
    private void showInventory(){
        String contents=inventory.isEmpty()?"Seu inventário está vazio.":String.join("\n",inventory);
        new AlertDialog.Builder(this).setTitle("INVENTÁRIO").setMessage(contents).setPositiveButton("Fechar",null).show();
    }
}
