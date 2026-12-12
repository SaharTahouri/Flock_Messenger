package com.flock.app.ui;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.flock.app.R;
import com.flock.app.data.Chat;
import com.flock.app.data.Contact;
import com.flock.app.data.Db;
import com.flock.app.util.ContactsImporter;
import com.flock.app.util.Fa;
import com.flock.app.util.Perms;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ContactsFragment extends Fragment {
    private Db db;
    private ContactAdapter adapter;
    private View permCard, emptyView;
    private TextView count;
    private String query = "";
    private boolean askedOnce = false;
    private final Runnable observer = this::refresh;

    private final ActivityResultLauncher<String> contactsPerm =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) ContactsImporter.importDevice(requireContext(), n -> refresh());
                refresh();
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_contacts, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        db = Db.get(requireContext());
        permCard = v.findViewById(R.id.permCard);
        emptyView = v.findViewById(R.id.contactsEmpty);
        count = v.findViewById(R.id.contactCount);

        RecyclerView list = v.findViewById(R.id.contactList);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ContactAdapter(false, contact -> {
            Chat chat = db.chatForContact(contact);
            Intent i = new Intent(requireContext(), ChatActivity.class);
            i.putExtra(ChatActivity.EXTRA_CHAT_ID, chat.id);
            startActivity(i);
        });
        list.setAdapter(adapter);

        ((EditText) v.findViewById(R.id.searchContacts)).addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                query = Fa.latin(s.toString()).trim().toLowerCase(Locale.ROOT);
                refresh();
            }
        });

        v.findViewById(R.id.btnAddContact).setOnClickListener(x -> startActivity(new Intent(requireContext(), AddContactActivity.class)));
        v.findViewById(R.id.btnNewGroup).setOnClickListener(x -> startActivity(new Intent(requireContext(), NewGroupActivity.class)));
        v.findViewById(R.id.btnGrant).setOnClickListener(x -> {
            if (askedOnce && !shouldShowRequestPermissionRationale(Manifest.permission.READ_CONTACTS)) {
                // "don't ask again": only the system settings can grant it now
                Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + requireContext().getPackageName()));
                startActivity(i);
            } else {
                askedOnce = true;
                contactsPerm.launch(Manifest.permission.READ_CONTACTS);
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        db.addObserver(observer);
        if (Perms.hasContacts(requireContext())) ContactsImporter.importDevice(requireContext(), null);
        refresh();
    }

    @Override
    public void onStop() {
        db.removeObserver(observer);
        super.onStop();
    }

    private void refresh() {
        if (!isAdded()) return;
        permCard.setVisibility(Perms.hasContacts(requireContext()) ? View.GONE : View.VISIBLE);
        List<Contact> shown = new ArrayList<>();
        for (Contact c : db.sortedContacts()) {
            if (!query.isEmpty()) {
                String digits = query.replaceAll("[^0-9]", "");
                if (digits.startsWith("0")) digits = digits.substring(1);
                boolean nameMatch = c.name.toLowerCase(Locale.ROOT).contains(query);
                boolean phoneMatch = !digits.isEmpty()
                        && Fa.latin(c.phone).replaceAll("[^0-9]", "").contains(digits);
                if (!nameMatch && !phoneMatch) continue;
            }
            shown.add(c);
        }
        adapter.submit(shown);
        count.setText(Fa.digits(shown.size()) + " مخاطب");
        emptyView.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
