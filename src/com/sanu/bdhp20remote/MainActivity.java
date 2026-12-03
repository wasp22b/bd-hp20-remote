package com.sanu.bdhp20remote;

import android.app.Activity;
import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import java.util.ArrayList;

public class MainActivity extends Activity implements View.OnClickListener {
    private ConsumerIrManager ir;
    private boolean hasIr;
    private TextView display;
    private LinearLayout numbersBox;
    private boolean coverOpen = false;

    public static int[] pattern(String hex) {
        ArrayList<Integer> p = new ArrayList<>();
        p.add(3456); p.add(1728);
        for (int i = 0; i < hex.length(); i++) {
            int v = Character.digit(hex.charAt(i), 16);
            for (int bit = 3; bit >= 0; bit--) {
                p.add(432);
                p.add(((v >> bit) & 1) == 1 ? 1296 : 432);
            }
        }
        p.add(432); p.add(74736);
        int[] out = new int[p.size()];
        for (int i = 0; i < p.size(); i++) out[i] = p.get(i);
        return out;
    }

    private void send(String label, String hex) {
        if (display != null) display.setText(label);
        if (!hasIr || ir == null) {
            if (display != null) display.setText("NO IR");
            return;
        }
        try {
            ir.transmit(37000, pattern(hex));
        } catch (Exception e) {
            if (display != null) display.setText("ERR: " + e.getMessage());
        }
    }

    public void onClick(View v) {
        try {
        Object tag = v.getTag();
        if (tag == null) return;
        String s = tag.toString();
        if (s.startsWith("COVER|")) {
            coverOpen = !coverOpen;
            numbersBox.setVisibility(coverOpen ? View.VISIBLE : View.GONE);
            ((Button) v).setText(coverOpen ? "▲  Numbers — tap to close cover" : "▼  Flip cover open — numbers");
            return;
        }
        int i = s.indexOf('|');
        if (i < 0) return;
        send(s.substring(0, i), s.substring(i + 1));
        } catch (Exception e) {
            if (display != null) display.setText("ERR: " + e.getMessage());
        }
    }

