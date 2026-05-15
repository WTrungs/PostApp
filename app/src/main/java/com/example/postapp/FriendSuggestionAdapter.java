package com.example.postapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FriendSuggestionAdapter extends ArrayAdapter<FriendSuggestion> {
    public interface OnAddFriendClickListener {
        void onAddFriend(Account account);
    }

    int resource;
    OnAddFriendClickListener listener;

    public FriendSuggestionAdapter(
            Context context,
            int resource,
            List<FriendSuggestion> suggestions,
            OnAddFriendClickListener listener
    ) {
        super(context, resource, suggestions);
        this.resource = resource;
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View v = convertView;
        if (v == null) {
            LayoutInflater inflater = LayoutInflater.from(this.getContext());
            v = inflater.inflate(this.resource, parent, false);
        }
        FriendSuggestion suggestion = getItem(position);
        if (suggestion != null) {
            Account account = suggestion.getAccount();
            TextView suggestionName = v.findViewById(R.id.suggestionName);
            TextView suggestionEmail = v.findViewById(R.id.suggestionEmail);
            TextView suggestionReason = v.findViewById(R.id.suggestionReason);
            AppCompatButton addFriendButton = v.findViewById(R.id.addFriendButton);
            suggestionName.setText(account.getName());
            suggestionEmail.setText(account.getEmail());
            if (suggestion.isFromContact()) {
                suggestionReason.setText("From your contacts");
            } else {
                suggestionReason.setText("Other account");
            }
            addFriendButton.setOnClickListener(view -> {
                if (listener != null) {
                    listener.onAddFriend(account);
                }
            });
        }
        return v;
    }
}
