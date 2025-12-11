package com.example.android.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Utility class for searching photos by date range and tags.
 * Provides pure Java search logic without any UI dependencies.
 */
public class SearchUtils {
    
    /**
     * Search criteria for photo searches.
     */
    public static class SearchCriteria {
        private LocalDate startDate;
        private LocalDate endDate;
        private String tag1Type;
        private String tag1Value;
        private String tag2Type;
        private String tag2Value;
        private boolean useAndOperator; // true for AND, false for OR
        
        public SearchCriteria() {
            this.useAndOperator = true; // Default to AND
        }
        
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        
        public String getTag1Type() { return tag1Type; }
        public void setTag1Type(String tag1Type) { this.tag1Type = tag1Type; }
        
        public String getTag1Value() { return tag1Value; }
        public void setTag1Value(String tag1Value) { this.tag1Value = tag1Value; }
        
        public String getTag2Type() { return tag2Type; }
        public void setTag2Type(String tag2Type) { this.tag2Type = tag2Type; }
        
        public String getTag2Value() { return tag2Value; }
        public void setTag2Value(String tag2Value) { this.tag2Value = tag2Value; }
        
        public boolean isUseAndOperator() { return useAndOperator; }
        public void setUseAndOperator(boolean useAndOperator) { this.useAndOperator = useAndOperator; }
    }
    
    /**
     * Validates search criteria.
     * 
     * @param criteria the search criteria to validate
     * @return null if valid, error message if invalid
     */
    public static String validateCriteria(SearchCriteria criteria) {
        if (criteria == null) {
            return "Search criteria cannot be null";
        }
        
        // Validate date range
        if (criteria.getStartDate() != null && criteria.getEndDate() != null) {
            if (criteria.getStartDate().isAfter(criteria.getEndDate())) {
                return "Start date must be before or equal to end date";
            }
        }
        
        // Check if at least one search criterion is specified
        boolean hasDateFilter = criteria.getStartDate() != null || criteria.getEndDate() != null;
        boolean hasTag1 = criteria.getTag1Type() != null && 
                         criteria.getTag1Value() != null && 
                         !criteria.getTag1Value().trim().isEmpty();
        boolean hasTag2 = criteria.getTag2Type() != null && 
                         criteria.getTag2Value() != null && 
                         !criteria.getTag2Value().trim().isEmpty();
        
        if (!hasDateFilter && !hasTag1 && !hasTag2) {
            return "Please specify at least one search criterion";
        }
        
        return null; // Valid
    }
    
    /**
     * Searches photos from a list of albums based on the given criteria.
     * 
     * @param albums the list of albums to search
     * @param criteria the search criteria
     * @return a Set of photos matching the search criteria
     */
    public static Set<Photo> searchPhotos(List<Album> albums, SearchCriteria criteria) {
        if (albums == null || criteria == null) {
            return new HashSet<>();
        }
        
        // Validate criteria
        String validationError = validateCriteria(criteria);
        if (validationError != null) {
            return new HashSet<>();
        }
        
        // Collect all photos from all albums
        Set<Photo> allPhotos = new HashSet<>();
        for (Album album : albums) {
            if (album != null && album.getPhotos() != null) {
                allPhotos.addAll(album.getPhotos());
            }
        }
        
        // Filter by date range
        Set<Photo> dateFilteredPhotos = filterByDateRange(allPhotos, criteria.getStartDate(), criteria.getEndDate());
        
        // Filter by tags
        Set<Photo> tagFilteredPhotos = filterByTags(dateFilteredPhotos, criteria);
        
        return tagFilteredPhotos;
    }
    
