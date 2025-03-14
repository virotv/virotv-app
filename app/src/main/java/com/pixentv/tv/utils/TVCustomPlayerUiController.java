package com.pixentv.tv.utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.media3.common.util.UnstableApi;

import com.pixentv.R;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.customui.utils.FadeViewHelper;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.customui.views.YouTubePlayerSeekBar;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.utils.YouTubePlayerTracker;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView;
import com.pixentv.shared.models.VideoCard;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;
import com.pixentv.shared.utils.PlayerUtils;
import com.pixentv.tv.activities.TVPlayerActivity;

import java.util.List;
import java.util.Objects;

public class TVCustomPlayerUiController extends AbstractYouTubePlayerListener {
    private final YouTubePlayerTracker playerTracker;
    private final Context context;
    private final YouTubePlayer youTubePlayer;
    private final YouTubePlayerView youTubePlayerView;
    // panel is used to intercept clicks on the WebView, I don't want the user to be able to click the WebView directly.
    private View custom_playback, controlsContainer;
    private YouTubePlayerSeekBar seekBar;
    ImageButton playBtn;
    ConstraintLayout progressBar;
    public VideoCard videoCard;
    boolean firstStart;
    public String videoId;
    public boolean isPlaying;
    private final Handler handler = new Handler();
    private final Runnable videoPositionTrackingRunnable = this::videoPositionTracking;
    int videoPos = 0;
    public TVCustomPlayerUiController(Context context, View customPlayerUi, YouTubePlayer youTubePlayer, YouTubePlayerView youTubePlayerView) {
        this.context = context;
        this.youTubePlayer = youTubePlayer;
        this.youTubePlayerView = youTubePlayerView;

        playerTracker = new YouTubePlayerTracker();
        youTubePlayer.addListener(playerTracker);

        initViews(customPlayerUi);
    }

    private void initViews(View playerUi) {
        progressBar = playerUi.findViewById(R.id.progressBar);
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

    @OptIn(markerClass = UnstableApi.class) @Override
    public void onStateChange(@NonNull YouTubePlayer youTubePlayer, @NonNull PlayerConstants.PlayerState state) {
        isPlaying = state == PlayerConstants.PlayerState.PLAYING;
        if (state == PlayerConstants.PlayerState.PLAYING  || state == PlayerConstants.PlayerState.VIDEO_CUED) {
            if (!firstStart) {
                new Handler().postDelayed(() -> {
                    youTubePlayer.unMute();
                    progressBar.setVisibility(View.GONE);
                    custom_playback.setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent));
                    handler.postDelayed(videoPositionTrackingRunnable, 1000);
                }, 3000);
                firstStart = true;
            }
            if (videoId != null){
                PlayerUtils.addContentToPrefWithTimeKeys(GlobalVars.watchHistoryPref, videoId);
            }
        } else if (state == PlayerConstants.PlayerState.PAUSED) {
            custom_playback.setVisibility(View.VISIBLE);
        } else if (state == PlayerConstants.PlayerState.BUFFERING) {
            custom_playback.setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent));
//            if (custom_playback.getVisibility() == View.VISIBLE) {
//                custom_playback.setVisibility(View.GONE);
//            }
        }  else if (state == PlayerConstants.PlayerState.ENDED) {
            List<VideoCard> videoCards = GlobalFuncs.getAllVideos();
            if (!videoCards.isEmpty()) {
                int index = GlobalFuncs.genRandomNum(videoCards.size(), 0);
                VideoCard videoCard = videoCards.get(index);
                ((TVPlayerActivity) context).playVideo(videoCard.getId());
            }

            PlayerUtils.sendVideoEnd(GlobalVars.reasonVideoEnd.VIDEO_END, videoPos , videoId);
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

    public void onBackPress() {
        try {
            handler.removeCallbacks(videoPositionTrackingRunnable);
            if (videoId != null){
                PlayerUtils.sendVideoEnd(GlobalVars.reasonVideoEnd.VIDEO_END, videoPos , videoId);
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
    }

    public void videoPositionTracking() {
        videoPos +=1;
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