package com.example.imagerecognitionapp.data;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.graphics.Bitmap;

import org.tensorflow.lite.Interpreter;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Runs the bundled LiteRT image classification model on the device. */
public class LiteRtClassifier implements Classifier {

    private static final String MODEL_FILE = "model.tflite";
    private static final String LABELS_FILE = "labels.txt";
    private static final int MAX_RESULTS = 3;
    private static final int NUM_THREADS = 2;

    private final Context appContext;
    private final Interpreter interpreter;
    private final List<String> labels;
    private final int inputHeight;
    private final int inputWidth;
    private final ByteBuffer inputBuffer;
    private final int[] pixels;
    private boolean closed;

    public LiteRtClassifier(Context context) throws IOException {
        appContext = context.getApplicationContext();
        AssetManager assets = appContext.getAssets();

        labels = loadLabels(assets);
        Interpreter.Options options = new Interpreter.Options();
        options.setNumThreads(NUM_THREADS);
        interpreter = new Interpreter(loadModel(assets), options);

        int[] inputShape = interpreter.getInputTensor(0).shape();
        int[] outputShape = interpreter.getOutputTensor(0).shape();
        if (inputShape.length != 4 || inputShape[3] != 3) {
            close();
            throw new IllegalStateException("Unexpected model input shape: "
                    + Arrays.toString(inputShape));
        }
        if (outputShape.length != 2 || outputShape[1] != labels.size()) {
            close();
            throw new IllegalStateException("Model output count ("
                    + Arrays.toString(outputShape) + ") does not match labels ("
                    + labels.size() + ")");
        }

        inputHeight = inputShape[1];
        inputWidth = inputShape[2];
        inputBuffer = ByteBuffer.allocateDirect(4 * inputHeight * inputWidth * 3)
                .order(ByteOrder.nativeOrder());
        pixels = new int[inputWidth * inputHeight];
    }

    @Override
    public List<Prediction> classify(Bitmap image) {
        if (closed) {
            throw new IllegalStateException("Classifier has already been closed");
        }

        Bitmap argb = null;
        Bitmap scaled = null;
        try {
            Bitmap source = image;
            if (source.getConfig() != Bitmap.Config.ARGB_8888) {
                argb = source.copy(Bitmap.Config.ARGB_8888, false);
                source = argb;
            }
            if (source.getWidth() != inputWidth || source.getHeight() != inputHeight) {
                scaled = Bitmap.createScaledBitmap(source, inputWidth, inputHeight, true);
                source = scaled;
            }

            // model.tflite includes its own Rescaling(1/127.5, -1) layer, so pass raw 0..255 RGB
            source.getPixels(pixels, 0, inputWidth, 0, 0, inputWidth, inputHeight);
            inputBuffer.rewind();
            for (int pixel : pixels) {
                inputBuffer.putFloat((pixel >> 16) & 0xFF);
                inputBuffer.putFloat((pixel >> 8) & 0xFF);
                inputBuffer.putFloat(pixel & 0xFF);
            }
        } finally {
            if (scaled != null && scaled != argb && scaled != image) {
                scaled.recycle();
            }
            if (argb != null && argb != image) {
                argb.recycle();
            }
        }

        float[][] output = new float[1][labels.size()];
        interpreter.run(inputBuffer, output);
        return topPredictions(output[0]);
    }

    @Override
    public void close() {
        if (!closed) {
            closed = true;
            interpreter.close();
        }
    }

    private List<Prediction> topPredictions(float[] scores) {
        Integer[] indices = new Integer[scores.length];
        for (int i = 0; i < scores.length; i++) {
            indices[i] = i;
        }
        Arrays.sort(indices, (a, b) -> Float.compare(scores[b], scores[a]));

        // Labels without a record (the "other" class for non-target photos) are left out,
        // so the list only holds real objects. Their score still counts against the others,
        // so a photo that looks like "other" stays below the threshold.
        List<Prediction> results = new ArrayList<>();
        for (int i = 0; i < indices.length && results.size() < MAX_RESULTS; i++) {
            int idx = indices[i];
            GardenObject object = ObjectRepository.getByLabel(appContext, labels.get(idx));
            if (object != null) {
                results.add(new Prediction(object, scores[idx]));
            }
        }
        return results;
    }

    private static MappedByteBuffer loadModel(AssetManager assets) throws IOException {
        try (AssetFileDescriptor afd = assets.openFd(MODEL_FILE);
             FileInputStream in = new FileInputStream(afd.getFileDescriptor());
             FileChannel channel = in.getChannel()) {
            return channel.map(FileChannel.MapMode.READ_ONLY,
                    afd.getStartOffset(), afd.getDeclaredLength());
        }
    }

    private static List<String> loadLabels(AssetManager assets) throws IOException {
        List<String> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(assets.open(LABELS_FILE), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String label = line.trim();
                if (!label.isEmpty()) {
                    list.add(label);
                }
            }
        }
        return list;
    }
}
