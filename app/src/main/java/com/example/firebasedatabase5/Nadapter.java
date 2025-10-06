package com.example.firebasedatabase5;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class Nadapter extends RecyclerView.Adapter<Nadapter.ViewHolder> {
    private List<Notes> list;
    private Context context;
    private DeleteListner deleteListner;
    private OnNoteClickListener noteClickListener;

    public interface OnNoteClickListener {
        void onNoteClick(Notes note);
    }

    public Nadapter(List<Notes> list, Context context, DeleteListner deleteListner) {
        this.list = list;
        this.context = context;
        this.deleteListner = deleteListner;
        if (context instanceof OnNoteClickListener) {
            this.noteClickListener = (OnNoteClickListener) context;
        }
    }

    @NonNull
    @Override
    public Nadapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.custom, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Nadapter.ViewHolder holder, int position) {
        Notes note = list.get(position);
        
        holder.title.setText(note.getTitle());
        holder.content.setText(note.getPreview());
        holder.timestamp.setText(note.getRelativeTimestamp());

        // Set card background color if specified
        if (note.getColor() != 0) {
            holder.cardView.setCardBackgroundColor(note.getColor());
        }

        // Set click listener for the entire card
        holder.cardView.setOnClickListener(v -> {
            if (noteClickListener != null) {
                noteClickListener.onNoteClick(note);
            }
        });

        // Edit button click listener
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(holder.btnEdit.getContext(), UpdateActivity.class);
            intent.putExtra("key", note.getKey());
            intent.putExtra("title", note.getTitle());
            intent.putExtra("content", note.getContent());
            holder.itemView.getContext().startActivity(intent);
        });

        // Delete button click listener
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListner != null) {
                deleteListner.onDelete(note.getKey());
            }
        });

        // Add ripple effect and animation
        holder.cardView.setClickable(true);
        holder.cardView.setFocusable(true);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void updateList(List<Notes> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, content, timestamp;
        MaterialButton btnEdit, btnDelete;
        MaterialCardView cardView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTitle);
            content = itemView.findViewById(R.id.tvContent);
            timestamp = itemView.findViewById(R.id.tvTimestamp);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            cardView = itemView.findViewById(R.id.cardView);
        }
    }
}
