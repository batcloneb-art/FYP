package com.example.imagerecognitionapp.ui.checklist;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.imagerecognitionapp.R;
import com.example.imagerecognitionapp.data.GardenObject;
import com.example.imagerecognitionapp.data.HistoryStore;
import com.example.imagerecognitionapp.data.ObjectRepository;
import com.example.imagerecognitionapp.ui.info.InfoActivity;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Discovery checklist. Progress comes from saved history, so deleting history updates it. */
public class ChecklistFragment extends Fragment {

    private ChecklistAdapter adapter;
    private TextView progressText;
    private LinearProgressIndicator progressBar;
    private TextView message;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_checklist, container, false);
        progressText = view.findViewById(R.id.tv_progress);
        progressBar = view.findViewById(R.id.progress_bar);
        message = view.findViewById(R.id.tv_message);

        adapter = new ChecklistAdapter(object ->
                startActivity(InfoActivity.newIntent(requireContext(), object.id)));
        RecyclerView list = view.findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        List<GardenObject> objects = ObjectRepository.getAll(requireContext());

        // Only count history entries whose object is still in the list
        Set<String> found = new HashSet<>();
        Set<String> savedIds = new HistoryStore(requireContext()).foundObjectIds();
        for (GardenObject object : objects) {
            if (savedIds.contains(object.id)) {
                found.add(object.id);
            }
        }

        adapter.setData(objects, found);
        progressText.setText(getString(R.string.checklist_progress, found.size(), objects.size()));
        progressBar.setMax(Math.max(1, objects.size()));
        progressBar.setProgress(found.size());

        if (objects.isEmpty()) {
            message.setText(R.string.checklist_no_objects);
            message.setVisibility(View.VISIBLE);
        } else if (found.isEmpty()) {
            message.setText(R.string.checklist_none_found);
            message.setVisibility(View.VISIBLE);
        } else {
            message.setVisibility(View.GONE);
        }
    }
}
