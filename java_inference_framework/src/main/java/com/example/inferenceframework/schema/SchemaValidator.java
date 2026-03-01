package com.example.inferenceframework.schema;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SchemaValidator {
    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<String, JsonSchema> schemaMap = new HashMap<>();

    public SchemaValidator(List<String> schemaNames, String resourcePrefix) throws IOException {
        loadSchemas(schemaNames, resourcePrefix);
    }

    private void loadSchemas(List<String> schemaNames, String resourcePrefix) throws IOException {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
        for (String name : schemaNames) {
            String path = resourcePrefix + "/" + name + ".json";
            try (InputStream is = getClass().getClassLoader().getResourceAsStream(path)) {
                if (is != null) {
                    JsonNode schemaNode = mapper.readTree(is);
                    JsonSchema schema = factory.getSchema(schemaNode);
                    schemaMap.put(name, schema);
                }
            }
        }
    }

    public JsonNode validate(String schemaName, JsonNode payload) {
        JsonSchema schema = schemaMap.get(schemaName);
        if (schema == null) {
            return null;
        }
        Set<ValidationMessage> errors = schema.validate(payload);
        if (!errors.isEmpty()) {
            return null;
        }
        return payload;
    }
}
