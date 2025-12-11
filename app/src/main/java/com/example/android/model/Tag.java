package com.example.android.model;

import java.io.Serializable;

/**
 * Represents a tag as a name-value pair.
 * Examples: ("location", "Paris"), ("person", "Kevin").
 * No duplicate (name, value) pairs are allowed for the same photo.
 */
public class Tag implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** The name of this tag (e.g., "location", "person"). */
    private String name;
    
    /** The value of this tag (e.g., "Paris", "Kevin"). */
    private String value;
    
    /**
     * Constructs a new Tag with the given name and value.
     * 
     * @param name the tag name
     * @param value the tag value
     */
    public Tag(String name, String value) {
        this.name = name;
        this.value = value;
    }
    
    /**
     * Gets the name of this tag.
     * 
     * @return the tag name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Sets the name of this tag.
     * 
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Gets the value of this tag.
     * 
     * @return the tag value
     */
    public String getValue() {
        return value;
    }
    
    /**
     * Sets the value of this tag.
     * 
     * @param value the value to set
     */
    public void setValue(String value) {
        this.value = value;
    }
    
    @Override
    public String toString() {
        return name + " = " + value;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Tag tag = (Tag) obj;
        return name.equals(tag.name) && value.equals(tag.value);
    }
    
    @Override
    public int hashCode() {
        return name.hashCode() * 31 + value.hashCode();
    }
}

