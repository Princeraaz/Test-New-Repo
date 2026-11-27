package com.taskmatcher.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class CsvParsingServiceTest {

    private final CsvParsingService service = new CsvParsingService();

    @Test
    void parsesRowsAndQuotedCommas() {
        String csv = "id,name,skills\n1,\"Rahul Kumar\",\"Java, Spring\"\n";

        List<Map<String, String>> rows = service.parse(input(csv));

        assertEquals(1, rows.size());
        assertEquals("1", rows.get(0).get("id"));
        assertEquals("Rahul Kumar", rows.get(0).get("name"));
        assertEquals("Java, Spring", rows.get(0).get("skills"));
    }

    @Test
    void handlesUtf8Bom() {
        String csv = "\uFEFFid,name\n1,Rahul\n";

        List<Map<String, String>> rows = service.parse(input(csv));

        assertEquals("1", rows.get(0).get("id"));
    }

    @Test
    void rejectsDuplicateHeaders() {
        String csv = "id,name,name\n1,Rahul,Other\n";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.parse(input(csv)));

        assertEquals("Duplicate CSV column name: name", exception.getMessage());
    }

    @Test
    void rejectsRowsWithWrongNumberOfColumns() {
        String csv = "id,name\n1,Rahul,extra\n";

        assertThrows(IllegalArgumentException.class,
                () -> service.parse(input(csv)));
    }

    @Test
    void rejectsEmptyInput() {
        assertThrows(IllegalArgumentException.class,
                () -> service.parse(input("")));
    }

    private ByteArrayInputStream input(String csv) {
        return new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8));
    }
}
