package com.example.imagerecognitionapp.ui.history;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.imagerecognitionapp.R;
import com.example.imagerecognitionapp.data.HistoryItem;
import com.example.imagerecognitionapp.util.ImageLoader;
import com.example.imagerecognitionapp.util.ImageUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    public interface Listener {
        void onOpen(HistoryItem item);

        void onDelete(HistoryItem item);

        void onSelectionChanged(boolean selecting, int selectedCount);
    }

    private static final int THUMB_SIZE = 160;

    private final List<HistoryItem> items = new ArrayList<>();
    private final Set<Long> selectedIds = new HashSet<>();
    private final Listener listener;
    private boolean selecting;

    public HistoryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<HistoryItem> newItems) {
        items.clear();
        items.addAll(newItems);
        Set<Long> validIds = new HashSet<>();
        for (HistoryItem item : newItems) {
            validIds.add(item.id);
        }
        selectedIds.retainAll(validIds);
        if (items.isEmpty()) {
            selecting = false;
        }
        notifyDataSetChanged();
        listener.onSelectionChanged(selecting, selectedIds.size());
    }

    public boolean isSelecting() {
        return selecting;
    }

    public Set<Long> getSelectedIds() {
        return Collections.unmodifiableSet(new HashSet<>(selectedIds));
    }

    public void setSelecting(boolean selecting) {
        this.selecting = selecting;
        if (!selecting) {
            selectedIds.clear();
        }
        notifyDataSetChanged();
        listener.onSelectionChanged(this.selecting, selectedIds.size());
    }

    private void toggleSelection(long id) {
        if (!selectedIds.remove(id)) {
            selectedIds.add(id);
        }
        notifyDataSetChanged();
        listener.onSelectionChanged(selecting, selectedIds.size());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryItem item = items.get(position);
        holder.name.setText(item.name);
        holder.date.setText(DateUtils.formatDateTime(holder.itemView.getContext(), item.timestamp,
                DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR
                        | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_ABBREV_MONTH));
        ImageLoader.load(holder.photo, item.imagePath,
                () -> ImageUtils.loadBitmap(new File(item.imagePath), THUMB_SIZE), null);

        holder.select.setVisibility(selecting ? View.VISIBLE : View.GONE);
        holder.select.setChecked(selectedIds.contains(item.id));
        holder.delete.setVisibility(selecting ? View.GONE : View.VISIBLE);

        holder.itemView.setOnClickListener(v -> {
            if (selecting) {
                toggleSelection(item.id);
            } else {
                listener.onOpen(item);
            }
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (!selecting) {
                selecting = true;
                selectedIds.clear();
                selectedIds.add(item.id);
                notifyDataSetChanged();
                listener.onSelectionChanged(true, selectedIds.size());
            } else {
                toggleSelection(item.id);
            }
            return true;
        });
        holder.delete.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final CheckBox select;
        final ImageView photo;
        final TextView name;
        final TextView date;
        final View delete;

        ViewHolder(View view) {
            super(view);
            select = view.findViewById(R.id.cb_select);
            photo = view.findViewById(R.id.iv_photo);
            name = view.findViewById(R.id.tv_name);
            date = view.findViewById(R.id.tv_date);
            delete = view.findViewById(R.id.btn_delete);
        }
    }
}
