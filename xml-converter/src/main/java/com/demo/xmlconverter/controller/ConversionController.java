package com.demo.xmlconverter.controller;


import com.demo.xmlconverter.dto.ConversionResponse;
import com.demo.xmlconverter.service.XmlValidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.InputSource;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/convert")
public class ConversionController {

    private final XmlValidationService validationService;

    // Spring creates the service and passes it here (dependency injection)
    public ConversionController(XmlValidationService validationService) {
        this.validationService = validationService;
    }

    @PostMapping("/files")
    public ResponseEntity<ConversionResponse> convertFiles(
            @RequestParam(name = "xml", required = false) MultipartFile xml,
            @RequestParam(name = "xsd", required = false) MultipartFile xsd) throws IOException {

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

        // Parsing and conversion will be added in the next steps
        return ResponseEntity.ok(new ConversionResponse(true, "The XML is valid.", List.of()));
    }

    private ResponseEntity<ConversionResponse> failure(List<String> errors) {
        return ResponseEntity.badRequest().body(new ConversionResponse(false, null, errors));
    }
}