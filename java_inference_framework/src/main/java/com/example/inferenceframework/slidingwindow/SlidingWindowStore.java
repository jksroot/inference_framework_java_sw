package com.example.inferenceframework.slidingwindow;

import java.util.List;
import java.util.Map;

public interface SlidingWindowStore {
    void addEvent(String userId, Map<String, Object> event);
    List<Map<String, Object>> getWindow(String userId);
    List<Map<String, Object>> getWindowBatch(List<String> userIds);
    void clearUser(String userId);
    void clearAll();
    Map<String, Object> getStats();
}
