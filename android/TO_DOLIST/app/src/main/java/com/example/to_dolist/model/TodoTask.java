package com.example.to_dolist.model;

/**
 * Classe modèle représentant une tâche dans la ToDo List.
 */
public class TodoTask {
    public int id;
    public boolean isDone;
    public String description;
    public TodoTask(int id, boolean isDone, String description) {
        this.id = id;
        this.isDone = isDone;
        this.description = description;
    }
}
