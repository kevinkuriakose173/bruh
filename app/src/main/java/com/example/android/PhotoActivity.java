package com.example.android;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.android.model.Album;
import com.example.android.model.AppDataStore;
import com.example.android.model.Photo;
import com.example.android.model.Tag;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Activity for displaying a single photo with details and tag management.
 * Supports slideshow navigation (Next/Previous) within the album.
 */
public class PhotoActivity extends AppCompatActivity {
    
    private ImageView imageViewPhoto;
    private Button buttonPrevious;
    private Button buttonNext;
    private Button buttonAddTag;
    private Button buttonMovePhoto;
    private LinearLayout linearLayoutTags;
    
    private AppDataStore dataStore;
    private Album album;
    private Photo photo;
    private String albumName;
    private int photoIndex;
    private List<Photo> photos;
    private boolean fromSearch; // Flag to disable slideshow when coming from search
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo);
        
        // Get album name and photo index from intent
        albumName = getIntent().getStringExtra("album_name");
        photoIndex = getIntent().getIntExtra("photo_index", -1);
        fromSearch = getIntent().getBooleanExtra("from_search", false);
        
        if (albumName == null || photoIndex < 0) {
            Toast.makeText(this, "Invalid photo data", Toast.LENGTH_SHORT).show();
            finish();
            return;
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
        
        // Get photos list
        photos = album.getPhotos();
        if (photos == null || photos.isEmpty() || photoIndex >= photos.size()) {
            Toast.makeText(this, "Photo not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Get current photo
        photo = photos.get(photoIndex);
        
        // Initialize views
        imageViewPhoto = findViewById(R.id.imageViewPhoto);
        buttonPrevious = findViewById(R.id.buttonPrevious);
        buttonNext = findViewById(R.id.buttonNext);
        buttonAddTag = findViewById(R.id.buttonAddTag);
        buttonMovePhoto = findViewById(R.id.buttonMovePhoto);
        linearLayoutTags = findViewById(R.id.linearLayoutTags);
        
        // Enable back button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        
        // Setup click listeners
        setupClickListeners();
        
        // Load photo
        loadPhoto();
    }
    
    /**
     * Handles the back button press to navigate to the previous activity.
     * 
     * @return true if the event was handled
     */
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // Go back to the previous activity (AlbumActivity or SearchActivity)
        return true;
    }
    
    /**
     * Sets up all click listeners.
     */
    private void setupClickListeners() {
        // Previous button
        buttonPrevious.setOnClickListener(v -> navigateToPhoto(photoIndex - 1));
        
        // Next button
        buttonNext.setOnClickListener(v -> navigateToPhoto(photoIndex + 1));
        
        // Add tag button
        buttonAddTag.setOnClickListener(v -> showAddTagDialog());
        
        // Move photo button
        buttonMovePhoto.setOnClickListener(v -> showMovePhotoDialog());
    }
    
    /**
     * Loads and displays the current photo.
     */
    private void loadPhoto() {
        if (photo == null) {
            return;
        }
        
        // Update title
        setTitle(albumName + " - Photo " + (photoIndex + 1) + " of " + photos.size());
        
        // Load full-size image
        loadFullSizeImage();
        
        // Update navigation buttons
        updateNavigationButtons();
        
        // Load tags
        loadTags();
    }
    
    /**
     * Loads the full-size image from URI.
     */
    private void loadFullSizeImage() {
        String uriString = photo.getFilePath();
        if (uriString == null || uriString.isEmpty()) {
            imageViewPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
            return;
        }
        
        try {
            InputStream inputStream;
            
            // Check if it's a URI or a file path
            if (uriString.startsWith("content://") || uriString.startsWith("file://")) {
                // It's a URI - use ContentResolver
                Uri uri = Uri.parse(uriString);
                inputStream = getContentResolver().openInputStream(uri);
            } else {
                // It's a file path - open directly
                java.io.File file = new java.io.File(uriString);
                inputStream = new java.io.FileInputStream(file);
            }
            if (inputStream == null) {
                imageViewPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
                return;
            }
            
            // Decode full-size bitmap
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();
            
            if (bitmap != null) {
                imageViewPhoto.setImageBitmap(bitmap);
            } else {
                imageViewPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } catch (SecurityException e) {
            // Permission denied
            imageViewPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
        } catch (Exception e) {
            imageViewPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }
    
    /**
     * Updates the navigation buttons (Previous/Next) based on current position.
     * Disables navigation if coming from search context.
     */
    private void updateNavigationButtons() {
        if (fromSearch) {
            // Disable slideshow navigation when in search context
            buttonPrevious.setEnabled(false);
            buttonNext.setEnabled(false);
        } else {
            buttonPrevious.setEnabled(photoIndex > 0);
            buttonNext.setEnabled(photoIndex < photos.size() - 1);
        }
    }
    
    /**
     * Navigates to a different photo in the album.
     * 
     * @param newIndex the index of the photo to navigate to
     */
    private void navigateToPhoto(int newIndex) {
        if (newIndex < 0 || newIndex >= photos.size()) {
            return;
        }
        
        photoIndex = newIndex;
        photo = photos.get(photoIndex);
        loadPhoto();
    }
    
    /**
     * Loads and displays tags for the current photo.
     * Only shows "person" and "location" tags.
     */
    private void loadTags() {
        linearLayoutTags.removeAllViews();
        
        if (photo == null || photo.getTags() == null) {
            return;
        }
        
        List<Tag> tags = photo.getTags();
        List<Tag> filteredTags = new ArrayList<>();
        
        // Filter to only show "person" and "location" tags
        for (Tag tag : tags) {
            String tagName = tag.getName();
            if (tagName != null && (tagName.equalsIgnoreCase("person") || 
                                    tagName.equalsIgnoreCase("location"))) {
                filteredTags.add(tag);
            }
        }
        
        if (filteredTags.isEmpty()) {
            TextView noTagsText = new TextView(this);
            noTagsText.setText("No tags");
            noTagsText.setTextAppearance(android.R.style.TextAppearance_Medium);
            noTagsText.setTextColor(getResources().getColor(android.R.color.darker_gray));
            linearLayoutTags.addView(noTagsText);
            return;
        }
        
        // Create tag views
        for (Tag tag : filteredTags) {
            View tagView = createTagView(tag);
            linearLayoutTags.addView(tagView);
        }
    }
    
    /**
     * Creates a view for displaying a tag with a remove button.
     * 
     * @param tag the tag to display
     * @return the created view
     */
    private View createTagView(Tag tag) {
        // Inflate or create tag item layout
        LinearLayout tagLayout = new LinearLayout(this);
        tagLayout.setOrientation(LinearLayout.HORIZONTAL);
        tagLayout.setPadding(8, 8, 8, 8);
        
        // Tag text
        TextView tagText = new TextView(this);
        tagText.setText(tag.getName() + " = " + tag.getValue());
        tagText.setTextAppearance(android.R.style.TextAppearance_Large);
        tagText.setTextSize(18);
        tagText.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        
        // Remove button
        Button removeButton = new Button(this);
        removeButton.setText(R.string.remove_tag);
        removeButton.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, 
                LinearLayout.LayoutParams.WRAP_CONTENT));
        removeButton.setOnClickListener(v -> {
            if (photo.removeTag(tag)) {
                dataStore.save(this);
                loadTags();
                Toast.makeText(this, "Tag removed", Toast.LENGTH_SHORT).show();
            }
        });
        
        tagLayout.addView(tagText);
        tagLayout.addView(removeButton);
        
        return tagLayout;
    }
    
    /**
     * Shows a dialog to add a new tag.
     */
    private void showAddTagDialog() {
        // Create dialog with tag type selection and value input
        View dialogView = LayoutInflater.from(this).inflate(
                android.R.layout.simple_list_item_1, null);
        
        // Create a simple dialog with type selection first
        String[] tagTypes = {"person", "location"};
        
        new AlertDialog.Builder(this)
                .setTitle(R.string.select_tag_type)
                .setItems(tagTypes, (dialog, which) -> {
                    String selectedType = tagTypes[which];
                    showTagValueDialog(selectedType);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
    
    /**
     * Shows a dialog to enter the tag value.
     * 
     * @param tagType the selected tag type
     */
    private void showTagValueDialog(String tagType) {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint(getString(R.string.enter_tag_value));
        
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.add_tag) + " - " + tagType)
                .setView(input)
                .setPositiveButton(R.string.add, (dialog, which) -> {
                    String tagValue = input.getText().toString().trim();
                    if (tagValue.isEmpty()) {
                        Toast.makeText(this, R.string.tag_value_empty, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    // Create new tag
                    Tag newTag = new Tag(tagType, tagValue);
                    
                    // Add tag to photo
                    if (photo.addTag(newTag)) {
                        dataStore.save(this);
                        loadTags();
                        Toast.makeText(this, "Tag added", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, R.string.tag_already_exists, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
    
    /**
     * Shows a dialog to move the photo to another album.
     */
    private void showMovePhotoDialog() {
        List<Album> allAlbums = dataStore.getAlbums();
        if (allAlbums == null || allAlbums.isEmpty()) {
            Toast.makeText(this, "No other albums available", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Filter out the current album
        List<Album> otherAlbums = new ArrayList<>();
        for (Album a : allAlbums) {
            if (a != null && !a.getName().equals(albumName)) {
                otherAlbums.add(a);
            }
        }
        
        if (otherAlbums.isEmpty()) {
            Toast.makeText(this, "No other albums available to move to", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Create array of album names
        String[] albumNames = new String[otherAlbums.size()];
        for (int i = 0; i < otherAlbums.size(); i++) {
            albumNames[i] = otherAlbums.get(i).getName();
        }
        
        new AlertDialog.Builder(this)
                .setTitle(R.string.select_destination_album)
                .setItems(albumNames, (dialog, which) -> {
                    Album destinationAlbum = otherAlbums.get(which);
                    if (destinationAlbum != null) {
                        movePhotoToAlbum(destinationAlbum);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
    
    /**
     * Moves the current photo to the destination album.
     * 
     * @param destinationAlbum the album to move the photo to
     */
    private void movePhotoToAlbum(Album destinationAlbum) {
        if (destinationAlbum == null || photo == null || album == null) {
            return;
        }
        
        // Check if photo is already in destination album
        if (destinationAlbum.getPhotos().contains(photo)) {
            Toast.makeText(this, R.string.cannot_move_to_same_album, Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Remove from current album
        album.removePhoto(photo);
        
        // Add to destination album
        destinationAlbum.addPhoto(photo);
        
        // Save changes
        dataStore.save(this);
        
        // Update current album reference
        album = dataStore.getAlbum(albumName);
        if (album != null) {
            photos = album.getPhotos();
            
            // Adjust photo index if needed
            if (photoIndex >= photos.size()) {
                photoIndex = photos.size() - 1;
            }
            
            if (photoIndex >= 0 && photoIndex < photos.size()) {
                photo = photos.get(photoIndex);
                loadPhoto();
            } else {
                // No more photos in this album, go back
                finish();
                return;
            }
        }
        
        Toast.makeText(this, R.string.photo_moved, Toast.LENGTH_SHORT).show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Reload data in case it was changed elsewhere
        dataStore = AppDataStore.getInstance(this);
        if (dataStore == null) {
            dataStore = AppDataStore.load(this);
        }
        
        album = dataStore.getAlbum(albumName);
        if (album != null) {
            photos = album.getPhotos();
            if (photoIndex >= 0 && photoIndex < photos.size()) {
                photo = photos.get(photoIndex);
                loadPhoto();
            }
        }
    }
}
