package com.example.imagerecognitionapp.util;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.annotation.WorkerThread;

import com.example.imagerecognitionapp.R;

import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/** Decodes images off the main thread and puts them into an ImageView. */
public final class ImageLoader {

    public interface Source {
        @WorkerThread
        Bitmap load() throws IOException;
    }

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ImageLoader() {
    }

    /**
     * @param key identifies the image, so a recycled list row doesn't show an old image
     * @param onDone called on the main thread with true if the image loaded, may be null
     */
    public static void load(ImageView view, Object key, Source source,
                            @Nullable Consumer<Boolean> onDone) {
        view.setTag(R.id.image_loader_key, key);
        view.setImageDrawable(null);
        EXECUTOR.execute(() -> {
            Bitmap bitmap;
            try {
                bitmap = source.load();
            } catch (IOException | RuntimeException e) {
                bitmap = null;
            }
            Bitmap result = bitmap;
            MAIN.post(() -> {
                if (!Objects.equals(view.getTag(R.id.image_loader_key), key)) {
                    return;
                }
                view.setImageBitmap(result);
                if (onDone != null) {
                    onDone.accept(result != null);
                }
            });
        });
    }
}
