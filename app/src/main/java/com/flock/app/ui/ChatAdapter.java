package com.flock.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.flock.app.R;
import com.flock.app.data.Chat;
import com.flock.app.data.Db;
import com.flock.app.util.Avatars;
import com.flock.app.util.Fa;

import java.util.ArrayList;
import java.util.List;

/** Chat list rows. Each row is built from a Chat object when it scrolls into view. */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.VH> {
    public interface Listener {
        void onOpen(Chat chat);
        void onMore(Chat chat);
    }

    private final List<Chat> items = new ArrayList<>();
    private final Listener listener;
    private final Db db;

    public ChatAdapter(Db db, Listener listener) {
        this.db = db;
        this.listener = listener;
    }

    public void submit(List<Chat> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Chat chat = items.get(position);
        String title = db.displayTitle(chat);
        Avatars.bindChat(h.avatar, chat, title);
        h.name.setText(title);
        h.time.setText(chat.messages.isEmpty() ? "" : Fa.listTime(chat.lastTime()));
        h.preview.setText(Fa.digits(chat.preview().replace('\n', ' ')));
        h.adTag.setVisibility(chat.isSpamFolder() ? View.VISIBLE : View.GONE);
        if (chat.unread > 0) {
            h.badge.setVisibility(View.VISIBLE);
            h.badge.setText(Fa.digits(chat.unread));
        } else {
            h.badge.setVisibility(View.GONE);
        }
        h.itemView.setOnClickListener(v -> listener.onOpen(chat));
        h.more.setOnClickListener(v -> listener.onMore(chat));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView avatar, name, time, preview, adTag, badge;
        final View more;

        VH(View v) {
            super(v);
            avatar = v.findViewById(R.id.avatar);
            name = v.findViewById(R.id.name);
            time = v.findViewById(R.id.time);
            preview = v.findViewById(R.id.preview);
            adTag = v.findViewById(R.id.adTag);
            badge = v.findViewById(R.id.badge);
            more = v.findViewById(R.id.more);
        }
    }
}
