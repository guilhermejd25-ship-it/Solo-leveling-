package com.guilherme.sololeveling;

import android.app.Activity;
import android.app.AlertDialog;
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
        buildScreen();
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
            java.io.InputStream coverStream = getAssets().open("sung_jin_woo_cover.b64");
            java.io.ByteArrayOutputStream coverBytes = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = coverStream.read(buffer)) != -1) coverBytes.write(buffer, 0, read);
            coverStream.close();
            byte[] imageData = android.util.Base64.decode(coverBytes.toString("UTF-8"), android.util.Base64.DEFAULT);
            android.graphics.Bitmap coverBitmap = BitmapFactory.decodeByteArray(imageData, 0, imageData.length);
            if (coverBitmap != null) cover.setImageBitmap(coverBitmap);
            else cover.setImageDrawable(null);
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
        heading("PORTAIS E DUNGEONS");
        LinearLayout dungeonCard=card();
        TextView dungeonInfo=text("Entre em portais, enfrente chefes e conquiste recompensas. Dungeons de rank mais alto exigem mais experiência.",13,Color.rgb(180,198,230),false);
        dungeonCard.addView(dungeonInfo);
        Button dungeonBtn=button("EXPLORAR DUNGEONS");
        dungeonBtn.setOnClickListener(v -> showDungeons());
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
        check.setOnCheckedChangeListener((b,value)->{
            if(!value) return;
            completed[task]=true;
            int gained=25+random.nextInt(26);
            xp+=gained; coins+=10+random.nextInt(16);
            String item=loot[random.nextInt(loot.length)];
            if(!item.equals("Moedas do Sistema")) inventory.add(item);
            while(xp>=100){xp-=100;level++; new AlertDialog.Builder(this).setTitle("LEVEL UP!").setMessage("Você alcançou o nível "+level+"! Continue evoluindo com descanso e consistência.").setPositiveButton("Continuar",null).show();}
            prefs.edit().putBoolean("task"+task,true).putInt("xp",xp).putInt("coins",coins).putInt("level",level).putStringSet("inventory",new HashSet<>(inventory)).apply();
            check.setEnabled(false); refresh();
            String reward="+"+gained+" XP\n"+(10)+"+ moedas\n"+(item.equals("Moedas do Sistema")?"Bônus de moedas!":"Item: "+item);
            new AlertDialog.Builder(this).setTitle("BAÚ DESBLOQUEADO!").setMessage("Missão concluída: "+titles[task]+"\n\n"+reward).setPositiveButton("Coletar",null).show();
        });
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

    private String rank(){ if(level>=30)return "S"; if(level>=20)return "A"; if(level>=12)return "B"; if(level>=7)return "C"; if(level>=3)return "D"; return "E"; }
    private void refresh(){
        if(levelText==null)return;
        levelText.setText("NÍVEL "+level); rankText.setText("PATENTE "+rank()+"  •  CAÇADOR");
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
