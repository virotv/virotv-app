package com.castify.shared.utils;

import static com.castify.shared.utils.GlobalFuncs.setConstantMacros;
import static com.castify.shared.utils.GlobalVars.adModel;
import static com.castify.shared.utils.GlobalVars.cwSPref;
import static com.castify.shared.utils.GlobalVars.myListSPref;
import static com.castify.shared.utils.GlobalVars.watchHistoryPref;
import android.util.Pair;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import androidx.annotation.OptIn;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.Timeline;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.common.util.Util;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DataSpec;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.dash.DashMediaSource;
import androidx.media3.exoplayer.hls.HlsMediaSource;
import androidx.media3.exoplayer.ima.ImaAdsLoader;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.media3.exoplayer.source.ads.AdsMediaSource;
import androidx.media3.ui.CaptionStyleCompat;
import androidx.media3.ui.PlayerView;
import androidx.media3.ui.SubtitleView;

import com.castify.shared.models.Analytics;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.google.ads.interactivemedia.v3.api.AdsRequest;
import com.google.ads.interactivemedia.v3.api.ImaSdkFactory;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaQueueItem;
import com.google.common.collect.ImmutableList;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

@OptIn(markerClass = UnstableApi.class)
public class PlayerUtils {
    public  static  List<MediaItem> buildMediaItems(List<VideoCard> videoCards) {
        List<MediaItem> mediaItems = new ArrayList<>();
        for (VideoCard videoCard: videoCards) {
            try {
                mediaItems.add(PlayerUtils.buildMediaItem(videoCard, false));
            } catch (Exception e) {
                GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {
                }.getClass().getEnclosingMethod()), e);
            }
        }
        return mediaItems;
    }

    public static MediaItem buildMediaItem(VideoCard videoCard, boolean tryWithHls, boolean...noAds) {
        String streamUrl = videoCard.getStreamURL();
        streamUrl = setConstantMacros(streamUrl);
        streamUrl = GlobalFuncs.setMacros(streamUrl, videoCard, null, GlobalVars.PLAY_VIDEO);

        MediaMetadata mediaMetadata = new MediaMetadata.Builder()
                .setDescription(videoCard.getDescription())
                .setDisplayTitle(videoCard.getTitle())
                .setTitle(videoCard.getTitle())
                .setArtworkUri(Uri.parse(videoCard.getThumbnail()))
                .build();
        MediaItem mediaItem = new MediaItem.Builder().setUri(Uri.parse(streamUrl)).setMediaId(videoCard.getId()).setMediaMetadata(mediaMetadata).build();
        if (GlobalFuncs.hasValue(videoCard.getContent_type()) && videoCard.getContent_type().equals("audio")) {
            mediaItem = mediaItem.buildUpon().setMimeType(MimeTypes.BASE_TYPE_AUDIO).build();
        }
        if (noAds.length == 0) {
            mediaItem = configAdMediaItem(mediaItem, videoCard, null);
        }
        // Set subtitle if available
        MediaItem.SubtitleConfiguration subtitleC = GlobalFuncs.buildSubtitleConfig(videoCard);
        if (subtitleC != null) {
            mediaItem = mediaItem.buildUpon().setSubtitleConfigurations(ImmutableList.of(subtitleC)).build();
        }

        // configure to use hls if video is hls
        if (videoCard.isUse_hls() || videoCard.getStreamURL() != null && videoCard.getStreamURL().endsWith("m3u8".toLowerCase()) || tryWithHls) {
            mediaItem = mediaItem.buildUpon().setMimeType(MimeTypes.APPLICATION_M3U8).build();
        }
        return mediaItem;
    }



    public static List<MediaQueueItem> getMediaQueueItems( List<VideoCard> videoCards) {
        List<MediaQueueItem> mediaQueueItems = new ArrayList<>();
        for (VideoCard videoCard:  videoCards) {
//            MediaMetadata contentMetadata = new MediaMetadata(MediaMetadata.MEDIA_TYPE_MOVIE);
//            contentMetadata.putString(MediaMetadata.KEY_TITLE, "Test Stream");
//            contentMetadata.addImage(new WebImage(Uri.parse(videoCard.getThumbnail())));
            MediaInfo mediaInfo = new MediaInfo.Builder(videoCard.getStreamURL())
                    .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
                    .setContentType(MimeTypes.VIDEO_UNKNOWN).build();
//                    .setMetadata(contentMetadata).build();
             MediaQueueItem mediaItem = new MediaQueueItem.Builder(mediaInfo).build();
             mediaQueueItems.add(mediaItem);
        }

        return mediaQueueItems;
    }

    public static void configureSubtitleView(PlayerView playerView) {
        try {
            SubtitleView subtitleView = playerView.getSubtitleView();
            if (subtitleView != null) {
                CaptionStyleCompat style = new CaptionStyleCompat(Color.WHITE, Color.parseColor("#66000000"), Color.TRANSPARENT, CaptionStyleCompat.EDGE_TYPE_NONE, Color.TRANSPARENT, null);
                subtitleView.setStyle(style);
                subtitleView.setPaddingRelative(0, 0, 0, 25);
                subtitleView.setPadding(0, 0, 0, 0);
                subtitleView.setClipToPadding(true);
                subtitleView.setUserDefaultTextSize();
                subtitleView.setApplyEmbeddedFontSizes(true);
            }
        }  catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }


    public static void toggleSubtitles(PlayerView playerView, boolean off) {
        SubtitleView subtitleView = playerView.getSubtitleView();
        if (subtitleView != null) {
            if (off) {
                subtitleView.setVisibility(View.INVISIBLE);
            } else {
                subtitleView.setVisibility(View.VISIBLE);
            }
        }
    }


    public static void  sendVideoEnd(GlobalVars.reasonVideoEnd reasonVideoEnd, long currentPos, long videoDuration, VideoCard videoCard, PageModel pageModel, Context...ctx) {
        try {
            DateTime currentTime = new DateTime(DateTimeZone.UTC);
            videoCard.setContentEndTime(currentTime.toString());
            if (reasonVideoEnd.equals(GlobalVars.reasonVideoEnd.VIDEO_END) || currentPos >= (videoDuration - 10)) {
                PlayerUtils.deleteContentFromPrefByKey(cwSPref, videoCard.getId()); // Delete content window (CW) data
            } else {
                videoCard.setCurrentPlayPosition(currentPos);
                PlayerUtils.addCw(videoCard, currentPos, videoDuration);
            }
            if (!reasonVideoEnd.equals(GlobalVars.reasonVideoEnd.VIDEO_END)){
                Analytics.event(Analytics.Events.CONTENT_EXIT, videoCard);
            }
            if (currentPos > 0) {
                addContentToPrefWithTimeKeys(watchHistoryPref, videoCard.getId());
            }
        }  catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        new AppAnalytics(GlobalVars.VIDEO_END, videoCard, pageModel).start();
    }


    public static String[] fetchMyListIds() {
        String[] myListIds = null;
        try {
            Map<String, ?> myListIdsRaw = myListSPref.getAll();
            myListIds = new String[myListIdsRaw.size()];
            int index = 0;
            for (Map.Entry<String, ?>  myListId   : myListIdsRaw.entrySet()) {
                myListIds[index++] = myListId.getKey();
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return myListIds;
    }



    public static void deleteFromMyList(VideoCard videoCard) {
        try {
            if (videoCard == null ) { return; }
            myListSPref.edit().remove(videoCard.getId()).apply();
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    public static void addTMyList(VideoCard videoCard) {
        try {
            if (videoCard == null ) { return; }
            myListSPref.edit().putString(videoCard.getId(), videoCard.getTitle()).apply();
//            GlobalFuncs.toast();
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    public static boolean inMyList (VideoCard videoCard) {
        Map<String, ?> myListIds = myListSPref.getAll();
        if (myListIds.isEmpty()) {
            return false;
        }

        for (Map.Entry<String, ?> myListId : myListIds.entrySet()) {
            if (videoCard.getId().equals(myListId.getKey())) {
                return true;
            }
        }
        return  false;
    }

    public static void addContentToPrefWithTimeKeys(SharedPreferences pref, String key) {
        try {
            if (key == null || key.isEmpty()){
                return;
            }
            Date currentTime = new Date();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            String timeString = dateFormat.format(currentTime);
            pref.edit().putString(key, timeString).apply();
            if (pref == GlobalVars.myListSPref) {
                VideoCard videoCard = DataOrganizer.getAVideoContent(key);
                Analytics.event(Analytics.Events.CONTENT_LIKE, videoCard);
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    public static boolean containsKeyInPref(SharedPreferences pref, String keyToCheck) {
        try {
            if (keyToCheck == null || keyToCheck.isEmpty()) {
                return false; // Invalid key
            }
            return pref.contains(keyToCheck);
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
            return false; // Return false in case of an error
        }
    }

    public static List<String> getContentsFromPrefSortedByTime(SharedPreferences pref) {
        List<Map.Entry<String, String>> entries = new ArrayList<>();

        // Step 1: Collect all entries
        for (Map.Entry<String, ?> entry : pref.getAll().entrySet()) {
            if (entry.getValue() instanceof String) {
                entries.add(new AbstractMap.SimpleEntry<>(entry.getKey(), (String) entry.getValue()));
            }
        }

        // Step 2: Sort entries by timestamp in descending order
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        entries.sort((e1, e2) -> {
            try {
                Date date1 = dateFormat.parse(e1.getValue());
                Date date2 = dateFormat.parse(e2.getValue());
                assert date2 != null;
                return date2.compareTo(date1); // Descending order
            } catch (Exception e) {
                GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {
                }.getClass().getEnclosingMethod()), e);
                return 0;
            }
        });

        // Step 3: Extract keys in sorted order
        List<String> sortedKeys = new ArrayList<>();
        for (Map.Entry<String, String> entry : entries) {
            sortedKeys.add(entry.getKey());
        }

        return sortedKeys;
    }

    public static void deleteContentFromPrefByKey(SharedPreferences pref, String keyToDelete) {
        try {
            if (keyToDelete == null || keyToDelete.isEmpty()) {
                return; // Exit if the key is null or empty
            }
            // Check if the key exists in SharedPreferences
            if (pref.contains(keyToDelete)) {
                pref.edit().remove(keyToDelete).apply(); // Remove the key
                Log.e("SharedPreferences", "Key deleted: " + keyToDelete);
            } else {
                Log.e("SharedPreferences", "Key not found: " + keyToDelete);
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }




    public static  MediaItem configAdMediaItem(MediaItem mediaItem, VideoCard videoCard, PageModel pageModel) {
        try {
            if (!videoCard.isShow_ads() ) {
               return mediaItem;
            }

            String AD_URL = adModel.getVastURL();
            AD_URL = setConstantMacros(AD_URL);
            AD_URL = GlobalFuncs.setMacros(AD_URL, videoCard, pageModel, null);
            if(GlobalFuncs.hasValue(AD_URL)) {
                if (GlobalFuncs.hasValue(videoCard.getNonce())) {
//                    AD_URL +=  "&u_paln=" + videoCard.getNonce(); // Ad the nonce
                    AD_URL = AD_URL.replace("[PAL_STRING]", videoCard.getNonce());
                }
                mediaItem = mediaItem.buildUpon().setAdsConfiguration(new MediaItem.AdsConfiguration.Builder(Uri.parse(AD_URL)).build()).build();
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return mediaItem;
    }

    public static List<VideoCard> getEpgData(VideoCard videoPlaying)    {
        List<VideoCard> epgVideoCards = new ArrayList<>();
        try {
            if (videoPlaying.getEpg() == null) {
                return epgVideoCards;
            }
            JsonObject epgObj = videoPlaying.getEpg();
            JsonElement epgElem = epgObj.get("link");
            if (epgElem == null) {
                return epgVideoCards;
            }
            String epgUrl = epgObj.get("link").getAsString();
//            epgUrl = "https://cdn.castify.ai/files/video_libraries/lw/290/35/705/epg/reclXZ9lPJjrXBDT7.json";
            if (GlobalFuncs.hasValue(epgUrl)) {
                JsonObject response = HttpConnect.getReq(epgUrl, null);
                if (response != null) {
                        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        Date date = new Date();
                        String d = dateFormat.format(date);
                        JsonElement epgData = response.get("2024-02-26");
                        if (epgData != null) {
                            JsonArray currentEpg = epgData.getAsJsonArray();
                            for (int x = 0; x < currentEpg.size(); x++) {
                                JsonObject epg = currentEpg.get(x).getAsJsonObject();
                                VideoCard videoCard = new VideoCard();
                                videoCard.setTitle(epg.get("title").getAsString());
                                String startTimeS = epg.get("start_time").getAsString();
                                String endTimeS = epg.get("end_time").getAsString();

                                videoCard.setEpgStartTime(startTimeS);
                                videoCard.setEpgEndTime(endTimeS);
                                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
                                videoCard.setDescription( sdf.format(new Date(Long.parseLong(startTimeS)  *1000L)) + " - " + sdf.format(new Date(Long.parseLong(endTimeS)*1000L)));

                                videoCard.setId(epg.get("index").getAsString());
                                JsonObject icon = epg.getAsJsonObject("icon");
                                if (icon != null) {
                                    String thumbnail = icon.get("url").getAsString();
                                    videoCard.setThumbnail(thumbnail);
                                }
                                epgVideoCards.add(videoCard);
                            }
                        }
                    }
            }
        }catch (Exception e) {
           GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return  epgVideoCards;
    }

    public static void loadAds(ExoPlayer player, VideoCard videoCard, ImaAdsLoader imaAdsLoader, MediaSource.Factory mediaSourceFactory, PlayerView playerView, long...pos) {
        try {
            ImaSdkFactory sdkFactory = ImaSdkFactory.getInstance();
            AdsRequest adsRequest = sdkFactory.createAdsRequest();
            String adUrl = GlobalFuncs.setMacros(adModel.getVastURL(), videoCard, null,  GlobalVars.PLAY_VIDEO);
            adsRequest.setAdTagUrl(adUrl);
            adsRequest.setAdWillAutoPlay(true);
            adsRequest.setContentTitle(videoCard.getTitle());
            adsRequest.setContentDuration(player.getContentDuration());
            adsRequest.setContentUrl(videoCard.getStreamURL());
            if (imaAdsLoader.getAdsLoader() != null) {
                imaAdsLoader.getAdsLoader().addAdsLoadedListener(adsManagerLoadedEvent -> {
                    adsManagerLoadedEvent.getAdsManager().init();
                    adsManagerLoadedEvent.getAdsManager().start();
                });
                imaAdsLoader.getAdsLoader().addAdErrorListener(adErrorEvent -> {
                   try {
                       Log.e("Error", "AdError", adErrorEvent.getError());
                       new AppAnalytics(GlobalVars.AD_ERROR, videoCard, null).start();
                       long adInterval = (Integer.parseInt(adModel.getAdInterval()))* 1000L;
                       // request again after the ad interval value
                       new Timer().schedule(new TimerTask() {
                           @Override
                           public void run() {
                               Handler handler = new Handler(Looper.getMainLooper());
                               handler.post(() -> {
                                   loadAds(player, videoCard, imaAdsLoader, mediaSourceFactory, playerView, pos);// Reschedule the ad after adInterval
                               });
                           }
                       }, adInterval);
                   } catch (Exception e) {
                       GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
                   }

                });
                Analytics.event(Analytics.Events.AD_REQUEST, videoCard);// Player is buffering
                new AppAnalytics(GlobalVars.AD_REQUEST, videoCard, null).start();
                imaAdsLoader.getAdsLoader().requestAds(adsRequest);
            } else {
                player.play();
                Log.e("imaAdsLoader", "isnull");
//                player.setMediaItem(PlayerUtils.buildMediaItem(videoCard, false), pos != null && pos.length > 0 ? pos[0] : 0);
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    public static AdsMediaSource buildAdMediaSource(VideoCard videoCard, ImaAdsLoader imaAdsLoader, MediaSource.Factory mediaSourceFactory, PlayerView playerView) {
        DataSpec dataSpec = new DataSpec(Uri.parse(adModel.getVastURL()));
        Random rand = new Random();
        int r = rand.nextInt((170 -  1) + 100); // get random Video
        Object adId = String.valueOf(r);

        MediaSource contentMediaSource = buildMediaSource(Uri.parse(videoCard.getStreamURL()));
        mediaSourceFactory.createMediaSource(PlayerUtils.buildMediaItem(videoCard, false));

        // Set up AdsMediaSource
        return new AdsMediaSource(
                contentMediaSource, dataSpec, adId, mediaSourceFactory,
                imaAdsLoader, playerView);
    }

    public static  MediaSource buildMediaSource(Uri uri) {
        DataSource.Factory dataSourceFactory = new DefaultHttpDataSource.Factory();
        int type = Util.inferContentType(uri);
        switch (type) {
            case C.CONTENT_TYPE_DASH:
                return new DashMediaSource.Factory(dataSourceFactory).createMediaSource(MediaItem.fromUri(uri));
            case C.CONTENT_TYPE_HLS:
                return new HlsMediaSource.Factory(dataSourceFactory).createMediaSource(MediaItem.fromUri(uri));
            default:
                return new ProgressiveMediaSource.Factory(dataSourceFactory).createMediaSource(MediaItem.fromUri(uri));
        }
    }

    public static long getAdDurationFromTimeline(Timeline timeline) {
        long adDuration = 0;
        int windowCount = timeline.getWindowCount();
        for (int i = 0; i < windowCount; i++) {
            Timeline.Window window = new Timeline.Window();
            timeline.getWindow(i, window);
            if (window.isDynamic || window.isPlaceholder || window.durationUs == C.TIME_UNSET) {
                // Ignore dynamic windows, placeholders, and windows with unset duration
                continue;
            }
            adDuration += window.durationUs / 1000; // Convert microseconds to milliseconds
        }
        return adDuration;
    }


    public static PlayList setupBanner() {
        PlayList playList = DataOrganizer.getAPlaylist(GlobalVars.bannerPlayListId);
        if (playList == null) {
            playList = new PlayList();
            playList.setEntity_id(GlobalVars.bannerPlayListId);
            playList.setName("Banner");
        }
        return playList;
    }

    public static PlayList getCW() {
        PlayList playList = DataOrganizer.getAPlaylist(GlobalVars.cwPlayListId);
        if (playList == null) {
            playList = new PlayList();
            playList.setEntity_id(GlobalVars.cwPlayListId);
            playList.setName(GlobalVars.cwHeaderTitle);
        }

        String[] cwIds = PlayerUtils.getCwVideoIdsSortedByTime().toArray(new String[0]);
        playList.setItemIds(cwIds);
        playList.setDetailedCarousel(true);
//        getPlayListVideos(playList);
        return playList;
    }

    public static void addCw(VideoCard videoCard, long currentPos, long videoDuration) {
        if (currentPos > 10 && currentPos <= (videoDuration - 10)) {
            SharedPreferences preferences = cwSPref;
            // Find and remove existing entry for the video
            Map<String, ?> allEntries = preferences.getAll();
            String existingKey = null;

            for (String key : allEntries.keySet()) {
                if (key.equals(videoCard.getId())) {
                    existingKey = key;
                    break;
                }
            }

            if (existingKey != null) {
                preferences.edit().remove(existingKey).apply(); // Remove the old entry
            }

            // Add the video with a new timestamp
            String value = System.currentTimeMillis() + "_" + currentPos;
            preferences.edit().putString(videoCard.getId() , value).apply();
        }
    }

    public static void deleteCW( String videoId) {
        // Get all entries from SharedPreferences
        Map<String, ?> allEntries = cwSPref.getAll();
        String keyToDelete = null;

        // Find the key matching the video ID
        for (String key : allEntries.keySet()) {
            if (key.startsWith(videoId + "_")) { // Match the video ID with the key
                keyToDelete = key;
                break;
            }
        }

        // Remove the key if found
        if (keyToDelete != null) {
            cwSPref.edit().remove(keyToDelete).apply();
            Log.e("Preferences", "Deleted video: " + videoId);
        } else {
            Log.e("Preferences", "Video not found: " + videoId);
        }
    }

    public static List<String> getCwVideoIdsSortedByTime() {
        SharedPreferences preferences = cwSPref;
        Map<String, ?> allEntries = preferences.getAll();

        // List to hold pairs of keys and their timestamps
        List<Pair<String, Long>> entriesWithTimestamps = new ArrayList<>();

        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            String key = entry.getKey();
            String value = String.valueOf(entry.getValue());

            // Parse the stored value (format: timestamp_currentPos)
            String[] parts = value.split("_");
            if (parts.length == 2) {
                try {
                    long timestamp = Long.parseLong(parts[0]);
                    entriesWithTimestamps.add(new Pair<>(key, timestamp));
                }  catch (Exception e) {
                    GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
            }
        }

        // Sort the list by timestamp (second element in the Pair)
        entriesWithTimestamps.sort((pair1, pair2) -> Long.compare(pair2.second, pair1.second));

        // Extract and return the sorted keys
        List<String> sortedKeys = new ArrayList<>();
        for (Pair<String, Long> pair : entriesWithTimestamps) {
            sortedKeys.add(pair.first);
        }

        return sortedKeys;
    }

    public static void cwVideoConfig(VideoCard videoCard) {
        if (videoCard != null) {
            videoCard.setCwPos(0);
            try {
                Map<String, ?> cwIds = cwSPref.getAll();
                for (Map.Entry<String, ?> cwId : cwIds.entrySet()) {
                    if (videoCard.getId().equals(cwId.getKey())) {
                        String[] value = cwId.getValue().toString().split("_");
                        if (value.length > 1) {
                            videoCard.setStorageTime(Long.parseLong(value[0]));
                        }
                        videoCard.setCwPos(Long.parseLong(String.valueOf(value[1])));
                        break;
                    }
                }
            } catch (Exception e) {
                GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
            }
        }
    }

    public static Map.Entry<PlayList, List<VideoCard>> getNextPlaylistAndVideos(String currentPlaylistId) {
        Iterator<Map.Entry<PlayList, List<VideoCard>>> iterator = GlobalVars.videos.entrySet().iterator();
        PlayList previousPlaylist = null;

        while (iterator.hasNext()) {
            Map.Entry<PlayList, List<VideoCard>> entry = iterator.next();
            PlayList currentPlaylist = entry.getKey();

            if (previousPlaylist != null && Objects.equals(previousPlaylist.getEntity_id(), currentPlaylistId)) {
                // Return both the next playlist and its videos
                return entry;
            }
            previousPlaylist = currentPlaylist; // Move to the next playlist
        }
        return null; // Return null if no next playlist is found
    }
}