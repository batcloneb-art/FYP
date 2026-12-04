package com.example.imagerecognitionapp.data;

public class Prediction {

    public final GardenObject object;
    /** Between 0 and 1. */
    public final float confidence;

    public Prediction(GardenObject object, float confidence) {
        this.object = object;
        this.confidence = confidence;
    }
}
