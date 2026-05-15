package com.example.postapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ContactListAdapter extends ArrayAdapter<Contact> {
    int resource;

    public ContactListAdapter(Context context, int resource, List<Contact> contacts) {
        super(context, resource, contacts);
        this.resource = resource;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View v = convertView;
        if (v == null) {
            LayoutInflater inflater = LayoutInflater.from(this.getContext());
            v = inflater.inflate(this.resource, parent, false);
        }
        Contact contact = getItem(position);
        if (contact != null) {
            TextView contactName = v.findViewById(R.id.contactName);
            TextView contactEmail = v.findViewById(R.id.contactEmail);
            contactName.setText(contact.getName());
            contactEmail.setText(contact.getEmail());
        }
        return v;
    }
}
