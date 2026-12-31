package com.oibsip.todo.backend.tasks;

public final class Task {
    public final long id;
    public final String name;
    public final String notes;
    public final boolean done;

    Task(long id, String name, String notes, boolean done) {
        this.id = id;
        this.name = name;
        this.notes = notes;
        this.done = done;
    }
}
