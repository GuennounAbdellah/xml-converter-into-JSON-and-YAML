package com.demo.xmlconverter.service;

import org.springframework.stereotype.Service;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.XMLReader;

import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.sax.SAXSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class XmlValidationService {

    /** Returns the list of errors. An empty list means the XML is valid. */
    public List<String> validate(InputSource xml, InputSource xsd) {
        List<String> errors = new ArrayList<>();

        // 1. Read the XSD (it must itself be a correct schema)
        Schema schema;
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            schema = factory.newSchema(secureSource(xsd));
        } catch (SAXParseException e) {
            errors.add(describe("XSD", e));
            return errors;
        } catch (SAXException | ParserConfigurationException e) {
            errors.add("XSD: " + e.getMessage());
            return errors;
        }

        // 2. Check the XML against the schema
        try {
            Validator validator = schema.newValidator();
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            validator.setErrorHandler(new ErrorHandler() {
                @Override
                public void warning(SAXParseException e) {
                    // warnings do not make a document invalid
                }

                @Override
                public void error(SAXParseException e) {
                    // schema violation: remember it and continue
                    errors.add(describe("XML", e));
                }

                @Override
                public void fatalError(SAXParseException e) throws SAXException {
                    // not well-formed: impossible to continue
                    throw e;
                }
            });
            validator.validate(secureSource(xml));
        } catch (SAXParseException e) {
            errors.add(describe("XML", e));
        } catch (SAXException | IOException | ParserConfigurationException e) {
            errors.add("XML: " + e.getMessage());
        }
        return errors;
    }

    /** A source read by a parser that refuses any DOCTYPE (blocks external entities). */
    private SAXSource secureSource(InputSource input)
            throws ParserConfigurationException, SAXException {
        SAXParserFactory factory = SAXParserFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        XMLReader reader = factory.newSAXParser().getXMLReader();
        return new SAXSource(reader, input);
    }

    private String describe(String file, SAXParseException e) {
        return file + ", line " + e.getLineNumber() + ", column " + e.getColumnNumber()
                + ": " + e.getMessage();
    }
}