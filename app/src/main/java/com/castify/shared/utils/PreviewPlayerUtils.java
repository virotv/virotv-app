package com.castify.shared.utils;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.Timeline;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultDataSourceFactory;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.ui.PlayerView;

import com.castify.shared.models.Analytics;
import com.castify.shared.models.VideoCard;
import com.castify.tv.presenters.ContentCardDefault;

import java.util.Objects;

public class PreviewPlayerUtils {

//    boolean playPreview;
    Context context;
    boolean previewDidPlay;
    public PreviewPlayerUtils(Context context) {
//        this.playPreview = playPreview;
        this.context = context;
    }

    @OptIn(markerClass = UnstableApi.class)
    public ExoPlayer cardPlayer(Context context) {
        DefaultLoadControl.Builder loadBuilder = new DefaultLoadControl.Builder(); // Create a load control builder
        final int loadControlStartBufferMs = 1500; // Set start buffer duration
        loadBuilder.setBufferDurationsMs(DefaultLoadControl.DEFAULT_MIN_BUFFER_MS, DefaultLoadControl.DEFAULT_MAX_BUFFER_MS, loadControlStartBufferMs, DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS); // Set buffer durations
        DataSource.Factory dataSourceFactory = new DefaultDataSourceFactory(context, GlobalVars.USER_AGENT);
        MediaSource.Factory mediaSourceFactory = new DefaultMediaSourceFactory(dataSourceFactory); // Set ad loader and ad view providers
        return new ExoPlayer.Builder(context) // Create an ExoPlayer builder
                .setLoadControl(loadBuilder.build()) // Set load control
                .setMediaSourceFactory(mediaSourceFactory) // Set media source factory
                .build();
    }

    @OptIn(markerClass = UnstableApi.class) public void playVideo(ExoPlayer player, PlayerView playerView, VideoCard videoCard) {
        if (playerView == null) {
            return;
        }
        if (videoCard ==  null ) {
            return;
        }

        if (player == null) {
            player = cardPlayer(context);
        }

        int randomStartPos;
        if (Integer.parseInt(videoCard.getVideoDuration()) > 0 ) {
            // Calculate a random start position within the video duration
            randomStartPos = GlobalFuncs.genRandomNum( Integer.parseInt(videoCard.getVideoDuration())/ 4, Integer.parseInt(videoCard.getVideoDuration())/2);
        } else {
            randomStartPos = 0;
        }
//        new Handler(Looper.getMainLooper()).post(()->{
        playerView.hideController(); // Hide the player controls
        player.setMediaItem(PlayerUtils.buildMediaItem(videoCard, false), randomStartPos); // Set the media item for the player
        player.prepare();
        player.setPlayWhenReady(true);
//        });
    }

    public void releasePlayer(ExoPlayer player, PlayerView playerView, VideoCard videoCard, Player.Listener playbackStateListener) {
        try {
//            new Handler(Looper.getMainLooper()).post(()->{
                if (player != null) { // Check if the player is not null
                    if (player.getCurrentPosition() > 0) {
                        Analytics.event(Analytics.Events.CONTENT_PREVIEW_EXIT, videoCard);
                    }
                    player.stop();
                    player.removeListener(playbackStateListener); // Remove the playback state listener
                    playerView.setPlayer(null); // Set the player view'splayer to null
                    player.release(); // Release the player
                    player = null;
                    changePlayerVisibility(playerView, false);
                }
//            });
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during player release
        }
    }

    public Player.Listener playerListener(ExoPlayer player, PlayerView playerView, VideoCard videoCard) {
        Player.Listener listener = new Player.Listener() {

            @Override
            public void onTimelineChanged(Timeline timeline, int reason) {
                // Not implemented
            }

            @Override
            public void onPlaybackStateChanged(int state) {
                try {
                    switch (state) {
                        case ExoPlayer.STATE_READY: // Player is ready
                            Analytics.event(Analytics.Events.CONTENT_PREVIEW_START, videoCard);
                            changePlayerVisibility(playerView, true);
                            // Schedule to stop the player after 30 sec
                            if (!previewDidPlay && player != null ) {
                                new android.os.Handler().postDelayed(() -> {
                                    if (player != null && player.getCurrentPosition() > 0) {
                                        previewDidPlay = true;
                                        Analytics.event(Analytics.Events.CONTENT_PREVIEW_END, videoCard);
                                    }
                                    releasePlayer(player, playerView, videoCard, this);
                                }, 30000);
                            }
                            break;
                        case ExoPlayer.STATE_ENDED: // Playback ended
                            previewDidPlay = true;
                            changePlayerVisibility(playerView, false);
                            releasePlayer(player, playerView, videoCard, this);
                            break;
                        case Player.STATE_BUFFERING: // Player is buffering
                            Analytics.event(Analytics.Events.CONTENT_PREVIEW_BUFFERING, videoCard);
                            changePlayerVisibility(playerView, false);
                        case Player.STATE_IDLE: // Player is idle
                            changePlayerVisibility(playerView, false);
                            break;
                        default:
                            changePlayerVisibility(playerView, false);
                            break;
                    }
                } catch (Exception e) {
                    GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during player release
                }
            }

            @Override
            public void onPlayerError(@NonNull PlaybackException e) { // Handle player error
                Analytics.event(Analytics.Events.CONTENT_PREVIEW_ERROR, videoCard);
            }
        };
        return listener;
    }
    public  class PlaybackStateListener implements Player.Listener {
//        ContentCardDefault.CustomViewHolder viewHolder;
        ExoPlayer player;
        PlayerView playerView;
        VideoCard videoCard;
        PlaybackStateListener(ExoPlayer player, PlayerView playerView, VideoCard videoCard) {
            this.player = player;
            this.playerView = playerView;
            this.videoCard = videoCard;
            player.addListener(this);
        }
    }

    void  changePlayerVisibility(View view, boolean isVisible) {
        if (isVisible) {
            fadeIn(view);
        } else {
            fadeOut(view);
        }
    }
    public void fadeIn(View view) {
        if (view.getVisibility() == View.VISIBLE) {
            return;
        }
        view.setVisibility(View.VISIBLE);
        view.setAlpha(0f);
        view.animate()
                .alpha(1f)
                .setDuration(500) // Duration in milliseconds
                .setListener(null).start();
    }
    public void fadeOut(View view) {
        if (view.getVisibility() == View.GONE) {
            return;
        }
        view.animate()
                .alpha(0f)
                .setDuration(500) // Duration in milliseconds
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        view.setVisibility(View.GONE);
                    }
                }).start();
    }


}
