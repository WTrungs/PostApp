package com.example.postapp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PostStorage {
    public static HashMap<Integer, Post> postMap = new HashMap<>();
    public static HashMap<Integer, Set<Integer>> userHiddenMap = new HashMap<>();

    public static int generateMEXId() {
        int mex = 0;
        while (postMap.containsKey(mex)) {
            mex++;
        }
        return mex;
    }

    public static void addPost(Post p) {
        postMap.put(p.getId(), p);
    }

    public static void hidePost(int userId, int postId) {
        if (!userHiddenMap.containsKey(userId)) {
            userHiddenMap.put(userId, new HashSet<>());
        }
        userHiddenMap.get(userId).add(postId);
    }

    public static List<Post> getVisiblePosts(int userId) {
        List<Post> visible = new ArrayList<>();
        Set<Integer> hidden = userHiddenMap.get(userId);
        for (Post p : postMap.values()) {
            if (hidden == null || !hidden.contains(p.getId())) {
                visible.add(p);
            }
        }
        Collections.sort(visible, (a, b) -> Long.compare(b.getPostTime(), a.getPostTime()));
        return visible;
    }

    public static void updateAuthorName(int authorId, String newName) {
        for (Post p : postMap.values()) {
            if (p.getAuthorId() == authorId) {
                p.setAuthorName(newName);
            }
        }
    }

    public static void removePost(int postId) {
        postMap.remove(postId);
    }
}