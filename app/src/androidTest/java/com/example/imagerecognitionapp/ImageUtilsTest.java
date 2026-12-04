package com.example.imagerecognitionapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.graphics.Bitmap;

import androidx.exifinterface.media.ExifInterface;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.imagerecognitionapp.util.ImageUtils;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

@RunWith(AndroidJUnit4.class)
public class ImageUtilsTest {

    @Test
    public void stripLocation_removesGpsTags() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        File jpeg = new File(context.getCacheDir(), "gps_test.jpg");
        Bitmap bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888);
        try (OutputStream out = new FileOutputStream(jpeg)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
        }

        ExifInterface exif = new ExifInterface(jpeg);
        exif.setLatLong(1.3138, 103.8159);
        exif.setAttribute(ExifInterface.TAG_MAKE, "TestMake");
        exif.saveAttributes();
        assertNotNull(new ExifInterface(jpeg).getLatLong());

        ImageUtils.stripLocation(jpeg);

        ExifInterface result = new ExifInterface(jpeg);
        assertNull(result.getLatLong());
        assertNull(result.getAttribute(ExifInterface.TAG_GPS_LATITUDE));
        assertNull(result.getAttribute(ExifInterface.TAG_GPS_LONGITUDE));
        // Other EXIF data is left alone
        assertNotNull(result.getAttribute(ExifInterface.TAG_MAKE));
        jpeg.delete();
    }

    @Test
    public void loadBitmap_scalesDownToMaxSize() throws Exception {
        File jpeg = writeJpeg("large_test.jpg", 3000, 2000);

        Bitmap loaded = ImageUtils.loadBitmap(jpeg, 1024);

        assertEquals(1024, loaded.getWidth());
        assertEquals(683, loaded.getHeight());
        jpeg.delete();
    }

    @Test
    public void loadBitmap_appliesExifRotation() throws Exception {
        File jpeg = writeJpeg("rotated_test.jpg", 200, 100);
        ExifInterface exif = new ExifInterface(jpeg);
        exif.setAttribute(ExifInterface.TAG_ORIENTATION,
                String.valueOf(ExifInterface.ORIENTATION_ROTATE_90));
        exif.saveAttributes();

        Bitmap loaded = ImageUtils.loadBitmap(jpeg, 1024);

        assertEquals(100, loaded.getWidth());
        assertEquals(200, loaded.getHeight());
        jpeg.delete();
    }

    private static File writeJpeg(String name, int width, int height) throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        File jpeg = new File(context.getCacheDir(), name);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        try (OutputStream out = new FileOutputStream(jpeg)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
        }
        return jpeg;
    }
}
