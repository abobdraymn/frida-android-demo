package com.example.fridademo;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

public class MainActivity extends Activity {

    public int getScore() {
        return 1;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        System.loadLibrary("gadget");

        TextView tv = new TextView(this);
        tv.setTextSize(24f);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(Color.WHITE);
        tv.setBackgroundColor(Color.parseColor("#0F172A"));
        tv.setPadding(48, 48, 48, 48);
        tv.setText(buildText());
        tv.setOnClickListener(v -> tv.setText(buildText()));

        setContentView(tv);
    }

    private String buildText() {
        return "Frida Gadget Demo\n\nscore = " + getScore()
                + "\n\n(tap to refresh)";
    }
}
