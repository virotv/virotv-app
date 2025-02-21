package com.castify.tv.presenters;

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
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.AspectRatioFrameLayout;
import androidx.media3.ui.PlayerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.PlayerUtils;
import com.castify.tv.rowvideos.InitialHomeVideos;
import com.castify.tv.utils.ExoPlayerAdIntegration;

import java.util.Objects;

public class ContentCardBanner extends Presenter {
    Context context;
    Activity activity;
    final boolean playPreview;
    int randomPos = -1;
    private final Runnable func;
    public ContentCardBanner(boolean playPreview, Runnable func) {
        this.playPreview = playPreview;
        this.func = func;
    }



    @OptIn(markerClass = UnstableApi.class) @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        context = parent.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.tv_content_card_banner, parent, false);
        activity =  GlobalFuncs.getActivityFromContext(context);
        view.setElevation(0);
        view.setBackgroundColor(Color.TRANSPARENT);
        view.setAlpha(1.0f);
        CustomViewHolder viewHolder = new CustomViewHolder(view);
        initViews(view, viewHolder);
        if (viewHolder.playerView != null && playPreview) {
            initializePlayer(viewHolder);
        }
        view.setOnFocusChangeListener((view1, hasFocus) -> {
            if (hasFocus) {
                GlobalFuncs.keepScreenOn(activity, true);
                if (viewHolder.videoCard.isForAd()) {
                    viewHolder.exoPlayerAdIntegration.requestAds();
                } else {
//                    viewHolder.handler.postDelayed(viewHolder.playVideoRunnable, 2500);
                }
                viewHolder.defaultCardViews.setForeground(ContextCompat.getDrawable(context, R.drawable.card_border_focused));
                new Handler().postDelayed(() -> {
                    paginationFocus(viewHolder.pagination);
                }, 100);
            } else {
                if (viewHolder.videoCard.isForAd()) {
                    viewHolder.exoPlayerAdIntegration.skipAd();
                }
//                viewHolder.handler.removeCallbacks(viewHolder.playVideoRunnable);
//                viewHolder.handler.post(() -> releasePlayer(viewHolder, true));
                viewHolder.defaultCardViews.setForeground(ContextCompat.getDrawable(context, R.drawable.card_border_unfocused));
            }
        });
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, Object item) {
        contentCard(viewHolder, (VideoCard) item);

//        executor.execute(()-> new Handler(Looper.getMainLooper()).post(() -> {
//            contentCard(viewHolder, (VideoCard) item);
//        }));
    }

    @Override
    public void onUnbindViewHolder(ViewHolder vH) {
        CustomViewHolder viewHolder = (CustomViewHolder) vH;
        releasePlayer(viewHolder);
    }

    private void contentCard(ViewHolder vH, VideoCard videoCard) {
        CustomViewHolder viewHolder = (CustomViewHolder) vH;
        viewHolder.videoCard = videoCard;
        Glide.with(context)
                .load(viewHolder.videoCard.getThumbnail())
                .placeholder(R.drawable.bg_empty_carousel) // Use placeholder for better perceived performance
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .into(viewHolder.thumbnailImage);
        viewHolder.bannerTitle.setText(viewHolder.videoCard.getTitle());
        viewHolder.bannerDesc.setText(viewHolder.videoCard.getDescription());
        if (viewHolder.videoCard.isForAd()){
            viewHolder.exoPlayerAdIntegration = new ExoPlayerAdIntegration(context, viewHolder.player,  viewHolder.playerView, viewHolder.progressBar, viewHolder.bannerDetails, GlobalVars.adModel.getVastURL(), viewHolder.videoCard, func);
            viewHolder.bannerDetails.setVisibility(View.GONE);
        }
    }


    private void initViews( View view, CustomViewHolder viewHolder) {
        viewHolder.defaultCardViews = view.findViewById(R.id.defaultCardViews);
        viewHolder.bannerDetails = view.findViewById(R.id.bannerDetails);
        viewHolder.imageCardHolder = view.findViewById(R.id.imageCardHolder);
        viewHolder.thumbnailImage = view.findViewById(R.id.thumbnailImage);
        viewHolder.bannerDesc = view.findViewById(R.id.bannerDesc);
        viewHolder.bannerTitle = view.findViewById(R.id.bannerTitle);
        viewHolder.playerView = view.findViewById(R.id.playerView);
        viewHolder.pagination = view.findViewById(R.id.pagination);
        viewHolder.progressBar = view.findViewById(R.id.progressBar);
        viewHolder.progressBar.setVisibility(View.GONE);
        setupPagination(viewHolder);
    }


    // CustomViewHolder class to hold references to the views to avoid redundant findViewById calls
     class CustomViewHolder extends ViewHolder {
        // Default
        ConstraintLayout bannerDetails;
        ConstraintLayout defaultCardViews;
        PlayerView playerView;
        CardView imageCardHolder;
        ImageView thumbnailImage;
        TextView bannerTitle, bannerDesc;
        ProgressBar progressBar;
        LinearLayout pagination;
        boolean previewDidPlay = false; // Add a flag to track focus state
        VideoCard videoCard;
        ExoPlayer player;
//        ImaAdsLoader imaAdsLoader;
        PlaybackStateListener playbackStateListener = null;
        android.os.Handler handler = null;
        Runnable playVideoRunnable;
        ExoPlayerAdIntegration exoPlayerAdIntegration;
        CustomViewHolder(View view) {
            super(view);
        }
    }
    @OptIn(markerClass = UnstableApi.class) void initializePlayer(CustomViewHolder viewHolder) {
        viewHolder.playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL);
        cardPlayer(viewHolder);
        viewHolder.playbackStateListener = new PlaybackStateListener(viewHolder);
        viewHolder.handler = new android.os.Handler();
        viewHolder.playVideoRunnable = () -> playVideo(viewHolder);
        viewHolder.playerView.setPlayer(viewHolder.player); // Set the player for the player view
        viewHolder.playerView.setControllerAutoShow(false);
        fadeOut( viewHolder);
        viewHolder.playerView.setUseController(false);
    }

    @OptIn(markerClass = UnstableApi.class)
    void cardPlayer(CustomViewHolder viewHolder) {
        DefaultLoadControl.Builder loadBuilder = new DefaultLoadControl.Builder(); // Create a load control builder
        final int loadControlStartBufferMs = 1500; // Set start buffer duration
        loadBuilder.setBufferDurationsMs(DefaultLoadControl.DEFAULT_MIN_BUFFER_MS, DefaultLoadControl.DEFAULT_MAX_BUFFER_MS, loadControlStartBufferMs, DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS); // Set buffer durations

        viewHolder.player = new ExoPlayer.Builder(context) // Create an ExoPlayer builder
                .setLoadControl(loadBuilder.build()) // Set load control
//                .setMediaSourceFactory(mediaSourceFactory) // Set media source factory
                .build();
        viewHolder.playerView.setPlayer(viewHolder.player); // Set the player for the player view
        viewHolder.playerView.setControllerAutoShow(false);
        fadeOut( viewHolder);
        viewHolder.playerView.setUseController(false);
    }

    @OptIn(markerClass = UnstableApi.class) private void playVideo(CustomViewHolder viewHolder) {
        if (viewHolder.playerView == null || viewHolder.videoCard ==  null ) {
            return;
        }
        if (viewHolder.player == null) {
            initializePlayer(viewHolder);
        }

        if (randomPos == -1) {
            randomPos = playRandomPos(viewHolder.videoCard);
        }
//        new Handler(Looper.getMainLooper()).post(()->{
        viewHolder.playerView.hideController(); // Hide the player controls
        if (viewHolder.videoCard.isForAd()) {
            viewHolder.player.setMediaItem(PlayerUtils.buildMediaItem(viewHolder.videoCard, false, viewHolder.videoCard.isForAd()), 0);
        } else {
            viewHolder.player.setMediaItem(PlayerUtils.buildMediaItem(viewHolder.videoCard, false, true), randomPos);
        }

        viewHolder.player.prepare();
        viewHolder.player.setPlayWhenReady(true);

//        });
    }

    private static int playRandomPos(VideoCard videoCard) {
        int randomStartPos = 0;
        try {
            int contentDuration  = Integer.parseInt(videoCard.getVideoDuration());
            if (contentDuration > 0 ) {
                randomStartPos = GlobalFuncs.genRandomNum( contentDuration / 4, contentDuration/2);
                if (randomStartPos > 0) {
                    randomStartPos *= 1000;
                }
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during player release
        }
        return randomStartPos ;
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
                    if (viewHolder.exoPlayerAdIntegration != null) {
                        viewHolder.exoPlayerAdIntegration.release();
                    }
//                    viewHolder.imaAdsLoader .release();
                    changePlayerVisibility(viewHolder, false);
                }
            });
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during player release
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
                        viewHolder.progressBar.setVisibility(View.GONE);
                        Analytics.event(Analytics.Events.CONTENT_PREVIEW_START, viewHolder.videoCard);
                        changePlayerVisibility(viewHolder, true);
                        // Schedule to stop the player after 30 sec
                        if (viewHolder.player != null && viewHolder.player.isPlaying()) {
                            new android.os.Handler().postDelayed(() -> {
                                if (viewHolder.player != null && viewHolder.player.getCurrentPosition() > 0) {
                                    Analytics.event(Analytics.Events.CONTENT_PREVIEW_END, viewHolder.videoCard);
                                    func.run();
                                }
                                releasePlayer(viewHolder);
                            }, 30000);
                        }
                        break;
                    case ExoPlayer.STATE_ENDED: // Playback ended
                        changePlayerVisibility(viewHolder, false);
                        releasePlayer(viewHolder);
                        if (func != null)func.run();
                        break;
                    case Player.STATE_BUFFERING: // Player is buffering
                        Analytics.event(Analytics.Events.CONTENT_PREVIEW_BUFFERING, viewHolder.videoCard);
                        changePlayerVisibility(viewHolder, false);
                    case Player.STATE_IDLE: // Player is idle
                        changePlayerVisibility(viewHolder, false);
                        break;
                    default:
                        changePlayerVisibility(viewHolder, false);
                        break;
                }
            } catch (Exception e) {
                GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during player release
            }
        }

        @Override
        public void onPlayerError(@NonNull PlaybackException e) { // Handle player error
            Analytics.event(Analytics.Events.CONTENT_PREVIEW_ERROR, viewHolder.videoCard);
            if (func != null)func.run();
        }
    }

    void  changePlayerVisibility(CustomViewHolder view, boolean isVisible) {
        if (isVisible) {
            fadeIn(view);
        } else {
            fadeOut(view);
        }
    }
    private void fadeIn(CustomViewHolder view) {
        if (view.playerView.getVisibility() == View.VISIBLE) {
            return;
        }
        view.playerView.setVisibility(View.VISIBLE);
        view.bannerDetails.setVisibility(View.GONE);
        view.playerView.setAlpha(0f);
        view.playerView.animate()
                .alpha(1f)
                .setDuration(500) // Duration in milliseconds
                .setListener(null).start();
    }
    private void fadeOut(CustomViewHolder view) {
        if (view.playerView.getVisibility() == View.GONE) {
            return;
        }
        view.playerView.animate()
                .alpha(0f)
                .setDuration(500) // Duration in milliseconds
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        view.playerView.setVisibility(View.GONE);
                        if (view.videoCard != null && !view.videoCard.isForAd()) {
                            view.bannerDetails.setVisibility(View.VISIBLE);
                        }
                    }
                }).start();
    }

    // Utility function to convert dp to pixels
    int dpToPx(int dp) {
        return (int) (dp * context.getResources().getDisplayMetrics().density);
    }

    void setupPagination(CustomViewHolder viewHolder) {
        if ( InitialHomeVideos.bannerVideosCount <= 1 || viewHolder.pagination.getChildCount() >= InitialHomeVideos.bannerVideosCount) {
            return;
        }

        for (int x = 0; x < InitialHomeVideos.bannerVideosCount; x++) {
            ImageView imageView = new ImageView(context);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dpToPx(8), dpToPx(8));
            lp.setMargins(6,6,6,6);
            imageView.setLayoutParams(lp);
            viewHolder.pagination.addView(imageView);
        }

    }

    void  paginationFocus(LinearLayout pagination) {
        if (InitialHomeVideos.bannerVideosCount <= 1) {
            return;
        }
        if (InitialHomeVideos.selectedItemPagination < pagination.getChildCount()) {
            for (int x = 0; x < InitialHomeVideos.bannerVideosCount; x++) {
                ImageView imageView = (ImageView) pagination.getChildAt(x);
                if (x == InitialHomeVideos.selectedItemPagination) {
                    imageView.setImageResource(R.drawable.icon_pagination);
                } else {
                    imageView.setImageResource(R.drawable.icon_pagination_inactive);
                }
            }
        } else  {
            for (int x = 0; x < InitialHomeVideos.bannerVideosCount; x++) {
                ImageView imageView = (ImageView) pagination.getChildAt(x);
                imageView.setImageResource(R.drawable.icon_pagination_inactive);
            }
            ImageView imageView = (ImageView)pagination.getChildAt(pagination.getChildCount() - 1);
            imageView.setImageResource(R.drawable.icon_pagination);
        }
    }
}