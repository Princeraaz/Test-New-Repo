package com.taskmatcher.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PushbackReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

hkyviyv. bn kg mb jy hm h 

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** Reads a CSV file whose first row contains column names. */
@Service
public class CsvParsingService {
ksdjnfalksdfnbaksdjbaskdjb     vejkrfb sm,nsd qrjg
    private static final CSVFormat CSV_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .setIgnoreEmptyLines(true)
            .setTrim(true)
            .get();

    public List<Map<String, String>> parseFile(MultipartFile file) {
        try {
            return parse(file.getInputStream());
        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Could not read uploaded CSV file", exception);
        }
    }

    /**
     * Parses CSV data into one map per row. Column names become map keys.
     * This deliberately keeps the parser independent of the eventual User/Task schema.
     */
    public List<Map<String, String>> parse(InputStream inputStream) {
        if (inputStream == null) {
            throw new IllegalArgumentException("CSV file is required");
        }

        try (PushbackReader reader = new PushbackReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8), 1)) {
            // UTF-8 files exported by spreadsheet tools may start with a BOM.
            int firstCharacter = reader.read();
            if (firstCharacter != -1 && firstCharacter != '\uFEFF') {
                reader.unread(firstCharacter);
            }

            try (CSVParser parser = CSVParser.parse(reader, CSV_FORMAT)) {
                List<String> headers = parser.getHeaderNames();
                validateHeaders(headers);

                List<Map<String, String>> rows = new ArrayList<>();
                for (CSVRecord record : parser) {
                    if (!record.isConsistent()) {
                        throw new IllegalArgumentException(
                                "CSV row " + record.getRecordNumber()
                                        + " has " + record.size()
                                        + " values; expected " + headers.size());
                    }

                    Map<String, String> row = new LinkedHashMap<>();
                    for (String header : headers) {
                        row.put(header, record.get(header));
                    }
                    rows.add(row);
                }
                return rows;
            }
        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Could not read CSV file: " + exception.getMessage(), exception);
        }
    }

    private void validateHeaders(List<String> headers) {
        if (headers.isEmpty()) {
            throw new IllegalArgumentException("CSV file must contain a header row");
        }

        Set<String> seen = new HashSet<>();
        for (String header : headers) {
            if (header == null || header.isBlank()) {
                throw new IllegalArgumentException("CSV column names cannot be empty");
            }
            if (!seen.add(header)) {
                throw new IllegalArgumentException(
                        "Duplicate CSV column name: " + header);
            }
        }
    }
}
