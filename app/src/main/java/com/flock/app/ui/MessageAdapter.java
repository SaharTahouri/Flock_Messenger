package com.flock.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.flock.app.R;
import com.flock.app.data.Chat;
import com.flock.app.data.Message;
import com.flock.app.util.Fa;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.VH> {
    private Chat chat;

    public MessageAdapter(Chat chat) {
        this.chat = chat;
    }

    @Override
    public int getItemViewType(int position) {
        return chat.messages.get(position).isMe() ? 1 : 0;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == 1 ? R.layout.item_message_out : R.layout.item_message_in;
        return new VH(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Message m = chat.messages.get(position);
        h.text.setText(Fa.digits(m.text));
        h.time.setText(Fa.clock(m.time));

        boolean newDay = position == 0 || !Fa.sameDay(chat.messages.get(position - 1).time, m.time);
        h.day.setVisibility(newDay ? View.VISIBLE : View.GONE);
        if (newDay) h.day.setText(Fa.dayMarker(m.time));

        boolean showSender = chat.isGroup() && !m.isMe() && m.sender != null && !m.sender.isEmpty();
        h.sender.setVisibility(showSender ? View.VISIBLE : View.GONE);
        if (showSender) h.sender.setText(m.sender);
    }

    @Override
    public int getItemCount() {
        return chat.messages.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView text, time, day, sender;

        VH(View v) {
            super(v);
            text = v.findViewById(R.id.text);
            time = v.findViewById(R.id.time);
            day = v.findViewById(R.id.dayMarker);
            sender = v.findViewById(R.id.sender);
        }
    }
}
