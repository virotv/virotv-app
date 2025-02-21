package com.castify.tv.utils;

import android.content.Context;
import android.util.Log;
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

public class TVCustomPlayerUiController extends AbstractYouTubePlayerListener {
    private final YouTubePlayerTracker playerTracker;
    private final Context context;
    private final YouTubePlayer youTubePlayer;
    private final YouTubePlayerView youTubePlayerView;
    // panel is used to intercept clicks on the WebView, I don't want the user to be able to click the WebView directly.
    private View custom_playback, controlsContainer;
    private YouTubePlayerSeekBar seekBar;
    ImageButton playBtn;

    public TVCustomPlayerUiController(Context context, View customPlayerUi, YouTubePlayer youTubePlayer, YouTubePlayerView youTubePlayerView) {
        this.context = context;
        this.youTubePlayer = youTubePlayer;
        this.youTubePlayerView = youTubePlayerView;

        playerTracker = new YouTubePlayerTracker();
        youTubePlayer.addListener(playerTracker);

        initViews(customPlayerUi);
    }

    private void initViews(View playerUi) {
        custom_playback = playerUi.findViewById(R.id.custom_playback);
        seekBar = playerUi.findViewById(R.id.seekbar);
//        videoCurrentTimeTextView = playerUi.findViewById(R.id.video_current_time);
//        videoDurationTextView = playerUi.findViewById(R.id.video_duration);
        playBtn = playerUi.findViewById(R.id.playBtn);
        seekBar.setYoutubePlayerSeekBarListener(youTubePlayer::seekTo);
        youTubePlayer.addListener(seekBar);

        FadeViewHelper fadeViewHelper = new FadeViewHelper(custom_playback);
//        fadeViewHelper.setAnimationDuration(FadeViewHelper.DEFAULT_ANIMATION_DURATION);
//        fadeViewHelper.setFadeOutDelay(FadeViewHelper.DEFAULT_FADE_OUT_DELAY);
        youTubePlayer.addListener(fadeViewHelper);

//        controlsContainer.setOnClickListener(view -> fadeViewHelper.toggleVisibility());
//        custom_playback.setOnClickListener(view -> fadeViewHelper.toggleVisibility());
    }

    @Override
    public void onReady(@NonNull YouTubePlayer youTubePlayer) {
//        custom_playback.setVisibility(View.GONE);
    }

    @Override
    public void onStateChange(@NonNull YouTubePlayer youTubePlayer, @NonNull PlayerConstants.PlayerState state) {
        if (state == PlayerConstants.PlayerState.PLAYING || state == PlayerConstants.PlayerState.PAUSED || state == PlayerConstants.PlayerState.VIDEO_CUED) {
            custom_playback.setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent));
        } else if (state == PlayerConstants.PlayerState.BUFFERING) {
            custom_playback.setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent));
            if (custom_playback.getVisibility() != View.VISIBLE) {
                custom_playback.setVisibility(View.GONE);
            }
        }
    }

    public void playPauseContent() {
        Log.e("playBtnplayBtn", playerTracker.getState() + "");

        if (playerTracker.getState() == PlayerConstants.PlayerState.PLAYING) {
            youTubePlayer.pause();
            playBtn.setImageResource(R.drawable.baseline_play_circle_outline_24);
        } else {
            youTubePlayer.play();
            playBtn.setImageResource(R.drawable.baseline_pause_circle_outline_24);
        }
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