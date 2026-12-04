package com.example.imagerecognitionapp.data;

import android.content.Context;

import androidx.core.util.AtomicFile;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Saved identifications, kept on the phone in history.json with a copy of each photo.
 * Will move to the backend once accounts exist.
 */
public class HistoryStore {

    private static final Object LOCK = new Object();

    private final File dir;
    // Writes go to a temporary file first, so a crash mid-save can't corrupt the history
    private final AtomicFile indexFile;

    public HistoryStore(Context context) {
        dir = new File(context.getFilesDir(), "history");
        dir.mkdirs();
        indexFile = new AtomicFile(new File(dir, "history.json"));
    }

    /** Newest first. */
    public List<HistoryItem> getAll() {
        List<HistoryItem> items = new ArrayList<>();
        synchronized (LOCK) {
            try {
                JSONArray array = readIndex();
                for (int i = array.length() - 1; i >= 0; i--) {
                    JSONObject o = array.getJSONObject(i);
                    items.add(new HistoryItem(o.getLong("id"), o.getString("objectId"),
                            o.getString("name"), new File(dir, o.getString("photo")).getPath(),
                            o.getLong("timestamp")));
                }
            } catch (IOException | JSONException e) {
                // A broken file shouldn't stop the app; just show an empty history
            }
        }
        return items;
    }

    /** Objects with at least one saved entry. Repeat photos of the same object count once. */
    public Set<String> foundObjectIds() {
        Set<String> ids = new HashSet<>();
        for (HistoryItem item : getAll()) {
            ids.add(item.objectId);
        }
        return ids;
    }

    public void add(GardenObject object, File photo) throws IOException {
        synchronized (LOCK) {
            long id = System.currentTimeMillis();
            File copy = new File(dir, id + ".jpg");
            while (copy.exists()) {
                copy = new File(dir, ++id + ".jpg");
            }
            Files.copy(photo.toPath(), copy.toPath());
            try {
                JSONArray array = readIndex();
                array.put(new JSONObject()
                        .put("id", id)
                        .put("objectId", object.id)
                        .put("name", object.name)
                        .put("photo", copy.getName())
                        .put("timestamp", System.currentTimeMillis()));
                writeIndex(array);
            } catch (IOException | JSONException e) {
                copy.delete();
                throw e instanceof IOException ? (IOException) e : new IOException(e);
            }
        }
    }

    public void delete(long id) throws IOException {
        delete(Collections.singleton(id));
    }

    public void delete(Collection<Long> ids) throws IOException {
        if (ids.isEmpty()) {
            return;
        }
        Set<Long> toDelete = new HashSet<>(ids);
        synchronized (LOCK) {
            List<File> photos = new ArrayList<>();
            try {
                JSONArray array = readIndex();
                JSONArray kept = new JSONArray();
                for (int i = 0; i < array.length(); i++) {
                    JSONObject o = array.getJSONObject(i);
                    if (toDelete.contains(o.getLong("id"))) {
                        photos.add(new File(dir, o.getString("photo")));
                    } else {
                        kept.put(o);
                    }
                }
                writeIndex(kept);
            } catch (JSONException e) {
                throw new IOException(e);
            }
            // Only remove photos once the entries are gone, so a failed save keeps both
            for (File photo : photos) {
                photo.delete();
            }
        }
    }

    private JSONArray readIndex() throws IOException {
        try {
            // readFully also recovers from the backup if a previous write was interrupted
            return new JSONArray(new String(indexFile.readFully(), StandardCharsets.UTF_8));
        } catch (FileNotFoundException | JSONException e) {
            return new JSONArray();
        }
    }

    private void writeIndex(JSONArray array) throws IOException {
        FileOutputStream out = indexFile.startWrite();
        try {
            out.write(array.toString().getBytes(StandardCharsets.UTF_8));
            indexFile.finishWrite(out);
        } catch (IOException e) {
            indexFile.failWrite(out);
            throw e;
        }
    }
}
