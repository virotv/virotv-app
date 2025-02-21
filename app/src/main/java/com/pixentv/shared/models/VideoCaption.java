package com.pixentv.shared.models;

import java.io.Serializable;

public class VideoCaption implements Serializable {
    private String kind;
    private String srclang;
    private String src;
    private String label;

    public String getKind() {
        return kind;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }

    public String getSrclang() {
        return srclang;
    }

    public void setSrclang(String srclang) {
        this.srclang = srclang;
    }

    public String getSrc() {
        return src;
    }

    public void setSrc(String src) {
        this.src = src;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }
    /**
     * Creates a deep copy of the current object.
     */
    public VideoCaption deepCopy() {
        VideoCaption copy = new VideoCaption();
        copy.setKind(this.kind); // Copy the kind field
        copy.setSrclang(this.srclang); // Copy the srclang field
        copy.setSrc(this.src); // Copy the src field
        copy.setLabel(this.label); // Copy the label field
        return copy;
    }
}

