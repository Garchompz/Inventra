package com.example.inventra;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.bumptech.glide.Glide;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.ImageView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private List<HistoryItem> list;
    private List<HistoryItem> originalList;

    public HistoryAdapter(List<HistoryItem> list) {
        this.list = list;
        this.originalList = new ArrayList<>(list);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.history_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryItem item = list.get(position);

        holder.action.setText(item.action);
        holder.item.setText(item.name + " (" + item.itemId + ")");
        holder.person.setText("By: " + item.personName);

        SimpleDateFormat sdf =
                new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
        if (item.timeStamp != null) {
            holder.date.setText(sdf.format(item.timeStamp.toDate()));
        } else {
            holder.date.setText("-");
        }

        // Color
        if ("BORROW".equals(item.action)) {
            holder.action.setTextColor(0xFFC62828);
        } else {
            holder.action.setTextColor(0xFF2E7D32);
        }

        Glide.with(holder.image.getContext())
                .load(item.imageUrl)
                .placeholder(R.drawable.img_no_image)
                .error(R.drawable.img_no_image)
                .centerCrop()
                .into(holder.image);
    }

    public void filter(String query, String actionFilter) {
        list.clear();

        for (HistoryItem item : originalList) {
            boolean matchesSearch =
                    (item.name != null && item.name.toLowerCase().contains(query.toLowerCase())) ||
                            (item.itemId != null && item.itemId.toLowerCase().contains(query.toLowerCase()));

            boolean matchesAction =
                    actionFilter.equals("ALL") ||
                            (item.action != null && item.action.equalsIgnoreCase(actionFilter));

            if (matchesSearch && matchesAction) {
                list.add(item);
            }
        }

        notifyDataSetChanged();
    }



    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView image;
        TextView action, item, person, date;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.imgHistory);
            action = itemView.findViewById(R.id.txtAction);
            item = itemView.findViewById(R.id.txtItem);
            person = itemView.findViewById(R.id.txtPerson);
            date = itemView.findViewById(R.id.txtDate);
        }
    }
}