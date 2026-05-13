package com.example.taskmaster;

public class Task {
    private String name;
    private String tag;
    private boolean isDone;

    public Task(String name, String tag, boolean isDone) {
        this.name = name;
        this.tag = tag;
        this.isDone = isDone;
    }

    public String getName() {
        return name;
    }

    public String getTag() {
        return tag;
    }

    public boolean isDone() {
        return isDone;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDone(boolean done) {
        isDone = done;
    }
}