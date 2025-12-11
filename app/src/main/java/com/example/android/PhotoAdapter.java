package com.example.android;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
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
import java.util.List;

/**
 * Adapter for displaying photos in a RecyclerView.
 */
public class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder> {
    
    private List<Photo> photos;
    private OnPhotoClickListener onPhotoClickListener;
    private OnDeleteClickListener onDeleteClickListener;
    private android.content.ContentResolver contentResolver;
    
    private static final int THUMBNAIL_SIZE = 120;
    
    /**
     * Interface for handling photo click events.
     */
    public interface OnPhotoClickListener {
        void onPhotoClick(Photo photo, int position);
    }
    
    /**
     * Interface for handling delete click events.
     */
    public interface OnDeleteClickListener {
        void onDeleteClick(Photo photo);
    }
    
    /**
     * ViewHolder for photo items.
     */
    public static class PhotoViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageViewThumbnail;
        private final TextView textViewCaption;
        private final TextView textViewDate;
        private final TextView textViewTags;
        private final ImageButton buttonDelete;
        
        public PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewThumbnail = itemView.findViewById(R.id.imageViewThumbnail);
            textViewCaption = itemView.findViewById(R.id.textViewCaption);
            textViewDate = itemView.findViewById(R.id.textViewDate);
            textViewTags = itemView.findViewById(R.id.textViewTags);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
    
    /**
     * Constructs a new PhotoAdapter.
     * 
     * @param photos the list of photos to display
     * @param contentResolver the ContentResolver for loading images
     */
    public PhotoAdapter(List<Photo> photos, android.content.ContentResolver contentResolver) {
        this.photos = photos;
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
        
        // Set tags
        List<Tag> tags = photo.getTags();
        if (tags != null && !tags.isEmpty()) {
            StringBuilder tagsText = new StringBuilder("Tags: ");
            for (int i = 0; i < tags.size() && i < 3; i++) {
                if (i > 0) tagsText.append(", ");
                Tag tag = tags.get(i);
                tagsText.append(tag.getName()).append("=").append(tag.getValue());
            }
            if (tags.size() > 3) {
                tagsText.append("...");
            }
            holder.textViewTags.setText(tagsText.toString());
        } else {
            holder.textViewTags.setText("");
        }
        
        // Set click listener for the entire item
        holder.itemView.setOnClickListener(v -> {
            if (onPhotoClickListener != null) {
                onPhotoClickListener.onPhotoClick(photo, position);
            }
        });
        
        // Set click listener for delete button
        holder.buttonDelete.setOnClickListener(v -> {
            if (onDeleteClickListener != null) {
                onDeleteClickListener.onDeleteClick(photo);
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
     * @param photos the new list of photos
     */
    public void setPhotos(List<Photo> photos) {
        this.photos = photos;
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
     * Sets the delete click listener.
     * 
     * @param listener the listener to set
     */
    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.onDeleteClickListener = listener;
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
        } catch (SecurityException e) {
            // Permission denied - URI permissions may have expired
            // Try to re-grant permission using reflection
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT) {
                    Uri uri = Uri.parse(uriString);
                    java.lang.reflect.Method method = contentResolver.getClass()
                            .getMethod("takePersistentUriPermission", Uri.class, int.class);
                    method.invoke(contentResolver, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    
                    // Retry loading after taking permission
                    InputStream retryStream = contentResolver.openInputStream(uri);
                    if (retryStream != null) {
                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inJustDecodeBounds = true;
                        BitmapFactory.decodeStream(retryStream, null, options);
                        retryStream.close();
                        
                        options.inSampleSize = calculateInSampleSize(options, THUMBNAIL_SIZE, THUMBNAIL_SIZE);
                        options.inJustDecodeBounds = false;
                        retryStream = contentResolver.openInputStream(uri);
                        if (retryStream != null) {
                            Bitmap bitmap = BitmapFactory.decodeStream(retryStream, null, options);
                            retryStream.close();
                            if (bitmap != null) {
                                imageView.setImageBitmap(bitmap);
                                return;
                            }
                        }
                    }
                }
            } catch (Exception retryException) {
                // Retry failed - show placeholder
            }
            imageView.setImageResource(android.R.drawable.ic_menu_gallery);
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

