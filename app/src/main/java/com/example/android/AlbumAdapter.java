package com.example.android;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.model.Album;

import java.util.List;

/**
 * Adapter for displaying albums in a RecyclerView.
 */
public class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.AlbumViewHolder> {
    
    private List<Album> albums;
    private OnAlbumClickListener onAlbumClickListener;
    private OnRenameClickListener onRenameClickListener;
    private OnDeleteClickListener onDeleteClickListener;
    
    /**
     * Interface for handling album click events.
     */
    public interface OnAlbumClickListener {
        void onAlbumClick(Album album);
    }
    
    /**
     * Interface for handling rename click events.
     */
    public interface OnRenameClickListener {
        void onRenameClick(Album album);
    }
    
    /**
     * Interface for handling delete click events.
     */
    public interface OnDeleteClickListener {
        void onDeleteClick(Album album);
    }
    
    /**
     * ViewHolder for album items.
     */
    public static class AlbumViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewAlbumName;
        private final TextView textViewPhotoCount;
        private final ImageButton buttonRename;
        private final ImageButton buttonDelete;
        
        public AlbumViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewAlbumName = itemView.findViewById(R.id.textViewAlbumName);
            textViewPhotoCount = itemView.findViewById(R.id.textViewPhotoCount);
            buttonRename = itemView.findViewById(R.id.buttonRename);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
    
    /**
     * Constructs a new AlbumAdapter.
     * 
     * @param albums the list of albums to display
     */
    public AlbumAdapter(List<Album> albums) {
        this.albums = albums;
    }
    
    @NonNull
    @Override
    public AlbumViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_album, parent, false);
        return new AlbumViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull AlbumViewHolder holder, int position) {
        Album album = albums.get(position);
        
        holder.textViewAlbumName.setText(album.getName());
        
        int photoCount = album.getPhotoCount();
        String photoCountText = holder.itemView.getContext()
                .getString(R.string.photos_count, photoCount);
        holder.textViewPhotoCount.setText(photoCountText);
        
        // Set click listener for the entire item
        holder.itemView.setOnClickListener(v -> {
            if (onAlbumClickListener != null) {
                onAlbumClickListener.onAlbumClick(album);
            }
        });
        
        // Set click listener for rename button
        holder.buttonRename.setOnClickListener(v -> {
            if (onRenameClickListener != null) {
                onRenameClickListener.onRenameClick(album);
            }
        });
        
        // Set click listener for delete button
        holder.buttonDelete.setOnClickListener(v -> {
            if (onDeleteClickListener != null) {
                onDeleteClickListener.onDeleteClick(album);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return albums != null ? albums.size() : 0;
    }
    
    /**
     * Updates the list of albums and notifies the adapter.
     * 
     * @param albums the new list of albums
     */
    public void setAlbums(List<Album> albums) {
        this.albums = albums;
        notifyDataSetChanged();
    }
    
    /**
     * Sets the album click listener.
     * 
     * @param listener the listener to set
     */
    public void setOnAlbumClickListener(OnAlbumClickListener listener) {
        this.onAlbumClickListener = listener;
    }
    
    /**
     * Sets the rename click listener.
     * 
     * @param listener the listener to set
     */
    public void setOnRenameClickListener(OnRenameClickListener listener) {
        this.onRenameClickListener = listener;
    }
    
    /**
     * Sets the delete click listener.
     * 
     * @param listener the listener to set
     */
    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.onDeleteClickListener = listener;
    }
}

