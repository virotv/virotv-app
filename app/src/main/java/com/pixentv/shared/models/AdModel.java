package com.pixentv.shared.models;

public class AdModel {
    private String vastURL;

    private boolean preRoll;

    private boolean midRoll;

    private boolean postRoll;

    private String adPod;

    private String vastID;

    private String adInterval;
    private String sdk_type;

    private boolean show_ads = true;

    public String getVastURL() {
        return vastURL;
    }

    public void setVastURL(String vastURL) {
        this.vastURL = vastURL;
    }

    public boolean isPreRoll() {
        return preRoll;
    }

    public void setPreRoll(boolean preRoll) {
        this.preRoll = preRoll;
    }

    public boolean isMidRoll() {
        return midRoll;
    }

    public void setMidRoll(boolean midRoll) {
        this.midRoll = midRoll;
    }

    public boolean isPostRoll() {
        return postRoll;
    }

    public void setPostRoll(boolean postRoll) {
        this.postRoll = postRoll;
    }

    public String getAdPod() {
        return adPod;
    }

    public void setAdPod(String adPod) {
        this.adPod = adPod;
    }

    public String getVastID() {
        return vastID;
    }

    public void setVastID(String vastID) {
        this.vastID = vastID;
    }

    public String getAdInterval() {
        return adInterval;
    }

    public void setAdInterval(String adInterval) {
        this.adInterval = adInterval;
    }

    public String getSdk_type() {
        return sdk_type;
    }

    public void setSdk_type(String sdk_type) {
        this.sdk_type = sdk_type;
    }

    public boolean isShow_ads() {
        return show_ads;
    }

    public void setShow_ads(boolean show_ads) {
        this.show_ads = show_ads;
    }
}
