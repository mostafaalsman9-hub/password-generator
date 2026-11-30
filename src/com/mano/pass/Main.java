package com.mano.pass;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.security.SecureRandom;
import java.util.Locale;

public class Main extends Activity {
    static final int BG = Color.parseColor("#060E1A"), CARD = Color.parseColor("#0F1F36"), EM = Color.parseColor("#34D399"), TXT = Color.parseColor("#E8F6F0"), SUB = Color.parseColor("#7FA3A0");
    static final String LOW = "abcdefghijkmnopqrstuvwxyz", UP = "ABCDEFGHJKLMNPQRSTUVWXYZ", DIG = "23456789", SYM = "!@#$%^&*-_=+?";
    static final String[] WORDS = {"نجم","بحر","جبل","نخل","شمس","قمر","ورد","ريح","صقر","نهر","سحاب","ليل","فجر","غيم","رمل","تين","زيت","عسل","لؤلؤ","مطر","ظل","برق","رعد","وادي","سهل","غابة","جزيرة","شاطئ","صخر","ماس","ذهب","فضة","حديد","نار","ثلج","عشب","زهرة","طير","فهد","نمر","أسد","غزال","حصان","جمل","نحل","فراشة","سمك","قلم","كتاب","سيف","درع","مفتاح","باب","نافذة","سراج","شراع","قارب","طريق","جسر","برج","قلعة"};
    SecureRandom rnd = new SecureRandom(); int len = 16; boolean lo = true, up = true, di = true, sy = true, words = false; TextView pw, strength, lenT; ClipboardManager cb; LinearLayout opts;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); cb = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🔐 مولّد كلمات المرور", 26, EM, true)); c.addView(tv("كلمات قوية عشوائية، تتولد على جهازك فقط ولا تُحفظ", 14, SUB, false));
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(16), dp(20), dp(16), dp(16)); box.setBackground(bg(CARD, 22));
        pw = tv("", 22, TXT, true); pw.setTypeface(Typeface.MONOSPACE, Typeface.BOLD); pw.setGravity(Gravity.CENTER); pw.setTextIsSelectable(true); pw.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); box.addView(pw);
        strength = tv("", 14, EM, true); strength.setGravity(Gravity.CENTER); box.addView(strength, lp(10)); c.addView(box, lp(14));
        LinearLayout br = new LinearLayout(this); br.setWeightSum(2);
        TextView gen = tv("🎲 ولّد جديدة", 16, Color.BLACK, true), cp = tv("📋 انسخ", 16, TXT, true); gen.setGravity(Gravity.CENTER); cp.setGravity(Gravity.CENTER);
        for (TextView t : new TextView[]{gen, cp}) { t.setPadding(dp(8), dp(14), dp(8), dp(14)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(4), 0, dp(4), 0); br.addView(t, p); }
        gen.setBackground(bg(EM, 16)); cp.setBackground(bg(CARD, 16)); gen.setOnClickListener(v -> make()); cp.setOnClickListener(v -> { cb.setPrimaryClip(ClipData.newPlainText("p", pw.getText())); Toast.makeText(this, "تم النسخ ✅ (امسحها من الحافظة بعد الاستخدام)", Toast.LENGTH_LONG).show(); }); c.addView(br, lp(12));
        lenT = tv("", 15, TXT, true); c.addView(lenT, lp(18)); SeekBar sb = new SeekBar(this); sb.setMax(44); sb.setProgress(len - 4); c.addView(sb);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { public void onProgressChanged(SeekBar s, int p, boolean u) { len = p + 4; if (u) make(); else lenT.setText(lt()); } public void onStartTrackingTouch(SeekBar s) {} public void onStopTrackingTouch(SeekBar s) {} });
        opts = new LinearLayout(this); opts.setOrientation(LinearLayout.VERTICAL); c.addView(opts, lp(10)); drawOpts();
        c.addView(tv("عبارة المرور (٤ كلمات عربية) أسهل في الحفظ. الطول يقوى كلمة المرور أكتر من الرموز. استخدم كلمة مختلفة لكل حساب.", 12, SUB, false), lp(14));
        setContentView(sv); make();
    }
    String lt() { return words ? "عدد الكلمات: " + Math.max(3, Math.min(8, len / 4)) : "الطول: " + len; }

    void drawOpts() {
        opts.removeAllViews(); String[] n = {"abc أحرف صغيرة", "ABC أحرف كبيرة", "123 أرقام", "#$% رموز", "🗣️ عبارة مرور (كلمات)"}; boolean[] v = {lo, up, di, sy, words};
        for (int i = 0; i < 5; i++) { final int k = i; TextView t = tv((v[i] ? "✅  " : "⬜  ") + n[i], 15, v[i] ? TXT : SUB, false); t.setPadding(dp(14), dp(12), dp(14), dp(12)); t.setBackground(bg(CARD, 12));
            t.setOnClickListener(x -> { if (k == 0) lo = !lo; else if (k == 1) up = !up; else if (k == 2) di = !di; else if (k == 3) sy = !sy; else words = !words; if (!words && !lo && !up && !di && !sy) lo = true; drawOpts(); make(); }); opts.addView(t, lp(6)); }
    }

    void make() {
        lenT.setText(lt()); double bits;
        if (words) { int n = Math.max(3, Math.min(8, len / 4)); StringBuilder s = new StringBuilder(); for (int i = 0; i < n; i++) { if (i > 0) s.append('-'); s.append(WORDS[rnd.nextInt(WORDS.length)]); } if (di) s.append('-').append(10 + rnd.nextInt(90)); pw.setText(s); bits = n * (Math.log(WORDS.length) / Math.log(2)) + (di ? 6.5 : 0); }
        else { StringBuilder pool = new StringBuilder(); if (lo) pool.append(LOW); if (up) pool.append(UP); if (di) pool.append(DIG); if (sy) pool.append(SYM); String P = pool.toString(); char[] out = new char[len];
            for (int i = 0; i < len; i++) out[i] = P.charAt(rnd.nextInt(P.length()));
            String[] sets = {lo ? LOW : "", up ? UP : "", di ? DIG : "", sy ? SYM : ""}; int pos = 0; for (String s : sets) if (!s.isEmpty() && pos < len) out[pos++] = s.charAt(rnd.nextInt(s.length()));
            for (int i = len - 1; i > 0; i--) { int j = rnd.nextInt(i + 1); char t = out[i]; out[i] = out[j]; out[j] = t; }
            pw.setText(new String(out)); bits = len * (Math.log(P.length()) / Math.log(2)); }
        String lv = bits < 40 ? "ضعيفة 🔴" : bits < 60 ? "متوسطة 🟡" : bits < 80 ? "قوية 🟢" : "قوية جداً 💪"; strength.setText(lv + "  •  ≈ " + (int) bits + " بت عشوائية");
        strength.setTextColor(bits < 40 ? Color.parseColor("#F87171") : bits < 60 ? Color.parseColor("#FBBF24") : EM);
    }
}
