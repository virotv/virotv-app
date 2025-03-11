package com.pixentv.shared.models;

public class Settings {
    private boolean enablePlayerTimerBar;
    private boolean isTest = true;

    public boolean isEnablePlayerTimerBar() {
        return enablePlayerTimerBar;
    }

    public void setEnablePlayerTimerBar(boolean enablePlayerTimerBar) {
        this.enablePlayerTimerBar = enablePlayerTimerBar;
    }

    public boolean isTest() {
        return isTest;
    }

    public void setTest(boolean test) {
        isTest = test;
    }
}