package com.arcrm.util;

import java.util.concurrent.ConcurrentHashMap;

public class GlobalUserIndexManager {

    private static final ConcurrentHashMap<Long, Integer> userIndexMap = new ConcurrentHashMap<>();

    public static void setNextUserIndex(Long ruleId, Integer nextIndex) {
        userIndexMap.put(ruleId, nextIndex);
    }

    public static Integer getNextUserIndex(Long ruleId) {
        return userIndexMap.getOrDefault(ruleId, 0);
    }
}