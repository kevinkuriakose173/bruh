package com.example.android.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an album containing photos.
 * Each album has a name and a list of photos.
 */
public class Album implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** The name of this album. */
    private String name;
    
    /** The list of photos in this album. */
    private List<Photo> photos;
    
    /**
     * Constructs a new Album with the given name.
     * 
     * @param name the name of the album
     */
    public Album(String name) {
        this.name = name;
        this.photos = new ArrayList<>();
    }
    
    /**
     * Gets the name of this album.
     * 
     * @return the album name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Sets the name of this album.
     * 
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Gets the list of photos in this album.
     * 
     * @return the list of photos
     */
    public List<Photo> getPhotos() {
        return photos;
    }
    
    /**
     * Sets the list of photos for this album.
     * 
     * @param photos the list of photos to set
     */
    public void setPhotos(List<Photo> photos) {
        this.photos = photos;
    }
    
    /**
     * Adds a photo to this album.
     * 
     * @param photo the photo to add
     */
    public void addPhoto(Photo photo) {
        if (photo != null && !photos.contains(photo)) {
            photos.add(photo);
        }
    }
    
    /**
     * Removes a photo from this album.
     * 
     * @param photo the photo to remove
     */
    public void removePhoto(Photo photo) {
        photos.remove(photo);
    }
    
    /**
     * Gets the number of photos in this album.
     * 
     * @return the photo count
     */
    public int getPhotoCount() {
        return photos.size();
    }
    
    /**
     * Gets the earliest date of any photo in this album.
     * 
     * @return the start date, or null if album is empty
     */
    public LocalDate getStartDate() {
        if (photos.isEmpty()) {
            return null;
        }
        
        LocalDate earliest = null;
        for (Photo photo : photos) {
            if (photo.getDateTaken() != null) {
                LocalDate photoDate = photo.getDateTaken().toLocalDate();
                if (earliest == null || photoDate.isBefore(earliest)) {
                    earliest = photoDate;
                }
            }
        }
        return earliest;
    }
    
    /**
     * Gets the latest date of any photo in this album.
     * 
     * @return the end date, or null if album is empty
     */
    public LocalDate getEndDate() {
        if (photos.isEmpty()) {
            return null;
        }
        
        LocalDate latest = null;
        for (Photo photo : photos) {
            if (photo.getDateTaken() != null) {
                LocalDate photoDate = photo.getDateTaken().toLocalDate();
                if (latest == null || photoDate.isAfter(latest)) {
                    latest = photoDate;
                }
            }
        }
        return latest;
    }
    
    @Override
    public String toString() {
        return "Album{name='" + name + "', photos=" + photos.size() + "}";
    }
}

