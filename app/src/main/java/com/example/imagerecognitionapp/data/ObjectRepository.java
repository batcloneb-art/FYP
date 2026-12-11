package com.example.imagerecognitionapp.data;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Object records, read from assets/objects.json for now.
 * Later this can load from the backend instead, without changing the screens.
 *
 * Record format (all fields are strings, only id and name are required):
 * { "id", "label", "category", "name", "scientificName", "description",
 *   "location", "facts", "referenceImage", "referenceCredit", "learnMoreUrl" }
 */
public final class ObjectRepository {

    private static final String TAG = "ObjectRepository";

    private static List<GardenObject> objects;

    private ObjectRepository() {
    }

    public static synchronized List<GardenObject> getAll(Context context) {
        if (objects == null) {
            objects = load(context.getApplicationContext());
        }
        return objects;
    }

    @Nullable
    public static GardenObject get(Context context, String id) {
        for (GardenObject object : getAll(context)) {
            if (object.id.equals(id)) {
                return object;
            }
        }
        return null;
    }

    /** Finds the record for a class label output by the model. */
    @Nullable
    public static GardenObject getByLabel(Context context, String label) {
        for (GardenObject object : getAll(context)) {
            if (object.label.equals(label)) {
                return object;
            }
        }
        return null;
    }

    private static List<GardenObject> load(Context context) {
        List<GardenObject> list = new ArrayList<>();
        try (InputStream in = context.getAssets().open("objects.json")) {
            JSONArray array = new JSONArray(readAll(in));
            for (int i = 0; i < array.length(); i++) {
                try {
                    JSONObject o = array.getJSONObject(i);
                    String id = o.getString("id");
                    list.add(new GardenObject(
                            id,
                            o.optString("label", id),
                            o.optString("category"),
                            o.getString("name"),
                            o.optString("scientificName"),
                            o.optString("description"),
                            o.optString("location"),
                            o.optString("facts"),
                            o.optString("referenceImage"),
                            o.optString("referenceCredit"),
                            o.optString("learnMoreUrl")));
                } catch (JSONException e) {
                    Log.w(TAG, "Skipping malformed record at index " + i, e);
                }
            }
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Could not read objects.json", e);
        }
        return Collections.unmodifiableList(list);
    }

    private static String readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int n;
        while ((n = in.read(buffer)) != -1) {
            out.write(buffer, 0, n);
        }
        return out.toString(StandardCharsets.UTF_8.name());
    }
}
