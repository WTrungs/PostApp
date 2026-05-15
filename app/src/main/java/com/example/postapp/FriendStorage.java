package com.example.postapp;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class FriendStorage {
    public static HashMap<Integer, Set<Integer>> friendMap = new HashMap<>();

    public static void addFriend(int firstUserId, int secondUserId) {
        if (firstUserId == secondUserId) {
            return;
        }
        addOneWayFriend(firstUserId, secondUserId);
        addOneWayFriend(secondUserId, firstUserId);
    }

    public static boolean areFriends(int firstUserId, int secondUserId) {
        Set<Integer> friends = friendMap.get(firstUserId);
        return friends != null && friends.contains(secondUserId);
    }

    private static void addOneWayFriend(int ownerId, int friendId) {
        if (!friendMap.containsKey(ownerId)) {
            friendMap.put(ownerId, new HashSet<>());
        }
        friendMap.get(ownerId).add(friendId);
    }
}
