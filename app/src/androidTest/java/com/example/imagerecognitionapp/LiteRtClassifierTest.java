package com.example.imagerecognitionapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.imagerecognitionapp.data.LiteRtClassifier;
import com.example.imagerecognitionapp.data.Prediction;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class LiteRtClassifierTest {

    @Test
    public void classify_returnsSortedTopThreeWithMatchingRecords() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Bitmap sample = Bitmap.createBitmap(300, 300, Bitmap.Config.ARGB_8888);
        sample.eraseColor(Color.rgb(60, 140, 40));

        try (LiteRtClassifier classifier = new LiteRtClassifier(context)) {
            List<Prediction> predictions = classifier.classify(sample);

            assertEquals(3, predictions.size());
            for (int i = 0; i < predictions.size(); i++) {
                Prediction p = predictions.get(i);
                assertNotNull("Expected a matching GardenObject record", p.object);
                assertTrue("Confidence out of range: " + p.confidence,
                        p.confidence >= 0f && p.confidence <= 1f);
                if (i > 0) {
                    assertTrue("Predictions should be sorted highest first",
                            predictions.get(i - 1).confidence >= p.confidence);
                }
            }
        } finally {
            sample.recycle();
        }
    }
}
