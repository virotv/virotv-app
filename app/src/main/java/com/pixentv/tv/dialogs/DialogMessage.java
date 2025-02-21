package com.pixentv.tv.dialogs;

public enum DialogMessage {
    PAGE_DIALOG_APP_LAUNCH_ERROR("App not able to launch", "An unexpected error has occurred that is preventing this app from starting!.", "Relaunch",  "Exit"),
    PAGE_DIALOG_CONTENT_PLAY_ERROR("Content Unavailable", "The requested content is currently unavailable.", "Play Next", "Back"),
    PAGE_DIALOG_LIVE_STREAM_ERROR("Live Stream Error", "An unexpected error has occurred that is preventing this Live Stream from playing!.", "Retry", "Exit"),
    PAGE_DIALOG_APP_EXIT("You are about to exit", "Are you sure you want to continue?", "Yes", "No"),
    NO_INTERNET("No Internet", "Please check your internet connection and try again.", "Retry", "Exit"),
    PAGE_DIALOG_NO_CHANNEL_CONTENT("App Content Unavailable", "No content available at the moment, please try again later.", "OK", null),
    STREAM_ERROR("Stream Error", "Video can\\'t be played at the moment. Try again later!.", "Play Next", "Back"),
    CUSTOM_MESSAGE(null, null, null, null);

    private String title;
    private String message;
    private String yesActionTxt;
    private String noActionTxt;

    DialogMessage(String title, String message, String yesActionTxt, String noActionTxt) {
        this.title = title;
        this.message = message;
        this.yesActionTxt = yesActionTxt;
        this.noActionTxt = noActionTxt;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getYesActionTxt() {
        return yesActionTxt;
    }

    public String getNoActionTxt() {
        return noActionTxt;
    }
    // Convenience method for setting both dynamically
    public void setDynamicMessage(String title, String message, String yesActionTxt, String noActionTxt) {
        this.title = title;
        this.message = message;
        this.yesActionTxt = yesActionTxt;
        this.noActionTxt = noActionTxt;
    }
}
