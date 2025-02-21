package com.pixentv.shared.models.plugins;

public class ApplovinModel {
    private String name;
    private String appOpenAdUnitId;
    private String uCTemplateId;

    private String interstitialAdUnitId;
    private String bannerAdUnitId;
    private String placementId;
    private String[] adPoints;



    public void setName(String name) {
        this.name = name;
    }

    public String getInterstitialAdUnitId() {
        return interstitialAdUnitId;
    }

    public void setInterstitialAdUnitId(String interstitialAdUnitId) {
        this.interstitialAdUnitId = interstitialAdUnitId;
    }

    public String getBannerAdUnitId() {
        return bannerAdUnitId;
    }

    public void setBannerAdUnitId(String bannerAdUnitId) {
        this.bannerAdUnitId = bannerAdUnitId;
    }

    public String getPlacementId() {
        return placementId;
    }

    public void setPlacementId(String placementId) {
        this.placementId = placementId;
    }

    public String[] getAdPoints() {
        return adPoints;
    }

    public void setAdPoints(String[] adPoints) {
        this.adPoints = adPoints;
    }

    public String getName() {
        return name;
    }

    public String getAppOpenAdUnitId() {
        return appOpenAdUnitId;
    }

    public void setAppOpenAdUnitId(String appOpenAdUnitId) {
        this.appOpenAdUnitId = appOpenAdUnitId;
    }

    public String getuCTemplateId() {
        return uCTemplateId;
    }

    public void setuCTemplateId(String uCTemplateId) {
        this.uCTemplateId = uCTemplateId;
    }
}
