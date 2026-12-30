package com.example.to_dolist.model;

import java.util.List;

public class TasksResponse {

    private List<TodoTask> tasks;
    private String error;

    public List<TodoTask> getTasks() {
        return tasks;
    }

    public String getError() {
        return error;
    }
}
