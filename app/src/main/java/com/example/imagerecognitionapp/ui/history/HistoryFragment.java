package com.example.imagerecognitionapp.ui.history;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.imagerecognitionapp.R;
import com.example.imagerecognitionapp.data.HistoryItem;
import com.example.imagerecognitionapp.data.HistoryStore;
import com.example.imagerecognitionapp.ui.info.InfoActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class HistoryFragment extends Fragment implements HistoryAdapter.Listener {

    private HistoryStore store;
    private HistoryAdapter adapter;
    private View emptyView;
    private View headerView;
    private TextView selectedCountView;
    private Button selectToggleButton;
    private Button deleteSelectedButton;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);
        store = new HistoryStore(requireContext());
        adapter = new HistoryAdapter(this);
        emptyView = view.findViewById(R.id.tv_empty);
        headerView = view.findViewById(R.id.layout_header);
        selectedCountView = view.findViewById(R.id.tv_selected_count);
        selectToggleButton = view.findViewById(R.id.btn_select_toggle);
        deleteSelectedButton = view.findViewById(R.id.btn_delete_selected);

        selectToggleButton.setOnClickListener(v -> adapter.setSelecting(!adapter.isSelecting()));
        deleteSelectedButton.setOnClickListener(v -> confirmDeleteSelected());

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
        List<HistoryItem> items = store.getAll();
        headerView.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
        emptyView.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.setItems(items);
    }

    @Override
    public void onOpen(HistoryItem item) {
        startActivity(InfoActivity.newIntent(requireContext(), item.objectId));
    }

    @Override
    public void onDelete(HistoryItem item) {
        confirmDelete(Collections.singleton(item.id));
    }

    @Override
    public void onSelectionChanged(boolean selecting, int selectedCount) {
        if (selecting) {
            selectedCountView.setText(getString(R.string.selected_count, selectedCount));
            selectToggleButton.setText(R.string.cancel);
            deleteSelectedButton.setVisibility(View.VISIBLE);
            deleteSelectedButton.setEnabled(selectedCount > 0);
        } else {
            selectedCountView.setText("");
            selectToggleButton.setText(R.string.select);
            deleteSelectedButton.setVisibility(View.GONE);
        }
    }

    private void confirmDeleteSelected() {
        Set<Long> ids = adapter.getSelectedIds();
        if (!ids.isEmpty()) {
            confirmDelete(ids);
        }
    }

    private void confirmDelete(Collection<Long> ids) {
        int count = ids.size();
        String title = count == 1
                ? getString(R.string.delete_history_title)
                : getString(R.string.delete_selected_title, count);
        String message = count == 1
                ? getString(R.string.delete_history_message)
                : getString(R.string.delete_selected_message);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> delete(ids))
                .show();
    }

    private void delete(Collection<Long> ids) {
        try {
            store.delete(ids);
            adapter.setSelecting(false);
            Toast.makeText(requireContext(), R.string.deleted, Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(requireContext(), R.string.delete_failed, Toast.LENGTH_SHORT).show();
        }
        reload();
    }
}
