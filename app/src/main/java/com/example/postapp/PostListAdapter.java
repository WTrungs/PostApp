package com.example.postapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.postapp.Post;
import com.example.postapp.R;

import org.jetbrains.annotations.Nullable;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PostListAdapter extends ArrayAdapter<Post> {
    int resource;

    public PostListAdapter(Context context, int resource, List<Post> posts) {
        super(context, resource, posts);
        this.resource = resource;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View v = convertView;
        if (v == null) {
            LayoutInflater vi;
            vi = LayoutInflater.from(this.getContext());
            v = vi.inflate(this.resource, null);
        }
        Post p = getItem(position);
        if (p != null) {
            TextView postAuthorView = (TextView) v.findViewById(R.id.postAuthor);
            TextView postTimeView = (TextView) v.findViewById(R.id.postTime);
            TextView postContentView = (TextView) v.findViewById(R.id.postContent);
            fillText(postAuthorView, p.getAuthorName());
            fillText(postContentView, p.getContent());
            String formattedTime = formatTimestamp(p.getPostTime());
            postTimeView.setText(formattedTime);
        }
        return v;
    }

    void fillText(TextView v, String str) {
        if (v != null) {
            v.setText(str);
        }
    }

    private String formatTimestamp(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
}