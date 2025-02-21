


package com.castify.tv.activities;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentActivity;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;

import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.GlobalVars;
import com.castify.tv.utils.TVCustomPlayerUiController;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.customui.DefaultPlayerUiController;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.customui.views.YouTubePlayerSeekBar;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.utils.YouTubePlayerUtils;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView;


@UnstableApi public class TVPlayerActivity extends FragmentActivity {
    public static ExoPlayer player;
    YouTubePlayerView youTubePlayerView;
    String videoId;
    ConstraintLayout controlsContainer;
    ConstraintLayout controlsLayout;
    ImageButton playBtn;
    YouTubePlayerSeekBar seekbar;
    private final Handler handler = new Handler();
    private final Runnable hideControlsRunnable = this::hideControls;
    TVCustomPlayerUiController tvCustomPlayerUiController;

    public TVPlayerActivity newInstance() {
        return  new TVPlayerActivity();
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tv_activity_player);
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            videoId = bundle.getString(GlobalVars.selectedVideoToPlayTag);
        }

        youTubePlayerView = findViewById(R.id.youtube_player_view);
        getLifecycle().addObserver(youTubePlayerView); // Bind the player to the lifecycle
        youTubePlayerView.setEnableAutomaticInitialization(false);
        View controls =  youTubePlayerView.inflateCustomPlayerUi(R.layout.tv_custom_playback);
        controlsContainer = controls.findViewById(R.id.controlsContainer);
        controlsLayout = controls.findViewById(R.id.custom_playback);
        playBtn = controls.findViewById(R.id.playBtn);
        seekbar = controls.findViewById(R.id.seekbar);
        controlsContainer.requestFocus();
        seekbar.setOnKeyListener((view, i, keyEvent) -> {
            if (keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
                if (i == KeyEvent.KEYCODE_DPAD_LEFT) {
                    playBtn.requestFocus();
                    return true;
                }
            }
            return false;
        });

        playBtn.setOnKeyListener((view, i, keyEvent) -> {
            if (keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
                if (i == KeyEvent.KEYCODE_DPAD_RIGHT) {
                    seekbar.requestFocus();
                    return true;
                }
            }
            return false;
        });

        playBtn.setOnClickListener(view -> Log.e("playBtnplayBtn", "playBtnplayBtn"));

        YouTubePlayerListener youTubePlayerListener = new AbstractYouTubePlayerListener() {
            @Override
            public void onReady(@NonNull YouTubePlayer youTubePlayer) {
                super.onReady(youTubePlayer);tvCustomPlayerUiController = new TVCustomPlayerUiController(TVPlayerActivity.this, controls, youTubePlayer, youTubePlayerView);
                youTubePlayer.addListener(tvCustomPlayerUiController);
                YouTubePlayerUtils.loadOrCueVideo(youTubePlayer, getLifecycle(), videoId, 0f);
            }
        };

        IFramePlayerOptions options = new IFramePlayerOptions.Builder().controls(0).ivLoadPolicy(3).rel(0).build();
        youTubePlayerView.initialize(youTubePlayerListener, options);

        Analytics.navigation(Analytics.NavEvents.PAGE_PLAYER);
        TVHome.stopHandler();

    }


    /**
     * Called when the activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        super.onStart(); // Call the superclass onStart() method

    }


    /**
     * Called when the activity will start interacting with the user.
     */
    @Override
    public void onResume() {
        super.onResume(); // Call the superclass onResume() method
    }

    /**
     * Called when the system is about to start resuming a previous activity.
     */
    @Override
    public void onPause() {super.onPause(); // Call the superclass onPause() method
        AppAnalytics.trackScreens(this); // Track screen view for analytics
    }

    /**
     * Called when the activity is no longer visible to the user.
     */
    @Override
    public void onStop() {super.onStop(); // Call the superclass onStop() method

    }

    /**
     * Called before the activity is destroyed.
     */
    @Override
    public void onDestroy() {
        super.onDestroy(); // Call the superclass onDestroy() method
        youTubePlayerView.release(); // Release the player when the activity is destroyed
    }


    @SuppressLint("RestrictedApi")
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_DOWN || event.getKeyCode() == KeyEvent.KEYCODE_DPAD_UP) {
                showControls();
                return true;  // Consume event
            }
//
            if (playBtn.hasFocus() && (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_CENTER || event.getKeyCode() == KeyEvent.KEYCODE_ENTER) ) {
                 Log.e("playBtnplayBtn00",  "playBtnplayBtn00");
                 tvCustomPlayerUiController.playPauseContent();
                return true;  // Consume event
            }

            else if (playBtn.hasFocus() && event.getKeyCode() == KeyEvent.KEYCODE_DPAD_RIGHT) {
                Log.e("requestFocus", "seekbar");
                seekbar.requestFocus();
                return true;  // Consume event
            }

            else if (seekbar.hasFocus() && event.getKeyCode() == KeyEvent.KEYCODE_DPAD_LEFT ) {
                Log.e("requestFocus", "playBtn");
                playBtn.requestFocus();
                return true;  // Consume event
            }
        }

        return super.dispatchKeyEvent(event);

    }


    void showControls() {
        controlsLayout.setVisibility(View.VISIBLE);
        new Handler().postDelayed(() -> playBtn.requestFocus(), 200);
        // Remove any existing callbacks to prevent multiple postings
        handler.removeCallbacks(hideControlsRunnable);

        // Delay hiding
        handler.postDelayed(hideControlsRunnable, 5000);
    }

    void hideControls() {
        controlsLayout.setVisibility(View.GONE);
    }

}

