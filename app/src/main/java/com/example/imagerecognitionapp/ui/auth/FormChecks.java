package com.example.imagerecognitionapp.ui.auth;

import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;

import com.example.imagerecognitionapp.R;

/** Simple input checks shared by the login and register screens. Each one shows its own error. */
final class FormChecks {

    static final int MIN_PASSWORD_LENGTH = 8;

    private FormChecks() {
    }

    static boolean required(EditText field) {
        if (TextUtils.isEmpty(text(field))) {
            field.setError(field.getContext().getString(R.string.error_required));
            return false;
        }
        return true;
    }

    static boolean email(EditText field) {
        if (!required(field)) {
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(text(field)).matches()) {
            field.setError(field.getContext().getString(R.string.error_email));
            return false;
        }
        return true;
    }

    static boolean newPassword(EditText field) {
        if (!required(field)) {
            return false;
        }
        if (field.getText().length() < MIN_PASSWORD_LENGTH) {
            field.setError(field.getContext().getString(R.string.error_password_length));
            return false;
        }
        return true;
    }

    static boolean matches(EditText confirm, EditText password) {
        if (!required(confirm)) {
            return false;
        }
        if (!confirm.getText().toString().equals(password.getText().toString())) {
            confirm.setError(confirm.getContext().getString(R.string.error_password_match));
            return false;
        }
        return true;
    }

    static String text(EditText field) {
        return field.getText().toString().trim();
    }
}
