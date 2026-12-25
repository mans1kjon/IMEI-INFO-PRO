package com.imeinfopro.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.AsyncTask;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.content.Intent;
import android.net.Uri;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(9,9,9), CARD = Color.rgb(22,22,22), GOLD = Color.rgb(212,175,55), WHITE = Color.WHITE, MUTED = Color.rgb(165,165,165);
    private LinearLayout results;
    private EditText imeiInput, apiKeyInput;
    private Button checkButton;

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

        TextView apiTitle = text("ОНЛАЙН-БАЗА TAC (НЕОБЯЗАТЕЛЬНО)", 11, GOLD, true); apiTitle.setPadding(2,dp(20),0,dp(7)); root.addView(apiTitle);
        apiKeyInput = new EditText(this); apiKeyInput.setSingleLine(true); apiKeyInput.setHint("HiCellTek API key"); apiKeyInput.setHintTextColor(MUTED); apiKeyInput.setTextColor(WHITE); apiKeyInput.setTextSize(14); apiKeyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD); apiKeyInput.setPadding(dp(16),dp(13),dp(16),dp(13)); apiKeyInput.setBackground(round(CARD,12,Color.rgb(75,65,38))); root.addView(apiKeyInput,params(-1,-2));
        TextView apiHint = text("Для онлайн-определения модели нужен личный API-ключ. Приложение отправляет поставщику только 8-значный TAC, а не полный IMEI.", 11, MUTED, false); apiHint.setPadding(2,dp(7),2,0); root.addView(apiHint);
        Button getKey = new Button(this); getKey.setText("ПОЛУЧИТЬ ТЕСТОВЫЙ API-КЛЮЧ"); getKey.setTextColor(GOLD); getKey.setTextSize(11); getKey.setAllCaps(false); getKey.setBackground(round(BG,12,GOLD)); LinearLayout.LayoutParams kp=params(-1,dp(46)); kp.topMargin=dp(9); root.addView(getKey,kp);
        getKey.setOnClickListener(v -> { try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://hicelltek.com/en/api-documentation/"))); } catch(Exception ignored) {} });

        checkButton = new Button(this); checkButton.setText("АНАЛИЗИРОВАТЬ IMEI"); checkButton.setTextColor(Color.BLACK); checkButton.setTextSize(13); checkButton.setTypeface(null,Typeface.BOLD); checkButton.setAllCaps(false); checkButton.setBackground(round(GOLD,14,GOLD)); LinearLayout.LayoutParams bp=params(-1,dp(54)); bp.topMargin=dp(14); root.addView(checkButton,bp);
        TextView privacy = text("Локальная проверка Luhn выполняется на телефоне. TAC-запрос отправляется в сторонний сервис только после ввода API-ключа. Приложение не определяет местоположение или владельца устройства.", 11, MUTED, false); privacy.setPadding(2,dp(14),2,dp(18)); root.addView(privacy);
        results = new LinearLayout(this); results.setOrientation(LinearLayout.VERTICAL); root.addView(results);
        TextView footer = text("IMEI INFO PRO  •  VERSION 2.0.0", 10, MUTED, true); footer.setGravity(Gravity.CENTER); footer.setPadding(0,dp(28),0,0); root.addView(footer);
        checkButton.setOnClickListener(v -> analyze());
        setContentView(scroll);
    }

    private void analyze() {
        final String value = imeiInput.getText().toString().trim();
        final String key = apiKeyInput.getText().toString().trim();
        results.removeAllViews();
        if (!value.matches("\\d{15}")) { addResult("Ошибка ввода", "IMEI должен содержать ровно 15 цифр."); return; }
        boolean valid = luhn(value);
        final String tac = value.substring(0,8);
        addResult("Результат проверки", valid ? "Формат IMEI корректен. Контрольная цифра Luhn пройдена." : "Контрольная цифра Luhn не совпадает. Проверьте введённый IMEI.");
        addResult("IMEI", value);
        addResult("TAC", tac);
        addResult("Серийная часть", value.substring(8,14));
        addResult("Контрольная цифра", value.substring(14));
        if (!valid) { addResult("Онлайн-определение", "Запрос не отправлен: сначала исправьте IMEI."); return; }
        if (key.isEmpty()) {
            addResult("Производитель и модель", "Введите личный API-ключ HiCellTek выше и повторите анализ. Ключ можно запросить через кнопку «Получить тестовый API-ключ».");
            addResult("Чёрный список", "Не проверен. TAC lookup не является проверкой блокировки или кражи устройства.");
            return;
        }
        addResult("Онлайн-определение", "Выполняется запрос TAC-базы…");
        checkButton.setEnabled(false); checkButton.setText("ПРОВЕРКА…");
        new TacLookupTask(key, tac).execute();
    }

    private class TacLookupTask extends AsyncTask<Void,Void,String> {
        private final String key, tac;
        TacLookupTask(String key, String tac) { this.key=key; this.tac=tac; }
        @Override protected String doInBackground(Void... ignored) {
            HttpURLConnection connection=null;
            try {
                URL url=new URL("https://imei.hicelltek.com/api/v1/tac/lookup");
                connection=(HttpURLConnection)url.openConnection();
                connection.setRequestMethod("POST"); connection.setConnectTimeout(15000); connection.setReadTimeout(15000); connection.setDoOutput(true);
                connection.setRequestProperty("X-Api-Key",key);
                connection.setRequestProperty("Content-Type","application/json; charset=utf-8");
                connection.setRequestProperty("Accept","application/json");
                byte[] body=new JSONObject().put("query",tac).put("lang","en").toString().getBytes(StandardCharsets.UTF_8);
                try(OutputStream out=connection.getOutputStream()){ out.write(body); }
                int code=connection.getResponseCode();
                InputStream stream=(code>=200 && code<300)?connection.getInputStream():connection.getErrorStream();
                StringBuilder response=new StringBuilder();
                if(stream!=null){ try(BufferedReader reader=new BufferedReader(new InputStreamReader(stream,StandardCharsets.UTF_8))){ String line; while((line=reader.readLine())!=null)response.append(line); } }
                if(code<200 || code>=300) return "HTTP "+code+": "+response.toString();
                JSONObject json=new JSONObject(response.toString());
                if(!json.optBoolean("found",false)) return "NOT_FOUND";
                JSONObject brand=json.optJSONObject("brand");
                String brandName=brand==null?"Не указано":brand.optString("name","Не указано");
                return "FOUND|"+brandName+"|"+json.optString("model","Не указано")+"|"+json.optString("model_info","")+"|"+json.optString("year","")+"|"+json.optString("chipset","");
            } catch(Exception e) { return "ERROR:"+e.getMessage(); }
            finally { if(connection!=null)connection.disconnect(); }
        }
        @Override protected void onPostExecute(String result) {
            results.removeAllViews();
            // Re-render the local analysis without sending the full IMEI again.
            String value=imeiInput.getText().toString().trim();
            if(value.matches("\\d{15}")) {
                addResult("Результат проверки", luhn(value)?"Формат IMEI корректен. Контрольная цифра Luhn пройдена.":"Контрольная цифра Luhn не совпадает.");
                addResult("IMEI",value); addResult("TAC",value.substring(0,8)); addResult("Серийная часть",value.substring(8,14)); addResult("Контрольная цифра",value.substring(14));
            }
            if(result.startsWith("FOUND|")) {
                String[] p=result.split("\\|",-1);
                addResult("Производитель",p[1]); addResult("Модель",p[2]);
                if(!p[3].isEmpty())addResult("Код модели",p[3]);
                if(!p[4].isEmpty())addResult("Год выпуска",p[4]);
                if(!p[5].isEmpty())addResult("Чипсет",p[5]);
                addResult("Источник данных","HiCellTek TAC Database. Результат зависит от покрытия и актуальности базы.");
            } else if("NOT_FOUND".equals(result)) {
                addResult("Производитель и модель","Этот TAC не найден в базе HiCellTek. Это не доказывает подделку устройства.");
            } else {
                addResult("Онлайн-проверка не выполнена",result.startsWith("ERROR:")?result.substring(6):result);
                addResult("Подсказка","Проверьте API-ключ, интернет-соединение и лимит запросов.");
            }
            addResult("Чёрный список","Не проверен. Для этого нужен отдельный легальный сервис GSMA/оператора; TAC lookup не сообщает статус блокировки.");
            addResult("Сетевые характеристики","Не запрашивались: доступность зависит от данных, возвращаемых поставщиком.");
            checkButton.setEnabled(true); checkButton.setText("АНАЛИЗИРОВАТЬ IMEI");
        }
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
