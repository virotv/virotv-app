package com.castify.shared.models;

import com.google.gson.JsonObject;

public class ManifestModel {
    private String content_feed_url;

    private String splash_screen;
    private JsonObject multi_geo_content;
    private String content_feed_url_compressed;
    private String content_feed_hash;
    private String translation_url;
    private String channel_status;
    private String channel_hash;
    private BeaconModel beacons;
    private String channel_settings_url;


    public String getContent_feed_url() {
        return content_feed_url;
    }

    public void setContent_feed_url(String content_feed_url) {
        this.content_feed_url = content_feed_url;
    }

    public String getSplash_screen() {
        return splash_screen;
    }

    public void setSplash_screen(String splash_screen) {
        this.splash_screen = splash_screen;
    }

    public JsonObject getMulti_geo_content() {
        return multi_geo_content;
    }

    public void setMulti_geo_content(JsonObject multi_geo_content) {
        this.multi_geo_content = multi_geo_content;
    }

    public String getContent_feed_url_compressed() {
        return content_feed_url_compressed;
    }

    public void setContent_feed_url_compressed(String content_feed_url_compressed) {
        this.content_feed_url_compressed = content_feed_url_compressed;
    }

    public String getContent_feed_hash() {
        return content_feed_hash;
    }

    public void setContent_feed_hash(String content_feed_hash) {
        this.content_feed_hash = content_feed_hash;
    }

    public String getTranslation_url() {
        return translation_url;
    }

    public void setTranslation_url(String translation_url) {
        this.translation_url = translation_url;
    }

    public String getChannel_status() {
        return channel_status;
    }

    public void setChannel_status(String channel_status) {
        this.channel_status = channel_status;
    }

    public String getChannel_hash() {
        return channel_hash;
    }

    public void setChannel_hash(String channel_hash) {
        this.channel_hash = channel_hash;
    }

    public BeaconModel getBeacons() {
        return beacons;
    }

    public void setBeacons(BeaconModel beacons) {
        this.beacons = beacons;
    }

    public String getChannel_settings_url() {
        return channel_settings_url;
    }

    public void setChannel_settings_url(String channel_settings_url) {
        this.channel_settings_url = channel_settings_url;
    }
}
