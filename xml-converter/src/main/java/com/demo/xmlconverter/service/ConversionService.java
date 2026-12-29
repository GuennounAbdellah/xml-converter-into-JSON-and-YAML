package com.demo.xmlconverter.service;



import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.yaml.YAMLMapper;

import java.util.Locale;
import java.util.Map;

@Service
public class ConversionService {

    private final ObjectMapper jsonMapper = JsonMapper.builder().build();
    private final ObjectMapper yamlMapper = YAMLMapper.builder().build();

    /** Serializes the parsed structure into the requested format. */
    public String convert(Map<String, Object> data, String format) {
        ObjectMapper mapper = switch (format.toLowerCase(Locale.ROOT)) {
            case "json" -> jsonMapper;
            case "yaml" -> yamlMapper;
            default -> throw new IllegalArgumentException("Unsupported output format: " + format);
        };
        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(data);
    }
}