    private Button makeBtn(String label, String hex, int color) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(color);
        btn.setTextSize(13);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        lp.setMargins(4, 4, 4, 4);
        btn.setLayoutParams(lp);
        btn.setTag(label + "|" + hex);
        btn.setOnClickListener(this);
        return btn;
    }

    private Button makeBtn(String label, String hex) {
        return makeBtn(label, hex, 0xFF2A2A2A);
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        return r;
    }

    private void addRow(LinearLayout parent, Button... btns) {
        LinearLayout r = row();
        for (Button b : btns) r.addView(b);
        parent.addView(r);
    }

    private TextView section(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(Color.WHITE);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(4, 12, 4, 4);
        return t;
    }

    private TextView note(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(Color.GRAY);
        t.setTextSize(12);
        t.setPadding(4, 4, 4, 4);
        return t;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ir = (ConsumerIrManager) getSystemService(Context.CONSUMER_IR_SERVICE);
        hasIr = ir != null && ir.hasIrEmitter();

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0A0A0A);
        root.setPadding(16, 16, 16, 16);
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("SHARP");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("AQUOS  BD PLAYER");
        sub.setTextColor(0xFF2E9BD6);
        sub.setTextSize(14);
        sub.setTypeface(null, Typeface.BOLD);
        root.addView(sub);

        TextView model = new TextView(this);
        model.setText("BD-HP20  •  BD FULL HIGH-DEFINITION PLAYBACK");
        model.setTextColor(0xFFC0C0C0);
        model.setTextSize(11);
        root.addView(model);

        display = new TextView(this);
        display.setText("STANDBY");
        display.setTextColor(0xFFFF4DA6);
        display.setTextSize(18);
        display.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        display.setBackgroundColor(Color.BLACK);
        display.setPadding(16, 16, 16, 16);
        root.addView(display);

        root.addView(note(hasIr ? "IR ready — point the top edge at the player" : "No IR blaster on this phone"));
        try {
            if (ir != null) {
                android.hardware.ConsumerIrManager.CarrierFrequencyRange[] r = ir.getCarrierFrequencies();
                StringBuilder sb = new StringBuilder("IR freq: ");
                for (int i = 0; i < r.length; i++) sb.append(r[i].getMinFrequency()).append("-").append(r[i].getMaxFrequency()).append(" ");
                root.addView(note(sb.toString()));
            }
        } catch (Exception e) {
            root.addView(note("IR freq check failed: " + e.getMessage()));
        }

        addRow(root,
            makeBtn("POWER", "555AF10C828F", 0xFFE60012),
            makeBtn("OPEN/CLOSE", "555AF10C4283"));

        root.addView(section("TV CONTROL — no TV codes in your file"));
        root.addView(note("TV POWER   TV INPUT   TV VOL+ / −   TV CH+ / −"));

        addRow(root,
            makeBtn("TOP MENU", "555AF10C1C88"),
            makeBtn("SETUP", "555AF10CA58A"),
            makeBtn("POP-UP MENU", "555AF10CD880"));

        addRow(root,
            makeBtn("DISPLAY", "555AF10CC28B"),
            makeBtn("FUNCTION", "555AF10C9884"));

        root.addView(section("Navigation"));
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.VERTICAL);
        nav.setGravity(Gravity.CENTER_HORIZONTAL);
        Button up = makeBtn("▲ UP", "555AF10C0481");
        up.setLayoutParams(new LinearLayout.LayoutParams(400, LinearLayout.LayoutParams.WRAP_CONTENT));
        nav.addView(up);
        LinearLayout mid = row();
        mid.addView(makeBtn("◀ LEFT", "555AF10C4485"));
        mid.addView(makeBtn("ENTER", "555AF10C388E", 0xFF2E7D32));
        mid.addView(makeBtn("RIGHT ▶", "555AF10CC48D"));
        nav.addView(mid);
        Button down = makeBtn("▼ DOWN", "555AF10C8489");
        down.setLayoutParams(new LinearLayout.LayoutParams(400, LinearLayout.LayoutParams.WRAP_CONTENT));
        nav.addView(down);
        root.addView(nav);

        addRow(root,
            makeBtn("EXIT", "555AF10CE58E"),
            makeBtn("RETURN", "555AF10CB886"));

        addRow(root,
            makeBtn("A", "555AF10C5585", 0xFFE60012),
            makeBtn("B", "555AF10CD58D", 0xFF2E7D32),
            makeBtn("C", "555AF10C3583", 0xFFB8860B),
            makeBtn("D", "555AF10CB58B", 0xFF2E9BD6));

        addRow(root,
            makeBtn("AUDIO", "555AF10C3C8A"),
            makeBtn("SUBTITLE", "555AF10CDC84"),
            makeBtn("ANGLE", "555AF10C9C80"));
        addRow(root,
            makeBtn("ZOOM+", "555AF10C1E8A"),
            makeBtn("ZOOM-", "555AF10CA788"));
        addRow(root,
            makeBtn("KEY LOCK", "555AF10C5989"),
            makeBtn("REPEAT", "555AF10CAC83"),
            makeBtn("REPEAT OFF", "555AF10C6784"));

        root.addView(section("Flip cover — playback"));
        addRow(root,
            makeBtn("REV", "555AF10CF48E"),
            makeBtn("PLAY", "555AF10C6487", 0xFF2E7D32),
            makeBtn("FWD", "555AF10C0C89"));
        addRow(root,
            makeBtn("SKIP BACK", "555AF10CB48A"),
            makeBtn("PAUSE", "555AF10C5484"),
            makeBtn("SKIP FWD", "555AF10C7486"));
        addRow(root,
            makeBtn("REPLAY", "555AF10C0D88"),
            makeBtn("STOP", "555AF10CE48F"),
            makeBtn("SKIP SEARCH", "555AF10C5181"));
        addRow(root,
            makeBtn("SLOW", "555AF10C3482"),
            makeBtn("LIGHT", "555AF10CAE81"));
        addRow(root,
            makeBtn("COMPONENT RESET", "555AF10CE78C"),
            makeBtn("HDMI", "555AF10C1387"));

        final Button coverBtn = new Button(this);
        coverBtn.setText("▼  Flip cover open — numbers");
        coverBtn.setTextColor(Color.WHITE);
        coverBtn.setBackgroundColor(0xFF333333);
        coverBtn.setTag("COVER|");
        coverBtn.setOnClickListener(this);
        root.addView(coverBtn);
        root.addView(note("On the original, the flip cover is the playback row. Flip it open to reveal the numbers."));

        numbersBox = new LinearLayout(this);
        numbersBox.setOrientation(LinearLayout.VERTICAL);
        numbersBox.setVisibility(View.GONE);
        addRow(numbersBox,
            makeBtn("1", "555AF10C808D"),
            makeBtn("2", "555AF10C4081"),
            makeBtn("3", "555AF10CC089"));
        addRow(numbersBox,
            makeBtn("4", "555AF10C2087"),
            makeBtn("5", "555AF10CA08F"),
            makeBtn("6", "555AF10C6083"));
        addRow(numbersBox,
            makeBtn("7", "555AF10CE08B"),
            makeBtn("8", "555AF10C1084"),
            makeBtn("9", "555AF10C908C"));
        addRow(numbersBox,
            makeBtn("0", "555AF10C5080"),
            makeBtn("ENTER", "555AF10C388E", 0xFF2E7D32),
            makeBtn("CLEAR", "555AF10CF882"));
        root.addView(numbersBox);

        root.addView(note("SHARP  •  BD-HP20  •  Codes verified in IR Blaster Remote"));
    }
}
