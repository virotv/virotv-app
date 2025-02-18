package com.castify.tv.presenters;

import static android.view.View.GONE;

import static com.castify.shared.utils.GlobalFuncs.logError;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.leanback.widget.Presenter;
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
import androidx.media3.ui.AspectRatioFrameLayout;
import androidx.media3.ui.PlayerView;

import com.bumptech.glide.Glide;
import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.ParentalControl;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.PlayerUtils;
import com.castify.tv.rowvideos.InitialHomeVideos;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ContentCardDefault extends Presenter {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    Activity activity;

    private final int height, width;
    Context context;
    boolean allTextVisible, includeCW, playPreview;
    public ContentCardDefault(int width, int height, boolean playPreview, boolean allTextVisible) {
        this.height = height;
        this.width = width;
        this.allTextVisible = allTextVisible;
        this.playPreview = playPreview;
    }
    public ContentCardDefault(int width, int height, boolean playPreview, boolean allTextVisible, boolean includeCW) {
        this.height = height;
        this.width = width;
        this.allTextVisible = allTextVisible;
        this.playPreview = playPreview;
        this.includeCW = includeCW;
    }



    @OptIn(markerClass = UnstableApi.class) @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        context = parent.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.tv_content_card_normal, parent, false);
        activity =  GlobalFuncs.getActivityFromContext(context);
        view.setFocusable(true);
        view.setFocusableInTouchMode(true);
        view.setElevation(0);
        view.setBackgroundColor(Color.TRANSPARENT);
