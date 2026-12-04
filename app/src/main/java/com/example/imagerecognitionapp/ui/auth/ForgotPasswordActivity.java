package com.example.imagerecognitionapp.ui.auth;

import android.os.Bundle;
import android.widget.EditText;

import com.example.imagerecognitionapp.BaseActivity;
import com.example.imagerecognitionapp.R;

public class ForgotPasswordActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        EditText email = findViewById(R.id.input_email);

        findViewById(R.id.btn_submit).setOnClickListener(v -> {
            if (FormChecks.email(email)) {
                // TODO: send password reset email once the backend is set up
                comingSoon();
            }
        });
    }
}
