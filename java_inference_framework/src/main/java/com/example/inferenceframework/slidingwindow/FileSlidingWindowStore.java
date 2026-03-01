package com.example.inferenceframework.slidingwindow;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class FileSlidingWindowStore implements SlidingWindowStore {
    private final Path storeDir;
    private final int windowSize;
    private final Integer ttlSeconds;
    private final ObjectMapper mapper = new ObjectMapper();

    public FileSlidingWindowStore(Path storeDir, int windowSize, Integer ttlSeconds) throws IOException {
        this.storeDir = storeDir;
        this.windowSize = windowSize;
        this.ttlSeconds = ttlSeconds;
        Files.createDirectories(storeDir);
    }

    @Override
    public void addEvent(String userId, Map<String, Object> event) {
        try {
            List<StoredRecord> records = loadRecords(userId);
            records.add(new StoredRecord(Instant.now().toEpochMilli(), event));
            records = evictExpired(records);
            if (records.size() > windowSize) {
                records = records.subList(records.size() - windowSize, records.size());
            }
            saveRecords(userId, records);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public List<Map<String, Object>> getWindow(String userId) {
        try {
            List<StoredRecord> records = loadRecords(userId);
            records = evictExpired(records);
            saveRecords(userId, records);
            List<Map<String, Object>> events = new ArrayList<>();
            for (StoredRecord record : records) {
                events.add(record.event());
            }
            return events;
        } catch (IOException ex) {
            return List.of();
        }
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
        try {
            Files.deleteIfExists(userPath(userId));
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public void clearAll() {
        try (var stream = Files.list(storeDir)) {
            stream.filter(path -> path.toString().endsWith(".json"))
                .forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                });
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public Map<String, Object> getStats() {
        int totalEvents = 0;
        int numUsers = 0;
        try (var stream = Files.list(storeDir)) {
            for (Path path : stream.filter(path -> path.toString().endsWith(".json")).toList()) {
                numUsers += 1;
                List<StoredRecord> records = loadRecords(path.getFileName().toString().replace(".json", ""));
                totalEvents += records.size();
            }
        } catch (IOException ex) {
            return Map.of();
        }
        return Map.of(
            "backend", "file",
            "store_dir", storeDir.toString(),
            "window_size", windowSize,
            "ttl_seconds", ttlSeconds,
            "num_users", numUsers,
            "total_events", totalEvents
        );
    }

    private List<StoredRecord> loadRecords(String userId) throws IOException {
        Path path = userPath(userId);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        return mapper.readValue(Files.readAllBytes(path), new TypeReference<>() {});
    }

    private void saveRecords(String userId, List<StoredRecord> records) throws IOException {
        Path path = userPath(userId);
        mapper.writeValue(path.toFile(), records);
    }

    private Path userPath(String userId) {
        String safeName = userId.replaceAll("[^a-zA-Z0-9_-]", "_");
        return storeDir.resolve(safeName + ".json");
    }

    private List<StoredRecord> evictExpired(List<StoredRecord> records) {
        if (ttlSeconds == null) {
            return records;
        }
        long cutoff = Instant.now().minusSeconds(ttlSeconds).toEpochMilli();
        List<StoredRecord> filtered = new ArrayList<>();
        for (StoredRecord record : records) {
            if (record.insertedAt() >= cutoff) {
                filtered.add(record);
            }
        }
        return filtered;
    }

    private record StoredRecord(long insertedAt, Map<String, Object> event) {}
}
