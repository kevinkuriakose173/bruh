package com.example.android;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.model.Album;
import com.example.android.model.AppDataStore;
import com.example.android.model.Photo;
import com.example.android.model.SearchUtils;
import com.example.android.model.Tag;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Activity for searching photos by tags.
 * Supports autocomplete for tag values and AND/OR logic.
 */
public class SearchActivity extends AppCompatActivity {
    
    private Spinner spinnerTag1Type;
    private Spinner spinnerTag2Type;
    private AutoCompleteTextView autoCompleteTag1Value;
    private AutoCompleteTextView autoCompleteTag2Value;
    private RadioGroup radioGroupOperator;
    private RadioButton radioButtonAnd;
    private RadioButton radioButtonOr;
    private Button buttonSearch;
    private TextView textViewResultsTitle;
    private RecyclerView recyclerViewResults;
    
    private AppDataStore dataStore;
    private SearchResultAdapter resultAdapter;
    private List<String> allTagValues;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        
        setTitle("Search Photos");
        
        // Initialize data store
        dataStore = AppDataStore.getInstance(this);
        if (dataStore == null) {
            dataStore = AppDataStore.load(this);
        }
        
        // Initialize views
        spinnerTag1Type = findViewById(R.id.spinnerTag1Type);
        spinnerTag2Type = findViewById(R.id.spinnerTag2Type);
        autoCompleteTag1Value = findViewById(R.id.autoCompleteTag1Value);
        autoCompleteTag2Value = findViewById(R.id.autoCompleteTag2Value);
        radioGroupOperator = findViewById(R.id.radioGroupOperator);
        radioButtonAnd = findViewById(R.id.radioButtonAnd);
        radioButtonOr = findViewById(R.id.radioButtonOr);
        buttonSearch = findViewById(R.id.buttonSearch);
        textViewResultsTitle = findViewById(R.id.textViewResultsTitle);
        recyclerViewResults = findViewById(R.id.recyclerViewResults);
        
        // Setup tag type spinners
        setupTagTypeSpinners();
        
        // Collect all tag values for autocomplete
        collectAllTagValues();
        
        // Setup autocomplete adapters
        setupAutocompleteAdapters();
        
        // Setup RecyclerView
        recyclerViewResults.setLayoutManager(new LinearLayoutManager(this));
        resultAdapter = new SearchResultAdapter(new HashSet<>(), getContentResolver());
        recyclerViewResults.setAdapter(resultAdapter);
        
