package com.example.android;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.model.Album;
import com.example.android.model.AppDataStore;
import com.example.android.model.Photo;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Activity that displays photos in an album.
 * Allows users to add and delete photos.
 */
public class AlbumActivity extends AppCompatActivity {
    
    private static final int REQUEST_CODE_OPEN_DOCUMENT = 1;
    
    private RecyclerView recyclerViewPhotos;
    private FloatingActionButton fabAddPhoto;
    private PhotoAdapter photoAdapter;
    private AppDataStore dataStore;
    private Album album;
    private String albumName;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_album);
        
        // Get album name from intent
        albumName = getIntent().getStringExtra("album_name");
        if (albumName == null) {
            Toast.makeText(this, "Album name not provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        setTitle(albumName);
        
        // Enable back button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        
        // Initialize data store
        dataStore = AppDataStore.getInstance(this);
        if (dataStore == null) {
            dataStore = AppDataStore.load(this);
        }
        
        // Get album
        album = dataStore.getAlbum(albumName);
        if (album == null) {
            Toast.makeText(this, "Album not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize views
        recyclerViewPhotos = findViewById(R.id.recyclerViewPhotos);
        fabAddPhoto = findViewById(R.id.fabAddPhoto);
        
        // Setup RecyclerView with GridLayoutManager (2 columns)
        recyclerViewPhotos.setLayoutManager(new GridLayoutManager(this, 2));
        photoAdapter = new PhotoAdapter(album.getPhotos(), getContentResolver());
        recyclerViewPhotos.setAdapter(photoAdapter);
        
        // Setup click listeners
        setupClickListeners();
        
        // Load photos
        refreshPhotoList();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        // Handle back button click
        finish();
        return true;
    }
    
    /**
     * Sets up all click listeners.
     */
    private void setupClickListeners() {
        // FAB - Add Photo
        fabAddPhoto.setOnClickListener(v -> {
            Toast.makeText(this, "Opening image picker...", Toast.LENGTH_SHORT).show();
            openImagePicker();
        });
        
        // Photo click - Navigate to PhotoActivity
        photoAdapter.setOnPhotoClickListener((photo, position) -> {
            Intent intent = new Intent(AlbumActivity.this, PhotoActivity.class);
            intent.putExtra("album_name", albumName);
            intent.putExtra("photo_index", position);
            startActivity(intent);
        });
        
        // Delete button
        photoAdapter.setOnDeleteClickListener(photo -> showDeletePhotoDialog(photo));
    }
    
    /**
     * Opens the image picker using ACTION_OPEN_DOCUMENT or ACTION_GET_CONTENT as fallback.
     */
    private void openImagePicker() {
        try {
            // Try ACTION_OPEN_DOCUMENT first (for persistent URI access)
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
            
            // Check if there's an app that can handle this intent
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(intent, REQUEST_CODE_OPEN_DOCUMENT);
                return;
            }
            
            // Fallback to ACTION_GET_CONTENT (more widely supported, especially on emulators)
            Intent fallbackIntent = new Intent(Intent.ACTION_GET_CONTENT);
            fallbackIntent.setType("image/*");
            fallbackIntent.addCategory(Intent.CATEGORY_OPENABLE);
            
            if (fallbackIntent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(fallbackIntent, REQUEST_CODE_OPEN_DOCUMENT);
                return;
            }
            
            // Last resort: Try ACTION_PICK with MediaStore
            Intent pickIntent = new Intent(Intent.ACTION_PICK);
            pickIntent.setType("image/*");
            
            if (pickIntent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(pickIntent, REQUEST_CODE_OPEN_DOCUMENT);
                return;
            }
            
            // If all fail, show error message
            Toast.makeText(this, "No app available to pick images. Please install a gallery app on the emulator.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error opening image picker: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == REQUEST_CODE_OPEN_DOCUMENT && resultCode == RESULT_OK) {
            if (data != null && data.getData() != null) {
                Uri imageUri = data.getData();
                
                // For ACTION_OPEN_DOCUMENT, we need to take persistent URI permission
                // This allows us to access the URI even after the activity is destroyed
                try {
                    int takeFlags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    if (takeFlags != 0) {
                        // Take persistent URI permission (available in API 19+)
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT) {
                            try {
                                // Try using reflection first (in case method isn't directly accessible)
                                java.lang.reflect.Method method = getContentResolver().getClass()
                                        .getMethod("takePersistentUriPermission", Uri.class, int.class);
                                method.invoke(getContentResolver(), imageUri, takeFlags);
                            } catch (NoSuchMethodException e) {
                                // Method doesn't exist - try alternative approach
                                android.util.Log.w("AlbumActivity", "takePersistentUriPermission not available");
                            } catch (java.lang.reflect.InvocationTargetException e) {
                                // Method exists but invocation failed - check if it's a SecurityException
                                Throwable cause = e.getCause();
                                if (cause instanceof SecurityException) {
                                    android.util.Log.w("AlbumActivity", "Cannot take persistent URI permission: " + cause.getMessage());
                                } else {
                                    android.util.Log.w("AlbumActivity", "Error taking persistent URI permission: " + e.getMessage());
                                }
                            } catch (Exception e) {
                                android.util.Log.w("AlbumActivity", "Unexpected error taking persistent URI permission: " + e.getMessage());
                            }
                        }
                    } else {
                        // No flags set - try to take read permission anyway
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT) {
                            try {
                                java.lang.reflect.Method method = getContentResolver().getClass()
                                        .getMethod("takePersistentUriPermission", Uri.class, int.class);
                                method.invoke(getContentResolver(), imageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            } catch (Exception e) {
                                // Ignore - permissions might still work temporarily
                            }
                        }
                    }
                } catch (Exception e) {
                    android.util.Log.w("AlbumActivity", "Error handling URI permissions: " + e.getMessage());
                }
                
                // Copy image to app-specific storage for reliable access
                String copiedFilePath = copyImageToAppStorage(imageUri);
                if (copiedFilePath == null) {
                    Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Create photo with copied file path and current date/time
                LocalDateTime dateTaken = LocalDateTime.now();
                Photo photo = new Photo(copiedFilePath, dateTaken);
                
                // Make sure we have the current album reference
                album = dataStore.getAlbum(albumName);
                if (album == null) {
                    Toast.makeText(this, "Album not found", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Add photo to album
                album.addPhoto(photo);
                dataStore.save(this);
                
                // Refresh to show the new photo
                refreshPhotoList();
                
                Toast.makeText(this, "Photo added to " + albumName, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_CODE_OPEN_DOCUMENT && resultCode == RESULT_CANCELED) {
            // User cancelled - no need to show error
        }
    }
    
    /**
     * Copies an image from a URI to app-specific storage.
     * 
     * @param imageUri the URI of the image to copy
     * @return the file path of the copied image, or null if copying failed
     */
    private String copyImageToAppStorage(Uri imageUri) {
        try {
            // Open input stream from URI
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream == null) {
                return null;
            }
            
            // Create a unique filename based on timestamp
            String filename = "photo_" + System.currentTimeMillis() + ".jpg";
            java.io.File outputFile = new java.io.File(getFilesDir(), filename);
            
            // Copy the file
            try (FileOutputStream outputStream = new FileOutputStream(outputFile)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }
            inputStream.close();
            
            // Return the absolute path
            return outputFile.getAbsolutePath();
        } catch (Exception e) {
            android.util.Log.e("AlbumActivity", "Error copying image: " + e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Shows a dialog to confirm photo deletion.
     * 
     * @param photo the photo to delete
     */
    private void showDeletePhotoDialog(Photo photo) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_photo)
                .setMessage(R.string.confirm_delete_photo)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    album.removePhoto(photo);
                    dataStore.save(this);
                    refreshPhotoList();
                    Toast.makeText(this, 
                            getString(R.string.delete) + " photo", 
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
    
    /**
     * Refreshes the photo list in the RecyclerView.
     */
    private void refreshPhotoList() {
        // Reload data store to ensure we have the latest data
        dataStore = AppDataStore.getInstance(this);
        if (dataStore == null) {
            dataStore = AppDataStore.load(this);
        }
        
        // Get updated album - make sure we're getting the correct album by name
        album = dataStore.getAlbum(albumName);
        if (album != null) {
            // Get photos ONLY from this specific album
            List<Photo> photos = album.getPhotos();
            if (photos != null) {
                photoAdapter.setPhotos(photos);
                
                if (photos.isEmpty()) {
                    // Don't show toast on every refresh, only if user explicitly checks
                }
            } else {
                photoAdapter.setPhotos(new java.util.ArrayList<>());
            }
        } else {
            Toast.makeText(this, "Album not found: " + albumName, Toast.LENGTH_SHORT).show();
            photoAdapter.setPhotos(new java.util.ArrayList<>());
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the list when returning to this activity
        refreshPhotoList();
    }
}
