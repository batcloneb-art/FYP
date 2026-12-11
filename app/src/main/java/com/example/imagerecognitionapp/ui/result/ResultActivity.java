package com.example.imagerecognitionapp.ui.result;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import com.example.imagerecognitionapp.BaseActivity;
import com.example.imagerecognitionapp.R;
import com.example.imagerecognitionapp.data.Classifier;
import com.example.imagerecognitionapp.data.GardenObject;
import com.example.imagerecognitionapp.data.HistoryStore;
import com.example.imagerecognitionapp.data.LiteRtClassifier;
import com.example.imagerecognitionapp.data.ModelConfig;
import com.example.imagerecognitionapp.data.Prediction;
import com.example.imagerecognitionapp.ui.info.InfoActivity;
import com.example.imagerecognitionapp.util.ImageLoader;
import com.example.imagerecognitionapp.util.ImageUtils;
import com.example.imagerecognitionapp.util.Links;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ResultActivity extends BaseActivity {

    private static final String TAG = "ResultActivity";

    /** Returned to the home screen when the user wants to try another photo. */
    public static final String EXTRA_NEXT_ACTION = "next_action";
    public static final String ACTION_RETAKE = "retake";
    public static final String ACTION_CHOOSE_ANOTHER = "choose_another";

    // Candidates below this are not listed as possible matches
    private static final float MIN_CANDIDATE_THRESHOLD = 0.15f;

    private static final int PHOTO_SIZE = 1024;
    private static final int REFERENCE_SIZE = 512;
    private static final int THUMB_SIZE = 160;

    private Classifier classifier;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private static final String STATE_SELECTED = "selected";
    private static final String STATE_SAVED = "saved";

    private File photoFile;
    private List<Prediction> predictions = new ArrayList<>();
    @Nullable
    private Prediction selected;
    private boolean saved;

    // Restored after rotation, applied once the photo has been classified again
    private int restoreSelected = -1;
    private boolean restoreSaved;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        if (savedInstanceState != null) {
            restoreSelected = savedInstanceState.getInt(STATE_SELECTED, -1);
            restoreSaved = savedInstanceState.getBoolean(STATE_SAVED);
        }

        findViewById(R.id.btn_retake).setOnClickListener(v -> finishWith(ACTION_RETAKE));
        findViewById(R.id.btn_choose_another).setOnClickListener(v ->
                finishWith(ACTION_CHOOSE_ANOTHER));
        findViewById(R.id.btn_confirm).setOnClickListener(v -> saveToHistory());
        findViewById(R.id.btn_view_info).setOnClickListener(v -> {
            if (selected != null) {
                startActivity(InfoActivity.newIntent(this, selected.object.id));
            }
        });
        findViewById(R.id.btn_learn_more).setOnClickListener(v -> {
            if (selected != null) {
                Links.openLearnMore(this, selected.object.learnMoreUrl);
            }
        });
        findViewById(R.id.btn_search_web).setOnClickListener(v -> {
            if (selected != null) {
                Links.searchWeb(this, selected.object.name);
            }
        });
        findViewById(R.id.btn_share).setOnClickListener(v -> share());

        Uri imageUri = getIntent().getData();
        if (imageUri == null || imageUri.getPath() == null) {
            showUnreadable();
            return;
        }
        photoFile = new File(imageUri.getPath());
        classifyInBackground();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_SELECTED, selected == null ? -1 : predictions.indexOf(selected));
        outState.putBoolean(STATE_SAVED, saved);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.execute(() -> {
            if (classifier != null) {
                classifier.close();
                classifier = null;
            }
        });
        executor.shutdown();
    }

    private void classifyInBackground() {
        executor.execute(() -> {
            Bitmap photo;
            try {
                photo = ImageUtils.loadBitmap(photoFile, PHOTO_SIZE);
            } catch (IOException | RuntimeException e) {
                Log.w(TAG, "Could not load photo", e);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        showUnreadable();
                    }
                });
                return;
            }

            List<Prediction> results = new ArrayList<>();
            try {
                if (classifier == null) {
                    classifier = new LiteRtClassifier(this);
                }
                for (Prediction p : classifier.classify(photo)) {
                    // Skip classes that have no record yet, instead of crashing
                    if (p.object != null) {
                        results.add(p);
                    }
                }
            } catch (IOException | RuntimeException e) {
                Log.e(TAG, "Classification failed", e);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        ((ImageView) findViewById(R.id.iv_photo)).setImageBitmap(photo);
                        showClassificationFailed();
                    }
                });
                return;
            }

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                ((ImageView) findViewById(R.id.iv_photo)).setImageBitmap(photo);
                showPredictions(results);
            });
        });
    }

    private void showPredictions(List<Prediction> results) {
        predictions = results;
        findViewById(R.id.progress).setVisibility(View.GONE);
        Prediction top = results.isEmpty() ? null : results.get(0);

        // Threshold comes with the model (assets/config.json)
        if (top != null && top.confidence >= ModelConfig.get(this).confidenceThreshold) {
            select(top);
        } else {
            // Below the threshold: not recognised (US-05), but list any suitable
            // candidates straight away so the user can pick one (US-04)
            showNotRecognised();
            List<Prediction> candidates = new ArrayList<>();
            for (Prediction p : results) {
                if (p.confidence >= MIN_CANDIDATE_THRESHOLD && candidates.size() < 3) {
                    candidates.add(p);
                }
            }
            if (candidates.isEmpty()) {
                return;
            }
            showMatches(candidates);
        }

        if (restoreSelected >= 0 && restoreSelected < results.size()) {
            select(results.get(restoreSelected));
            if (restoreSaved) {
                saved = true;
                findViewById(R.id.btn_confirm).setEnabled(false);
            }
        }
        restoreSelected = -1;
    }

    private void showMatches(List<Prediction> predictions) {
        findViewById(R.id.layout_matches).setVisibility(View.VISIBLE);
        findViewById(R.id.layout_retry).setVisibility(View.VISIBLE);
        LinearLayout list = findViewById(R.id.list_matches);
        list.removeAllViews();

        LayoutInflater inflater = getLayoutInflater();
        for (Prediction p : predictions) {
            View row = inflater.inflate(R.layout.item_match, list, false);
            ((TextView) row.findViewById(R.id.tv_title)).setText(
                    getString(R.string.match_item, p.object.name, percent(p.confidence)));
            if (!TextUtils.isEmpty(p.object.referenceImage)) {
                ImageLoader.load(row.findViewById(R.id.iv_thumb), p.object.referenceImage,
                        () -> ImageUtils.loadAsset(getAssets(), p.object.referenceImage, THUMB_SIZE),
                        null);
            }
            row.setOnClickListener(v -> select(p));
            list.addView(row);
        }
    }

    private void select(Prediction prediction) {
        selected = prediction;
        saved = false;
        GardenObject object = prediction.object;

        findViewById(R.id.layout_result).setVisibility(View.VISIBLE);
        // A chosen match replaces the "Unrecognised Object" message
        findViewById(R.id.layout_not_recognised).setVisibility(View.GONE);
        ((TextView) findViewById(R.id.tv_name)).setText(object.name);
        ((TextView) findViewById(R.id.tv_confidence)).setText(
                getString(R.string.confidence, percent(prediction.confidence)));
        ((TextView) findViewById(R.id.tv_description)).setText(object.description);

        showReference(object);
        findViewById(R.id.btn_confirm).setEnabled(true);
    }

    private void showReference(GardenObject object) {
        ImageView referenceView = findViewById(R.id.iv_reference);
        View noImage = findViewById(R.id.tv_no_reference);
        TextView creditView = findViewById(R.id.tv_reference_credit);
        creditView.setText(object.referenceCredit);
        creditView.setVisibility(View.GONE);
        String path = object.referenceImage;
        if (TextUtils.isEmpty(path)) {
            referenceView.setTag(R.id.image_loader_key, null);
            referenceView.setVisibility(View.GONE);
            noImage.setVisibility(View.VISIBLE);
            return;
        }
        noImage.setVisibility(View.GONE);
        ImageLoader.load(referenceView, path,
                () -> ImageUtils.loadAsset(getAssets(), path, REFERENCE_SIZE),
                loaded -> {
                    referenceView.setVisibility(loaded ? View.VISIBLE : View.GONE);
                    noImage.setVisibility(loaded ? View.GONE : View.VISIBLE);
                    creditView.setVisibility(loaded && !TextUtils.isEmpty(object.referenceCredit)
                            ? View.VISIBLE : View.GONE);
                });
    }

    private void showNotRecognised() {
        String title = ModelConfig.get(this).unknownLabel;
        if (!TextUtils.isEmpty(title)) {
            ((TextView) findViewById(R.id.tv_not_recognised_title)).setText(title);
        }
        findViewById(R.id.progress).setVisibility(View.GONE);
        findViewById(R.id.layout_not_recognised).setVisibility(View.VISIBLE);
        findViewById(R.id.layout_retry).setVisibility(View.VISIBLE);
    }

    private void showUnreadable() {
        showNotRecognised();
        ((TextView) findViewById(R.id.tv_not_recognised_title)).setText(R.string.image_load_failed_title);
        ((TextView) findViewById(R.id.tv_not_recognised_message)).setText(R.string.image_load_failed);
        findViewById(R.id.tv_tips).setVisibility(View.GONE);
    }

    private void showClassificationFailed() {
        showNotRecognised();
        ((TextView) findViewById(R.id.tv_not_recognised_title)).setText(R.string.classification_failed_title);
        ((TextView) findViewById(R.id.tv_not_recognised_message)).setText(R.string.classification_failed);
        findViewById(R.id.tv_tips).setVisibility(View.GONE);
    }

    private void saveToHistory() {
        if (selected == null || saved) {
            return;
        }
        try {
            new HistoryStore(this).add(selected.object, photoFile);
            saved = true;
            findViewById(R.id.btn_confirm).setEnabled(false);
            Toast.makeText(this, R.string.saved_to_history, Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show();
        }
    }

    /** Shares the photo and a short message. GPS data was already removed after cropping. */
    private void share() {
        if (selected == null) {
            return;
        }
        GardenObject object = selected.object;
        String text = TextUtils.isEmpty(object.learnMoreUrl)
                ? getString(R.string.share_text, object.name)
                : getString(R.string.share_text_link, object.name, object.learnMoreUrl);
        Uri photoUri = FileProvider.getUriForFile(this,
                getPackageName() + ".fileprovider", photoFile);

        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("image/jpeg");
        send.putExtra(Intent.EXTRA_STREAM, photoUri);
        send.putExtra(Intent.EXTRA_TEXT, text);
        send.setClipData(ClipData.newRawUri(null, photoUri));
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(Intent.createChooser(send, getString(R.string.share)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show();
        }
    }

    private void finishWith(String action) {
        setResult(RESULT_OK, new Intent().putExtra(EXTRA_NEXT_ACTION, action));
        finish();
    }

    private static int percent(float confidence) {
        return Math.round(confidence * 100);
    }
}
