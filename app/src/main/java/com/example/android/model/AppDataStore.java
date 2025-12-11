package com.example.android.model;

import android.content.Context;

import java.io.*;
import java.util.*;

/**
 * Manages app data for a single-user application using Java serialization.
 * Supports both Android internal storage (via Context) and generic InputStream/OutputStream.
 * Uses singleton pattern to ensure a single instance throughout the application.
 */
public class AppDataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String DATA_FILE = "appdata.ser";
    
    private static AppDataStore instance;
    
    /** List of albums for the single user. */
    private List<Album> albums;
    
    /** Set of allowed tag types (e.g., "person", "location"). */
    private Set<String> tagTypes;
    
    /**
     * Private constructor for singleton pattern.
     */
    private AppDataStore() {
        this.albums = new ArrayList<>();
        this.tagTypes = new HashSet<>(Arrays.asList("person", "location"));
    }
    
    /**
     * Creates a new empty AppDataStore instance.
     * 
     * @return a new AppDataStore instance
     */
    public static AppDataStore createNew() {
        return new AppDataStore();
    }
    
    /**
     * Gets the singleton instance of AppDataStore.
     * If instance is null and context is provided, attempts to load from Android internal storage.
     * 
     * @param context the Android Context for file operations (optional)
     * @return the singleton instance, or null if not yet initialized and no context provided
     */
    public static AppDataStore getInstance(Context context) {
        if (instance == null && context != null) {
            load(context);
        }
        return instance;
    }
    
    /**
     * Gets the singleton instance of AppDataStore.
     * Returns null if not yet loaded. Use load(Context) or load(InputStream) to load data.
     * 
     * @return the singleton instance, or null if not yet initialized
     */
    public static AppDataStore getInstance() {
        return instance;
    }
    
    /**
     * Sets the singleton instance.
     * Typically called after loading from an InputStream or Context.
     * 
     * @param store the AppDataStore instance to set
     */
    public static void setInstance(AppDataStore store) {
        instance = store;
    }
    
    /**
     * Loads AppDataStore from Android internal storage.
     * If the file doesn't exist (first run), creates a new empty instance.
     * 
     * @param context the Android Context for file operations
     * @return the loaded or new AppDataStore instance
     */
    public static AppDataStore load(Context context) {
        if (context == null) {
            AppDataStore newStore = new AppDataStore();
            instance = newStore;
            return newStore;
        }
        
        try (FileInputStream fis = context.openFileInput(DATA_FILE);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            
            AppDataStore loaded = (AppDataStore) ois.readObject();
            // Ensure tagTypes is initialized (for backward compatibility)
            if (loaded.tagTypes == null || loaded.tagTypes.isEmpty()) {
                loaded.tagTypes = new HashSet<>(Arrays.asList("person", "location"));
            }
            // Ensure albums is initialized
            if (loaded.albums == null) {
                loaded.albums = new ArrayList<>();
            }
            instance = loaded;
            return loaded;
        } catch (FileNotFoundException e) {
            // First run - create new instance
            AppDataStore newStore = new AppDataStore();
            instance = newStore;
            return newStore;
        } catch (IOException | ClassNotFoundException e) {
            // Return new instance if loading fails
            AppDataStore newStore = new AppDataStore();
            instance = newStore;
            return newStore;
        }
    }
    
    /**
     * Loads AppDataStore from an InputStream.
     * If loading fails, creates a new empty instance.
     * 
     * @param inputStream the InputStream to read from
     * @return the loaded or new AppDataStore instance
     * @throws IOException if an I/O error occurs
     */
    public static AppDataStore load(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            AppDataStore newStore = new AppDataStore();
            instance = newStore;
            return newStore;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(inputStream)) {
            AppDataStore loaded = (AppDataStore) ois.readObject();
            // Ensure tagTypes is initialized (for backward compatibility)
            if (loaded.tagTypes == null || loaded.tagTypes.isEmpty()) {
                loaded.tagTypes = new HashSet<>(Arrays.asList("person", "location"));
            }
            // Ensure albums is initialized
            if (loaded.albums == null) {
                loaded.albums = new ArrayList<>();
            }
            instance = loaded;
            return loaded;
        } catch (ClassNotFoundException e) {
            // Return new instance if deserialization fails
            AppDataStore newStore = new AppDataStore();
            instance = newStore;
            return newStore;
        }
    }
    
    /**
     * Saves the AppDataStore instance to Android internal storage.
     * 
     * @param context the Android Context for file operations
     */
    public void save(Context context) {
        if (context == null) {
            return; // Silently fail if context is null
        }
        
        try (FileOutputStream fos = context.openFileOutput(DATA_FILE, Context.MODE_PRIVATE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(this);
        } catch (IOException e) {
            // Error saving - silently fail (data will be saved on next operation)
        }
    }
    
    /**
     * Saves the AppDataStore instance to an OutputStream.
     * 
     * @param outputStream the OutputStream to write to
     * @throws IOException if an I/O error occurs
     */
    public void save(OutputStream outputStream) throws IOException {
        if (outputStream == null) {
            throw new IllegalArgumentException("OutputStream cannot be null");
        }
        
        try (ObjectOutputStream oos = new ObjectOutputStream(outputStream)) {
            oos.writeObject(this);
        }
    }
    
    /**
     * Gets the list of albums.
     * 
     * @return the list of albums
     */
    public List<Album> getAlbums() {
        return albums;
    }
    
    /**
     * Sets the list of albums.
     * 
     * @param albums the list of albums to set
     */
    public void setAlbums(List<Album> albums) {
        this.albums = albums;
    }
    
    /**
     * Adds a new album to the store.
     * Rejects null/empty names and duplicates (case-insensitive).
     * 
     * @param albumName the name of the album to add
     * @return true if album was added successfully, false otherwise
     */
    public boolean addAlbum(String albumName) {
        // Reject null or empty
        if (albumName == null || albumName.trim().isEmpty()) {
            return false;
        }
        
        String trimmedName = albumName.trim();
        
        // Check for duplicate names (case-insensitive)
        for (Album album : albums) {
            if (album.getName().equalsIgnoreCase(trimmedName)) {
                return false;
            }
        }
        
        // Create and add album
        Album newAlbum = new Album(trimmedName);
        albums.add(newAlbum);
        return true;
    }
    
    /**
     * Removes an album from the store.
     * 
     * @param albumName the name of the album to remove
     * @return true if album was removed successfully, false otherwise
     */
    public boolean removeAlbum(String albumName) {
        if (albumName == null) {
            return false;
        }
        
        return albums.removeIf(album -> album.getName().equals(albumName));
    }
    
    /**
     * Gets an album by name.
     * 
     * @param albumName the name of the album to search for
     * @return the Album object if found, null otherwise
     */
    public Album getAlbum(String albumName) {
        if (albumName == null) {
            return null;
        }
        
        for (Album album : albums) {
            if (album.getName().equals(albumName)) {
                return album;
            }
        }
        return null;
    }
    
    /**
     * Checks if an album exists.
     * 
     * @param albumName the name of the album to check
     * @return true if album exists, false otherwise
     */
    public boolean albumExists(String albumName) {
        return getAlbum(albumName) != null;
    }
    
    /**
     * Adds a tag type to the allowed tag types.
     * 
     * @param tagType the tag type to add
     */
    public void addTagType(String tagType) {
        if (tagType != null && !tagType.trim().isEmpty()) {
            tagTypes.add(tagType.trim().toLowerCase());
        }
    }
    
    /**
     * Gets all allowed tag types.
     * 
     * @return a Set of tag type names
     */
    public Set<String> getTagTypes() {
        return new HashSet<>(tagTypes);
    }
    
    /**
     * Gets all photos from all albums.
     * Returns a set to avoid duplicates (since photos can appear in multiple albums).
     * 
     * @return a Set of all photos
     */
    public Set<Photo> getAllPhotos() {
        Set<Photo> allPhotos = new HashSet<>();
        for (Album album : albums) {
            allPhotos.addAll(album.getPhotos());
        }
        return allPhotos;
    }
}
