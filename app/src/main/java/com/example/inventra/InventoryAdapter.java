package com.example.inventra;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.example.inventra.Item;
import com.example.inventra.ItemDetailActivity;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ViewHolder> {

    private List<Item> originalList;   // full data
    private List<Item> filteredList;   // filtered data

    public InventoryAdapter(List<Item> itemList) {
        this.originalList = new ArrayList<>(itemList);
        this.filteredList = new ArrayList<>(itemList);
    }

    public void setItems(List<Item> items) {
        originalList.clear();
        originalList.addAll(items);

        filteredList.clear();
        filteredList.addAll(items);

        notifyDataSetChanged();
    }

    public boolean isEmpty() {
        return filteredList.isEmpty();
    }


    public void filter(String query, String statusFilter) {
        filteredList.clear();

        for (Item item : originalList) {
            boolean matchesQuery =
                    (item.getName() != null && item.getName().toLowerCase().contains(query.toLowerCase())) ||
                            (item.getItemId() != null && item.getItemId().toLowerCase().contains(query.toLowerCase()));

            boolean matchesStatus =
                    statusFilter.equals("ALL") ||
                            (item.getStatus() != null && item.getStatus().equalsIgnoreCase(statusFilter));

            if (matchesQuery && matchesStatus) {
                filteredList.add(item);
            }
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inventory, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Item item = filteredList.get(position);

        holder.name.setText(item.getName());
        holder.itemId.setText("ID: " + item.getItemId());
        holder.category.setText("Category: " + item.getCategory());

        String status = item.getStatus() != null ? item.getStatus().trim().toLowerCase() : "";
        holder.status.setText(
                !status.isEmpty() ? status.substring(0,1).toUpperCase() + status.substring(1) : ""
        );

        holder.status.setTextColor(
                status.equals("available")
                        ? 0xFF2E7D32   // green
                        : 0xFFC62828   // red
        );

        SimpleDateFormat sdf =
                new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

        String registered =
                item.getRegisteredAt() != null
                        ? sdf.format(item.getRegisteredAt().toDate())
                        : "-";

        String returned =
                item.getLastReturnAt() != null
                        ? sdf.format(item.getLastReturnAt().toDate())
                        : "-";

        holder.dates.setText(
                "Registered: " + registered + "\nLast Return: " + returned
        );

        String imageUrl = item.getImageUrl();

        Glide.with(holder.image.getContext())
                .load(imageUrl)
                .placeholder(R.drawable.img_no_image)
                .error(R.drawable.img_no_image)
                .centerCrop()
                .into(holder.image);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ItemDetailActivity.class);

            intent.putExtra("docId", item.getDocId());
            intent.putExtra("name", item.getName());
            intent.putExtra("id", item.getItemId());
            intent.putExtra("category", item.getCategory());
            intent.putExtra("status", item.getStatus());
            intent.putExtra("imageUrl", item.getImageUrl());
            if (item.getRegisteredAt() != null) {
                intent.putExtra("registeredAt", item.getRegisteredAt().toDate().getTime());
            }

            if (item.getLastReturnAt() != null) {
                intent.putExtra("lastReturnAt", item.getLastReturnAt().toDate().getTime());
            }


            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView image;
        TextView name, itemId, category, status, dates;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.itemImage);
            name = itemView.findViewById(R.id.itemName);
            itemId = itemView.findViewById(R.id.itemId);
            category = itemView.findViewById(R.id.itemCategory);
            status = itemView.findViewById(R.id.itemStatus);
            dates = itemView.findViewById(R.id.itemDates);
        }
    }
}