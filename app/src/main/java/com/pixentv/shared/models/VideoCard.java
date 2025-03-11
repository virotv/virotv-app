package com.pixentv.shared.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.pixentv.shared.utils.GlobalFuncs;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class VideoCard implements Parcelable {
    @SerializedName("video_id")
    private String id;
    private String title;
    private int duration;
    private long views;
    private String url;
    private String description;
    private String thumbnail;
    private String published_at;


    private String category;
    private boolean detailedCarousel;
    private String streamURL;
    private String videoQuality;
    private String audioQuality;
    private boolean is_live_streaming;
    private String likes;
    private long currentPlayPosition = 0;
    private long cwPos;

    private String videoDuration;
    private transient List<VideoCaption> captions;
    private transient List<ParentalControl> parental_control;
    private JsonObject restrictions;
    private String contentSessionID;
    private String epgStartTime;
    private String epgEndTime;

    private String contentStartTime;
    private String contentEndTime;
    private String eventTime;

    private String thumbnail_playlist;
    private String video_cover;
    private boolean use_hls;
    private String content_type;
    private String nonce;
    private boolean show_ads = true;

    private transient JsonObject graphic;

    private JsonObject epg;

    private String playlistName;
    private String playlistId;
    private boolean isForAd;
    private long storageTime;

    public long getStorageTime() {
        return storageTime;
    }

    public void setStorageTime(long storageTime) {
        this.storageTime = storageTime;
    }

    public boolean isForAd() {
        return isForAd;
    }

    public void setForAd(boolean forAd) {
        isForAd = forAd;
    }

    public List<VideoCaption> getCaptions() {
        return captions;
    }

    public void setCaptions(List<VideoCaption> captions) {
        this.captions = captions;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isDetailedCarousel() {
        return detailedCarousel;
    }

    public void setDetailedCarousel(boolean detailedCarousel) {
        this.detailedCarousel = detailedCarousel;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public String getThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public String getStreamURL() {
        if (GlobalFuncs.hasValue(streamURL)) {
            streamURL = streamURL.trim();
        }
        return streamURL;
    }

    public String getPlaylistName() {
        return playlistName;
    }

    public void setPlaylistName(String playlistName) {
        this.playlistName = playlistName;
    }

    public void setStreamURL(String streamURL) {
        this.streamURL = streamURL;
    }

    public String getVideoQuality() {
        return videoQuality;
    }

    public void setVideoQuality(String videoQuality) {
        this.videoQuality = videoQuality;
    }

    public String getAudioQuality() {
        return audioQuality;
    }

    public void setAudioQuality(String audioQuality) {
        this.audioQuality = audioQuality;
    }

    public String getVideoDuration() {
        return videoDuration;
    }

    public void setVideoDuration(String videoDuration) {
        this.videoDuration = videoDuration;
    }

    public boolean isIs_live_streaming() {
        return is_live_streaming;
    }

    public void setIs_live_streaming(boolean is_live_streaming) {
        this.is_live_streaming = is_live_streaming;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public long getViews() {
        return views;
    }

    public void setViews(int views) {
        this.views = views;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPublished_at() {
        return published_at;
    }

    public void setPublished_at(String published_at) {
        this.published_at = published_at;
    }

    public String getLikes() {
        return likes;
    }

    public void setLikes(String likes) {
        this.likes = likes;
    }

    public long getCurrentPlayPosition() {
        return currentPlayPosition;
    }

    public void setCurrentPlayPosition(long currentPlayPosition) {
        this.currentPlayPosition = currentPlayPosition;
    }

    public List<ParentalControl> getParental_control() {
        return parental_control;
    }

    public void setParental_control(List<ParentalControl> parental_control) {
        this.parental_control = parental_control;
    }

    public JsonObject getRestrictions() {
        return restrictions;
    }

    public void setRestrictions(JsonObject restrictions) {
        this.restrictions = restrictions;
    }

    public String getContentSessionID() {
        return contentSessionID;
    }

    public void setContentSessionID(String contentSessionID) {
        this.contentSessionID = contentSessionID;
    }

    public String getEpgStartTime() {
        return epgStartTime;
    }

    public void setEpgStartTime(String epgStartTime) {
        this.epgStartTime = epgStartTime;
    }

    public String getEpgEndTime() {
        return epgEndTime;
    }

    public void setEpgEndTime(String epgEndTime) {
        this.epgEndTime = epgEndTime;
    }

    public JsonObject getGraphic() {
        return graphic;
    }

    public void setGraphic(JsonObject graphic) {
        this.graphic = graphic;
    }

    public String getThumbnail_playlist() {
        return thumbnail_playlist;
    }

    public void setThumbnail_playlist(String thumbnail_playlist) {
        this.thumbnail_playlist = thumbnail_playlist;
    }

    public String getVideo_cover() {
        return video_cover;
    }

    public void setVideo_cover(String video_cover) {
        this.video_cover = video_cover;
    }

    public boolean isUse_hls() {
        return use_hls;
    }

    public void setUse_hls(boolean use_hls) {
        this.use_hls = use_hls;
    }

    public String getContent_type() {
        return content_type;
    }

    public void setContent_type(String content_type) {
        this.content_type = content_type;
    }

    public String getEventTime() {
        return eventTime;
    }

    public void setEventTime(String eventTime) {
        this.eventTime = eventTime;
    }

    public VideoCard(){}

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }

    public long getCwPos() {
        return cwPos;
    }

    public void setCwPos(long cwPos) {
        this.cwPos = cwPos;
    }

    public boolean isShow_ads() {
        return show_ads;
    }

    public void setShow_ads(boolean show_ads) {
        this.show_ads = show_ads;
    }

    public JsonObject getEpg() {
        return epg;
    }

    public void setEpg(JsonObject epg) {
        this.epg = epg;
    }

    public String getContentStartTime() {
        return contentStartTime;
    }

    public void setContentStartTime(String contentStartTime) {
        this.contentStartTime = contentStartTime;
    }

    public String getPlaylistId() {
        return playlistId;
    }

    public void setPlaylistId(String playlistId) {
        this.playlistId = playlistId;
    }

    public String getContentEndTime() {
        return contentEndTime;
    }

    public void setContentEndTime(String contentEndTime) {
        this.contentEndTime = contentEndTime;
    }

    @SuppressWarnings("unchecked")
    public VideoCard(Parcel in) {
        category = in.readString();
        detailedCarousel = (in.readInt() == 1);
        id = in.readString();
        title = in.readString();
        description = in.readString();
        thumbnail = in.readString();
        streamURL = in.readString();
        videoQuality = in.readString();
        audioQuality = in.readString();
        is_live_streaming = (in.readInt() == 1);
        views = in.readInt();
        likes = in.readString();
        videoDuration = in.readString();
//        captions = (List<VideoCaptions>) in.readValue(VideoCaptions.class.getClassLoader());
        captions = in.readArrayList(VideoCaption.class.getClassLoader());
        parental_control = in.readArrayList(ParentalControl.class.getClassLoader());
        contentSessionID = in.readString();
        epgStartTime = in.readString();
        epgEndTime = in.readString();
//        use_hls = (in.readInt() == 1);
        content_type = in.readString();
        thumbnail_playlist = in.readString();
        video_cover = in.readString();
        epgEndTime = in.readString();
        nonce = in.readString();
        cwPos = in.readLong();
        playlistName = in.readString();
        playlistId = in.readString();
        contentStartTime = in.readString();
        contentEndTime = in.readString();
        storageTime = in.readLong();
    }
    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(category);
        parcel.writeInt(detailedCarousel ? 1 :0);
        parcel.writeString(id);
        parcel.writeString(title);
        parcel.writeString(description);
        parcel.writeString(thumbnail);
        parcel.writeString(streamURL);
        parcel.writeString(videoQuality);
        parcel.writeString(audioQuality);
        parcel.writeInt(is_live_streaming ? 1 : 0);
        parcel.writeLong(views);
        parcel.writeString(likes);
        parcel.writeString(videoDuration);
        parcel.writeList(captions);
        parcel.writeList(parental_control);
        parcel.writeString(contentSessionID);
        parcel.writeString(epgStartTime);
        parcel.writeString(epgEndTime);
        parcel.writeString(content_type);
        parcel.writeString(video_cover);
        parcel.writeString(thumbnail_playlist);
        parcel.writeString(eventTime);
        parcel.writeString(nonce);
        parcel.writeLong(cwPos);
        parcel.writeString(playlistName);
        parcel.writeString(playlistId);
        parcel.writeString(contentStartTime);
        parcel.writeLong(storageTime);
    }

    public static final Creator<VideoCard> CREATOR = new Creator<VideoCard>() {
        @Override
        public VideoCard createFromParcel(Parcel in) {
            return new VideoCard(in);
        }

        @Override
        public VideoCard[] newArray(int size) {
            return new VideoCard[size];
        }
    };

    public VideoCard deepCopy(String playlistId) {
        // Create a Parcel to write the current object
        Parcel parcel = Parcel.obtain();
        this.writeToParcel(parcel, 0);
        parcel.setDataPosition(0); // Reset position for reading

        // Read the copied object from the Parcel
        VideoCard copiedVideoCard = VideoCard.CREATOR.createFromParcel(parcel);
        parcel.recycle(); // Recycle the Parcel to free resources

        // Handle transient fields manually
        if (this.captions != null) {
            copiedVideoCard.captions = new ArrayList<>();
            for (VideoCaption caption : this.captions) {
                copiedVideoCard.captions.add(caption.deepCopy()); // Ensure deep copy if necessary
            }
        }

        if (this.parental_control != null) {
            copiedVideoCard.parental_control = new ArrayList<>();
            for (ParentalControl control : this.parental_control) {
                copiedVideoCard.parental_control.add(control.deepCopy()); // Ensure deep copy if necessary
            }
        }

        if (this.graphic != null) {
            copiedVideoCard.graphic = this.graphic.deepCopy(); // Use deep copy for JsonObject
        }
        copiedVideoCard.playlistId = playlistId;
        return copiedVideoCard;
    }}
