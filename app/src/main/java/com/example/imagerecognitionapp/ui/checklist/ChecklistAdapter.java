package com.example.imagerecognitionapp.ui.checklist;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.imagerecognitionapp.R;
import com.example.imagerecognitionapp.data.GardenObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class ChecklistAdapter extends RecyclerView.Adapter<ChecklistAdapter.ViewHolder> {

    private final List<GardenObject> objects = new ArrayList<>();
    private final Set<String> foundIds = new HashSet<>();
    private final Consumer<GardenObject> onClick;

    public ChecklistAdapter(Consumer<GardenObject> onClick) {
        this.onClick = onClick;
    }

    public void setData(List<GardenObject> newObjects, Set<String> newFoundIds) {
        objects.clear();
        objects.addAll(newObjects);
        foundIds.clear();
        foundIds.addAll(newFoundIds);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_checklist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GardenObject object = objects.get(position);
        holder.found.setChecked(foundIds.contains(object.id));
        holder.name.setText(object.name);
        holder.category.setText(object.category);
        holder.category.setVisibility(TextUtils.isEmpty(object.category) ? View.GONE : View.VISIBLE);
        holder.itemView.setOnClickListener(v -> onClick.accept(object));
    }

    @Override
    public int getItemCount() {
        return objects.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final CheckBox found;
        final TextView name;
        final TextView category;

        ViewHolder(View view) {
            super(view);
            found = view.findViewById(R.id.cb_found);
            name = view.findViewById(R.id.tv_name);
            category = view.findViewById(R.id.tv_category);
        }
    }
}
