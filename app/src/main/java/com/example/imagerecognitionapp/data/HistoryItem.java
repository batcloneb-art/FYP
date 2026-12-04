package com.example.imagerecognitionapp.data;

public class HistoryItem {

    public final long id;
    public final String objectId;
    public final String name;
    public final String imagePath;
    public final long timestamp;

    public HistoryItem(long id, String objectId, String name, String imagePath, long timestamp) {
        this.id = id;
        this.objectId = objectId;
        this.name = name;
        this.imagePath = imagePath;
        this.timestamp = timestamp;
    }
}
