package com.example.medianotesapp;

import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.io.File;
import java.util.ArrayList;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.ViewHolder> {

    private ArrayList<Note> notesList;

    public NoteAdapter(ArrayList<Note> notesList) {
        this.notesList = notesList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Note currentNote = notesList.get(position);

        holder.tvTitle.setText(currentNote.title);
        holder.tvDesc.setText(currentNote.description);
        holder.tvDate.setText("Date: " + currentNote.date);

        // Set the text
        holder.tvPriority.setText("Priority: " + currentNote.priority);

        // --- NEW: Dynamic Priority Colors ---
        String priorityLevel = currentNote.priority.toLowerCase();
        switch (priorityLevel) {
            case "high":
                holder.tvPriority.setTextColor(Color.parseColor("#D32F2F")); // Material Red
                break;
            case "medium":
                holder.tvPriority.setTextColor(Color.parseColor("#F57C00")); // Material Amber/Orange
                break;
            case "low":
                holder.tvPriority.setTextColor(Color.parseColor("#388E3C")); // Material Green
                break;
            default:
                holder.tvPriority.setTextColor(Color.parseColor("#6C757D")); // Default Grey
                break;
        }

        // Load the image safely from internal storage
        if (!currentNote.imagePath.equals("No Image")) {
            File imgFile = new File(currentNote.imagePath);
            if (imgFile.exists()) {
                holder.ivImage.setImageURI(Uri.fromFile(imgFile));
            }
        } else {
            holder.ivImage.setImageResource(android.R.drawable.ic_menu_gallery); // Default icon
        }
    }

    @Override
    public int getItemCount() {
        return notesList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvDate, tvPriority;
        ImageView ivImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvItemTitle);
            tvDesc = itemView.findViewById(R.id.tvItemDesc);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            tvPriority = itemView.findViewById(R.id.tvItemPriority);
            ivImage = itemView.findViewById(R.id.ivItemImage);
        }
    }
}