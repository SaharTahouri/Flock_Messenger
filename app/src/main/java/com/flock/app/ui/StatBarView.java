package com.flock.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import com.flock.app.R;

/** Thin horizontal bar split into "sent" (right) and "received" (left), scaled against the busiest chat. */
public class StatBarView extends View {
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint recvPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final RectF rect = new RectF();
    private int sent, recv, max = 1;

    public StatBarView(Context c) {
        super(c);
        init();
    }

    public StatBarView(Context c, AttributeSet a) {
        super(c, a);
        init();
    }

    private void init() {
        track.setColor(getContext().getColor(R.color.flock_line));
        sentPaint.setColor(getContext().getColor(R.color.flock_mint_strong));
        recvPaint.setColor(getContext().getColor(R.color.flock_chart_recv));
    }

    public void setValues(int sent, int recv, int max) {
        this.sent = sent;
        this.recv = recv;
        this.max = Math.max(1, max);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight(), r = h / 2f;
        rect.set(0, 0, w, h);
        canvas.drawRoundRect(rect, r, r, track);

        int total = sent + recv;
        if (total <= 0) return;
        float barW = Math.max(h, w * total / (float) max);
        float sentW = barW * sent / total;

        clip.reset();
        rect.set(w - barW, 0, w, h);
        clip.addRoundRect(rect, r, r, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clip);
        canvas.drawRect(w - sentW, 0, w, h, sentPaint);       // sent: right
        canvas.drawRect(w - barW, 0, w - sentW, h, recvPaint); // received: left of it
        canvas.restore();
    }
}
