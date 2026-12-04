package com.example.imagerecognitionapp.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.imagerecognitionapp.R;
import com.example.imagerecognitionapp.ui.auth.LoginActivity;
import com.example.imagerecognitionapp.ui.auth.RegisterActivity;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        view.findViewById(R.id.btn_log_in).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), LoginActivity.class)));
        view.findViewById(R.id.btn_register).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), RegisterActivity.class)));
        return view;
    }
}
