package com.demo.xmlconverter.dto;

import java.util.List;

public record ConversionResponse(boolean success, String result, List<String> errors) {
}