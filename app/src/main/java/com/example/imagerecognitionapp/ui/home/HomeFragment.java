package com.example.imagerecognitionapp.ui.home;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.example.imagerecognitionapp.R;
import com.example.imagerecognitionapp.ui.result.ResultActivity;
import com.example.imagerecognitionapp.util.ImageUtils;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.io.IOException;

public class HomeFragment extends Fragment {

    private static final String TAG = "HomeFragment";

    // Reusing the same two files keeps the cache from filling up
    private static final String CAPTURE_FILE = "capture.jpg";
    private static final String CROPPED_FILE = "cropped.jpg";
    private static final int CROP_SIZE = 1024;

    private final ActivityResultLauncher<Uri> takePicture =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), saved -> {
                if (saved) {
                    startCrop(captureUri());
                }
            });

    private final ActivityResultLauncher<PickVisualMediaRequest> pickImage =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    startCrop(uri);
                }
            });

    private final ActivityResultLauncher<Intent> cropImage =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    this::onCropResult);

    private final ActivityResultLauncher<Intent> showResult =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    this::onResultClosed);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        view.findViewById(R.id.btn_take_photo).setOnClickListener(v -> takePhoto());
        view.findViewById(R.id.btn_choose_gallery).setOnClickListener(v -> choosePhoto());
        return view;
    }

    private void choosePhoto() {
        try {
            pickImage.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.no_app_found, Toast.LENGTH_SHORT).show();
        }
    }

    private void takePhoto() {
        try {
            takePicture.launch(captureUri());
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.no_camera_app, Toast.LENGTH_SHORT).show();
        }
    }

    /** Lets the user frame the object in a square, which is also the shape the model expects. */
    private void startCrop(Uri source) {
        UCrop.Options options = new UCrop.Options();
        options.setToolbarTitle(getString(R.string.crop_title));
        options.setToolbarColor(ContextCompat.getColor(requireContext(), R.color.theme_surface));
        options.setToolbarWidgetColor(
                ContextCompat.getColor(requireContext(), R.color.theme_on_surface));
        options.setCompressionFormat(Bitmap.CompressFormat.JPEG);
        options.setCompressionQuality(90);
        options.setHideBottomControls(true);

        Intent intent = UCrop.of(source, Uri.fromFile(imageFile(CROPPED_FILE)))
                .withAspectRatio(1, 1)
                .withMaxResultSize(CROP_SIZE, CROP_SIZE)
                .withOptions(options)
                .getIntent(requireContext());
        cropImage.launch(intent);
    }

    private void onCropResult(ActivityResult result) {
        imageFile(CAPTURE_FILE).delete();
        Intent data = result.getData();
        if (result.getResultCode() == Activity.RESULT_OK && data != null) {
            Uri cropped = UCrop.getOutput(data);
            if (cropped != null) {
                try {
                    // Gallery photos can carry GPS data; remove it before saving or sharing
                    ImageUtils.stripLocation(new File(cropped.getPath()));
                } catch (IOException e) {
                    Log.w(TAG, "Could not remove location data", e);
                }
                openResult(cropped);
            }
        } else if (result.getResultCode() == UCrop.RESULT_ERROR) {
            Log.e(TAG, "Crop failed", data != null ? UCrop.getError(data) : null);
            Toast.makeText(requireContext(), R.string.crop_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private File imageFile(String name) {
        File dir = new File(requireContext().getCacheDir(), "images");
        dir.mkdirs();
        return new File(dir, name);
    }

    private Uri captureUri() {
        return FileProvider.getUriForFile(requireContext(),
                requireContext().getPackageName() + ".fileprovider",
                imageFile(CAPTURE_FILE));
    }

    private void openResult(Uri imageUri) {
        Intent intent = new Intent(requireContext(), ResultActivity.class);
        intent.setData(imageUri);
        showResult.launch(intent);
    }

    private void onResultClosed(ActivityResult result) {
        Intent data = result.getData();
        if (result.getResultCode() != Activity.RESULT_OK || data == null) {
            return;
        }
        String next = data.getStringExtra(ResultActivity.EXTRA_NEXT_ACTION);
        if (ResultActivity.ACTION_RETAKE.equals(next)) {
            takePhoto();
        } else if (ResultActivity.ACTION_CHOOSE_ANOTHER.equals(next)) {
            choosePhoto();
        }
    }
}
