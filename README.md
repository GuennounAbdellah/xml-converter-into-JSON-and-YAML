# XML to JSON / YAML Converter

A small web application that validates an XML document against its XSD schema, then converts it to JSON or YAML. If validation fails, it shows the errors and converts nothing.

## Features

- Paste XML and XSD as text, or upload them as files
- XSD validation with line and column numbers in error messages
- JSON or YAML output, with copy and download buttons
- `DOCTYPE` and external resources are blocked

## Tech stack

Java 21, Spring Boot 4.2.1, Maven, Java DOM and XML Validation APIs, Jackson 3 (JSON and YAML), HTML, CSS and vanilla JavaScript.

## Getting started

You need JDK 21 and Maven.

```bash
mvn spring-boot:run
```

Then open http://localhost:8080.

## API

| Endpoint | Request body | Fields |
|---|---|---|
| `POST /api/convert/text` | JSON | `xml`, `xsd`, `format` |
| `POST /api/convert/files` | `multipart/form-data` | `xml`, `xsd`, `format` |

`format` is `json` (default) or `yaml`.

```bash
curl -F "xml=@samples/contact.xml" -F "xsd=@samples/contact.xsd" -F "format=yaml" \
  http://localhost:8080/api/convert/files
```

Response:

```json
{ "success": true, "result": "...", "errors": [] }
```

On failure, the status is `400`, `success` is `false` and `errors` lists the problems.

## Conversion rules

| XML | JSON / YAML |
|---|---|
| Attribute `id="1"` | `"@id": "1"` |
| Text-only element | String |
| Text in an element with attributes | `"#text"` key |
| Repeated element | Array |
| Empty element without attributes | `""` |

All values are strings, even if the XSD declares another type. Leading and trailing whitespace is removed.

## Limitations

- Mixed content and namespaced documents are not supported (`xmlns:xsi` and `xsi:` attributes are ignored).
- An element that appears only once is not turned into an array.
- The relative order of different repeated elements is not preserved.
- Schemas using several files (`include`, `import`) are not supported.
- Default values declared in the XSD are not added to the output.
- Uploaded files are limited to 1 MB each (Spring Boot default).

## Project structure

```
src/main/java/com/xmlconverter/
  controller/   REST endpoints
  service/      validation, parsing, conversion
  dto/          request and response records
src/main/resources/static/   web interface
samples/                     example XML and XSD files
```

## Context

A student project applying the XML and XSD concepts of the course XML 
