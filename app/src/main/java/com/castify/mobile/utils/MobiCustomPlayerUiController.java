package com.castify.mobile.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.castify.R;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.customui.utils.FadeViewHelper;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.customui.views.YouTubePlayerSeekBar;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.customui.views.YouTubePlayerSeekBarListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.utils.YouTubePlayerTracker;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView;

public class MobiCustomPlayerUiController extends AbstractYouTubePlayerListener {
    private final YouTubePlayerTracker playerTracker;
    private final Context context;
    private final YouTubePlayer youTubePlayer;
    private final YouTubePlayerView youTubePlayerView;
    // panel is used to intercept clicks on the WebView, I don't want the user to be able to click the WebView directly.
    private View mobileControls, controlsContainer;
    private YouTubePlayerSeekBar seekBar;
    private TextView videoCurrentTimeTextView;
    private TextView videoDurationTextView;
    private boolean fullscreen = false;

    public MobiCustomPlayerUiController(Context context, View customPlayerUi, YouTubePlayer youTubePlayer, YouTubePlayerView youTubePlayerView) {
        this.context = context;
        this.youTubePlayer = youTubePlayer;
        this.youTubePlayerView = youTubePlayerView;

        playerTracker = new YouTubePlayerTracker();
        youTubePlayer.addListener(playerTracker);

        initViews(customPlayerUi);
    }

    private void initViews(View playerUi) {
        mobileControls = playerUi.findViewById(R.id.mobileControls);
        controlsContainer = playerUi.findViewById(R.id.controlsContainer);
        seekBar = playerUi.findViewById(R.id.seekbar);
//        videoCurrentTimeTextView = playerUi.findViewById(R.id.video_current_time);
//        videoDurationTextView = playerUi.findViewById(R.id.video_duration);
        ImageButton playBtn = playerUi.findViewById(R.id.playBtn);
//        ImageButton pauseBtn = playerUi.findViewById(R.id.pauseBtn);
        ImageButton fullScreenControl = playerUi.findViewById(R.id.fullScreenControl);
        seekBar.setYoutubePlayerSeekBarListener(new YouTubePlayerSeekBarListener() {
            @Override
            public void seekTo(float v) {
                youTubePlayer.seekTo(v);
            }
        });
        youTubePlayer.addListener(seekBar);

        playBtn.setOnClickListener((view) -> {
            if (playerTracker.getState() == PlayerConstants.PlayerState.PLAYING) {
                youTubePlayer.pause();
                playBtn.setImageResource(R.drawable.baseline_play_arrow_24);
            } else {
                youTubePlayer.play();
                playBtn.setImageResource(androidx.leanback.R.drawable.lb_ic_pause);
            }
        });
//
//        pauseBtn.setOnClickListener((view) -> {
////            if (playerTracker.getState() == PlayerConstants.PlayerState.PLAYING) youTubePlayer.pause();
////            else youTubePlayer.pause();
//        });

        fullScreenControl.setOnClickListener((view) -> {
            if (fullscreen) youTubePlayerView.wrapContent();
            else youTubePlayerView.matchParent();

            fullscreen = !fullscreen;
        });

        FadeViewHelper fadeViewHelper = new FadeViewHelper(mobileControls);
//        fadeViewHelper.setAnimationDuration(FadeViewHelper.DEFAULT_ANIMATION_DURATION);
//        fadeViewHelper.setFadeOutDelay(FadeViewHelper.DEFAULT_FADE_OUT_DELAY);
        youTubePlayer.addListener(fadeViewHelper);

        controlsContainer.setOnClickListener(view -> fadeViewHelper.toggleVisibility());
        mobileControls.setOnClickListener(view -> fadeViewHelper.toggleVisibility());
    }

    @Override
    public void onReady(@NonNull YouTubePlayer youTubePlayer) {
        seekBar.setVisibility(View.GONE);
    }

    @Override
    public void onStateChange(@NonNull YouTubePlayer youTubePlayer, @NonNull PlayerConstants.PlayerState state) {
        if (state == PlayerConstants.PlayerState.PLAYING || state == PlayerConstants.PlayerState.PAUSED || state == PlayerConstants.PlayerState.VIDEO_CUED)
            mobileControls.setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent));
        else if (state == PlayerConstants.PlayerState.BUFFERING)
            mobileControls.setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent));
    }

//    @SuppressLint("SetTextI18n")
//    @Override
//    public void onCurrentSecond(@NonNull YouTubePlayer youTubePlayer, float second) {
////        videoCurrentTimeTextView.setText(second + "");
//    }
//
//    @SuppressLint("SetTextI18n")
//    @Override
//    public void onVideoDuration(@NonNull YouTubePlayer youTubePlayer, float duration) {
////        videoDurationTextView.setText(duration + "");
//    }
}