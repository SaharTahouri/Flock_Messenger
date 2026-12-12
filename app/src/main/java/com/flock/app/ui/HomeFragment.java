package com.flock.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.flock.app.R;
import com.flock.app.data.Chat;
import com.flock.app.data.Db;
import com.flock.app.util.Fa;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {
    private Db db;
    private ChatAdapter adapter;
    private String folder = "all";
    private String query = "";
    private TextView greeting, listTitle, listMeta;
    private TextView tabAll, tabPersonal, tabGroups, tabSpam;
    private View empty;
    private final Runnable observer = this::refresh;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        db = Db.get(requireContext());
        greeting = v.findViewById(R.id.greeting);
        listTitle = v.findViewById(R.id.listTitle);
        listMeta = v.findViewById(R.id.listMeta);
        empty = v.findViewById(R.id.emptyState);
        tabAll = v.findViewById(R.id.tabAll);
        tabPersonal = v.findViewById(R.id.tabPersonal);
        tabGroups = v.findViewById(R.id.tabGroups);
        tabSpam = v.findViewById(R.id.tabSpam);

        RecyclerView list = v.findViewById(R.id.chatList);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ChatAdapter(db, new ChatAdapter.Listener() {
            @Override
            public void onOpen(Chat chat) {
                Intent i = new Intent(requireContext(), ChatActivity.class);
                i.putExtra(ChatActivity.EXTRA_CHAT_ID, chat.id);
                startActivity(i);
            }

            @Override
            public void onMore(Chat chat) {
                ChatActions.show(requireContext(), chat, null);
            }
        });
        list.setAdapter(adapter);

        bindTab(tabAll, "all");
        bindTab(tabPersonal, Chat.F_PERSONAL);
        bindTab(tabGroups, Chat.F_GROUPS);
        bindTab(tabSpam, Chat.F_SPAM);

        EditText search = v.findViewById(R.id.searchChats);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                query = Fa.latin(s.toString()).trim().toLowerCase(Locale.ROOT);
                refresh();
            }
        });

        v.findViewById(R.id.btnSearchTop).setOnClickListener(x -> {
            search.requestFocus();
        });
        v.findViewById(R.id.btnProfileTop).setOnClickListener(x -> ((MainActivity) requireActivity()).select(MainActivity.TAB_PROFILE));
        v.findViewById(R.id.btnCompose).setOnClickListener(x -> ((MainActivity) requireActivity()).select(MainActivity.TAB_CONTACTS));
    }

    private void bindTab(TextView tab, String key) {
        tab.setOnClickListener(x -> {
            folder = key;
            refresh();
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        db.addObserver(observer);
        refresh();
    }

    @Override
    public void onStop() {
        db.removeObserver(observer);
        super.onStop();
    }

    private void refresh() {
        if (!isAdded()) return;
        String name = db.profile.name;
        greeting.setText(name.isEmpty() ? "سلام، روزت بخیر" : "سلام " + name + "، روزت بخیر");

        int nAll = 0, nPersonal = 0, nGroups = 0, nSpam = 0;
        List<Chat> shown = new ArrayList<>();
        for (Chat c : db.sortedChats()) {
            if (c.isSpamFolder()) nSpam++; else nAll++;
            if (Chat.F_PERSONAL.equals(c.folder)) nPersonal++;
            if (Chat.F_GROUPS.equals(c.folder)) nGroups++;

            boolean folderOk = folder.equals("all") ? !c.isSpamFolder() : folder.equals(c.folder);
            if (!folderOk) continue;
            if (!query.isEmpty()) {
                String hay = (db.displayTitle(c) + " " + c.preview()).toLowerCase(Locale.ROOT);
                if (!Fa.latin(hay).contains(query)) continue;
            }
            shown.add(c);
        }
        adapter.submit(shown);
        empty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);

        setTab(tabAll, "همه", nAll, folder.equals("all"));
        setTab(tabPersonal, "شخصی", nPersonal, folder.equals(Chat.F_PERSONAL));
        setTab(tabGroups, "گروه‌ها", nGroups, folder.equals(Chat.F_GROUPS));
        setTab(tabSpam, "هرزنامه", nSpam, folder.equals(Chat.F_SPAM));

        switch (folder) {
            case Chat.F_PERSONAL: listTitle.setText("شخصی"); break;
            case Chat.F_GROUPS: listTitle.setText("گروه‌ها"); break;
            case Chat.F_SPAM: listTitle.setText("هرزنامه"); break;
            default: listTitle.setText("همه گفتگوها");
        }
        listMeta.setText(folder.equals(Chat.F_SPAM) ? "بدون اعلان" : "آخرین پیام‌ها");
    }

    private void setTab(TextView tab, String label, int count, boolean selected) {
        tab.setText(count > 0 ? label + "  " + Fa.digits(count) : label);
        tab.setBackgroundResource(selected ? R.drawable.bg_tab_selected : R.drawable.bg_tab);
        tab.setTextColor(requireContext().getColor(selected ? R.color.flock_mint_ink : R.color.flock_ink2));
    }
}
