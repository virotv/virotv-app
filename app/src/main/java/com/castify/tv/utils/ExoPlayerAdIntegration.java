package com.castify.tv.utils;

import static com.castify.shared.utils.GlobalFuncs.setConstantMacros;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.media3.common.MediaItem;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.SimpleExoPlayer;
import androidx.media3.exoplayer.dash.DashMediaSource;
import androidx.media3.exoplayer.hls.HlsMediaSource;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.media3.ui.PlayerView;

import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.PlayerUtils;
import com.google.ads.interactivemedia.v3.api.*;
import com.google.ads.interactivemedia.v3.api.player.AdMediaInfo;
import com.google.ads.interactivemedia.v3.api.player.VideoAdPlayer;
import com.google.ads.interactivemedia.v3.api.player.VideoProgressUpdate;

import java.util.ArrayList;
import java.util.List;

public class ExoPlayerAdIntegration {

    private final ExoPlayer player;
    private final Context context;
    private final ImaSdkFactory sdkFactory;
    private final AdsLoader adsLoader;
    private final AdsRequest adsRequest;
    private final PlayerView playerView;
    private final ProgressBar adLoadProgressBar;
    private final ConstraintLayout bannerDetails;
    private Runnable func;
    AdsManager adsManager;
    boolean isAdPlaying;
    public ExoPlayerAdIntegration(Context context, ExoPlayer player, PlayerView playerView, ProgressBar adLoadProgressBar, ConstraintLayout bannerDetails, String adTagUrl, VideoCard videoCard, Runnable func) {
        this.context = context;
        this.player = player;
        this.playerView = playerView;
        this.adLoadProgressBar = adLoadProgressBar;
        this.bannerDetails = bannerDetails;
        this.func = func;
        // Initialize IMA SDK
        sdkFactory = ImaSdkFactory.getInstance();
        VideoAdPlayer videoAdPlayer = new ExoPlayerVideoAdPlayer(player, context);


        // Create AdDisplayContainer
        AdDisplayContainer adDisplayContainer = ImaSdkFactory.createAdDisplayContainer(playerView, videoAdPlayer);

        // Initialize AdsLoader
        ImaSdkSettings imaSdkSettings = sdkFactory.createImaSdkSettings();
        adsLoader = sdkFactory.createAdsLoader(context, imaSdkSettings, adDisplayContainer);
        // Set up Ad Request
        adsRequest = sdkFactory.createAdsRequest();
        adsRequest.setVastLoadTimeout(60000);
        adTagUrl = setConstantMacros(adTagUrl);
        adTagUrl = GlobalFuncs.setMacros(adTagUrl, videoCard, null, null);
//        adTagUrl = "https://pubads.g.doubleclick.net/gampad/ads?iu=/21775744923/external/single_ad_samples&sz=640x480&cust_params=sample_ct%3Dlinear&ciu_szs=300x250%2C728x90&gdfp_req=1&output=vast&unviewed_position_start=1&env=vp&impl=s&correlator=";
        adsRequest.setAdTagUrl(adTagUrl);
        Log.e("AdsLoader", adTagUrl);

        // Set up listeners for ad events
        setupAdEventListeners();
    }

    public  void requestAds() {
        adsLoader.requestAds(adsRequest);
        bannerDetails.setVisibility(View.GONE);
        adLoadProgressBar.setVisibility(View.VISIBLE);
    }

