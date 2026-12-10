package com.example.imagerecognitionapp.data;

import android.content.Context;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Settings that come with the model, read from assets/config.json. */
public final class ModelConfig {

    private static final String TAG = "ModelConfig";
    private static final String CONFIG_FILE = "config.json";
    private static final float DEFAULT_THRESHOLD = 0.75f;

    private static ModelConfig instance;

    /** Minimum confidence for a prediction to count as recognised. */
    public final float confidenceThreshold;
    /** Title shown when no prediction reaches the threshold; empty to use the app's own text. */
    public final String unknownLabel;

    private ModelConfig(float confidenceThreshold, String unknownLabel) {
        this.confidenceThreshold = confidenceThreshold;
        this.unknownLabel = unknownLabel;
    }

    public static synchronized ModelConfig get(Context context) {
        if (instance == null) {
            instance = load(context.getApplicationContext());
        }
        return instance;
    }

    private static ModelConfig load(Context context) {
        try (InputStream in = context.getAssets().open(CONFIG_FILE)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int n;
            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
            JSONObject json = new JSONObject(out.toString(StandardCharsets.UTF_8.name()));
            double threshold = json.optDouble("confidence_threshold", DEFAULT_THRESHOLD);
            if (threshold <= 0 || threshold > 1) {
                threshold = DEFAULT_THRESHOLD;
            }
            return new ModelConfig((float) threshold, json.optString("unknown_label"));
        } catch (IOException | JSONException e) {
            Log.w(TAG, "Could not read " + CONFIG_FILE + ", using defaults", e);
            return new ModelConfig(DEFAULT_THRESHOLD, "");
        }
    }
}
