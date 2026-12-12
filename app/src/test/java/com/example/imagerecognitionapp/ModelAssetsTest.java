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

    private static final String OTHER_LABEL = "other";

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
        File configFile = new File(assetsDir, "config.json");
        assertTrue("config.json must exist in assets/", configFile.isFile());
        String config = new String(Files.readAllBytes(configFile.toPath()), StandardCharsets.UTF_8);
        Matcher classes = Pattern.compile("\"num_classes\"\\s*:\\s*(\\d+)").matcher(config);
        assertTrue("config.json must give num_classes", classes.find());
        assertEquals(Integer.parseInt(classes.group(1)), labels.size());
        Matcher threshold = Pattern.compile("\"confidence_threshold\"\\s*:\\s*([0-9.]+)").matcher(config);
        assertTrue("config.json must give confidence_threshold", threshold.find());
        float value = Float.parseFloat(threshold.group(1));
        assertTrue("Threshold must be between 0 and 1: " + value, value > 0f && value <= 1f);

        String json = new String(Files.readAllBytes(objectsFile.toPath()), StandardCharsets.UTF_8);
        Set<String> jsonLabels = new HashSet<>();
        Matcher labelMatcher = Pattern.compile("\"label\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        while (labelMatcher.find()) {
            jsonLabels.add(labelMatcher.group(1));
        }

        // "other" is the model's class for non-target photos and has no record on purpose
        List<String> objectLabels = new ArrayList<>(labels);
        objectLabels.remove(OTHER_LABEL);
        for (String label : objectLabels) {
            assertTrue("objects.json is missing label: " + label, jsonLabels.contains(label));
        }

        Matcher imageMatcher = Pattern.compile("\"referenceImage\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        while (imageMatcher.find()) {
            String image = imageMatcher.group(1);
            assertTrue("Reference image missing from assets/: " + image,
                    new File(assetsDir, image).isFile());
        }

        Matcher urlMatcher = Pattern.compile("\"learnMoreUrl\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        int urlCount = 0;
        while (urlMatcher.find()) {
            String url = urlMatcher.group(1);
            assertTrue("Learn More URL must use https: " + url, url.startsWith("https://"));
            urlCount++;
        }
        assertFalse("Expected curated Learn More URLs", urlCount < objectLabels.size());
    }
}
