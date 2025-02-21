package com.pixentv.shared.models;

import java.io.Serializable;

public class ParentalControl implements Serializable {
    private String title;
    private String description;
    private String image;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    /**
     * Creates a deep copy of the current object.
     */
    public ParentalControl deepCopy() {
        ParentalControl copy = new ParentalControl();
        copy.setTitle(this.title); // Copy the title field
        copy.setDescription(this.description); // Copy the description field
        copy.setImage(this.image); // Copy the image field
        return copy;
    }
}