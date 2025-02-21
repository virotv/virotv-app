package com.pixentv.shared.models;

public class Restrictions {
    private String[] whitelist_countries;

    private String[] black_countries;


    public String[] getWhitelist_countries() {
        return whitelist_countries;
    }

    public void setWhitelist_countries(String[] whitelist_countries) {
        this.whitelist_countries = whitelist_countries;
    }

    public String[] getBlack_countries() {
        return black_countries;
    }

    public void setBlack_countries(String[] black_countries) {
        this.black_countries = black_countries;
    }
}
