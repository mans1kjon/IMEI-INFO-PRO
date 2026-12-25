package com.imeinfopro.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(9,9,9), CARD = Color.rgb(22,22,22), GOLD = Color.rgb(212,175,55), WHITE = Color.WHITE, MUTED = Color.rgb(165,165,165);
    private LinearLayout results;
    private EditText imeiInput;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(22),dp(26),dp(22),dp(28));
        scroll.addView(root);
        TextView brand = text("IMEI INFO PRO", 25, GOLD, true); brand.setLetterSpacing(.12f); root.addView(brand);
        TextView subtitle = text("DEVICE INTELLIGENCE  /  PREMIUM", 10, MUTED, true); subtitle.setPadding(0,dp(5),0,dp(24)); root.addView(subtitle);
        TextView heading = text("Проверка устройства", 22, WHITE, true); root.addView(heading);
        TextView hint = text("Введите 15-значный IMEI для анализа идентификатора.", 13, MUTED, false); hint.setPadding(0,dp(8),0,dp(18)); root.addView(hint);
        imeiInput = new EditText(this); imeiInput.setSingleLine(true); imeiInput.setHint("Например: 490154203237518"); imeiInput.setHintTextColor(MUTED); imeiInput.setTextColor(WHITE); imeiInput.setTextSize(16); imeiInput.setLetterSpacing(.08f); imeiInput.setInputType(InputType.TYPE_CLASS_NUMBER); imeiInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(15)}); imeiInput.setPadding(dp(16),dp(15),dp(16),dp(15)); imeiInput.setBackground(round(CARD,14,GOLD)); root.addView(imeiInput, params(-1,-2));
        Button check = new Button(this); check.setText("АНАЛИЗИРОВАТЬ IMEI"); check.setTextColor(Color.BLACK); check.setTextSize(13); check.setTypeface(null,Typeface.BOLD); check.setAllCaps(false); check.setBackground(round(GOLD,14,GOLD)); LinearLayout.LayoutParams bp=params(-1,dp(54)); bp.topMargin=dp(14); root.addView(check,bp);
        TextView privacy = text("Проверка выполняется локально. Приложение не получает местоположение, владельца или личные данные телефона.", 11, MUTED, false); privacy.setPadding(2,dp(14),2,dp(18)); root.addView(privacy);
        results = new LinearLayout(this); results.setOrientation(LinearLayout.VERTICAL); root.addView(results);
        TextView footer = text("IMEI INFO PRO  •  VERSION 1.0.0", 10, MUTED, true); footer.setGravity(Gravity.CENTER); footer.setPadding(0,dp(28),0,0); root.addView(footer);
        check.setOnClickListener(v -> analyze());
        setContentView(scroll);
    }

    private void analyze() {
        String value = imeiInput.getText().toString().trim(); results.removeAllViews();
        if (!value.matches("\\d{15}")) { addResult("Ошибка ввода", "IMEI должен содержать ровно 15 цифр."); return; }
        boolean valid = luhn(value);
        String tac = value.substring(0,8);
        addResult("Результат проверки", valid ? "Формат IMEI корректен. Контрольная цифра Luhn пройдена." : "Контрольная цифра Luhn не совпадает. Проверьте введённый IMEI.");
        addResult("IMEI", value);
        addResult("TAC", tac);
        addResult("Серийная часть", value.substring(8,14));
        addResult("Контрольная цифра", value.substring(14));
        addResult("Производитель и модель", "Для определения нужна актуальная TAC-база или подключённый поставщик данных. Онлайн-источник пока не настроен.");
        addResult("Чёрный список", "Не проверен. Нужен доступ к легальному сервису проверки GSMA/операторской базе.");
        addResult("Сетевые характеристики", "Не определены: TAC-справочник не подключён.");
    }

    private boolean luhn(String s) {
        int sum=0; boolean doubleDigit=false;
        for(int i=s.length()-1;i>=0;i--){ int n=s.charAt(i)-'0'; if(doubleDigit){ n*=2; if(n>9)n-=9; } sum+=n; doubleDigit=!doubleDigit; }
        return sum%10==0;
    }
    private void addResult(String title,String body){
        LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(16),dp(14),dp(16),dp(14)); card.setBackground(round(CARD,14,Color.rgb(55,47,27)));
        LinearLayout.LayoutParams cp=params(-1,-2); cp.topMargin=dp(9); results.addView(card,cp);
        TextView t=text(title.toUpperCase(),11,GOLD,true); t.setLetterSpacing(.06f); card.addView(t);
        TextView b=text(body,14,WHITE,false); b.setPadding(0,dp(7),0,0); card.addView(b);
    }
    private TextView text(String s,int size,int color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(null,Typeface.BOLD); return t; }
    private GradientDrawable round(int color,int radius,int stroke){ GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); d.setStroke(dp(1),stroke); return d; }
    private LinearLayout.LayoutParams params(int w,int h){ return new LinearLayout.LayoutParams(w,h); }
    private int dp(int v){ return (int)(v*getResources().getDisplayMetrics().density+.5f); }
}
