package com.castify.shared.models;

public class Category {
    private String id;
    private String name;
    private String thumbnail;
    private String query;
    private int maxResults;
    private String path;
    private boolean hasVideos;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public int getMaxResults() {
        return maxResults;
    }

    public void setMaxResults(int maxResults) {
        this.maxResults = maxResults;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public boolean isHasVideos() {
        return hasVideos;
    }

    public void setHasVideos(boolean hasVideos) {
        this.hasVideos = hasVideos;
    }
}