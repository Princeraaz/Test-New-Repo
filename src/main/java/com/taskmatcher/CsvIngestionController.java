package com.taskmatcher;

import java.util.List;
import java.util.Map;

import com.taskmatcher.service.CsvParsingService;
import com.taskmatcher.store.InMemoryDataStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/ingest")
public class CsvIngestionController {

    private final CsvParsingService csvParsingService;
    private final InMemoryDataStore dataStore;

    public CsvIngestionController(
            CsvParsingService csvParsingService, InMemoryDataStore dataStore) {
        this.csvParsingService = csvParsingService;
        this.dataStore = dataStore;
    }

    @PostMapping("/users")
    public ResponseEntity<Map<String, Object>> ingestUsers(
            @RequestParam("file") MultipartFile file) {
        List<Map<String, String>> rows = parseUpload(file);
        dataStore.replaceUsers(rows);
        return ResponseEntity.ok(Map.of(
                "message", "Users CSV ingested successfully",
                "count", rows.size()));
    }

    @PostMapping("/tasks")
    public ResponseEntity<Map<String, Object>> ingestTasks(
            @RequestParam("file") MultipartFile file) {
        List<Map<String, String>> rows = parseUpload(file);
        dataStore.replaceTasks(rows);
        return ResponseEntity.ok(Map.of(
                "message", "Tasks CSV ingested successfully",
                "count", rows.size()));
    }

    @GetMapping("/users")
    public List<Map<String, String>> getUsers() {
        return dataStore.getUsers();
    }

    @GetMapping("/tasks")
    public List<Map<String, String>> getTasks() {
        return dataStore.getTasks();
    }

    private List<Map<String, String>> parseUpload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a non-empty CSV file");
        }
        return csvParsingService.parseFile(file);
    }
}

@RestControllerAdvice
class CsvIngestionExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadCsv(
            IllegalArgumentException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }
}