        // Setup click listeners
        setupClickListeners();
    }
    
    /**
     * Sets up the tag type spinners with person and location options.
     */
    private void setupTagTypeSpinners() {
        String[] tagTypes = {"person", "location"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_spinner_item, tagTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        
        spinnerTag1Type.setAdapter(adapter);
        spinnerTag2Type.setAdapter(adapter);
    }
    
    /**
     * Collects all tag values from all albums for autocomplete.
     * Only collects values for "person" and "location" tags.
     */
    private void collectAllTagValues() {
        allTagValues = new ArrayList<>();
        Set<String> uniqueValues = new HashSet<>();
        
        List<Album> albums = dataStore.getAlbums();
        for (Album album : albums) {
            if (album != null && album.getPhotos() != null) {
                for (Photo photo : album.getPhotos()) {
                    if (photo != null && photo.getTags() != null) {
                        for (Tag tag : photo.getTags()) {
                            String tagName = tag.getName();
                            String tagValue = tag.getValue();
                            
                            // Only collect person and location tag values
                            if (tagName != null && tagValue != null && 
                                (tagName.equalsIgnoreCase("person") || 
                                 tagName.equalsIgnoreCase("location"))) {
                                String normalizedValue = tagValue.trim().toLowerCase();
                                if (!normalizedValue.isEmpty() && uniqueValues.add(normalizedValue)) {
                                    allTagValues.add(tagValue.trim()); // Keep original case for display
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Sets up autocomplete adapters for tag value fields.
     * Uses case-insensitive substring matching (e.g., "New" matches "New York", "New Mexico").
     */
    private void setupAutocompleteAdapters() {
        // Create custom adapter with case-insensitive filtering
        ArrayAdapter<String> autocompleteAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_dropdown_item_1line, allTagValues) {
            @Override
            public android.widget.Filter getFilter() {
                return new android.widget.Filter() {
                    @Override
                    protected FilterResults performFiltering(CharSequence constraint) {
                        FilterResults results = new FilterResults();
                        if (constraint == null || constraint.length() == 0) {
                            results.values = allTagValues;
                            results.count = allTagValues.size();
                        } else {
                            List<String> filteredList = new ArrayList<>();
                            String filterPattern = constraint.toString().toLowerCase().trim();
                            
                            for (String tagValue : allTagValues) {
                                // Case-insensitive substring matching (startsWith)
                                if (tagValue.toLowerCase().startsWith(filterPattern)) {
                                    filteredList.add(tagValue);
                                }
                            }
                            
                            results.values = filteredList;
                            results.count = filteredList.size();
                        }
                        return results;
                    }
                    
                    @Override
                    protected void publishResults(CharSequence constraint, FilterResults results) {
                        clear();
                        if (results.values != null) {
                            addAll((List<String>) results.values);
                        }
                        notifyDataSetChanged();
                    }
                };
            }
        };
        
        autoCompleteTag1Value.setAdapter(autocompleteAdapter);
        autoCompleteTag1Value.setThreshold(1); // Start suggesting after 1 character
        
        // Create a separate adapter instance for tag2 to avoid shared state
        ArrayAdapter<String> autocompleteAdapter2 = new ArrayAdapter<String>(this,
                android.R.layout.simple_dropdown_item_1line, allTagValues) {
            @Override
            public android.widget.Filter getFilter() {
                return new android.widget.Filter() {
                    @Override
                    protected FilterResults performFiltering(CharSequence constraint) {
                        FilterResults results = new FilterResults();
                        if (constraint == null || constraint.length() == 0) {
                            results.values = allTagValues;
                            results.count = allTagValues.size();
                        } else {
                            List<String> filteredList = new ArrayList<>();
                            String filterPattern = constraint.toString().toLowerCase().trim();
                            
                            for (String tagValue : allTagValues) {
                                // Case-insensitive substring matching (startsWith)
                                if (tagValue.toLowerCase().startsWith(filterPattern)) {
                                    filteredList.add(tagValue);
                                }
                            }
                            
                            results.values = filteredList;
                            results.count = filteredList.size();
                        }
                        return results;
                    }
                    
                    @Override
                    protected void publishResults(CharSequence constraint, FilterResults results) {
                        clear();
                        if (results.values != null) {
                            addAll((List<String>) results.values);
                        }
                        notifyDataSetChanged();
                    }
                };
            }
        };
        
        autoCompleteTag2Value.setAdapter(autocompleteAdapter2);
        autoCompleteTag2Value.setThreshold(1);
    }
    
    /**
     * Sets up all click listeners.
     */
    private void setupClickListeners() {
        buttonSearch.setOnClickListener(v -> performSearch());
        
        resultAdapter.setOnPhotoClickListener(photo -> {
            // Find which album contains this photo and its index
            String albumName = findAlbumForPhoto(photo);
            int photoIndex = findPhotoIndex(albumName, photo);
            
            if (albumName != null && photoIndex >= 0) {
                // Open PhotoActivity in search context (no slideshow)
                Intent intent = new Intent(SearchActivity.this, PhotoActivity.class);
                intent.putExtra("album_name", albumName);
                intent.putExtra("photo_index", photoIndex);
                intent.putExtra("from_search", true); // Flag to disable slideshow
                startActivity(intent);
            } else {
                Toast.makeText(this, "Could not find photo", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Performs the search using SearchUtils.
     */
    private void performSearch() {
        // Create search criteria
        SearchUtils.SearchCriteria criteria = new SearchUtils.SearchCriteria();
        
        // Get tag 1
        String tag1Type = (String) spinnerTag1Type.getSelectedItem();
        String tag1Value = autoCompleteTag1Value.getText().toString().trim();
        if (tag1Type != null && !tag1Value.isEmpty()) {
            criteria.setTag1Type(tag1Type);
            criteria.setTag1Value(tag1Value);
        }
        
        // Get tag 2
        String tag2Type = (String) spinnerTag2Type.getSelectedItem();
        String tag2Value = autoCompleteTag2Value.getText().toString().trim();
        if (tag2Type != null && !tag2Value.isEmpty()) {
            criteria.setTag2Type(tag2Type);
            criteria.setTag2Value(tag2Value);
        }
        
        // Get operator (AND/OR)
        boolean useAnd = radioButtonAnd.isChecked();
        criteria.setUseAndOperator(useAnd);
        
        // Validate criteria
        String validationError = SearchUtils.validateCriteria(criteria);
        if (validationError != null) {
            Toast.makeText(this, validationError, Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Perform search
        List<Album> albums = dataStore.getAlbums();
        Set<Photo> results = SearchUtils.searchPhotos(albums, criteria);
        
        // Display results
        if (results.isEmpty()) {
            textViewResultsTitle.setVisibility(View.GONE);
            Toast.makeText(this, R.string.no_results, Toast.LENGTH_SHORT).show();
        } else {
            textViewResultsTitle.setVisibility(View.VISIBLE);
            textViewResultsTitle.setText(getString(R.string.search_results) + 
                    " (" + results.size() + ")");
        }
        
        resultAdapter.setPhotos(results);
    }
    
    /**
     * Finds which album contains the given photo.
     * 
     * @param photo the photo to find
     * @return the album name, or null if not found
     */
    private String findAlbumForPhoto(Photo photo) {
        List<Album> albums = dataStore.getAlbums();
        for (Album album : albums) {
            if (album != null && album.getPhotos() != null) {
                if (album.getPhotos().contains(photo)) {
                    return album.getName();
                }
            }
        }
        return null;
    }
    
    /**
     * Finds the index of a photo in an album.
     * 
     * @param albumName the name of the album
     * @param photo the photo to find
     * @return the photo index, or -1 if not found
     */
    private int findPhotoIndex(String albumName, Photo photo) {
        if (albumName == null) {
            return -1;
        }
        
        Album album = dataStore.getAlbum(albumName);
        if (album == null || album.getPhotos() == null) {
            return -1;
        }
        
        List<Photo> photos = album.getPhotos();
        for (int i = 0; i < photos.size(); i++) {
            if (photos.get(i) == photo) {
                return i;
            }
        }
        
        return -1;
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh tag values in case they were changed
        collectAllTagValues();
        setupAutocompleteAdapters();
    }
}

