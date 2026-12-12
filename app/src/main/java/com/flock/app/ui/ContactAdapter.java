package com.flock.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.flock.app.R;
import com.flock.app.data.Contact;
import com.flock.app.util.Avatars;
import com.flock.app.util.Fa;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Contact rows. Used in 3 places:
 *  - contacts tab           (tap = open chat)
 *  - new group screen       (selectable = true, checkboxes)
 *  - group details screen   (members, no click)
 */
public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.VH> {
    public interface Listener {
        void onClick(Contact contact);
    }

    private final List<Contact> items = new ArrayList<>();
    private final Set<String> selected = new HashSet<>();
    private final boolean selectable;
    private final Listener listener;

    public ContactAdapter(boolean selectable, Listener listener) {
        this.selectable = selectable;
        this.listener = listener;
    }

    public void submit(List<Contact> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    public Set<String> getSelected() {
        return selected;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Contact c = items.get(position);
        Avatars.bindPerson(h.avatar, c.name, c.id);
        h.name.setText(c.name);
        h.phone.setText(Fa.phoneShow(c.phone));
        h.trailing.setVisibility(selectable || listener == null ? View.GONE : View.VISIBLE);
        h.check.setVisibility(selectable ? View.VISIBLE : View.GONE);
        h.check.setChecked(selected.contains(c.id));
        h.itemView.setOnClickListener(v -> {
            if (selectable) {
                if (!selected.remove(c.id)) selected.add(c.id);
                notifyItemChanged(h.getAdapterPosition());
            }
            if (listener != null) listener.onClick(c);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView avatar, name, phone;
        final View trailing;
        final CheckBox check;

        VH(View v) {
            super(v);
            avatar = v.findViewById(R.id.avatar);
            name = v.findViewById(R.id.name);
            phone = v.findViewById(R.id.phone);
            trailing = v.findViewById(R.id.trailing);
            check = v.findViewById(R.id.check);
        }
    }
}
