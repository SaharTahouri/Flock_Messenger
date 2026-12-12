package com.flock.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.core.content.res.ResourcesCompat;

import com.flock.app.R;
import com.flock.app.util.Fa;

/** Grouped bar chart: two bars (sent / received) for every label. Time runs right to left (RTL). */
public class BarChartView extends View {
    private String[] labels = new String[0];
    private int[] sent = new int[0];
    private int[] recv = new int[0];

    private final Paint sentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint recvPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valueText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public BarChartView(Context c) {
        super(c);
        init();
    }

    public BarChartView(Context c, AttributeSet a) {
        super(c, a);
        init();
    }

    private float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private void init() {
        sentPaint.setColor(getContext().getColor(R.color.flock_mint_strong));
        recvPaint.setColor(getContext().getColor(R.color.flock_chart_recv));
        gridPaint.setColor(getContext().getColor(R.color.flock_line));
        gridPaint.setStrokeWidth(dp(1));
        Typeface tf = null;
        try {
            tf = ResourcesCompat.getFont(getContext(), R.font.vazir);
        } catch (Exception ignored) {
        }
        for (Paint p : new Paint[]{axisText, valueText, emptyText}) {
            if (tf != null) p.setTypeface(tf);
        }
        axisText.setColor(getContext().getColor(R.color.flock_muted));
        axisText.setTextSize(sp(10));
        axisText.setTextAlign(Paint.Align.CENTER);
        valueText.setColor(getContext().getColor(R.color.flock_ink2));
        valueText.setTextSize(sp(9));
        valueText.setTextAlign(Paint.Align.CENTER);
        emptyText.setColor(getContext().getColor(R.color.flock_muted));
        emptyText.setTextSize(sp(13));
        emptyText.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(String[] labels, int[] sent, int[] recv) {
        this.labels = labels;
        this.sent = sent;
        this.recv = recv;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int h = View.resolveSize((int) dp(230), heightSpec);
        setMeasuredDimension(View.getDefaultSize(getSuggestedMinimumWidth(), widthSpec), h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int n = labels.length;
        int max = 0;
        for (int i = 0; i < n; i++) max = Math.max(max, Math.max(sent[i], recv[i]));
        float w = getWidth(), h = getHeight();
        if (n == 0 || max == 0) {
            canvas.drawText("در این بازه پیامی نیست", w / 2, h / 2, emptyText);
            return;
        }

        // y axis: 4 steps, labels on the right (start side in RTL)
        int step = Math.max(1, (int) Math.ceil(max / 4.0));
        int top = step * 4;
        float padRight = dp(30), padLeft = dp(4), padTop = dp(18), padBottom = dp(26);
        float plotL = padLeft, plotR = w - padRight, plotT = padTop, plotB = h - padBottom;
        float plotH = plotB - plotT;

        axisText.setTextAlign(Paint.Align.RIGHT);
        for (int i = 0; i <= 4; i++) {
            float y = plotB - plotH * i / 4f;
            canvas.drawLine(plotL, y, plotR, y, gridPaint);
            canvas.drawText(Fa.digits(i * step), w - dp(2), y + dp(4), axisText);
        }
        axisText.setTextAlign(Paint.Align.CENTER);

        float gw = (plotR - plotL) / n;
        float barW = Math.min(dp(14), gw * 0.34f);
        float gap = dp(2);
        boolean showValues = n <= 10;

        canvas.save();
        canvas.clipRect(0, 0, w, plotB);
        for (int i = 0; i < n; i++) {
            int pos = n - 1 - i; // oldest on the right
            float cx = plotL + (pos + 0.5f) * gw;
            float sentX = cx + gap / 2f;       // right of centre
            float recvX = cx - gap / 2f - barW; // left of centre
            drawBar(canvas, sentX, barW, sent[i], top, plotB, plotH, sentPaint, showValues);
            drawBar(canvas, recvX, barW, recv[i], top, plotB, plotH, recvPaint, showValues);
        }
        canvas.restore();

        for (int i = 0; i < n; i++) {
            int pos = n - 1 - i;
            float cx = plotL + (pos + 0.5f) * gw;
            canvas.drawText(Fa.digits(labels[i]), cx, h - dp(8), axisText);
        }
    }

    private void drawBar(Canvas c, float x, float bw, int value, int top, float base, float plotH,
                         Paint paint, boolean showValue) {
        if (value <= 0) return;
        float bh = plotH * value / (float) top;
        rect.set(x, base - bh, x + bw, base + dp(6)); // bottom corners hidden by the clip
        c.drawRoundRect(rect, dp(5), dp(5), paint);
        if (showValue) c.drawText(Fa.digits(value), x + bw / 2f, base - bh - dp(4), valueText);
    }
}
