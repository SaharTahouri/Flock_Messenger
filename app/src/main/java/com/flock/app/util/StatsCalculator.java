package com.flock.app.util;

import com.flock.app.data.Chat;
import com.flock.app.data.Db;
import com.flock.app.data.Message;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/** Counts sent / received messages per time bucket and per conversation. */
public class StatsCalculator {

    public static class Row {
        public Chat chat;
        public String name;
        public int sent, recv;

        public int total() {
            return sent + recv;
        }
    }

    public static class Result {
        public String[] labels;
        public int[] sent;
        public int[] recv;
        public int totalSent, totalRecv, activeChats;
        public final List<Row> rows = new ArrayList<>();
    }

    private static final double DAY_MS = 24d * 60 * 60 * 1000;

    private static long startOfDay(long ms) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(ms);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private static String persian(long ms, String pattern) {
        try {
            android.icu.text.SimpleDateFormat f = new android.icu.text.SimpleDateFormat(
                    pattern, new android.icu.util.ULocale("fa_IR@calendar=persian"));
            return f.format(new Date(ms));
        } catch (Throwable t) {
            return "";
        }
    }

    /**
     * @param days       length of the window ending today (7, 30, 90)
     * @param bucketDays how many days one bar group covers (1, 3, 10)
     */
    public static Result compute(Db db, int days, int bucketDays) {
        int buckets = (int) Math.ceil(days / (double) bucketDays);
        Result r = new Result();
        r.sent = new int[buckets];
        r.recv = new int[buckets];
        r.labels = new String[buckets];

        Calendar cal = Calendar.getInstance();
        long today = startOfDay(cal.getTimeInMillis());
        cal.setTimeInMillis(today);
        cal.add(Calendar.DAY_OF_YEAR, -(days - 1));
        final long start = cal.getTimeInMillis();

        for (int i = 0; i < buckets; i++) {
            Calendar b = Calendar.getInstance();
            b.setTimeInMillis(start);
            b.add(Calendar.DAY_OF_YEAR, i * bucketDays);
            long t = b.getTimeInMillis();
            r.labels[i] = bucketDays == 1 ? persian(t, "EEEEE") : persian(t, "M/d");
        }

        for (Chat chat : db.chats) {
            if (chat.isSpamFolder()) continue;
            Row row = new Row();
            row.chat = chat;
            row.name = db.displayTitle(chat);
            for (Message m : chat.messages) {
                // the "group created" notice written by the app itself is not a real message
                if (chat.isGroup() && !m.isMe() && "فلوک".equals(m.sender)) continue;
                if (m.time < start) continue;
                int day = (int) Math.round((startOfDay(m.time) - start) / DAY_MS);
                int idx = Math.min(day / bucketDays, buckets - 1);
                if (idx < 0) continue;
                if (m.isMe()) {
                    r.sent[idx]++;
                    row.sent++;
                    r.totalSent++;
                } else {
                    r.recv[idx]++;
                    row.recv++;
                    r.totalRecv++;
                }
            }
            if (row.total() > 0) {
                r.rows.add(row);
                r.activeChats++;
            }
        }

        Collections.sort(r.rows, new Comparator<Row>() {
            @Override
            public int compare(Row a, Row b) {
                return Integer.compare(b.total(), a.total());
            }
        });
        return r;
    }
}
