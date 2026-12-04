package com.example.imagerecognitionapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ModelAssetsTest {

    @Test
    public void modelAndLabelsMatchObjectsJson() throws Exception {
        File assetsDir = new File("src/main/assets");
        File modelFile = new File(assetsDir, "model.tflite");
        File labelsFile = new File(assetsDir, "labels.txt");
        File objectsFile = new File(assetsDir, "objects.json");

        assertTrue("model.tflite must exist in assets/", modelFile.isFile());
        assertTrue("model.tflite must not be empty", modelFile.length() > 0);
        assertTrue("labels.txt must exist in assets/", labelsFile.isFile());
        assertTrue("objects.json must exist in assets/", objectsFile.isFile());

        List<String> labels = new ArrayList<>();
        for (String line : Files.readAllLines(labelsFile.toPath(), StandardCharsets.UTF_8)) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                labels.add(trimmed);
            }
        }
        assertEquals(14, labels.size());

        String json = new String(Files.readAllBytes(objectsFile.toPath()), StandardCharsets.UTF_8);
        Set<String> jsonLabels = new HashSet<>();
        Matcher labelMatcher = Pattern.compile("\"label\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        while (labelMatcher.find()) {
            jsonLabels.add(labelMatcher.group(1));
        }

        for (String label : labels) {
            assertTrue("objects.json is missing label: " + label, jsonLabels.contains(label));
        }

        Matcher urlMatcher = Pattern.compile("\"learnMoreUrl\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        int urlCount = 0;
        while (urlMatcher.find()) {
            String url = urlMatcher.group(1);
            assertTrue("Learn More URL must use https: " + url, url.startsWith("https://"));
            urlCount++;
        }
        assertFalse("Expected curated Learn More URLs", urlCount < labels.size());
    }
}
