package com.example.imagerecognitionapp.util;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;

import androidx.annotation.WorkerThread;
import androidx.exifinterface.media.ExifInterface;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class ImageUtils {

    private static final String[] LOCATION_TAGS = {
            ExifInterface.TAG_GPS_LATITUDE, ExifInterface.TAG_GPS_LATITUDE_REF,
            ExifInterface.TAG_GPS_LONGITUDE, ExifInterface.TAG_GPS_LONGITUDE_REF,
            ExifInterface.TAG_GPS_ALTITUDE, ExifInterface.TAG_GPS_ALTITUDE_REF,
            ExifInterface.TAG_GPS_TIMESTAMP, ExifInterface.TAG_GPS_DATESTAMP,
            ExifInterface.TAG_GPS_PROCESSING_METHOD, ExifInterface.TAG_GPS_AREA_INFORMATION,
            ExifInterface.TAG_GPS_SPEED, ExifInterface.TAG_GPS_SPEED_REF,
            ExifInterface.TAG_GPS_IMG_DIRECTION, ExifInterface.TAG_GPS_IMG_DIRECTION_REF,
            ExifInterface.TAG_GPS_DEST_LATITUDE, ExifInterface.TAG_GPS_DEST_LATITUDE_REF,
            ExifInterface.TAG_GPS_DEST_LONGITUDE, ExifInterface.TAG_GPS_DEST_LONGITUDE_REF,
    };

    /** Opens a fresh stream each time, since decoding needs to read the image more than once. */
    private interface StreamOpener {
        InputStream open() throws IOException;
    }

    private ImageUtils() {
    }

    /**
     * Decodes the image scaled down so its longest side is at most maxSize pixels,
     * turned the right way up according to its EXIF orientation.
     */
    @WorkerThread
    public static Bitmap loadBitmap(File file, int maxSize) throws IOException {
        return decode(() -> new FileInputStream(file), maxSize);
    }

    /** Loads an image bundled in assets/, e.g. an object's reference image. */
    @WorkerThread
    public static Bitmap loadAsset(AssetManager assets, String path, int maxSize)
            throws IOException {
        return decode(() -> assets.open(path), maxSize);
    }

    private static Bitmap decode(StreamOpener opener, int maxSize) throws IOException {
        // First pass reads only the size
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = opener.open()) {
            BitmapFactory.decodeStream(in, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw new IOException("Not a supported image");
        }

        // Decode at the smallest power-of-two size that is still at least maxSize
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 1;
        int longest = Math.max(bounds.outWidth, bounds.outHeight);
        while (longest / (options.inSampleSize * 2) >= maxSize) {
            options.inSampleSize *= 2;
        }
        Bitmap bitmap;
        try (InputStream in = opener.open()) {
            bitmap = BitmapFactory.decodeStream(in, null, options);
        }
        if (bitmap == null) {
            throw new IOException("Could not decode image");
        }

        Matrix matrix = orientationMatrix(opener);
        float scale = Math.min(1f, (float) maxSize / Math.max(bitmap.getWidth(), bitmap.getHeight()));
        if (scale < 1f) {
            matrix.postScale(scale, scale);
        }
        if (matrix.isIdentity()) {
            return bitmap;
        }
        Bitmap result = Bitmap.createBitmap(bitmap, 0, 0,
                bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        if (result != bitmap) {
            bitmap.recycle();
        }
        return result;
    }

    private static Matrix orientationMatrix(StreamOpener opener) {
        Matrix matrix = new Matrix();
        try (InputStream in = opener.open()) {
            ExifInterface exif = new ExifInterface(in);
            matrix.setRotate(exif.getRotationDegrees());
            if (exif.isFlipped()) {
                matrix.postScale(-1, 1);
            }
        } catch (IOException | RuntimeException e) {
            // No readable EXIF data (e.g. some PNGs): leave the image as it is
        }
        return matrix;
    }

    /** Removes GPS data so saved and shared photos don't reveal where they were taken. */
    public static void stripLocation(File jpeg) throws IOException {
        ExifInterface exif = new ExifInterface(jpeg);
        for (String tag : LOCATION_TAGS) {
            exif.setAttribute(tag, null);
        }
        exif.saveAttributes();
    }
}
