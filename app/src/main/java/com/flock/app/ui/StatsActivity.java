package com.flock.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.flock.app.R;
import com.flock.app.data.Db;
import com.flock.app.util.Avatars;
import com.flock.app.util.Fa;
import com.flock.app.util.StatsCalculator;

public class StatsActivity extends BaseActivity {
    private static final int TOP_ROWS = 8;

    private Db db;
    private int period = 7; // 7, 30 or 90 days
    private TextView tab7, tab30, tab90, sumSent, sumRecv, sumChats, chartSubtitle, rowsEmpty;
    private BarChartView chart;
    private LinearLayout rowsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        db = Db.get(this);

        tab7 = findViewById(R.id.tab7);
        tab30 = findViewById(R.id.tab30);
        tab90 = findViewById(R.id.tab90);
        sumSent = findViewById(R.id.sumSent);
        sumRecv = findViewById(R.id.sumRecv);
        sumChats = findViewById(R.id.sumChats);
        chartSubtitle = findViewById(R.id.chartSubtitle);
        rowsEmpty = findViewById(R.id.rowsEmpty);
        chart = findViewById(R.id.barChart);
        rowsContainer = findViewById(R.id.rowsContainer);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        tab7.setOnClickListener(v -> setPeriod(7));
        tab30.setOnClickListener(v -> setPeriod(30));
        tab90.setOnClickListener(v -> setPeriod(90));
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        render(); // numbers may have changed while another screen was open
    }

    private void setPeriod(int days) {
        period = days;
        render();
    }

    private void styleTab(TextView t, boolean on) {
        t.setBackgroundResource(on ? R.drawable.bg_tab_selected : R.drawable.bg_tab);
        t.setTextColor(getColor(on ? R.color.flock_mint_ink : R.color.flock_ink2));
    }

    private void render() {
        styleTab(tab7, period == 7);
        styleTab(tab30, period == 30);
        styleTab(tab90, period == 90);

        int bucketDays = period == 7 ? 1 : (period == 30 ? 3 : 10);
        StatsCalculator.Result r = StatsCalculator.compute(db, period, bucketDays);

        sumSent.setText(Fa.digits(r.totalSent));
        sumRecv.setText(Fa.digits(r.totalRecv));
        sumChats.setText(Fa.digits(r.activeChats));
        chartSubtitle.setText(bucketDays == 1
                ? "تعداد پیام در هر روز"
                : "تعداد پیام در هر " + Fa.digits(bucketDays) + " روز (تاریخ، ابتدای هر بازه)");
        chart.setData(r.labels, r.sent, r.recv);

        rowsContainer.removeAllViews();
        int max = r.rows.isEmpty() ? 1 : r.rows.get(0).total();
        LayoutInflater inflater = LayoutInflater.from(this);
        int shown = Math.min(TOP_ROWS, r.rows.size());
        for (int i = 0; i < shown; i++) {
            final StatsCalculator.Row row = r.rows.get(i);
            View v = inflater.inflate(R.layout.item_stat_row, rowsContainer, false);
            Avatars.bindChat((TextView) v.findViewById(R.id.avatar), row.chat, row.name);
            ((TextView) v.findViewById(R.id.name)).setText(row.name);
            ((TextView) v.findViewById(R.id.counts)).setText(
                    "ارسال " + Fa.digits(row.sent) + " · دریافت " + Fa.digits(row.recv));
            ((StatBarView) v.findViewById(R.id.bar)).setValues(row.sent, row.recv, max);
            v.setOnClickListener(x -> {
                Intent i2 = new Intent(this, ChatActivity.class);
                i2.putExtra(ChatActivity.EXTRA_CHAT_ID, row.chat.id);
                startActivity(i2);
            });
            rowsContainer.addView(v);
        }
        rowsEmpty.setVisibility(shown == 0 ? View.VISIBLE : View.GONE);
    }
}
