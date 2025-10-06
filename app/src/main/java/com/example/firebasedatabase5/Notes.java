package com.example.firebasedatabase5;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Notes {
    private String title;
    private String content;
    private String key;
    private long timestamp;
    private boolean isPinned;
    private String category;
    private int color;

    // Empty constructor required for Firebase
    public Notes() {
        this.timestamp = System.currentTimeMillis();
        this.isPinned = false;
        this.category = "General";
        this.color = 0;
    }

    public Notes(String title, String content, String key) {
        this.title = title;
        this.content = content;
        this.key = key;
        this.timestamp = System.currentTimeMillis();
        this.isPinned = false;
        this.category = "General";
        this.color = 0;
    }

    public Notes(String title, String content, String key, long timestamp, boolean isPinned, String category, int color) {
        this.title = title;
        this.content = content;
        this.key = key;
        this.timestamp = timestamp;
        this.isPinned = isPinned;
        this.category = category;
        this.color = color;
    }

    // Getters and setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isPinned() {
        return isPinned;
    }

    public void setPinned(boolean pinned) {
        isPinned = pinned;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    // Utility methods
    public String getFormattedTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    public String getRelativeTimestamp() {
        long now = System.currentTimeMillis();
        long diff = now - timestamp;
        
        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        
        if (days > 0) {
            return days + " day" + (days > 1 ? "s" : "") + " ago";
        } else if (hours > 0) {
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        } else if (minutes > 0) {
            return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
        } else {
            return "Just now";
        }
    }

    public String getPreview() {
        if (content == null || content.isEmpty()) {
            return "No content";
        }
        return content.length() > 100 ? content.substring(0, 100) + "..." : content;
    }

    @Override
    public String toString() {
        return "Notes{" +
                "title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", key='" + key + '\'' +
                ", timestamp=" + timestamp +
                ", isPinned=" + isPinned +
                ", category='" + category + '\'' +
                ", color=" + color +
                '}';
    }
}

