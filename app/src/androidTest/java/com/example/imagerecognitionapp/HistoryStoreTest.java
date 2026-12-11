package com.example.imagerecognitionapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.imagerecognitionapp.data.GardenObject;
import com.example.imagerecognitionapp.data.HistoryItem;
import com.example.imagerecognitionapp.data.HistoryStore;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class HistoryStoreTest {

    private File historyDir;
    private File photo;
    private HistoryStore store;

    @Before
    public void setUp() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        historyDir = new File(context.getFilesDir(), "history");
        deleteDir(historyDir);
        photo = new File(context.getCacheDir(), "history_test.jpg");
        try (FileOutputStream out = new FileOutputStream(photo)) {
            out.write(new byte[]{1, 2, 3});
        }
        store = new HistoryStore(context);
    }

    @After
    public void tearDown() {
        deleteDir(historyDir);
        photo.delete();
    }

    @Test
    public void addThenDelete() throws Exception {
        GardenObject a = object("a");
        store.add(a, photo);
        store.add(a, photo);
        store.add(object("b"), photo);

        List<HistoryItem> items = store.getAll();
        assertEquals(3, items.size());
        // Newest first, and repeat photos of "a" only count once
        assertEquals("b", items.get(0).objectId);
        assertEquals(2, store.foundObjectIds().size());

        HistoryItem newest = items.get(0);
        assertTrue(new File(newest.imagePath).exists());
        store.delete(newest.id);

        assertEquals(2, store.getAll().size());
        assertFalse(new File(newest.imagePath).exists());
        assertFalse(store.foundObjectIds().contains("b"));

        // Deleting multiple items at once removes all of them and their photos
        List<HistoryItem> remaining = store.getAll();
        store.delete(Arrays.asList(remaining.get(0).id, remaining.get(1).id));
        assertTrue(store.getAll().isEmpty());
        assertFalse(new File(remaining.get(0).imagePath).exists());
        assertFalse(new File(remaining.get(1).imagePath).exists());
    }

    @Test
    public void corruptIndex_recoversOnAdd() throws Exception {
        File index = new File(historyDir, "history.json");
        try (FileOutputStream out = new FileOutputStream(index)) {
            out.write("not valid json".getBytes());
        }
        assertTrue(store.getAll().isEmpty());

        store.add(object("a"), photo);
        assertEquals(1, store.getAll().size());
    }

    private static GardenObject object(String id) {
        return new GardenObject(id, id, "", "Name " + id, "", "", "", "", "", "", "");
    }

    private static void deleteDir(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                f.delete();
            }
        }
        dir.delete();
    }
}
