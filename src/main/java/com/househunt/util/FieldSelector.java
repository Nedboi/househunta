package com.househunt.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Utility for implementing sparse fieldsets (API-06)
 * Allows clients to request only specific fields: ?fields=id,title,rentAmount
 */
@Component
public class FieldSelector {

    private final ObjectMapper objectMapper;

    public FieldSelector(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Set<String> parseFields(String fieldsParam) {
        if (fieldsParam == null || fieldsParam.isBlank()) {
            return Collections.emptySet();
        }
        return Arrays.stream(fieldsParam.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    public Map<String, Object> filterFields(Object object, Set<String> selectedFields) {
        if (selectedFields.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Object> result = new LinkedHashMap<>();

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> allFields = (Map<String, Object>) objectMapper.convertValue(object,
                    new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {
                    });

            for (String field : selectedFields) {
                if (allFields.containsKey(field)) {
                    result.put(field, allFields.get(field));
                }
            }
        } catch (Exception e) {
            return Collections.emptyMap();
        }

        return result;
    }

    public List<Map<String, Object>> filterList(List<?> objects, Set<String> selectedFields) {
        if (selectedFields.isEmpty()) {
            return Collections.emptyList();
        }

        return objects.stream()
                .map(obj -> filterFields(obj, selectedFields))
                .collect(Collectors.toList());
    }
}