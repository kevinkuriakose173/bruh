package com.example.android;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.model.Photo;
import com.example.android.model.Tag;

import java.io.FileInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Adapter for displaying search results in a RecyclerView.
 * Reuses item_photo.xml layout.
 */
public class SearchResultAdapter extends RecyclerView.Adapter<SearchResultAdapter.PhotoViewHolder> {
    
    private List<Photo> photos;
    private OnPhotoClickListener onPhotoClickListener;
    private android.content.ContentResolver contentResolver;
    
    private static final int THUMBNAIL_SIZE = 120;
    
    /**
     * Interface for handling photo click events.
     */
    public interface OnPhotoClickListener {
        void onPhotoClick(Photo photo);
    }
    
    /**
     * ViewHolder for photo items.
     */
    public static class PhotoViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageViewThumbnail;
        private final TextView textViewCaption;
        private final TextView textViewDate;
        private final TextView textViewTags;
        
        public PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewThumbnail = itemView.findViewById(R.id.imageViewThumbnail);
            textViewCaption = itemView.findViewById(R.id.textViewCaption);
            textViewDate = itemView.findViewById(R.id.textViewDate);
            textViewTags = itemView.findViewById(R.id.textViewTags);
            
            // Hide delete button for search results
            View deleteButton = itemView.findViewById(R.id.buttonDelete);
            if (deleteButton != null) {
                deleteButton.setVisibility(View.GONE);
            }
        }
    }
    
    /**
     * Constructs a new SearchResultAdapter.
     * 
     * @param photos the set of photos to display
     * @param contentResolver the ContentResolver for loading images
     */
    public SearchResultAdapter(Set<Photo> photos, android.content.ContentResolver contentResolver) {
        this.photos = new ArrayList<>(photos);
        this.contentResolver = contentResolver;
    }
    
    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_photo, parent, false);
        return new PhotoViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        Photo photo = photos.get(position);
        
        // Load thumbnail
        loadThumbnail(holder.imageViewThumbnail, photo.getFilePath());
        
        // Set caption
        String caption = photo.getCaption();
        if (caption == null || caption.trim().isEmpty()) {
            // Use filename if no caption
            String filePath = photo.getFilePath();
            if (filePath != null) {
                int lastSlash = Math.max(filePath.lastIndexOf('/'), filePath.lastIndexOf('\\'));
                if (lastSlash >= 0 && lastSlash < filePath.length() - 1) {
                    caption = filePath.substring(lastSlash + 1);
                } else {
                    caption = filePath;
                }
            } else {
                caption = "Photo";
            }
        }
        holder.textViewCaption.setText(caption);
        
        // Set date
        LocalDateTime dateTaken = photo.getDateTaken();
        if (dateTaken != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            holder.textViewDate.setText(dateTaken.format(formatter));
        } else {
            holder.textViewDate.setText("");
        }
        
        // Set tags (only person and location)
        List<Tag> tags = photo.getTags();
        if (tags != null && !tags.isEmpty()) {
            List<Tag> filteredTags = new ArrayList<>();
            for (Tag tag : tags) {
                String tagName = tag.getName();
                if (tagName != null && (tagName.equalsIgnoreCase("person") || 
                                        tagName.equalsIgnoreCase("location"))) {
                    filteredTags.add(tag);
                }
            }
            
            if (!filteredTags.isEmpty()) {
                StringBuilder tagsText = new StringBuilder("Tags: ");
                for (int i = 0; i < filteredTags.size() && i < 3; i++) {
                    if (i > 0) tagsText.append(", ");
                    Tag tag = filteredTags.get(i);
                    tagsText.append(tag.getName()).append("=").append(tag.getValue());
                }
                if (filteredTags.size() > 3) {
                    tagsText.append("...");
                }
                holder.textViewTags.setText(tagsText.toString());
            } else {
                holder.textViewTags.setText("");
            }
        } else {
            holder.textViewTags.setText("");
        }
        
        // Set click listener for the entire item
        holder.itemView.setOnClickListener(v -> {
            if (onPhotoClickListener != null) {
                onPhotoClickListener.onPhotoClick(photo);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return photos != null ? photos.size() : 0;
    }
    
    /**
     * Updates the list of photos and notifies the adapter.
     * 
     * @param photos the new set of photos
     */
    public void setPhotos(Set<Photo> photos) {
        this.photos = new ArrayList<>(photos);
        notifyDataSetChanged();
    }
    
    /**
     * Sets the photo click listener.
     * 
     * @param listener the listener to set
     */
    public void setOnPhotoClickListener(OnPhotoClickListener listener) {
        this.onPhotoClickListener = listener;
    }
    
    /**
     * Loads a thumbnail image from a URI string.
     * 
     * @param imageView the ImageView to set the thumbnail to
     * @param uriString the URI string of the image
     */
    private void loadThumbnail(ImageView imageView, String uriString) {
        if (uriString == null || uriString.isEmpty() || contentResolver == null) {
            imageView.setImageResource(android.R.drawable.ic_menu_gallery);
            return;
        }
        
        try {
            InputStream inputStream;
            
            // Check if it's a URI or a file path
            if (uriString.startsWith("content://") || uriString.startsWith("file://")) {
                // It's a URI - use ContentResolver
                Uri uri = Uri.parse(uriString);
                inputStream = contentResolver.openInputStream(uri);
            } else {
                // It's a file path - open directly
                java.io.File file = new java.io.File(uriString);
                inputStream = new java.io.FileInputStream(file);
            }
            
            if (inputStream == null) {
                imageView.setImageResource(android.R.drawable.ic_menu_gallery);
                return;
            }
            
            // First, decode just the bounds to get image dimensions
            if (inputStream == null) {
                imageView.setImageResource(android.R.drawable.ic_menu_gallery);
                return;
            }
            
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(inputStream, null, options);
            inputStream.close();
            
            // Calculate inSampleSize
            options.inSampleSize = calculateInSampleSize(options, THUMBNAIL_SIZE, THUMBNAIL_SIZE);
            
            // Decode bitmap with inSampleSize set
            options.inJustDecodeBounds = false;
            
            // Reopen input stream
            if (uriString.startsWith("content://") || uriString.startsWith("file://")) {
                Uri uri = Uri.parse(uriString);
                inputStream = contentResolver.openInputStream(uri);
            } else {
                java.io.File file = new java.io.File(uriString);
                inputStream = new java.io.FileInputStream(file);
            }
            if (inputStream == null) {
                imageView.setImageResource(android.R.drawable.ic_menu_gallery);
                return;
            }
            
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream, null, options);
            inputStream.close();
            
            if (bitmap != null) {
                imageView.setImageBitmap(bitmap);
            } else {
                imageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } catch (Exception e) {
            imageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }
    
    /**
     * Calculate an inSampleSize for use in a BitmapFactory.Options object
     * when decoding bitmaps using the decode* methods from BitmapFactory.
     * 
     * @param options the options with outWidth and outHeight
     * @param reqWidth the requested width
     * @param reqHeight the requested height
     * @return the inSampleSize value
     */
    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;
        
        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;
            
            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        
        return inSampleSize;
    }
}

