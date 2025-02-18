package com.castify.mobile.activities;

import android.content.res.Configuration;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.view.WindowManager;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.util.UnstableApi;

import com.castify.R;
import com.castify.mobile.utils.MobiCustomPlayerUiController;
import com.castify.mobile.utils.MobileUtils;
import com.castify.shared.models.VideoCard;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.customui.PlayerUiController;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.utils.YouTubePlayerUtils;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView;

import org.jetbrains.annotations.NotNull;


@UnstableApi public class MobiPlayVideo extends AppCompatActivity {
    YouTubePlayerView youTubePlayerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MobileUtils.shouldStartActivity = false;
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION| View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        setContentView(R.layout.mobile_activity_play_video);
        youTubePlayerView = findViewById(R.id.youtube_player_view);
        getLifecycle().addObserver(youTubePlayerView); // Bind the player to the lifecycle
        youTubePlayerView.setEnableAutomaticInitialization(false);

        View controls = youTubePlayerView.inflateCustomPlayerUi(R.layout.mobi_player_controls);
        YouTubePlayerListener youTubePlayerListener = new AbstractYouTubePlayerListener() {
            @Override
            public void onReady(@NonNull YouTubePlayer youTubePlayer) {
                super.onReady(youTubePlayer);
                MobiCustomPlayerUiController controller = new MobiCustomPlayerUiController(MobiPlayVideo.this, controls, youTubePlayer,  youTubePlayerView);
                youTubePlayer.addListener(controller);
                YouTubePlayerUtils.loadOrCueVideo(youTubePlayer, getLifecycle(), "4vUtXdXmnRE", 0f);
            }
        };

        IFramePlayerOptions options =  new IFramePlayerOptions.Builder().controls(0).build();
        youTubePlayerView.initialize(youTubePlayerListener, options);

        OnBackPressedCallback onBackPressedCallback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
            }
        };
        getOnBackPressedDispatcher().addCallback(this,onBackPressedCallback);

    }


    /**
     * Called by the system when the device configuration changeswhile your component is running.
     * @param newConfig The new device configuration.
     */
    @Override
    public void onConfigurationChanged(@NonNull @NotNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);// Call the superclass method to handle default configuration changes
        int orientation =newConfig.orientation; // Get the new screen orientation
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
       return super.onCreateOptionsMenu(menu);
    }

    /**
     * Selects the specified video card.
     * @param selectedVideoCard - The selected video card.
     */
    @OptIn(markerClass = UnstableApi.class) public void selectVideo(VideoCard selectedVideoCard){
    }
    @Override
    public void onStart() {
        super.onStart();
    }


/**
     * Called when the activity is first created.
     */
    @Override
    public void onResume() {
        super.onResume();
    }

    /**
     * Called when the activity is paused.
     */
    @Override
    public void onPause() {
        super.onPause();
    }

    /**
     * Called when the activity is stopped.
     */
    @Override
    public void onStop() {
        super.onStop();
    }


    /**
     * Called when the activity is destroyed.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        youTubePlayerView.release(); // Release the player when the activity is destroyed
    }

}


