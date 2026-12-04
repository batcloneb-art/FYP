package com.example.imagerecognitionapp.data;

import android.graphics.Bitmap;

import java.util.List;

/** Interface for on-device image classifiers. */
public interface Classifier extends AutoCloseable {

    /**
     * Returns up to three matches, highest confidence first.
     * Implementations must not mutate or recycle the input bitmap.
     */
    List<Prediction> classify(Bitmap image);

    @Override
    default void close() {
    }
}
