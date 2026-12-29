package com.demo.xmlconverter.dto;

public record ConversionRequest(String xml, String xsd, String format) {
}