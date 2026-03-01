package com.example.inferenceframework.slidingwindow;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemorySlidingWindowStore implements SlidingWindowStore {
    private final int windowSize;
    private final Integer ttlSeconds;
    private final Map<String, Deque<StoredEvent>> store = new HashMap<>();

    public InMemorySlidingWindowStore(int windowSize, Integer ttlSeconds) {
        this.windowSize = windowSize;
        this.ttlSeconds = ttlSeconds;
    }

    @Override
    public void addEvent(String userId, Map<String, Object> event) {
        store.computeIfAbsent(userId, key -> new ArrayDeque<>());
        Deque<StoredEvent> deque = store.get(userId);
        deque.addLast(new StoredEvent(Instant.now().toEpochMilli(), event));
        while (deque.size() > windowSize) {
            deque.pollFirst();
        }
        evictExpired(userId, deque);
    }

    @Override
    public List<Map<String, Object>> getWindow(String userId) {
        Deque<StoredEvent> deque = store.get(userId);
        if (deque == null) {
            return List.of();
        }
        evictExpired(userId, deque);
        List<Map<String, Object>> events = new ArrayList<>();
        for (StoredEvent stored : deque) {
            events.add(stored.event());
        }
        return events;
    }

    @Override
    public List<Map<String, Object>> getWindowBatch(List<String> userIds) {
        List<Map<String, Object>> events = new ArrayList<>();
        for (String userId : userIds) {
            events.addAll(getWindow(userId));
        }
        return events;
    }

    @Override
    public void clearUser(String userId) {
        store.remove(userId);
    }

    @Override
    public void clearAll() {
        store.clear();
    }

    @Override
    public Map<String, Object> getStats() {
        int totalEvents = store.values().stream().mapToInt(Deque::size).sum();
        return Map.of(
            "backend", "in_memory",
            "window_size", windowSize,
            "ttl_seconds", ttlSeconds,
            "num_users", store.size(),
            "total_events", totalEvents
        );
    }

    private void evictExpired(String userId, Deque<StoredEvent> deque) {
        if (ttlSeconds == null) {
            return;
        }
        long cutoff = Instant.now().minusSeconds(ttlSeconds).toEpochMilli();
        while (!deque.isEmpty() && deque.peekFirst().timestampMillis() < cutoff) {
            deque.pollFirst();
        }
    }

    private record StoredEvent(long timestampMillis, Map<String, Object> event) {}
}
