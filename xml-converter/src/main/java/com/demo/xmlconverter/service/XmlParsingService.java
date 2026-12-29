package com.demo.xmlconverter.service;


import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class XmlParsingService {

    private static final int MAX_DEPTH = 100;

    /** Turns an XML document into nested Maps, Lists and Strings. */
    public Map<String, Object> parse(InputSource xml)
            throws ParserConfigurationException, SAXException, IOException {

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);

        DocumentBuilder builder = factory.newDocumentBuilder();
        builder.setErrorHandler(new DefaultHandler()); // throw errors, do not print them
        Document document = builder.parse(xml);

        Element root = document.getDocumentElement();
        Object value = parseElement(root, 1);

        // LinkedHashMap keeps the insertion order
        Map<String, Object> result = new LinkedHashMap<>();
        result.put(root.getLocalName(), value);
        return result;
    }

    /** Returns a String (text only) or a Map (attributes and/or children). */
    private Object parseElement(Element element, int depth) {
        if (depth > MAX_DEPTH) {
            throw new IllegalArgumentException("The XML is nested too deeply.");
        }
        if (element.getNamespaceURI() != null) {
            throw new IllegalArgumentException(
                    "Namespaces are not supported: <" + element.getTagName() + ">");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        readAttributes(element, result);

        Map<String, List<Object>> children = new LinkedHashMap<>();
        StringBuilder text = new StringBuilder();

        for (Node node = element.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element child) {
                Object value = parseElement(child, depth + 1);
                children.computeIfAbsent(child.getTagName(), name -> new ArrayList<>()).add(value);
            } else if (node.getNodeType() == Node.TEXT_NODE
                    || node.getNodeType() == Node.CDATA_SECTION_NODE) {
                text.append(node.getNodeValue());
            }
            // comments and processing instructions are ignored
        }

        String content = text.toString().strip();

        if (!children.isEmpty() && !content.isEmpty()) {
            throw new IllegalArgumentException(
                    "Mixed content is not supported: <" + element.getTagName() + ">");
        }

        // One occurrence stays a single value, several become a List
        children.forEach((name, values) ->
                result.put(name, values.size() == 1 ? values.get(0) : values));

        if (result.isEmpty()) {
            return content; // text-only or empty element
        }
        if (!content.isEmpty()) {
            result.put("#text", content);
        }
        return result;
    }

    private void readAttributes(Element element, Map<String, Object> result) {
        NamedNodeMap attributes = element.getAttributes();
        for (int i = 0; i < attributes.getLength(); i++) {
            Node attribute = attributes.item(i);
            String namespace = attribute.getNamespaceURI();

            // xmlns:... and xsi:... only serve to declare namespaces and link a schema
            if (XMLConstants.XMLNS_ATTRIBUTE_NS_URI.equals(namespace)
                    || XMLConstants.W3C_XML_SCHEMA_INSTANCE_NS_URI.equals(namespace)) {
                continue;
            }
            if (namespace != null) {
                throw new IllegalArgumentException(
                        "Namespaces are not supported: " + attribute.getNodeName());
            }
            result.put("@" + attribute.getNodeName(), attribute.getNodeValue());
        }
    }
}