//        ((CardView)view).setRadius(GlobalVars.carouselRadius);
        view.setAlpha(1.0f); //Remove dimming here.
        // Set layout parameters if width and height are defined
        if (height > 0 && width > 0) {
            ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
            layoutParams.width = dpToPx(width); // Convert dp to pixels for width
            layoutParams.height = dpToPx(height); // Convert dp to pixels for height
            view.setLayoutParams(layoutParams);
        }
        CustomViewHolder viewHolder = new CustomViewHolder(view);
        initViews(view, viewHolder);

        if (viewHolder.playerView != null ) {
            initializePlayer(viewHolder);
        }

        viewHolder.view.setOnFocusChangeListener((view1, hasFocus) -> {
//            viewHolder.isCurrentlyFocused = hasFocus;
            if (hasFocus ) {
                if ( viewHolder.handler != null) {
                    viewHolder.handler.postDelayed(viewHolder.playVideoRunnable, 2500);
                }
                viewHolder.focusIndicator.setBackground(ContextCompat.getDrawable(context, R.drawable.card_border_focused));
                viewHolder.normalCardTitle.setVisibility(View.VISIBLE);
            } else {
                if ( viewHolder.handler != null) {
                    viewHolder.handler.removeCallbacks(viewHolder.playVideoRunnable);
                    viewHolder.handler.post(() -> releasePlayer(viewHolder, true));
                }

                if (!allTextVisible) {
                    viewHolder.normalCardTitle.setVisibility(View.INVISIBLE);
                }
                viewHolder.focusIndicator.setBackground(ContextCompat.getDrawable(context, R.drawable.card_border_unfocused));
            }
        });

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, Object item) {
        executor.execute(()-> new Handler(Looper.getMainLooper()).post(() -> {
            contentCard(viewHolder, (VideoCard) item);
        }));
    }

    @Override
    public void onUnbindViewHolder(ViewHolder viewHolder) {
        releasePlayer((CustomViewHolder) viewHolder);
    }
    private void contentCard(ViewHolder vH, VideoCard videoCard) {
        CustomViewHolder viewHolder = (CustomViewHolder) vH;
        viewHolder.videoCard = videoCard;
        Glide.with(context)
                .load(viewHolder.videoCard.getThumbnail())
                .placeholder(R.drawable.bg_empty_carousel)
                .into(viewHolder.thumbnailImage);
        viewHolder.normalCardTitle.setText(videoCard.getTitle());

        setParentalControl(viewHolder.parentalControl, videoCard);
        setLiveIcon(viewHolder.liveIconTxt, videoCard);
        updateProgress(viewHolder.cwProgress, videoCard);
    }

    private void initViews( View view, CustomViewHolder viewHolder) {
        viewHolder.secondaryHolder = view.findViewById(R.id.secondaryHolder);
        viewHolder.imageCardHolder = view.findViewById(R.id.imageCardHolder);
        viewHolder.focusIndicator = view.findViewById(R.id.focusIndicator);
        viewHolder.thumbnailImage = view.findViewById(R.id.thumbnailImage);
        viewHolder.normalCardTitle = view.findViewById(R.id.normalCardTitle);
        viewHolder.playerView = view.findViewById(R.id.playerView);
        viewHolder.playerView.setVisibility(GONE);
        viewHolder.cwProgress = view.findViewById(R.id.cwProgress);
        viewHolder.cwProgress.setVisibility(GONE);
        if (!allTextVisible) {
            viewHolder.normalCardTitle.setVisibility(View.INVISIBLE);
        }
        viewHolder.liveIconTxt = view.findViewById(R.id.liveIconTxt);
        viewHolder.liveIconTxt.setVisibility(GONE);
        viewHolder.parentalControl = view.findViewById(R.id.parentalControl);
        viewHolder.parentalControl.setVisibility(GONE);

    }


    private void updateProgress(ProgressBar cwProgress, VideoCard videoCard) {
        try {
             if (includeCW && Integer.parseInt(videoCard.getVideoDuration()) > 0) {
                 long currentProgress = videoCard.getCwPos();
                 if ( currentProgress > 0) {
                     cwProgress.setMax(Integer.parseInt(videoCard.getVideoDuration()) * 1000);
                     cwProgress.setProgress(Integer.parseInt(String.valueOf(videoCard.getCwPos())));
                 } else {
                     cwProgress.setMax(100);
                     cwProgress.setProgress(100);
                 }
                cwProgress.setVisibility(View.VISIBLE);

            } else {
                cwProgress.setVisibility(GONE);
            }
        } catch (Exception e) {
            logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    void setLiveIcon(TextView liveIconTxt, VideoCard videoCard) {
        if (!videoCard.isIs_live_streaming()) {
            return;
        }
        liveIconTxt.setVisibility(View.VISIBLE);
    }

    void setParentalControl(ImageView imageView, VideoCard videoCard) {
        try {
            if ( imageView.getVisibility() == View.VISIBLE) {
                return;
            }

            if (videoCard.getParental_control() == null || videoCard.getParental_control().isEmpty()) {
                return;
            }

            // Show parental control
            if (videoCard.getParental_control() != null && !videoCard.getParental_control().isEmpty()) {
                ParentalControl parentalControl = videoCard.getParental_control().get(0);
                if (parentalControl != null && parentalControl.getImage() != null) {
                    GlobalFuncs.loadImage(parentalControl.getImage(), context, imageView);
                    imageView.setVisibility(View.VISIBLE);
                }
            }
        } catch (Exception e) {
            logError(true,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    // CustomViewHolder class to hold references to the views to avoid redundant findViewById calls
    static class CustomViewHolder extends ViewHolder {
        FrameLayout focusIndicator;
        ConstraintLayout secondaryHolder;
        PlayerView playerView;
        CardView imageCardHolder;
        ImageView thumbnailImage;
        TextView normalCardTitle, liveIconTxt;
        ProgressBar cwProgress;
        ImageView parentalControl;
        boolean isCurrentlyFocused = false; // Add a flag to track focus state
        boolean previewDidPlay = false; // Add a flag to track focus state
        VideoCard videoCard;
        ExoPlayer player;
        android.os.Handler handler = null;
        Runnable playVideoRunnable;
        PlaybackStateListener playbackStateListener = null;
        CustomViewHolder(View view) {
            super(view);
        }
    }

    @OptIn(markerClass = UnstableApi.class) void initializePlayer(CustomViewHolder viewHolder) {
        if (!playPreview) return;
        viewHolder.playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL);
        cardPlayer(viewHolder);
        viewHolder.playbackStateListener = new PlaybackStateListener(viewHolder);
        viewHolder.handler = new android.os.Handler();
        viewHolder.playVideoRunnable = () -> playVideo(viewHolder);
        viewHolder.playerView.setPlayer(viewHolder.player); // Set the player for the player view
        viewHolder.playerView.setControllerAutoShow(false);
        fadeOut( viewHolder.playerView);
        viewHolder.playerView.setUseController(false);
    }

    @OptIn(markerClass = UnstableApi.class)
    void cardPlayer(CustomViewHolder viewHolder) {
        if (!playPreview) {
            return;
        }
        DefaultLoadControl.Builder loadBuilder = new DefaultLoadControl.Builder(); // Create a load control builder
        final int loadControlStartBufferMs = 1500; // Set start buffer duration
        loadBuilder.setBufferDurationsMs(DefaultLoadControl.DEFAULT_MIN_BUFFER_MS, DefaultLoadControl.DEFAULT_MAX_BUFFER_MS, loadControlStartBufferMs, DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS); // Set buffer durations
        DataSource.Factory dataSourceFactory = new DefaultDataSourceFactory(context, GlobalVars.USER_AGENT);
        MediaSource.Factory mediaSourceFactory = new DefaultMediaSourceFactory(dataSourceFactory); // Set ad loader and ad view providers
        viewHolder.player = new ExoPlayer.Builder(context) // Create an ExoPlayer builder
                .setLoadControl(loadBuilder.build()) // Set load control
                .setMediaSourceFactory(mediaSourceFactory) // Set media source factory
                .build();
        viewHolder.playerView.setPlayer(viewHolder.player); // Set the player for the player view
        viewHolder.playerView.setControllerAutoShow(false);
        fadeOut( viewHolder.playerView);
        viewHolder.playerView.setUseController(false);
    }

    @OptIn(markerClass = UnstableApi.class) private void playVideo(CustomViewHolder viewHolder) {
//        if (!playPreview || viewHolder.videoCard ==  null || !viewHolder.isCurrentlyFocused) {
        if (!playPreview || viewHolder.videoCard ==  null) {
            return;
        }
        GlobalFuncs.keepScreenOn(activity, true);
        if (viewHolder.player == null ) {
            initializePlayer(viewHolder);
        }

        int randomStartPos;
        if (viewHolder.videoCard.getVideoDuration() != null && Integer.parseInt(viewHolder.videoCard.getVideoDuration()) > 0 ) {
            // Calculate a random start position within the video duration
            randomStartPos = GlobalFuncs.genRandomNum( Integer.parseInt(viewHolder.videoCard.getVideoDuration())/ 4, Integer.parseInt(viewHolder.videoCard.getVideoDuration())/2);
        } else {
            randomStartPos = 0;
        }
//        new Handler(Looper.getMainLooper()).post(()->{
            viewHolder.playerView.hideController(); // Hide the player controls
            viewHolder.player.setMediaItem(PlayerUtils.buildMediaItem(viewHolder.videoCard, false), randomStartPos); // Set the media item for the player
            viewHolder.player.prepare();
            viewHolder.player.setPlayWhenReady(true);
//        });
    }

    private void releasePlayer(CustomViewHolder viewHolder, boolean...isUnFocus) {
        try {
            new Handler(Looper.getMainLooper()).post(()->{
                if (viewHolder.player != null) { // Check if the player is not null
                    if (viewHolder.player.getCurrentPosition() > 0 && (isUnFocus.length > 0 && isUnFocus[0])) {
                        Analytics.event(Analytics.Events.CONTENT_PREVIEW_EXIT, viewHolder.videoCard);
                    }
                    GlobalFuncs.keepScreenOn(activity, false);
                    viewHolder.player.stop();
                    viewHolder.player.removeListener(viewHolder.playbackStateListener); // Remove the playback state listener
                    viewHolder.playerView.setPlayer(null); // Set the player view'splayer to null
                    viewHolder.player.release(); // Release the player
                    viewHolder.player = null;
                    changePlayerVisibility(viewHolder.playerView, false);
                }
            });
        } catch (Exception e) {
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during player release
        }
    }

    private class PlaybackStateListener implements Player.Listener {
        CustomViewHolder viewHolder;
        PlaybackStateListener(CustomViewHolder viewHolder) {
            this.viewHolder = viewHolder;
            viewHolder.player.addListener(this);
        }
        @Override
        public void onTimelineChanged(Timeline timeline, int reason) {
            // Not implemented
        }

        @Override
        public void onPlaybackStateChanged(int state) {
            try {
                switch (state) {
                    case ExoPlayer.STATE_READY: // Player is ready
                        Analytics.event(Analytics.Events.CONTENT_PREVIEW_START, viewHolder.videoCard);
                        changePlayerVisibility(viewHolder.playerView, true);
                        // Schedule to stop the player after 30 sec
                        if (!viewHolder.previewDidPlay && viewHolder.player != null ) {
                            new android.os.Handler().postDelayed(() -> {
                                if (viewHolder.player != null && viewHolder.player.getCurrentPosition() > 0) {
                                    viewHolder.previewDidPlay = true;
                                    Analytics.event(Analytics.Events.CONTENT_PREVIEW_END, viewHolder.videoCard);
                                }
                                releasePlayer(viewHolder);
                            }, 30000);
                        }
                        break;
                    case ExoPlayer.STATE_ENDED: // Playback ended
                        viewHolder.previewDidPlay = true;
                        changePlayerVisibility(viewHolder.playerView, false);
                        releasePlayer(viewHolder);
                        break;
                    case Player.STATE_BUFFERING: // Player is buffering
                        Analytics.event(Analytics.Events.CONTENT_PREVIEW_BUFFERING, viewHolder.videoCard);
                        changePlayerVisibility(viewHolder.playerView, false);
                    case Player.STATE_IDLE: // Player is idle
                        changePlayerVisibility(viewHolder.playerView, false);
                        break;
                    default:
                        changePlayerVisibility(viewHolder.playerView, false);
                        break;
                }
            } catch (Exception e) {
                logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during player release
            }
        }

        @Override
        public void onPlayerError(@NonNull PlaybackException e) { // Handle player error
            Analytics.event(Analytics.Events.CONTENT_PREVIEW_ERROR, viewHolder.videoCard);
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

    // Utility function to convert dp to pixels
    int dpToPx(int dp) {
        return (int) (dp * context.getResources().getDisplayMetrics().density);
    }
}