    /**
     * Filters photos by date range.
     * 
     * @param photos the set of photos to filter
     * @param startDate the start date (inclusive), or null for no lower bound
     * @param endDate the end date (inclusive), or null for no upper bound
     * @return a Set of photos within the date range
     */
    private static Set<Photo> filterByDateRange(Set<Photo> photos, LocalDate startDate, LocalDate endDate) {
        Set<Photo> filtered = new HashSet<>();
        
        for (Photo photo : photos) {
            if (photo == null) {
                continue;
            }
            
            LocalDateTime dateTaken = photo.getDateTaken();
            
            if (dateTaken == null) {
                // If photo has no date, include it only if no date filter is specified
                if (startDate == null && endDate == null) {
                    filtered.add(photo);
                }
                continue;
            }
            
            LocalDate photoDate = dateTaken.toLocalDate();
            boolean matchesDate = true;
            
            if (startDate != null && photoDate.isBefore(startDate)) {
                matchesDate = false;
            }
            if (endDate != null && photoDate.isAfter(endDate)) {
                matchesDate = false;
            }
            
            if (matchesDate) {
                filtered.add(photo);
            }
        }
        
        return filtered;
    }
    
    /**
     * Filters photos by tags based on the search criteria.
     * 
     * @param photos the set of photos to filter
     * @param criteria the search criteria containing tag information
     * @return a Set of photos matching the tag criteria
     */
    private static Set<Photo> filterByTags(Set<Photo> photos, SearchCriteria criteria) {
        String tag1Type = criteria.getTag1Type();
        String tag1Value = criteria.getTag1Value();
        String tag2Type = criteria.getTag2Type();
        String tag2Value = criteria.getTag2Value();
        
        boolean useTag1 = tag1Type != null && tag1Value != null && !tag1Value.trim().isEmpty();
        boolean useTag2 = tag2Type != null && tag2Value != null && !tag2Value.trim().isEmpty();
        
        // If no tag filters, return all photos
        if (!useTag1 && !useTag2) {
            return photos;
        }
        
        Set<Photo> filtered = new HashSet<>();
        
        if (useTag1 && useTag2) {
            // Both tags specified - use AND or OR logic
            boolean useAnd = criteria.isUseAndOperator();
            
            for (Photo photo : photos) {
                if (photo == null || photo.getTags() == null) {
                    continue;
                }
                
                boolean hasTag1 = hasTag(photo, tag1Type, tag1Value);
                boolean hasTag2 = hasTag(photo, tag2Type, tag2Value);
                
                if (useAnd) {
                    // AND: photo must have both tags
                    if (hasTag1 && hasTag2) {
                        filtered.add(photo);
                    }
                } else {
                    // OR: photo has either tag
                    if (hasTag1 || hasTag2) {
                        filtered.add(photo);
                    }
                }
            }
        } else if (useTag1) {
            // Only tag1 specified
            for (Photo photo : photos) {
                if (photo != null && photo.getTags() != null && hasTag(photo, tag1Type, tag1Value)) {
                    filtered.add(photo);
                }
            }
        } else {
            // Only tag2 specified
            for (Photo photo : photos) {
                if (photo != null && photo.getTags() != null && hasTag(photo, tag2Type, tag2Value)) {
                    filtered.add(photo);
                }
            }
        }
        
        return filtered;
    }
    
    /**
     * Checks if a photo has a specific tag (case-insensitive matching).
     * 
     * @param photo the photo to check
     * @param tagType the tag type (name)
     * @param tagValue the tag value
     * @return true if the photo has the tag, false otherwise
     */
    private static boolean hasTag(Photo photo, String tagType, String tagValue) {
        if (photo == null || photo.getTags() == null || tagType == null || tagValue == null) {
            return false;
        }
        
        String normalizedTagType = tagType.trim().toLowerCase();
        String normalizedTagValue = tagValue.trim().toLowerCase();
        
        for (Tag tag : photo.getTags()) {
            if (tag == null) {
                continue;
            }
            
            String tagName = tag.getName() != null ? tag.getName().trim().toLowerCase() : "";
            String tagVal = tag.getValue() != null ? tag.getValue().trim().toLowerCase() : "";
            
            if (tagName.equals(normalizedTagType) && tagVal.equals(normalizedTagValue)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Searches photos from a single album based on the given criteria.
     * 
     * @param album the album to search
     * @param criteria the search criteria
     * @return a Set of photos matching the search criteria
     */
    public static Set<Photo> searchPhotos(Album album, SearchCriteria criteria) {
        if (album == null) {
            return new HashSet<>();
        }
        
        List<Album> albums = new ArrayList<>();
        albums.add(album);
        return searchPhotos(albums, criteria);
    }
}

