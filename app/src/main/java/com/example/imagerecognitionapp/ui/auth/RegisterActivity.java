package com.example.imagerecognitionapp.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import com.example.imagerecognitionapp.BaseActivity;
import com.example.imagerecognitionapp.R;

public class RegisterActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText name = findViewById(R.id.input_name);
        EditText email = findViewById(R.id.input_email);
        EditText password = findViewById(R.id.input_password);
        EditText confirm = findViewById(R.id.input_confirm_password);
        CheckBox consent = findViewById(R.id.cb_privacy_consent);

        findViewById(R.id.btn_go_login).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        findViewById(R.id.btn_submit).setOnClickListener(v -> {
            // Check every field so all errors show at once
            boolean valid = FormChecks.required(name);
            valid &= FormChecks.email(email);
            valid &= FormChecks.newPassword(password);
            valid &= FormChecks.matches(confirm, password);
            if (!consent.isChecked()) {
                Toast.makeText(this, R.string.error_privacy_consent, Toast.LENGTH_SHORT).show();
                valid = false;
            }
            if (valid) {
                // TODO: create the account once the backend is set up
                comingSoon();
            }
        });
    }
}
