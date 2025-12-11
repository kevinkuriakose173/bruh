package com.example.android.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a photo in the system.
 * Each photo has a file path, caption, date taken, and a list of tags.
 * A photo can appear in multiple albums (same logical photo object).
 */
public class Photo implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** The file path to the photo file. */
    private String filePath;
    
    /** The caption for this photo. */
    private String caption;
    
    /** The date and time when the photo was taken. */
    private LocalDateTime dateTaken;
    
    /** The list of tags associated with this photo. */
    private List<Tag> tags;
    
    /**
     * Constructs a new Photo with the given file path and date taken.
     * 
     * @param filePath the file path to the photo file
     * @param dateTaken the date and time the photo was taken
     */
    public Photo(String filePath, LocalDateTime dateTaken) {
        this.filePath = filePath;
        this.caption = "";
        this.dateTaken = dateTaken;
        this.tags = new ArrayList<>();
    }
    
    /**
     * Gets the file path of this photo.
     * 
     * @return the file path
     */
    public String getFilePath() {
        return filePath;
    }
    
    /**
     * Sets the file path of this photo.
     * 
     * @param filePath the file path to set
     */
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    /**
     * Gets the caption of this photo.
     * 
     * @return the caption
     */
    public String getCaption() {
        return caption;
    }
    
    /**
     * Sets the caption of this photo.
     * 
     * @param caption the caption to set
     */
    public void setCaption(String caption) {
        this.caption = caption;
    }
    
    /**
     * Gets the date and time this photo was taken.
     * 
     * @return the date taken
     */
    public LocalDateTime getDateTaken() {
        return dateTaken;
    }
    
    /**
     * Sets the date and time this photo was taken.
     * 
     * @param dateTaken the date taken to set
     */
    public void setDateTaken(LocalDateTime dateTaken) {
        this.dateTaken = dateTaken;
    }
    
    /**
     * Gets the list of tags associated with this photo.
     * 
     * @return the list of tags
     */
    public List<Tag> getTags() {
        return tags;
    }
    
    /**
     * Sets the list of tags for this photo.
     * 
     * @param tags the list of tags to set
     */
    public void setTags(List<Tag> tags) {
        this.tags = tags;
    }
    
    /**
     * Adds a tag to this photo.
     * Enforces rules: no duplicate (name, value) pairs, single-value tags.
     * 
     * @param tag the tag to add
     * @return true if tag was added, false if duplicate or single-value conflict
     */
    public boolean addTag(Tag tag) {
        if (tag == null || tag.getName() == null || tag.getValue() == null) {
            return false;
        }
        
        // Check for duplicate (name, value) pair
        if (tags.contains(tag)) {
            return false;
        }
        
        // Check for single-value tag conflict (e.g., location can only have one value)
        // If a tag with the same name already exists, remove it first (single-value rule)
        String tagName = tag.getName().toLowerCase();
        if (tagName.equals("location") || tagName.equals("date")) {
            // Remove existing tag with same name (single-value tags)
            tags.removeIf(t -> t.getName().equalsIgnoreCase(tag.getName()));
        }
        
        tags.add(tag);
        return true;
    }
    
    /**
     * Removes a tag from this photo.
     * 
     * @param tag the tag to remove
     * @return true if tag was removed, false otherwise
     */
    public boolean removeTag(Tag tag) {
        return tags.remove(tag);
    }
    
    @Override
    public String toString() {
        if (caption != null && !caption.isEmpty()) {
            return caption;
        }
        // Return filename from path
        String filename = filePath;
        int lastSeparator = Math.max(filePath.lastIndexOf('/'), filePath.lastIndexOf('\\'));
        if (lastSeparator >= 0 && lastSeparator < filePath.length() - 1) {
            filename = filePath.substring(lastSeparator + 1);
        }
        return filename;
    }
}

