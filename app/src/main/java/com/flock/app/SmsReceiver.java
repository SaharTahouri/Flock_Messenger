package com.flock.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Telephony;
import android.telephony.SmsMessage;

import com.flock.app.util.IncomingHandler;

import java.util.LinkedHashMap;
import java.util.Map;

public class SmsReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) return;
        SmsMessage[] parts = Telephony.Sms.Intents.getMessagesFromIntent(intent);
        if (parts == null) return;
        // long messages arrive in several parts: join them per sender
        Map<String, StringBuilder> bySender = new LinkedHashMap<>();
        for (SmsMessage part : parts) {
            if (part == null || part.getOriginatingAddress() == null) continue;
            StringBuilder sb = bySender.get(part.getOriginatingAddress());
            if (sb == null) {
                sb = new StringBuilder();
                bySender.put(part.getOriginatingAddress(), sb);
            }
            sb.append(part.getMessageBody());
        }
        for (Map.Entry<String, StringBuilder> e : bySender.entrySet()) {
            try {
                IncomingHandler.handle(context, e.getKey(), e.getValue().toString());
            } catch (Throwable t) {
                android.util.Log.e("FlockSms", "failed to handle incoming SMS", t);
            }
        }
    }
}
