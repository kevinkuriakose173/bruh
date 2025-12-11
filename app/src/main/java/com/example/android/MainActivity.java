package com.example.android;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.model.Album;
import com.example.android.model.AppDataStore;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Main activity that displays the list of albums.
 * Allows users to add, rename, and delete albums.
 */
public class MainActivity extends AppCompatActivity {
    
    private RecyclerView recyclerViewAlbums;
    private FloatingActionButton fabAddAlbum;
    private AlbumAdapter albumAdapter;
    private AppDataStore dataStore;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Initialize data store
        dataStore = AppDataStore.getInstance(this);
        if (dataStore == null) {
            dataStore = AppDataStore.load(this);
        }
        
        // Initialize views
        recyclerViewAlbums = findViewById(R.id.recyclerViewAlbums);
        fabAddAlbum = findViewById(R.id.fabAddAlbum);
        
        // Setup RecyclerView
        recyclerViewAlbums.setLayoutManager(new LinearLayoutManager(this));
        albumAdapter = new AlbumAdapter(dataStore.getAlbums());
        recyclerViewAlbums.setAdapter(albumAdapter);
        
        // Setup click listeners
        setupClickListeners();
        
        // Load albums
        refreshAlbumList();
    }
    
    /**
     * Creates the options menu.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }
    
    /**
     * Handles menu item selection.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_search) {
            // Navigate to SearchActivity
            Intent intent = new Intent(MainActivity.this, SearchActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    /**
     * Sets up all click listeners.
     */
    private void setupClickListeners() {
        // FAB - Add Album
        fabAddAlbum.setOnClickListener(v -> showAddAlbumDialog());
        
        // Album click - Navigate to AlbumActivity
        albumAdapter.setOnAlbumClickListener(album -> {
            Intent intent = new Intent(MainActivity.this, AlbumActivity.class);
            intent.putExtra("album_name", album.getName());
            startActivity(intent);
        });
        
        // Rename button
        albumAdapter.setOnRenameClickListener(album -> showRenameAlbumDialog(album));
        
        // Delete button
        albumAdapter.setOnDeleteClickListener(album -> showDeleteAlbumDialog(album));
    }
    
    /**
     * Shows a dialog to add a new album.
     */
    private void showAddAlbumDialog() {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint(getString(R.string.enter_album_name));
        
        new AlertDialog.Builder(this)
                .setTitle(R.string.add_album)
                .setView(input)
                .setPositiveButton(R.string.add, (dialog, which) -> {
                    String albumName = input.getText().toString().trim();
                    if (albumName.isEmpty()) {
                        Toast.makeText(this, R.string.album_name_empty, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (dataStore.addAlbum(albumName)) {
                        dataStore.save(this);
                        refreshAlbumList();
                        Toast.makeText(this, 
                                getString(R.string.add) + " " + albumName, 
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, R.string.album_name_exists, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
    
    /**
     * Shows a dialog to rename an album.
     * 
     * @param album the album to rename
     */
    private void showRenameAlbumDialog(Album album) {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(album.getName());
        input.selectAll();
        
        new AlertDialog.Builder(this)
                .setTitle(R.string.rename_album)
                .setView(input)
                .setPositiveButton(R.string.rename, (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (newName.isEmpty()) {
                        Toast.makeText(this, R.string.album_name_empty, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (newName.equals(album.getName())) {
                        // No change
                        return;
                    }
                    
                    // Check if new name already exists
                    if (dataStore.albumExists(newName)) {
                        Toast.makeText(this, R.string.album_name_exists, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    // Rename the album
                    album.setName(newName);
                    dataStore.save(this);
                    refreshAlbumList();
                    Toast.makeText(this, 
                            getString(R.string.rename) + " " + newName, 
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
    
    /**
     * Shows a dialog to confirm album deletion.
     * 
     * @param album the album to delete
     */
    private void showDeleteAlbumDialog(Album album) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_album)
                .setMessage(R.string.confirm_delete)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    if (dataStore.removeAlbum(album.getName())) {
                        dataStore.save(this);
                        refreshAlbumList();
                        Toast.makeText(this, 
                                getString(R.string.delete) + " " + album.getName(), 
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
    
    /**
     * Refreshes the album list in the RecyclerView.
     */
    private void refreshAlbumList() {
        // Reload data store to ensure we have the latest data
        dataStore = AppDataStore.getInstance(this);
        if (dataStore == null) {
            dataStore = AppDataStore.load(this);
        }
        
        List<Album> albums = dataStore.getAlbums();
        albumAdapter.setAlbums(albums);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the list when returning to this activity
        refreshAlbumList();
    }
}

