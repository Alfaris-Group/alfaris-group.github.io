package com.alfarislabs.voiceclock;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import java.util.Calendar;

/** Simple analog dial drawn in the app colours. */
class ClockFace extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    ClockFace(Context c) { super(c); }

    private void hand(Canvas g, float cx, float cy, double turn, float len, float width, int color) {
        double a = turn * 2 * Math.PI;
        p.setColor(color);
        p.setStrokeWidth(width);
        g.drawLine(cx, cy, cx + (float) Math.sin(a) * len, cy - (float) Math.cos(a) * len, p);
    }

    @Override
    protected void onDraw(Canvas g) {
        float cx = getWidth() / 2f, cy = getHeight() / 2f, r = Math.min(cx, cy) * 0.94f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF0B3F30);
        g.drawCircle(cx, cy, r, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(r * 0.05f);
        p.setColor(MainActivity.GOLD);
        g.drawCircle(cx, cy, r, p);
        p.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            float in = i % 3 == 0 ? 0.76f : 0.83f;
            p.setStrokeWidth(r * (i % 3 == 0 ? 0.035f : 0.018f));
            p.setColor(i % 3 == 0 ? MainActivity.INK : MainActivity.MUTE);
            g.drawLine(cx + (float) Math.sin(a) * r * in, cy - (float) Math.cos(a) * r * in,
                    cx + (float) Math.sin(a) * r * 0.89f, cy - (float) Math.cos(a) * r * 0.89f, p);
        }
        Calendar n = Calendar.getInstance();
        int h = n.get(Calendar.HOUR), m = n.get(Calendar.MINUTE), s = n.get(Calendar.SECOND);
        hand(g, cx, cy, (h + m / 60.0) / 12, r * 0.48f, r * 0.07f, MainActivity.INK);
        hand(g, cx, cy, (m + s / 60.0) / 60, r * 0.70f, r * 0.045f, MainActivity.INK);
        hand(g, cx, cy, s / 60.0, r * 0.76f, r * 0.018f, MainActivity.GOLD);
        p.setStyle(Paint.Style.FILL);
        p.setColor(MainActivity.GOLD);
        g.drawCircle(cx, cy, r * 0.06f, p);
    }
}
