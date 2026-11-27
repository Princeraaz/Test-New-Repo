package com.taskmatcher.store;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

/** Simple in-memory storage for the interview exercise. */
@Component
public class InMemoryDataStore {

    private volatile List<Map<String, String>> users = List.of();
    private volatile List<Map<String, String>> tasks = List.of();

    public void replaceUsers(List<Map<String, String>> users) {
        this.users = List.copyOf(users);
    }

    public void replaceTasks(List<Map<String, String>> tasks) {
        this.tasks = List.copyOf(tasks);
    }

    public List<Map<String, String>> getUsers() {
        return users;
    }

    public List<Map<String, String>> getTasks() {
        return tasks;
    }
}
