package com.example.medianotesapp;

public class Note {
    int id;
    String title, description, imagePath, date, priority;

    public Note(int id, String title, String description, String imagePath, String date, String priority) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.imagePath = imagePath;
        this.date = date;
        this.priority = priority;
    }
}