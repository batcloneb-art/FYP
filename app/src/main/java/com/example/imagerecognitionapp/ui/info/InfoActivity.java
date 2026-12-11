package com.example.imagerecognitionapp.ui.info;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.StringRes;

import com.example.imagerecognitionapp.BaseActivity;
import com.example.imagerecognitionapp.R;
import com.example.imagerecognitionapp.data.GardenObject;
import com.example.imagerecognitionapp.data.ObjectRepository;
import com.example.imagerecognitionapp.util.ImageLoader;
import com.example.imagerecognitionapp.util.ImageUtils;
import com.example.imagerecognitionapp.util.Links;

public class InfoActivity extends BaseActivity {

    private static final String EXTRA_OBJECT_ID = "object_id";
    private static final int REFERENCE_SIZE = 1024;

    public static Intent newIntent(Context context, String objectId) {
        return new Intent(context, InfoActivity.class).putExtra(EXTRA_OBJECT_ID, objectId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_info);

        String id = getIntent().getStringExtra(EXTRA_OBJECT_ID);
        GardenObject object = id == null ? null : ObjectRepository.get(this, id);
        if (object == null) {
            findViewById(R.id.layout_content).setVisibility(View.GONE);
            findViewById(R.id.tv_unavailable).setVisibility(View.VISIBLE);
            return;
        }

        ((TextView) findViewById(R.id.tv_name)).setText(object.name);
        setField(R.id.tv_scientific_name, R.string.label_scientific_name, object.scientificName);
        setField(R.id.tv_category, R.string.label_category, object.category);
        setField(R.id.tv_location, R.string.label_location, object.location);
        setField(R.id.tv_description, 0, object.description);
        setField(R.id.tv_facts, R.string.label_facts, object.facts);
        showReferenceImage(object.referenceImage, object.referenceCredit);

        findViewById(R.id.btn_learn_more).setOnClickListener(v ->
                Links.openLearnMore(this, object.learnMoreUrl));
        findViewById(R.id.btn_search_web).setOnClickListener(v ->
                Links.searchWeb(this, object.name));
    }

    /** Shows "Label: value", or hides the line when there is no value. */
    private void setField(int viewId, @StringRes int labelRes, String value) {
        TextView view = findViewById(viewId);
        if (TextUtils.isEmpty(value)) {
            view.setVisibility(View.GONE);
            return;
        }
        if (labelRes == 0) {
            view.setText(value);
            return;
        }
        SpannableStringBuilder text = new SpannableStringBuilder(getString(labelRes));
        text.setSpan(new StyleSpan(Typeface.BOLD), 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.append('\n').append(value);
        view.setText(text);
    }

    private void showReferenceImage(String path, String credit) {
        ImageView imageView = findViewById(R.id.iv_reference);
        View noImage = findViewById(R.id.tv_no_reference);
        TextView creditView = findViewById(R.id.tv_reference_credit);
        creditView.setText(credit);
        if (TextUtils.isEmpty(path)) {
            imageView.setVisibility(View.GONE);
            return;
        }
        noImage.setVisibility(View.GONE);
        ImageLoader.load(imageView, path,
                () -> ImageUtils.loadAsset(getAssets(), path, REFERENCE_SIZE),
                loaded -> {
                    imageView.setVisibility(loaded ? View.VISIBLE : View.GONE);
                    noImage.setVisibility(loaded ? View.GONE : View.VISIBLE);
                    creditView.setVisibility(loaded && !TextUtils.isEmpty(credit)
                            ? View.VISIBLE : View.GONE);
                });
    }
}
