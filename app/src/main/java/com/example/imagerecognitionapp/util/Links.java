package com.example.imagerecognitionapp.util;

import android.app.SearchManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import android.widget.Toast;

import com.example.imagerecognitionapp.R;

/** Opening Learn More links and web searches in other apps. */
public final class Links {

    private Links() {
    }

    public static void openLearnMore(Context context, String url) {
        if (TextUtils.isEmpty(url)) {
            Toast.makeText(context, R.string.no_link, Toast.LENGTH_SHORT).show();
            return;
        }
        Uri uri = Uri.parse(url.trim());
        String scheme = uri.getScheme();
        if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) {
            Toast.makeText(context, R.string.no_link, Toast.LENGTH_SHORT).show();
            return;
        }
        start(context, new Intent(Intent.ACTION_VIEW, uri));
    }

    public static void searchWeb(Context context, String query) {
        Intent intent = new Intent(Intent.ACTION_WEB_SEARCH);
        intent.putExtra(SearchManager.QUERY, query);
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            // Some phones have no app for web searches, so open the search in the browser
            Uri url = Uri.parse("https://www.google.com/search").buildUpon()
                    .appendQueryParameter("q", query)
                    .build();
            start(context, new Intent(Intent.ACTION_VIEW, url));
        }
    }

    private static void start(Context context, Intent intent) {
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.no_app_found, Toast.LENGTH_SHORT).show();
        }
    }
}
