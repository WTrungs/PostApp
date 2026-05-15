package com.example.postapp;

public class Post {
    private final int id;
    private int authorId;
    private String authorName;
    private long postTime;
    private String content;

    public Post(int authorId, String authorName, long postTime, String content) {
        this.id = PostStorage.generateMEXId();
        this.authorId = authorId;
        this.authorName = authorName;
        this.postTime = postTime;
        this.content = content;
    }

    public Post(int id, int authorId, String authorName, long postTime, String content) {
        this.id = id;
        this.authorId = authorId;
        this.authorName = authorName;
        this.postTime = postTime;
        this.content = content;
    }

    public int getId() { return id; }
    public int getAuthorId() { return authorId; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public long getPostTime() { return postTime; }
    public void setPostTime(long postTime) { this.postTime = postTime; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}