package com.pixentv.shared.models;

import com.pixentv.shared.utils.GlobalVars;
import com.google.gson.JsonObject;

import java.io.Serializable;
import java.util.List;

public class PlayList implements Serializable {
    private String entity_id;
    private GlobalVars.ContentTypes type;
    private String name;
    private String[] page_type_ids;
    private String description;
    private String[] parent_category_ids;
    private boolean detailedCarousel;
    private String keyword;
    private String color;
    private String text_color;
    private String background_image;
    private String[] itemIds;
    private String[] page_ids;
    private int level_id;
    private String image;
    private int bgImage;
    private boolean isAd;
    private boolean isCw;
    private String feature_client;
    private String[] playlist_ids;
    private String[] children_category_ids;
    private transient JsonObject restrictions;
    private transient JsonObject graphic;
    private List<VideoCard> videos;

    public String[] getPage_type_ids() {
        return page_type_ids;
    }

    public void setPage_type_ids(String[] page_type_ids) {
        this.page_type_ids = page_type_ids;
    }

    public String getEntity_id() {
        return entity_id;
    }

    public void setEntity_id(String entity_id) {
        this.entity_id = entity_id;
    }



    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String[] getParent_category_ids() {
        return parent_category_ids;
    }

    public void setParent_category_ids(String[] parent_category_ids) {
        this.parent_category_ids = parent_category_ids;
    }

    public GlobalVars.ContentTypes getType() {
        return type;
    }

    public void setType(GlobalVars.ContentTypes type) {
        this.type = type;
    }

    public String[] getItemIds() {
        return itemIds;
    }

    public void setItemIds(String[] itemIds) {
        this.itemIds = itemIds;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getText_color() {
        return text_color;
    }

    public void setText_color(String text_color) {
        this.text_color = text_color;
    }

    public String getBackground_image() {
        return background_image;
    }

    public void setBackground_image(String background_image) {
        this.background_image = background_image;
    }

    public String[] getPage_ids() {
        return page_ids;
    }

    public void setPage_ids(String[] page_ids) {
        this.page_ids = page_ids;
    }

    public int getLevel_id() {
        return level_id;
    }

    public void setLevel_id(int level_id) {
        this.level_id = level_id;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public boolean isDetailedCarousel() {
        return detailedCarousel;
    }

    public void setDetailedCarousel(boolean detailedCarousel) {
        this.detailedCarousel = detailedCarousel;
    }

    public int getBgImage() {
        return bgImage;
    }

    public void setBgImage(int bgImage) {
        this.bgImage = bgImage;
    }

    public boolean isAd() {
        return isAd;
    }

    public void setAd(boolean ad) {
        isAd = ad;
    }

    public String[] getPlaylist_ids() {
        return playlist_ids;
    }

    public void setPlaylist_ids(String[] playlist_ids) {
        this.playlist_ids = playlist_ids;
    }

    public String[] getChildren_category_ids() {
        return children_category_ids;
    }

    public void setChildren_category_ids(String[] children_category_ids) {
        this.children_category_ids = children_category_ids;
    }

    public JsonObject getRestrictions() {
        return restrictions;
    }

    public void setRestrictions(JsonObject restrictions) {
        this.restrictions = restrictions;
    }

    public JsonObject getGraphic() {
        return graphic;
    }

    public void setGraphic(JsonObject graphic) {
        this.graphic = graphic;
    }

    public boolean isCw() {
        return isCw;
    }

    public void setCw(boolean cw) {
        isCw = cw;
    }

    public String getFeature_client() {
        return feature_client;
    }

    public void setFeature_client(String feature_client) {
        this.feature_client = feature_client;
    }

    public List<VideoCard> getVideos() {
        return videos;
    }

    public void setVideos(List<VideoCard> videos) {
        this.videos = videos;
    }
}
