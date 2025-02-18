


package com.castify.tv.activities;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.KeyEvent;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;

import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.GlobalVars;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView;


@UnstableApi public class TVPlayerActivity extends FragmentActivity {
    public static ExoPlayer player;
    YouTubePlayerView youTubePlayerView;
    String videoId;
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
        youTubePlayerView.addYouTubePlayerListener(new AbstractYouTubePlayerListener() {
            @Override
            public void onReady(@NonNull YouTubePlayer youTubePlayer) {
                youTubePlayer.loadVideo(videoId, 0); // Load the video and start playing from the beginning
            }
        });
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
        return super.dispatchKeyEvent(event);
    }

}

