package com.example.inferenceframework.models;

import com.example.inferenceframework.output.OutputEvent;
import java.util.List;
import java.util.Map;

public interface ModelInterface {
    List<OutputEvent> process(
        List<Map<String, Object>> batch,
        Map<String, Map<String, Object>> features,
        List<Map<String, Object>> windowBatch
    );
}
