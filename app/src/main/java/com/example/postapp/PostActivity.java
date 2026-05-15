package com.example.postapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PostActivity extends AppCompatActivity {
    AppCompatButton postButton;
    EditText ideaTextBox;
    ListView postListView;
    PostListAdapter adapter;
    List<Post> displayList;
    Account currentUser;
    String currentEmail;
    Comparator<Post> currentPostComparator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_post);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        currentEmail = getIntent().getStringExtra("email");
        currentUser = AccountStorage.GetAccount(currentEmail);
        currentPostComparator = (a, b) -> Long.compare(b.getPostTime(), a.getPostTime());
        if (currentUser == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy tài khoản!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        initViews();
        initData();
        handleEvents();
    }

    private void initViews() {
        ideaTextBox = findViewById(R.id.ideaTextBox);
        postButton = findViewById(R.id.postButton);
        postListView = findViewById(R.id.postListView);
    }

    private void initData() {
        displayList = new ArrayList<>();
        adapter = new PostListAdapter(this, R.layout.post_item, displayList);
        postListView.setAdapter(adapter);
        refreshPostList();
        registerForContextMenu(postListView);
    }

    private void handleEvents() {
        postButton.setOnClickListener(v -> {
            String content = ideaTextBox.getText().toString().trim();
            if (content.isEmpty()) {
                Toast.makeText(this, "Bạn chưa nhập nội dung!", Toast.LENGTH_SHORT).show();
                return;
            }
            long currentTime = System.currentTimeMillis();
            Post newPost = new Post(
                    currentUser.getId(),
                    currentUser.getName(),
                    currentTime,
                    content
            );
            PostStorage.addPost(newPost);
            ideaTextBox.setText("");
            refreshPostList();
            Toast.makeText(this, "Đăng bài thành công!", Toast.LENGTH_SHORT).show();
        });
        postListView.setOnItemClickListener((parent, view, position, id) -> {
            Post clickedPost = displayList.get(position);
            int authorId = clickedPost.getAuthorId();
            Account authorAccount = AccountStorage.accountMap.get(authorId);
            if (authorAccount != null) {
                Intent intent = new Intent(PostActivity.this, ProfileActivity.class);
                intent.putExtra("email", authorAccount.getEmail());
                startActivity(intent);
            } else {
                Toast.makeText(this, "Lỗi: Không tìm thấy thông tin tác giả!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void refreshPostList() {
        displayList.clear();
        List<Post> visiblePosts = PostStorage.getVisiblePosts(currentUser.getId());
        displayList.addAll(visiblePosts);
        Collections.sort(displayList, currentPostComparator);
        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onCreateOptionsMenu(@NonNull Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_profile) {
            Intent intent = new Intent(PostActivity.this, ProfileActivity.class);
            intent.putExtra("email", currentUser.getEmail());
            startActivity(intent);
        } else if (id == R.id.menu_contacts) {
            Intent intent = new Intent(PostActivity.this, ContactActivity.class);
            startActivity(intent);
        } else if (id == R.id.menu_friend_suggestions) {
            Intent intent = new Intent(PostActivity.this, FriendSuggestionActivity.class);
            startActivity(intent);
        } else if (id == R.id.menu_sort_date) {
            currentPostComparator = (Post a, Post b) -> Long.compare(b.getPostTime(), a.getPostTime());
            refreshPostList();
        }
        else if (id == R.id.menu_sort_author) {
            currentPostComparator = Comparator.comparing(Post::getAuthorName);
            refreshPostList();
        }
        else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.context, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info == null) {
            return super.onContextItemSelected(item);
        }
        int position = info.position;
        Post selectedPost = displayList.get(position);
        if (selectedPost == null) {
            return super.onContextItemSelected(item);
        }
        Account authorAccount = AccountStorage.accountMap.get(selectedPost.getAuthorId());
        int id = item.getItemId();
        if (id == R.id.menu_detail) {
            Intent intent = new Intent(PostActivity.this, ProfileActivity.class);
            intent.putExtra("email", authorAccount.getEmail());
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_hide) {
            PostStorage.hidePost(authorAccount.getId(), selectedPost.getId());
            refreshPostList();
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
