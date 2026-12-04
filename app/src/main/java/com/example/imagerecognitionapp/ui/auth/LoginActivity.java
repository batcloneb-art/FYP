package com.example.imagerecognitionapp.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;

import com.example.imagerecognitionapp.BaseActivity;
import com.example.imagerecognitionapp.R;

public class LoginActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText email = findViewById(R.id.input_email);
        EditText password = findViewById(R.id.input_password);

        findViewById(R.id.btn_forgot_password).setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));

        findViewById(R.id.btn_go_register).setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });

        findViewById(R.id.btn_submit).setOnClickListener(v -> {
            // Check every field so all errors show at once
            boolean valid = FormChecks.email(email);
            valid &= FormChecks.required(password);
            if (valid) {
                // TODO: sign in once the backend is set up
                comingSoon();
            }
        });
    }
}
