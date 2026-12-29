package com.demo.xmlconverter.controller;


import com.demo.xmlconverter.dto.ConversionResponse;
import com.demo.xmlconverter.service.ConversionService;
import com.demo.xmlconverter.service.XmlParsingService;
import com.demo.xmlconverter.service.XmlValidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import tools.jackson.core.JacksonException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/convert")
public class ConversionController {

    private final XmlValidationService validationService;
    private final XmlParsingService parsingService;
    private final ConversionService conversionService;

    // Spring creates the services and passes them here (dependency injection)
    public ConversionController(XmlValidationService validationService,
                                XmlParsingService parsingService,
                                ConversionService conversionService) {
        this.validationService = validationService;
        this.parsingService = parsingService;
        this.conversionService = conversionService;
    }

    @PostMapping("/files")
    public ResponseEntity<ConversionResponse> convertFiles(
            @RequestParam(name = "xml", required = false) MultipartFile xml,
            @RequestParam(name = "xsd", required = false) MultipartFile xsd,
            @RequestParam(name = "format", defaultValue = "json") String format) throws IOException {

        if (xml == null || xml.isEmpty() || xsd == null || xsd.isEmpty()) {
            return failure(List.of("Both an XML file and an XSD file are required."));
        }

        // A byte stream lets the parser apply the encoding declared in the prologue
        List<String> errors = validationService.validate(
                new InputSource(xml.getInputStream()),
                new InputSource(xsd.getInputStream()));

        if (!errors.isEmpty()) {
            return failure(errors);
        }

        try {
            // A stream can be read only once, so we open a new one
            Map<String, Object> data = parsingService.parse(new InputSource(xml.getInputStream()));

            String output = conversionService.convert(data, format);
            return ResponseEntity.ok(new ConversionResponse(true, output, List.of()));
        } catch (IllegalArgumentException e) {
            return failure(List.of(e.getMessage()));
        } catch (ParserConfigurationException | SAXException e) {
            return failure(List.of("Parsing failed: " + e.getMessage()));
        } catch (JacksonException e) {
            return failure(List.of("Conversion failed: " + e.getMessage()));
        }
    }

    private ResponseEntity<ConversionResponse> failure(List<String> errors) {
        return ResponseEntity.badRequest().body(new ConversionResponse(false, null, errors));
    }
}