package com.guilherme.sololeveling;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private final String[] titles = {"100 flexões", "100 abdominais", "Correr 1 km"};
    private final String[] details = {"Divida em séries e respeite seus limites.", "Faça com calma e mantenha a técnica.", "Caminhar também é uma opção para adaptar a meta."};
    private final boolean[] completed = new boolean[3];
    private SharedPreferences prefs;
    private LinearLayout root;
    private TextView progressText;
    private ProgressBar progressBar;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(8, 12, 28));
        getWindow().setNavigationBarColor(Color.rgb(8, 12, 28));
        prefs = getSharedPreferences("daily_missions", MODE_PRIVATE);
        String today = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        if (!today.equals(prefs.getString("date", ""))) {
            prefs.edit().clear().putString("date", today).apply();
        }
        for (int i = 0; i < 3; i++) completed[i] = prefs.getBoolean("task" + i, false);
        buildScreen();
    }

    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void buildScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(20));
        root.setBackgroundColor(Color.rgb(8, 12, 28));

        TextView eyebrow = text("SISTEMA DE MISSÕES", 12, Color.rgb(126, 164, 255), true);
        root.addView(eyebrow);

        TextView title = text("SOLO LEVELING", 30, Color.WHITE, true);
        title.setPadding(0, dp(8), 0, dp(4));
        root.addView(title);
        root.addView(text("Sua evolução começa com um passo.", 14, Color.rgb(174, 185, 210), false));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        card.setBackground(shape(Color.rgb(20, 29, 55), 18));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = dp(26);
        root.addView(card, cp);

        card.addView(text("PROGRESSO DE HOJE", 12, Color.rgb(147, 174, 235), true));
        progressText = text("", 24, Color.WHITE, true);
        progressText.setPadding(0, dp(8), 0, dp(12));
        card.addView(progressText);
        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(3);
        progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.rgb(83, 137, 255)));
        progressBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(48, 61, 91)));
        card.addView(progressBar, new LinearLayout.LayoutParams(-1, dp(8)));

        TextView heading = text("MISSÕES DIÁRIAS", 13, Color.rgb(147, 174, 235), true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(26);
        hp.bottomMargin = dp(12);
        root.addView(heading, hp);

        for (int i = 0; i < titles.length; i++) addTask(i);
        TextView note = text("As metas são referências, não uma obrigação. Adapte ao seu nível, faça pausas e não continue se sentir dor ou mal-estar.", 12, Color.rgb(158, 170, 195), false);
        note.setPadding(dp(2), dp(18), dp(2), 0);
        root.addView(note);
        updateProgress();
        setContentView(root);
    }

    private void addTask(int index) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(10), dp(14), dp(10));
        card.setBackground(shape(Color.rgb(20, 29, 55), 16));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(10);
        root.addView(card, params);

        CheckBox check = new CheckBox(this);
        check.setText(titles[index]);
        check.setTextSize(17);
        check.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        check.setTextColor(Color.WHITE);
        check.setButtonTintList(new android.content.res.ColorStateList(
            new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
            new int[]{Color.rgb(83, 137, 255), Color.rgb(160, 175, 205)}));
        check.setChecked(completed[index]);
        card.addView(check);
        TextView description = text(details[index], 12, Color.rgb(165, 178, 205), false);
        description.setPadding(dp(34), 0, 0, dp(3));
        card.addView(description);
        final int task = index;
        check.setOnCheckedChangeListener((button, value) -> {
            completed[task] = value;
            prefs.edit().putBoolean("task" + task, value).apply();
            updateProgress();
        });
    }

    private void updateProgress() {
        int count = 0;
        for (boolean value : completed) if (value) count++;
        if (progressText != null) progressText.setText(count + " / 3 concluídas");
        if (progressBar != null) progressBar.setProgress(count);
    }
}
