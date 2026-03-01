package com.example.inferenceframework.schema;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

public class SchemaValidatorTest {
    @Test
    void validatesPayloadAgainstSchema() throws Exception {
        SchemaValidator validator = new SchemaValidator(java.util.List.of("app_log_type_login"), "schemas");
        ObjectMapper mapper = new ObjectMapper();
        JsonNode valid = mapper.readTree("{\"event_id\":\"1\",\"log_type\":\"login\",\"ip_address\":\"127.0.0.1\",\"event_timestamp\":\"2024-02-10T00:00:00Z\",\"user_id\":\"abc\"}");
        JsonNode invalid = mapper.readTree("{\"log_type\":\"login\"}");

        assertNotNull(validator.validate("app_log_type_login", valid));
        assertNull(validator.validate("app_log_type_login", invalid));
    }
}
