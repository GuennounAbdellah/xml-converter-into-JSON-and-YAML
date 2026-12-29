package com.demo.xmlconverter.service;


import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

@Service
public class ConversionService {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    /** Serializes the parsed structure into the requested format. */
    public String convert(Map<String, Object> data, String format) {
        if ("json".equalsIgnoreCase(format)) {
            return jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(data);
        }
        throw new IllegalArgumentException("Unsupported output format: " + format);
    }
}