    @OptIn(markerClass = UnstableApi.class) private void setupAdEventListeners() {
        adsLoader.addAdsLoadedListener(event -> {
            adsManager = event.getAdsManager();
            adsManager.addAdEventListener(adEvent -> {
                switch (adEvent.getType()) {
                    case LOADED:
                        playerView.setVisibility(View.VISIBLE);
                        playerView.hideController();
                        adsManager.start();
                        break;
                    case CONTENT_RESUME_REQUESTED:
//                        bannerDetails.setVisibility(View.VISIBLE);
                        if (player != null ){
                            player.play();
                        }
                        break;
                    case CONTENT_PAUSE_REQUESTED:
                        adLoadProgressBar.setVisibility(View.GONE);
                        if (player != null ){
                            player.pause();
                        }
                        break;
                    case STARTED:
                        isAdPlaying = true; // Set flag
                        break;
                    case COMPLETED:
                        isAdPlaying = false; // Set flag
                        func.run();
                        break;
                    case AD_BREAK_FETCH_ERROR:
//                        func.run();
                        break;

                }
            });

            adsManager.addAdErrorListener(adErrorEvent -> {
                // Handle ad errors
                isAdPlaying = false; // Set flag
                func.run();

//                bannerDetails.setVisibility(View.VISIBLE);
                Log.e("AdsLoader: ", "Error: ", adErrorEvent.getError());
            });
            adsManager.init();
        });
    }

    public void skipAd() {
        if (adsManager != null && isAdPlaying) {
            Log.e("sKIPPED", "isAdPlaying" );
            adsManager.skip();
        }
    }

    public void release() {
        if (adsLoader != null) {
            adsLoader.release();
        }
        if (player != null) {
            player.release();
        }
    }

    private static class ExoPlayerVideoAdPlayer implements VideoAdPlayer {
        private final ExoPlayer player;
        private final List<VideoAdPlayerCallback> callbacks = new ArrayList<>();
        Context context;
        public ExoPlayerVideoAdPlayer(ExoPlayer player, Context context) {
            this.player = player;
            this.context = context;
        }


        @Override
        public void addCallback(VideoAdPlayerCallback callback) {
            // Add callback handling here (e.g., for tracking ad events).
            callbacks.add(callback);
        }

        @OptIn(markerClass = UnstableApi.class) @Override
        public void loadAd(@NonNull AdMediaInfo adMediaInfo, @NonNull AdPodInfo adPodInfo) {
            Log.e("AdsLoader-URL", adMediaInfo.getUrl());
//            MediaSource adMediaSource = buildMediaSource(Uri.parse(adMediaInfo.getUrl()), context);
//            player.setMediaSource(adMediaSource);
            MediaItem adMediaItem = MediaItem.fromUri(adMediaInfo.getUrl());
            player.setMediaItem(adMediaItem);
            player.prepare();
            player.setPlayWhenReady(true);
            for (VideoAdPlayerCallback callback : callbacks) {
                callback.onPlay(adMediaInfo);
            }
        }

        @Override
        public void pauseAd(@NonNull AdMediaInfo adMediaInfo) {
            player.setPlayWhenReady(false);
        }

        @Override
        public void playAd(@NonNull AdMediaInfo adMediaInfo) {
            player.setPlayWhenReady(true);
        }

        @Override
        public void release() {

        }

        @Override
        public void removeCallback(@NonNull VideoAdPlayerCallback callback) {
            // Remove callback handling here.
            callbacks.remove(callback);
        }

        @Override
        public void stopAd(@NonNull AdMediaInfo adMediaInfo) {
            player.stop();
        }

        @NonNull
        @Override
        public VideoProgressUpdate getAdProgress() {
            return null;
        }

        @Override
        public int getVolume() {
            return 0;
        }

        @OptIn(markerClass = UnstableApi.class) public static MediaSource buildMediaSource(Uri uri, Context context) {
            String path = uri.getPath();
            DefaultDataSource.Factory dataSourceFactory = new DefaultDataSource.Factory(context);
            if (path != null && path.endsWith(".mpd")) {
                return new DashMediaSource.Factory(dataSourceFactory).createMediaSource(MediaItem.fromUri(uri));
            } else if (path != null && path.endsWith(".m3u8")) {
                return new HlsMediaSource.Factory(dataSourceFactory).createMediaSource(MediaItem.fromUri(uri));
            } else {
                return new ProgressiveMediaSource.Factory(dataSourceFactory).createMediaSource(MediaItem.fromUri(uri));
            }
        }
    }
}