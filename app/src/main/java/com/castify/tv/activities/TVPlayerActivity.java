


package com.castify.tv.activities;


import static com.castify.shared.utils.GlobalVars.adModel;
import static com.castify.shared.utils.GlobalVars.geoData;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.leanback.media.PlaybackTransportControlGlue;
import androidx.media3.common.C;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.TrackSelectionParameters;
import androidx.media3.common.util.Log;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultDataSourceFactory;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.ima.ImaAdsLoader;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter;
import androidx.media3.ui.AspectRatioFrameLayout;
import androidx.media3.ui.DefaultTimeBar;
import androidx.media3.ui.PlayerView;
import androidx.media3.ui.TimeBar;
import androidx.media3.ui.leanback.LeanbackPlayerAdapter;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.ParentalControl;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCaption;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.DeviceUtils;
import com.castify.shared.utils.ExtraLayout;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.Network;
import com.castify.shared.utils.PALSdk;
import com.castify.shared.utils.PlayerUtils;
import com.castify.tv.adapters.PlayerDialogContentAdapter;
import com.castify.tv.adapters.TvEpgList;
import com.castify.tv.dialogs.AlertDialogs;
import com.castify.tv.dialogs.ErrorDialogs;
import com.castify.tv.dialogs.DialogMessage;
import com.castify.tv.utils.FontStyles;
import com.google.ads.interactivemedia.v3.api.AdErrorEvent;
import com.google.ads.interactivemedia.v3.api.AdEvent;

import org.apache.commons.lang3.time.DurationFormatUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Executors;


@UnstableApi public class TVPlayerActivity extends FragmentActivity  implements TvEpgList.OnVideoClickLister, PlayerDialogContentAdapter.OnButtonClickListener {
    final int PLAY_INCREMENT = 10000;
    public static final float controlsGLInvisible = .95f;
    DefaultTimeBar exo_progress;
    public static boolean isScrolling;
    private PlaybackStateListener playbackStateListener;
    PlayerView playerView;
    ProgressBar playerExLoader;
    View liveIcon;
    LinearLayout titleHolder;
    ConstraintLayout controlsHolder;
    RelativeLayout playPauseHolder;
    TextView detailsTitle;
    AdEvent.AdEventListener adEventListener;
    AdErrorEvent.AdErrorListener adErrorListener;
    boolean isAdPlaying;
    Runnable logPositionRunnable;
    private final Handler adHandler = new Handler(Looper.getMainLooper());
    private Runnable adRunnable;
    private static final String TAG = TVPlayerActivity.class.getName();
    private VideoCard videoNext;
    public static VideoCard videoPlaying;
    private VideoCaption activeVideoCaption;
    private String searchKeyWord;
    private PlayList searchedCategory;
    TextView exo_position, videoPlayingTitle,exo_duration, videoDesc, detailsDesc, dialogTitle;
    LinearLayout applovinAdView, detailsDialog, dialogsHolder;
    RecyclerView dialogContentList, allEpgRV;
    List<String> subtitleOptions;
    PlayerDialogContentAdapter adapter;
    ConstraintLayout custom_playback, topControls;
    ImageView playerWaterMark;
    CardView playViewContainer;
    ProgressBar exo_buffering;
    public ImageButton playBtn, pauseBtn, subtitles, exoPrev, exoNext, epgList;
    public final ArrayList<ImageButton> topButtons = new ArrayList<>();
    CardView nextVideoDialog;
    ImageView nextVideoThumb;
    // dialog related
    ConstraintLayout timerHolder;
    ImageButton videoInfoPlayBtn;
//    private LinkedHashMap<PlayList, List<VideoCard>> videos = new LinkedHashMap<>();
    List<VideoCard> playlistVideos = new ArrayList<>();
    PlayList currentPlaylist;
    private List<VideoCard> epgVideos = new ArrayList<>();
    VideoCard currentEpg = null, nextEpg = null;
    Guideline epgGuideline, playerGuideline;
    ArrayList<PlayList> categories;
    PageModel pageModel;
    final Handler handler = new Handler(Looper.getMainLooper());

    public static boolean hasTriedHls = false;
    boolean videoIsPlaying = false; // helps to know the video state
    int customPos = 0;
    long currentVideoPos;

    boolean epgShowing;
    final int opacityLevel = 50;

    PALSdk palSdk;
    boolean alreadyStarted, viewRegistered;

    private static final int MIN_BITRATE = 100000; // 100 kbps
    private static final int MAX_BITRATE = 5000000; // 5 Mbps


    @Override
    public void OnClickVideoLister(int position, View view, VideoCard videoCard) {

    }

    @Override
    public void onPlayerDialogOptionClicked(String option, int pos) {
        try {
            if ( option.equals(subtitleOptions.get(0)) && !videoPlaying.getCaptions().isEmpty()) {
                activeVideoCaption = videoPlaying.getCaptions().get(subtitleOptions.indexOf(option)); // Set the active caption
                PlayerUtils.toggleSubtitles(playerView, false);
            }  else if ( option.equals(subtitleOptions.get(subtitleOptions.size() - 1))) {
                PlayerUtils.toggleSubtitles(playerView, true); // Turn off subtitles
                activeVideoCaption = null; // Clear the active caption
            }
            adapter.notifyItemChanged(0, adapter.getItemCount() -1);
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    public static ExoPlayer player;
    ImaAdsLoader imaAdsLoader;

    MediaSource.Factory mediaSourceFactory;
    private DataSource.Factory dataSourceFactory;

    private PlaybackTransportControlGlue<LeanbackPlayerAdapter> mTransportControlGlue;

    long contentPosBeforeFRFF; // stores the content position before user starts fast forwarding or rewinding
    public TVPlayerActivity newInstance() {
        return  new TVPlayerActivity();
    }

    @OptIn(markerClass = UnstableApi.class) @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        palSdk = new PALSdk(this); //  init the pal sdk as early as possible
        GlobalFuncs.changeToTRL(this);
        setContentView(R.layout.tv_activity_player);
        Analytics.navigation(Analytics.NavEvents.PAGE_PLAYER);
        playerView = findViewById(R.irf .gi.tv_player_view);
        playerExLoader = findViewById(R.id.playerExLoader);
        playPauseHolder = findViewById(R.id.playPauseHolder);
        titleHolder = findViewById(R.id.titleHolder);
        controlsHolder = findViewById(R.id.controlsHolder);
        detailsTitle = findViewById(R.id.detailsTitle);
        liveIcon = findViewById(R.id.liveIcon);
        custom_playback = findViewById(R.id.custom_playback);
        exo_position = findViewById(R.id.exo_position);
        exo_duration = findViewById(R.id.exo_duration);
        exoPrev = findViewById(R.id.exoPrev);
        exoNext = findViewById(R.id.exoNext);
        nextVideoDialog = findViewById(R.id.nextVideoDialog);
        nextVideoDialog.setVisibility(View.GONE);
        nextVideoThumb = findViewById(R.id.nextVideoThumb);
        playViewContainer = findViewById(R.id.playViewContainer);
        epgList = findViewById(R.id.epgList);
        epgList.setVisibility(View.GONE);
        timerHolder = findViewById(R.id.timerHolder);
        exo_progress = findViewById(R.id.exo_progress);
        detailsDialog = findViewById(R.id.detailsDialog);
        dialogsHolder = findViewById(R.id.dialogsHolder);
        dialogContentList = findViewById(R.id.dialogContentList);
        allEpgRV = findViewById(R.id.allEpgRV);
        detailsDialog.setVisibility(View.INVISIBLE);
        dialogsHolder.setVisibility(View.INVISIBLE);

        exo_buffering = findViewById(androidx.media3.ui.R.id.exo_buffering);
        playBtn = findViewById(R.id.exo_play_);
        pauseBtn = findViewById(R.id.exo_play_pause_);
        videoPlayingTitle = findViewById(R.id.videoPlayingTitle);
        detailsDesc = findViewById(R.id.detailsDesc);
        dialogTitle = findViewById(R.id.dialogTitle);
        topControls = findViewById(R.id.topControls);
        playerWaterMark = findViewById(R.id.playerWaterMark);
        applovinAdView = findViewById(R.id.applovinAd);
        videoDesc = findViewById(R.id.videoDesc);
        epgGuideline = findViewById(R.id.epgGuideline);
        playerGuideline = findViewById(R.id.playerStartGuideline);

        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(allEpgRV.getContext(), DividerItemDecoration.VERTICAL);
        allEpgRV.addItemDecoration(dividerItemDecoration);

        playerView.setControllerVisibilityListener((PlayerView.ControllerVisibilityListener) visibility -> {
            if (visibility == View.VISIBLE) {
                playPauseHolder.requestFocus();
            }
        });

        titleHolder.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                videoPlayingTitle.setTextColor(Color.BLACK);
                videoDesc.setTextColor(Color.BLACK);
            } else {
                detailsDialog.setVisibility(View.INVISIBLE);
                videoPlayingTitle.setTextColor(Color.WHITE);
                videoDesc.setTextColor(Color.WHITE);
            }

        });
        titleHolder.setOnClickListener(view -> {
            if (detailsDialog.getVisibility() == View.VISIBLE) {
                detailsDialog.setVisibility(View.INVISIBLE);
            } else {
                Analytics.click(Analytics.ClickEvents.CLICK_TITLE, Analytics.NavEvents.PAGE_PLAYER);
                detailsDialog.setVisibility(View.VISIBLE);
            }
        });

        exo_progress.setKeyTimeIncrement(PLAY_INCREMENT);
        exo_progress.addListener(new TimeBar.OnScrubListener() {
            @Override
            public void onScrubStart(TimeBar timeBar, long position) {
                contentPosBeforeFRFF = player.getContentPosition();
                if (position > player.getCurrentPosition()) {
                    Analytics.click(Analytics.ClickEvents.CLICK_FAST_FORWARD, Analytics.NavEvents.PAGE_PLAYER);
                } else if (position < player.getCurrentPosition()) {
                    Analytics.click(Analytics.ClickEvents.CLICK_FAST_REWIND, Analytics.NavEvents.PAGE_PLAYER);
                }
            }

            @Override
            public void onScrubMove(TimeBar timeBar, long position) {}

            @Override
            public void onScrubStop(TimeBar timeBar, long position, boolean canceled) {
//                if (!canceled) {
                    if (position > contentPosBeforeFRFF) {
                        Analytics.event(Analytics.Events.CONTENT_FAST_FORWARD, videoPlaying);
                    } else if (position < contentPosBeforeFRFF) {
                        Analytics.event(Analytics.Events.CONTENT_FAST_REWIND, videoPlaying);
                    }
                    player.seekTo(position);
                    player.play();
//                }
            }
        });


        subtitles = findViewById(R.id.subtitles);
        subtitles.setVisibility(View.GONE);


        exo_progress.addListener(new TimeBar.OnScrubListener() {
            @Override
            public void onScrubStart(@NonNull TimeBar timeBar, long position) {
                player.pause();
            }

            @Override
            public void onScrubMove(@NonNull TimeBar timeBar, long position) {
                exo_position.setText(DurationFormatUtils.formatDuration(position, "H:mm:ss", true));
            }

            @Override
            public void onScrubStop(@NonNull TimeBar timeBar, long position, boolean canceled) {
                player.seekTo((int) position);
            }
        });

        videoInfoPlayBtn = findViewById(R.id.videoInfoPlayBtn);

        topButtons.add(subtitles);

        FontStyles.setFontArimoBold(-1, this, exo_position, false);
//        FontStyles.setFontArimoBold(-1, this, nextVideoTitle, false);
//        FontStyles.setFontArimoBold(-1, this, nextVideoDuration, false);
//        FontStyles.setFontArimoBold(-1, this, playNext, false);
        FontStyles.setFontArimoBold(-1, this, exo_duration, false);

        playerView.setControllerHideDuringAds(true);
        playerView.setControllerAutoShow(true);
        ViewGroup adViewGroup = playerView.findViewById(androidx.media3.ui.R.id.exo_ad_overlay);
        // Hide the ad view group
//        adViewGroup.setPadding(20, 0, 0, 10);
        adViewGroup.setBackgroundColor(Color.TRANSPARENT);
        PlayerUtils.configureSubtitleView((PlayerView) playerView);



        exo_progress.setScrubberColor(Color.WHITE);
        exo_progress.setPlayedColor(Color.RED);
        exo_progress.hideScrubber(true);
        pauseBtn.setVisibility(View.VISIBLE);
        playBtn.setVisibility(View.GONE);
//        pauseBtn.requestFocus();
        setPlayPauseFocus(playBtn);
        setPlayPauseFocus(pauseBtn);
        setPlayPauseFocus(exoNext);
        setPlayPauseFocus(exoPrev);
        setPlayPauseFocus(epgList);
        setPlayPauseFocus(subtitles);
        exoNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PlayerUtils.sendVideoEnd(GlobalVars.reasonVideoEnd.VIDEO_NEXT, player.getCurrentPosition(), player.getContentDuration(), videoPlaying, pageModel); // Send video end analytics
                showDisclaimer(getNextOrPrevVideo(true));
            }
        });/**/

        subtitles.setOnClickListener(view -> {
            showHideSubtitleDialog();
        });

        exoPrev.setOnClickListener(view -> {
            PlayerUtils.sendVideoEnd(GlobalVars.reasonVideoEnd.VIDEO_PREV, player.getCurrentPosition(), player.getContentDuration(), videoPlaying, pageModel); // Send video end analytics
            VideoCard previousVideo = getNextOrPrevVideo(false);
            boolean isSkipped = previousVideo.getId().equals(videoPlaying.getId());
            showDisclaimer(previousVideo);
            if ( isSkipped ) {
                Analytics.event(Analytics.Events.CONTENT_REWIND, previousVideo);
            }

        });
        epgList.setOnClickListener(view -> loadEPGList());
        pauseBtn.setOnClickListener(view -> togglePlayerButton(false));
        playBtn.setOnClickListener(view -> togglePlayerButton(true));
        exo_progress.setOnFocusChangeListener((view, hasFocus) -> {
            if (videoPlaying != null && videoPlaying.isIs_live_streaming()) {
                return;
            }
            if (hasFocus) {
                exo_progress.showScrubber();
            } else {
                exo_progress.hideScrubber(true);
            }
        });


        loadPlayerVideoContents();
        dataSourceFactory = new DefaultDataSourceFactory(this, GlobalVars.USER_AGENT);
        TVHome.stopHandler();
    }


    /**
     * Called when the activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        super.onStart(); // Call the superclass onStart() method
        try {
            initializePlayer(); // Initialize the video player
            showDisclaimer(videoPlaying); // Show any necessary disclaimers for the video
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e ); // Log any errors during startup
        }
    }


    /**
     * Called when the activity will start interacting with the user.
     */
    @Override
    public void onResume() {
        super.onResume(); // Call the superclass onResume() method
        AppAnalytics.trackScreens(this); // Track screen view for analytics (called twice?)
        AppAnalytics.trackScreens(this);
        try {
            hideSystemUi(); // Hide system UI elements for immersive viewing
            if (player == null) { // Check if the player needs to be initialized
                initializePlayer(); // Initialize the video player
                playVideo(videoPlaying, currentVideoPos); // Start playing the current video
            }

        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e ); // Log any errors during resume
        }}

    /**
     * Called when the system is about to start resuming a previous activity.
     */
    @Override
    public void onPause() {super.onPause(); // Call the superclass onPause() method
        AppAnalytics.trackScreens(this); // Track screen view for analytics
        try {
            currentVideoPos = player.getCurrentPosition(); // Save current video position
            player.pause(); // Pause the video playback
        }catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e ); // Log any errors during pause
        }
    }

    /**
     * Called when the activity is no longer visible to the user.
     */
    @Override
    public void onStop() {super.onStop(); // Call the superclass onStop() method
        if (player != null) {
            PlayerUtils.sendVideoEnd(GlobalVars.reasonVideoEnd.BACK_CLICK, player.getCurrentPosition(), player.getDuration(), videoPlaying, pageModel); // Send video end event for analytics
        }
        releaseResources(); //Release the video player resources
    }

    /**
     * Called before the activity is destroyed.
     */
    @Override
    public void onDestroy() {
        super.onDestroy(); // Call the superclass onDestroy() method
        releaseResources();// Release the video player resources
    }


    @SuppressLint("RestrictedApi")
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        try {
            if (isAdPlaying) {
                return true;
            }
            if (event.getAction() == KeyEvent.ACTION_DOWN) {

                if (event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                    if (epgShowing) {
                        epgList.requestFocus();
                        animateGuideline(0.65f, 1f);
                        return true;
                    } else {
                        if (playerView.isControllerFullyVisible()) {
                            playerView.hideController();
                            return true;
                        } else {
                            if (!GlobalVars.hasHomeScreen) {
                                AlertDialogs.showOptionMessage(this, DialogMessage.PAGE_DIALOG_APP_EXIT,
                                        null, this::finishPlayer);
                            } else {
                                Analytics.click(Analytics.ClickEvents.CLICK_BACK, Analytics.NavEvents.PAGE_PLAYER);
                                finishPlayer();
                            }
                        }
                    }
                } else {
                    if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_CENTER) {
                        if (playBtn.hasFocus()) {
                            togglePlayerButton(true);
                        } else if (pauseBtn.hasFocus()) {
                            togglePlayerButton(false);
                        } else if (exoNext.hasFocus()) {
                            Analytics.click(Analytics.ClickEvents.CLICK_NEXT, Analytics.NavEvents.PAGE_PLAYER);
                            Analytics.event(Analytics.Events.CONTENT_SKIP, videoPlaying);
                            PlayerUtils.sendVideoEnd(GlobalVars.reasonVideoEnd.VIDEO_NEXT, player.getCurrentPosition(), player.getContentDuration(), videoPlaying, pageModel); // Send video end analytics
                            showDisclaimer(getNextOrPrevVideo(true));
                        } else if (exoPrev.hasFocus()) {
                            Analytics.click(Analytics.ClickEvents.CLICK_PREVIOUS, Analytics.NavEvents.PAGE_PLAYER);
                            PlayerUtils.sendVideoEnd(GlobalVars.reasonVideoEnd.VIDEO_PREV, player.getCurrentPosition(), player.getContentDuration(), videoPlaying, pageModel); // Send video end analytics
                            showDisclaimer(getNextOrPrevVideo(false));
                        } else if (epgList.hasFocus()) {
                            loadEPGList();
                        } else if (subtitles.hasFocus()) {
                            showHideSubtitleDialog();
                        }
                    } else if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_DOWN) {
                        playerView.showController();
                    }else if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_UP) {
                        playerView.showController();
                        if (exo_progress.hasFocus()) {
                            playPauseHolder.requestFocus();
                            return true;
                        }

                        if (subtitles.hasFocus()) {
                            dialogContentList.requestFocus();
                            return true;
                        }
                    } else if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_LEFT) {
                        if (epgShowing) {
                            animateGuideline(0.65f, 1f);
                            epgList.requestFocus();
                            return true;
                        }
                    }
                    else if (event.getKeyCode() == KeyEvent.KEYCODE_MEDIA_PLAY) {
                        togglePlayerButton(true);
                        return true;
                    } else if (event.getKeyCode() == KeyEvent.KEYCODE_MEDIA_PAUSE) {
                        togglePlayerButton(false);
                        return true;
                    } else if (event.getKeyCode() == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
                        togglePlayerButton(!player.isPlaying());
                        return true;
                    } else if (event.getKeyCode() == KeyEvent.KEYCODE_MEDIA_FAST_FORWARD) {
                        Analytics.click(Analytics.ClickEvents.CLICK_FAST_FORWARD, Analytics.NavEvents.PAGE_PLAYER);
                        fastForwardRewind(true);
                        return true;
                    } else if (event.getKeyCode() == KeyEvent.KEYCODE_MEDIA_REWIND) {
                        Analytics.click(Analytics.ClickEvents.CLICK_FAST_REWIND, Analytics.NavEvents.PAGE_PLAYER);
                        fastForwardRewind(false);
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }

        // See whether the PlayerUtils view wants to handle media or DPAD keys events.
        return super.dispatchKeyEvent(event);
    }

    void finishPlayer() {
//        Intent intent = new Intent();
//        intent.putExtra(GlobalVars.selectedVideoToPlayTag, videoPlaying.getId());
//        intent.putExtra(GlobalVars.playlist, videoPlaying.getPlaylistId());
//        setResult(Activity.RESULT_OK, intent);
        new Handler().postDelayed(this::finish, 500);
    }

    void showHideSubtitleDialog(boolean...show) {
        boolean showDialog = show.length > 0 ? show[0] : dialogsHolder.getVisibility() == View.GONE;
        // default Behaviour
        if (showDialog) {
            dialogTitle.setText(R.string.subtitles);
            dialogsHolder.setVisibility(View.VISIBLE);
            dialogContentList.getChildAt(adapter.selectedPos).requestFocus();
            Analytics.click(Analytics.ClickEvents.CLICK_CAPTIONS, Analytics.NavEvents.PAGE_PLAYER);
        } else {
            dialogsHolder.setVisibility(View.GONE);
        }

    }

    /**
     * This function displays information about the next video in the queue.
     */
    private void showNextVideo() {
        try {
            VideoCard nextVideo = getNextOrPrevVideo(true);
            if (nextVideo != null) {
                GlobalFuncs.loadImage(nextVideo.getThumbnail(), this, nextVideoThumb);
                nextVideoDialog.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            // Logs an error with details about the exception.
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
    }


    /**
     * Hides system UI elements to provide a more immersive video viewing experience.
     */
    @SuppressLint("InlinedApi")
    private void hideSystemUi() {playerView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LOW_PROFILE // Low profile system UI
            | View.SYSTEM_UI_FLAG_FULLSCREEN // Enter full screen mode
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE // Maintain stable layout| View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY // Immersive sticky mode (hides system bars temporarily)
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION // Hide navigation bar
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION); // Hide navigation bar
    }

    /**
     * Plays the specified video using the ExoPlayer.
     *
     * @param videoCard The VideoCard object containing information about the videoto be played.
     * @param currentVideoPos Optional parameter specifying the starting position of the video playback.
     */
    @OptIn(markerClass = UnstableApi.class)
    public void playVideo(VideoCard videoCard, long...currentVideoPos) {
        if (videoCard ==null) {
            return; // Do nothing if the video card is null
        }

//        ErrorDialogs.showVideStreamError(this, this::finish, () -> showDisclaimer(getNextOrPrevVideo(true))); // Show error dialog with exit option
        playerExLoader.setVisibility(View.VISIBLE);
        new Network().checkInternet(() -> {
            playerExLoader.setVisibility(View.GONE);
            setupEpg();

            if (!GlobalFuncs.hasValue(videoCard.getContentSessionID())) {
                videoCard.setContentSessionID(String.valueOf(new Date().getTime())); // Generate a content session ID if not available
            }
            // Check if the video is supposed to support PAL and if true recall this function through PALSdk class
            if (!GlobalFuncs.hasValue(videoCard.getNonce())) {
                palSdk.generateAdNonce(videoCard); // Generate an ad nonce if not availablereturn; // Exit the method after generating the nonce
                return;
            }
            PlayerUtils.cwVideoConfig(videoCard);
            long pos  = 0; // Initialize the starting position
            if (currentVideoPos.length > 0) {
                pos = currentVideoPos[0];
            }

            if (pos <= 0 && videoCard.getCwPos() > 0) {
                pos = videoCard.getCwPos(); // Set the starting position from the video card
            }

            if (GlobalFuncs.hasValue(videoPlaying.getNonce())) {
                String AD_URL = adModel.getVastURL(); // Get the ad URL
                AD_URL = AD_URL.replace("[PAL_STRING]", videoPlaying.getNonce()); // Replace placeholder with the nonce
                adModel.setVastURL(AD_URL); // Set the updated ad URL
            }
            Analytics.event(Analytics.Events.AD_BREAK_OPPORTUNITY, videoPlaying);

            playerView.hideController(); // Hide the player controls
            new AppAnalytics(GlobalVars.AD_REQUEST, videoPlaying, null).start(); // Start ad request analytics
            Analytics.event(Analytics.Events.AD_REQUEST, videoPlaying); // Player is buffering
            player.setMediaItem(PlayerUtils.buildMediaItem(videoCard, false), pos); // Set the media items for the player(, pos); // Set the media item for the player
            player.prepare(); // Prepare the player
            player.setPlayWhenReady(true); // Start playback
            alreadyStarted = false; // Reset the already started flag
            videoPlaying = videoCard; // Set the currently playing video
            activeVideoCaption = getActiveVideoCaption(-1); // Get the active video caption
            refreshPlayerUi(); // Refresh the player UI
            hasTriedHls = false; // Reset the HLS tried flag
            videoPlaying.setEpgStartTime(String.valueOf(Calendar.getInstance().getTime())); // Set EPG start time for live streams
            configAudioUI(); // Configure audio UI
        }, ()-> {
            playerExLoader.setVisibility(View.GONE);
            ErrorDialogs.noInternetError(this, this::finishPlayer, () -> playVideo(videoCard, currentVideoPos));
        });

    }


    private void scheduleAds(String calledBy) {
        try {
            int randomIntervalInMins = GlobalFuncs.genRandomNum(5, 10);
            long randomIntervalInMillis = randomIntervalInMins * 60 * 1000L; // Convert to milliseconds

            // Adjust ad interval based on video duration
            long videoDuration = player.getContentDuration();
            if (videoDuration <= 10 * 60 * 1000L) { // If video is less than 10 minutes
                randomIntervalInMillis = videoDuration / 2;
            }

            // Ensure remaining video time is sufficient for the ad interval
            if (randomIntervalInMillis >= videoDuration) {
                return;
            }
            randomIntervalInMillis = 100000;
            // Define the ad task
            adRunnable = () -> {
                try {
                    if (player != null && player.isPlaying()) {
                        // Trigger analytics for ad opportunity
                        new AppAnalytics(GlobalVars.AD_BREAK_OPPORTUNITY, videoPlaying, null).start();
                        Analytics.event(Analytics.Events.AD_BREAK_OPPORTUNITY, videoPlaying);
                        // Load and display ads
                        PlayerUtils.loadAds(
                                player,
                                videoPlaying,
                                imaAdsLoader,
                                mediaSourceFactory,
                                playerView,
                                player.getCurrentPosition()
                        );

                    }
                } catch (Exception e) {
                    GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
                // Reschedule the ad for the next interval
                scheduleAds(calledBy);
            };
            // Schedule the ad
            adHandler.postDelayed(adRunnable, randomIntervalInMillis);
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
    }

    // Call this method to stop ads when the activity/fragment is destroyed
    private void stopAdScheduling() {
        if (adHandler != null && adRunnable != null) {
            adHandler.removeCallbacks(adRunnable);
        }
    }

    /**
     * Schedules ads to be displayed during video playback.
     *
     * @param calledBy A string indicating the source or reason for schedulingthe ad.
     */
    @OptIn(markerClass = UnstableApi.class)
    private void scheduleAds1(String calledBy) {
        try {
            int randomIntervalInMins =  GlobalFuncs.genRandomNum(5, 10);
            Log.e(calledBy + " AdInterval ", String.valueOf(randomIntervalInMins));
            randomIntervalInMins *= 60; // convert to secs
            // Calculate ad interval in milliseconds
            long adInterval =  randomIntervalInMins * 1000L; //(Integer.parseInt(adModel.getAdPod())) * 1000L;
            // adInterval = 30000; // Override ad interval for testing (commented out)
            if ( player.getContentDuration() <= (10 * 60 * 1000L)) {
                adInterval =  player.getContentDuration() / 2;
                Log.e("adInterval", adInterval/60000 + "");
            }
            if (adInterval > player.getContentDuration() - player.getCurrentPosition()) {
                return; // Do not schedule ads if the remaining video duration is less than the ad interval
            }
            new Timer().schedule(new TimerTask() { // Schedule a timer task
                @Override
                public void run() {
                    handler.post(() -> { // Post a runnableto the main thread
                        try {
                            if (player != null && player.isPlaying()) { // Check if the player is available and playing
                                new AppAnalytics(GlobalVars.AD_BREAK_OPPORTUNITY, videoPlaying, null).start(); // Start ad break opportunity analytics
                                // if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                //     Log.e(calledBy + " AdBreakTime ", LocalTime.now().toString()); // Log ad break time (commented out)
                                // }
                                PlayerUtils.loadAds(player, videoPlaying, imaAdsLoader, mediaSourceFactory, playerView, player.getCurrentPosition()); // Load and display ads
                            }
                        } catch (Exception e) {
                            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during ad scheduling
                        }
                        // Reschedule the ad after adInterval
                    });
                }
            }, adInterval); // Schedule the task after the calculated ad interval
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during ad scheduling
        }
    }


    /**
     * Configures the audio UI for audio content.
     * Sets a default artwork for the player view if the content type is audio.*/
    @SuppressLint("StaticFieldLeak")
    public void configAudioUI() {
        if (videoPlaying.getContent_type() != null && videoPlaying.getContent_type().equals("audio")) { // Check if the content type is audio
            Executors.newSingleThreadExecutor().execute(() -> { // Execute on a background threadDrawable d = GlobalFuncs.drawableFromUrl(videoPlaying.getThumbnail()); // Get drawable from the video thumbnail URL
                Drawable d =  GlobalFuncs.drawableFromUrl(videoPlaying.getThumbnail());
                handler.post(()-> playerView.setDefaultArtwork(d)); //Set the default artwork on the main thread

            });
        }
    }

    /**
     * Updates the player controls based on the provided video card information.
     *
     * @param videoCard The VideoCard object containing informationabout the video.
     */
    public void updateControls(VideoCard videoCard) {
        try {
            exo_progress.setPosition(0);
            videoPlayingTitle.setText(videoCard.getTitle() != null ? videoCard.getTitle() : ""); // Set the video title
            detailsTitle.setText(videoCard.getTitle() != null ? videoCard.getTitle() : ""); // Set the video title
            videoDesc.setText(videoCard.getDescription());
            detailsDesc.setText(videoCard.getDescription());
            exo_duration.setText(GlobalFuncs.getDurationString(Integer.parseInt(videoCard.getVideoDuration()), false)); // Set the video duration
            if (videoCard.isIs_live_streaming()) { // Check if it's a live stream
                timerHolder.setVisibility(View.GONE); // Hide the progress barreplayVideo.setVisibility(View.GONE); // Hide the replay button
                liveIcon.setVisibility(View.VISIBLE);
            } else { // If it's not a live stream
                timerHolder.setVisibility(View.VISIBLE); // Show the progress bar
                liveIcon.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during control update
        }
    }

    /**
     * Sets up the Electronic Program Guide (EPG) information for the current and next video.
     */
    private void setupEpg() {
        new Thread(() -> { // Start a new thread for EPG data retrieval
            epgVideos= PlayerUtils.getEpgData(videoPlaying); // Get EPG data for the current video
            if (epgVideos.isEmpty()) {
                epgList.setVisibility(View.GONE);
                return; // Do nothing if no EPG data is available
            }
            for (VideoCard vC : epgVideos) { // Iterate through EPG videos
                Date start = new Date(Long.parseLong(vC.getEpgStartTime()) * 1000L); // Get start time
                Date end = new Date(Long.parseLong(vC.getEpgEndTime()) * 1000L); // Get end time
                Date current = new Date(); // Get current time
                 if (current.after(start) && current.before(end)) { // Check if current time is within the video's EPG time (commented out)
                currentEpg = vC; // Set the current EPG video
                break; // Exit the loop
                 }
            }

            if (currentEpg != null) { // Check if a current EPG video is found
                for (VideoCard vC : epgVideos) { // Iterate through EPG videos
                    if ((Integer.parseInt(currentEpg.getId()) + 1) == Integer.parseInt(vC.getId())) { // Check for the next EPG video
                        nextEpg = vC; // Set the next EPG video
                        break; // Exit the loop
                    }
                }
            }

            handler.removeCallbacks(updateEpgUIAction); // Remove any pending EPG update actions
            // Schedule an update if necessary.
            if (nextEpg != null) { // Check if a next EPG video is available
                Date end = new Date(Long.parseLong(nextEpg.getEpgEndTime()) * 1000L); // Get end time of the next EPG video
                Date current = new Date(); // Get current time
                long delayMs = end.getTime() - current.getTime(); // Calculate delay
//                handler.postDelayed(updateEpgUIAction, delayMs); // Schedule an update after the delay
            }
        }).start(); // Start the thread
    }

    /**
     * Sets up focus and key listeners for a play/pause image button.
     *
     * @param imageButton The ImageButton to configure.
     */
    private void setPlayPauseFocus(ImageButton imageButton) {
        imageButton.setBackground(ContextCompat.getDrawable(this, R.drawable.player_icons_bg));
        imageButton.setOnFocusChangeListener((v, hasFocus) -> { // Set focus change listener
            if (hasFocus) { // If the button has focus
                if (imageButton != subtitles) {
                    showHideSubtitleDialog(false);
                }
                if (imageButton == exoNext) {
                    showNextVideo();
                }
                DrawableCompat.setTint(imageButton.getDrawable(), Color.BLACK); // Tint the drawable with hover color
            } else { // If the button loses focus
                if (imageButton == exoNext){
                    nextVideoDialog.setVisibility(View.GONE);
                }
                DrawableCompat.setTint(imageButton.getDrawable(), Color.WHITE); // Tint the drawable with text color
            }
        });


        imageButton.setOnKeyListener((v, keyCode, event) -> { // Set key listener
            if (event.getAction() == KeyEvent.ACTION_DOWN) { // Check for key down events
                 if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                     if ( imageButton == subtitles){
                        dialogContentList.requestFocus();
                    }
                    return true; // Consume the event
                }

                if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER) {
                    imageButton.requestFocus();
                    return true; // Consume the event
                }
            }
            return false; // Do not consume the event
        });
    }

    void  togglePlayerButton(boolean...play){
        if (play.length > 0) {
            if (play[0]) {
                player.play();
                pauseBtn.setVisibility(View.VISIBLE);
                playBtn.setVisibility(View.INVISIBLE);
                pauseBtn.requestFocus();
                Analytics.click(Analytics.ClickEvents.CLICK_PLAY, Analytics.NavEvents.PAGE_PLAYER);
            } else {
                player.pause();
                playBtn.setVisibility(View.VISIBLE);
                pauseBtn.setVisibility(View.INVISIBLE);
                playBtn.requestFocus();
                Analytics.click(Analytics.ClickEvents.CLICK_PAUSE, Analytics.NavEvents.PAGE_PLAYER);
            }
        } else  {
            if (player.isPlaying()) {
                pauseBtn.setVisibility(View.VISIBLE);
                playBtn.setVisibility(View.INVISIBLE);
            } else {
                playBtn.setVisibility(View.VISIBLE);
                pauseBtn.setVisibility(View.INVISIBLE);
            }
        }
    }




    void loadSubtitles() {
        subtitleOptions = new ArrayList<>();
        if (videoPlaying.getCaptions() != null) {
            for (VideoCaption videoCaption : videoPlaying.getCaptions()) { // Iterate through captions
//            if (videoCaption.getSrclang().equals("en")) {
                subtitleOptions.add(videoCaption.getLabel());// Temporarily enable only English subtitles
//            }
            }
        }
        subtitleOptions.add("Off");
        adapter = new PlayerDialogContentAdapter(this, this, subtitleOptions);
        dialogContentList.setLayoutManager(new LinearLayoutManager(this));
        dialogContentList.setAdapter(adapter);
    }


    void loadEPGList() {
        playerView.hideController();
        TvEpgList adapter = new TvEpgList(this, this, pageModel, epgVideos, null, true);// Create the adapter for EPG data
        ExtraLayout layoutManager = new ExtraLayout(this); // Create a custom layout manager
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL); // Set vertical orientation
        layoutManager.setExtraLayoutSpace(2 * DeviceUtils.getScreenHeight(this)); // Set extra layout space
        allEpgRV.setLayoutManager(layoutManager); // Set the layout manager for the RecyclerView
        allEpgRV.setAdapter(adapter);
        animateGuideline(1f, 0.65f);
        Analytics.click(Analytics.ClickEvents.CLICK_EPG, Analytics.NavEvents.PAGE_PLAYER);
    }

    void animateGuideline(float start, float end) {
        ValueAnimator animator = ValueAnimator.ofFloat(start, end);
        animator.setDuration(200); // duration in milliseconds

        animator.addUpdateListener(animation -> {
            // Get the animated fraction and set it to the guideline
            float animatedValue = (float) animation.getAnimatedValue();
            epgGuideline.setGuidelinePercent(animatedValue);
            epgShowing = end == .65f;
            playerGuideline.setGuidelinePercent(epgShowing ? .02f : 0f);
            playerView.hideController();
            ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) playViewContainer.getLayoutParams();
            if (epgShowing) {
                layoutParams.topMargin = 150;
                layoutParams.bottomMargin = 150;
                playViewContainer.setRadius(50f);
                allEpgRV.requestFocus();
                playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL);
            } else {
                playViewContainer.setRadius(0);
                layoutParams.topMargin = 0;
                layoutParams.bottomMargin = 0;
                playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT);
            }
            playViewContainer.setLayoutParams(layoutParams);
        });

        animator.start();
    }


    /**
     * This method loads the video content to be played by the player.
     * It extracts necessary information from the intent's bundle,
     * organizes the video data, and prepares it for playback.
     */
    @SuppressWarnings("unchecked")
    private void loadPlayerVideoContents() {
        try {
            // Retrieve the bundle of extras from the intent
            Bundle bundle = getIntent().getExtras();
            assert bundle != null;

            // Extract the categories from the bundle
            categories = (ArrayList<PlayList>) bundle.getSerializable(GlobalVars.categoriesTag);

            // Extract the current page model from the bundle
            pageModel = bundle.getParcelable(GlobalVars.currentPageModelTag);

            // Extract the ID of the selected video to play from the bundle
            String videoId = bundle.getString(GlobalVars.selectedVideoToPlayTag);
            String playlistId = bundle.getString(GlobalVars.playlist);

            // Retrieve the video content based on the video ID
            videoPlaying = DataOrganizer.getAVideoContent(videoId);

            // Get the active video caption for the video
            activeVideoCaption = getActiveVideoCaption(-1);

            if ( playlistId == null) {
                playlistId = videoPlaying.getPlaylistId();
            }

            if ( playlistId != null) {
                currentPlaylist  = DataOrganizer.getAPlaylist(playlistId);
                if ( currentPlaylist != null) {
                    playlistVideos = DataOrganizer.getPlayListVideos(currentPlaylist);
                }
            }
        } catch (Exception e) {
            // Log any errors that occur during the execution of this method
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Loads videos that match the search keyword.
     * This method filters the list of all videos based on the search keyword and updates the`videos` map with the search results.
     */
//    public void loadSearchVideos() {
//        List<VideoCard> filteredArticleList = (Stream.of(GlobalVars.allVideos)
//                .filter(videoCard -> videoCard.getTitle().toLowerCase().contains(searchKeyWord.toLowerCase()))).collect(Collectors.toList()); // Filter videos based on search keyword
//        if (filteredArticleList == null) {
//            return; // Do nothing if no videos are found
//        }
//        searchedCategory = new PlayList(); // Create a new playlist for search results
//        searchedCategory.setName("Search Results for " + searchKeyWord); // Set the name of the search results playlist
//        videos.put(searchedCategory, new ArrayList<>(filteredArticleList)); // Add the search results to the videos map
//
//        for (PageModel pageModel : GlobalVars.menus.keySet()) { // Iteratethrough menu items
//            if (pageModel.getMenu_title().equalsIgnoreCase("home")) { // Check for the "home" menu item
//                PlayList homeContainer = GlobalFuncs.getContainer(pageModel.getPage_id()); // Get the home container
//                if (homeContainer != null) { // Check if the home container is not null
//                    List<PlayList> homeCats = GlobalFuncs.getContainerCategories(homeContainer); // Get home categories
//                    ArrayList<PlayList> l = new ArrayList<>(); // Create a new list
//                    l.add(homeContainer); // Add the home container to the list
//                    l.addAll(homeCats); // Add home categories to the list
//                    categories = l; // Update the categories list
//                    List<PlayList> categoryContents = GlobalFuncs.getCategoryContents(l); // Get category contents
//                    videos.putAll(GlobalFuncs.getPlaylistVideos(categoryContents)); // Add playlist videos to the videos map
//                }
//                return; // Exit the loop
//            }
//        }
//    }

    void loadWaterMark() {
        if (!GlobalFuncs.hasValue(GlobalVars.graphics.getWatermark_image())) {
            return;
        }
        GlobalFuncs.loadImage(GlobalVars.graphics.getWatermark_image(), this, playerWaterMark);
        if (!GlobalFuncs.checkString(GlobalVars.graphics.getWatermark_player_permanent()).isEmpty()) {
            int watermark_player_permanent = Integer.parseInt(GlobalVars.graphics.getWatermark_player_permanent());
            if (watermark_player_permanent < 0) {
                playerWaterMark.setVisibility(View.GONE);
                return;
            }
            if (watermark_player_permanent > 0) {
                handler.postDelayed(() -> playerWaterMark.setVisibility(View.GONE), watermark_player_permanent);
            }
        }
    }

    /**
     * Refreshes the player user interface (UI) elements.
     * This method updates the visibility of UI components, manages the "My List" button state, and sets up the player videos fragment.
     */
    public void refreshPlayerUi() {
        try {
            if (videoPlaying.getCaptions() != null && !videoPlaying.getCaptions().isEmpty()) { // Check if captions are available
//                nextVideoDialog.setPadding(4);
                subtitles.setVisibility(View.VISIBLE); // Show the subtitles button
                loadSubtitles();
            } else { // If no captions are available
                subtitles.setVisibility(View.GONE); // Hide the subtitles button
            }
            updateControls(videoPlaying); // Update player controls
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during UI refresh
        }
    }

    /**
     * Performs fast forward or rewind operation on the video player.
     *
     * @param fastForward True for fast forward, false forrewind.
     */
    private void fastForwardRewind(boolean fastForward) {
        try {
            playerView.showController();
            long pointToSeek = player.getCurrentPosition(); // Get the current position
            if (fastForward) { // If fast forward
                pointToSeek += PLAY_INCREMENT; // Add the incrementto the current position
                if (pointToSeek <= player.getDuration()) { // Check if the new position is within bounds
                    player.seekTo((int) pointToSeek); // Seek to the new position
                    Analytics.event(Analytics.Events.CONTENT_FAST_FORWARD, videoPlaying);
                }
            } else { // If rewind
                pointToSeek -= PLAY_INCREMENT; // Subtract the increment from the current position
                if (pointToSeek >= 0) { // Check if the new position is within bounds
                    player.seekTo((int) pointToSeek); // Seek to the new position
                    Analytics.event(Analytics.Events.CONTENT_FAST_REWIND, videoPlaying);
                }
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during fast forward/rewind
        }
    }


    /**
     * Shows a disclaimer dialog if the video has parental control restrictions.
     *
     * @param videoCard The VideoCard object containing information about the video.
     */
    void showDisclaimer(VideoCard videoCard){
        try {
            if (videoCard != null && videoCard.getParental_control() != null && !videoCard.getParental_control().isEmpty()) {
                ParentalControl parentalControl = videoCard.getParental_control().get(0);
                if (parentalControl.getTitle() != null) {
                    if (parentalControl.getTitle().equals("18")) {
                        DialogMessage message = DialogMessage.CUSTOM_MESSAGE;
                        message.setDynamicMessage("DISCLAIMER", getResources().getString(R.string.disclaimer), "Go back", "Continue");
                        AlertDialogs.showOptionMessage(
                                this,message,
                                this::finishPlayer, ()-> playVideo(videoCard)
                        );
                        return;

                    }
                }

            }
            playVideo(videoCard);
        }  catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }


    /**
     * Finds the index of the current video within a given playlist.
     *
     * @param playList The playlist to search in.* @return The index of the video in the playlist, or -1 if not found.
     */
//    public int videoIndexInPlaylist(PlayList playList) {
//        if (playList != null) { // Check if the playlist is not null
//            List<VideoCard> videoPlayingPlaylistVideos = videos.get(playList); // Get the list of videos in the playlist
//            if (videoPlayingPlaylistVideos != null) { // Check if the video list is not null
//                for (VideoCard videoCard : videoPlayingPlaylistVideos) { // Iterate through the videos in the playlist
//                    if (videoCard.getId().equals(videoPlaying.getId())) { // Check if the video ID matches the current video ID
//                        return videoPlayingPlaylistVideos.indexOf(videoCard); // Return the index of the video
//                    }
//                }
//            }
//        }
//        return -1;// Return -1 if the video is not found in the playlist
//    }


    /**
     * Retrieves the active video caption based on the provided index.
     * If the index is -1, it attempts to find an Englishcaption.
     *
     * @param captionIndex The index of the caption to retrieve.
     * @return The active VideoCaption object, or null if not found.
     */
    VideoCaption getActiveVideoCaption(int captionIndex) {
        try {
            if (videoPlaying.getCaptions()== null || videoPlaying.getCaptions().isEmpty()) { // Check if captions are available
                return null; // Return null if no captions are available
            }
            if (captionIndex == -1) { // If caption index is -1 (default)
                for (VideoCaption vC : videoPlaying.getCaptions()) { // Iterate through captions
                    if (vC.getSrclang().equals("en")) { // Check for English captions
                        return vC; // Return the English caption
                    }
                }
                captionIndex = 0; // If no English captionis found, set index to 0
            }
            return videoPlaying.getCaptions().get(captionIndex); // Return the caption at the specified index
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during caption retrieval
        }
        return null; // Return null if an error occurs
    }




    /**
     * Runnable for updating the Electronic Program Guide (EPG) information.
     */
    private final Runnable updateEpgUIAction = this::setupEpg;

    /**
     * Hides the AppLovin advertisement view with an animation.
     * This method fades outthe ad view and sets its visibility to GONE after the animation completes.
     */
    private void hideApplovinAd() {
        applovinAdView.animate().alpha(1f).setDuration(1000).setListener(new AnimatorListenerAdapter() { // Animate alpha to 1f (fade out)
            @Override
            public void onAnimationEnd(Animator animation) { // Listener for animation end
                applovinAdView.setVisibility(View.GONE); // Set visibility to GONE after animation
            }
        });
    }

    /**
     * Initializes the ExoPlayer instance for video playback with IMA ads integration.
     * This method sets up the player, ad event listeners,bandwidth meter, track selection parameters, and ad loader.
     */
    private void initializePlayer() {
        adEventListener = adEvent -> { // Ad event listener
            switch (adEvent.getType()) {
                case AD_BREAK_FETCH_ERROR: // Handle ad break fetch error
                    isAdPlaying = false;
                    new AppAnalytics(GlobalVars.AD_ERROR, videoPlaying, pageModel).start();
                    Analytics.event(Analytics.Events.AD_ERROR, videoPlaying);// Player is buffering
                    break;

                case CONTENT_PAUSE_REQUESTED: // Handle content pause request (ad starts)
                    hideApplovinAd();
                    Analytics.event(Analytics.Events.CONTENT_AD_PAUSE, videoPlaying);// Player is buffering
                    Analytics.event(Analytics.Events.AD_BREAK_STARTED, videoPlaying);// Player is buffering
                    new AppAnalytics(GlobalVars.PAUSE_VIDEO, videoPlaying, pageModel).start();
                    break;

                case CONTENT_RESUME_REQUESTED: // Handlecontent resume request (ad ends)
                    new AppAnalytics(GlobalVars.PLAY_VIDEO, videoPlaying, pageModel).start();
                    Analytics.event(Analytics.Events.CONTENT_AD_RESUME, videoPlaying);// Player is buffering
                    break;

                case AD_BUFFERING: // Handle ad break started
                    Analytics.event(Analytics.Events.AD_BUFFERING, videoPlaying);// Player is buffering
                    break;

                case STARTED: // Handle ad started
                    isAdPlaying = true;
                    playerView.hideController();
                    Analytics.event(Analytics.Events.AD_STARTED, videoPlaying);// Player is buffering
                    break;
                case FIRST_QUARTILE:
                    new AppAnalytics(GlobalVars.AD_IMPRESSION, videoPlaying, pageModel).start();
                    Analytics.event(Analytics.Events.AD_IMPRESSION, videoPlaying);// Player is buffering
                    break;

                case COMPLETED: // Handle ad completed
                    isAdPlaying = false;
                    new AppAnalytics(GlobalVars.AD_COMPLETE, videoPlaying, pageModel).start();
                    Analytics.event(Analytics.Events.AD_COMPLETED, videoPlaying);// Player is buffering
                    break;

                case ALL_ADS_COMPLETED: // Handle all ads completed
                    new AppAnalytics(GlobalVars.AD_BREAK_COMPLETED, videoPlaying, pageModel).start();
                    Analytics.event(Analytics.Events.AD_BREAK_COMPLETED, videoPlaying);// Player is buffering
                    isAdPlaying = false;
                    break;
                default:
                    break;
            }
        };

        adErrorListener = adErrorEvent -> { // Ad error listenerisAdPlaying = false;
            Log.e("Error", "AdError", adErrorEvent.getError());
        };

        DefaultLoadControl.Builder loadBuilder = new DefaultLoadControl.Builder(); // Create a load control builder
        final int loadControlStartBufferMs = 1500; // Set start buffer duration
        loadBuilder.setBufferDurationsMs(DefaultLoadControl.DEFAULT_MIN_BUFFER_MS, DefaultLoadControl.DEFAULT_MAX_BUFFER_MS, loadControlStartBufferMs, DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS); // Set buffer durations

        mediaSourceFactory = new DefaultMediaSourceFactory(dataSourceFactory) // Create a media source factory
                .setAdsLoaderProvider(unusedAdTagUri -> imaAdsLoader).setAdViewProvider(playerView); // Set ad loader and ad view providers
        DefaultBandwidthMeter BANDWIDTH_METER = new DefaultBandwidthMeter.Builder(this) // Create a bandwidth meter
                .setInitialBitrateEstimate(geoData.getCountryIsoCode()) // Set initial bitrate estimate based on country code
                .build();

        player = new ExoPlayer.Builder(this) // Create an ExoPlayer builder
                .setLoadControl(loadBuilder.build()) // Set load control
                .setSeekBackIncrementMs(PLAY_INCREMENT) // Set seek back increment
                .setSeekForwardIncrementMs(PLAY_INCREMENT) // Set seek forward increment
                .setMediaSourceFactory(mediaSourceFactory) // Set media source factory
                .build();

        TrackSelectionParameters trackSelectionParameters = new TrackSelectionParameters.Builder(this) // Create track selection parameters builder
                .setMaxVideoBitrate(MAX_BITRATE) // Set maximum video bitrate
                .setMinVideoBitrate(MIN_BITRATE) // Set minimum video bitrate
                .build();
        player.setTrackSelectionParameters(trackSelectionParameters); // Set track selection parameters for the player

        imaAdsLoader = new ImaAdsLoader.Builder(this) // Create an IMA ads loader builder
                .setAdEventListener(adEventListener) // Set ad event listener
                .setAdErrorListener(adErrorListener) // Set ad error listener
                .setPlayAdBeforeStartPosition(true) // Set to play ads before content starts
                .build();

        imaAdsLoader.setPlayer(player); // Set the player for the ad loader
        playerView.setPlayer(player); // Set the player for the player view
        playbackStateListener = new PlaybackStateListener(); // Create a playback state listener
        player.addListener(playbackStateListener); // Add the playback state listener to the player
        playerView.setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS); // Show buffering always
        player.setVideoScalingMode(C.VIDEO_SCALING_MODE_SCALE_TO_FIT); // Set video scaling mode to fit
    }

    /**
     * Calculates the bitrate based on the network speed.
     *
     * @param networkSpeedMbps The network speed in Mbps.
     * @return The calculated bitrate.*/
    private int calculateBitrate(int networkSpeedMbps) {
        if (networkSpeedMbps <= 2) {
            return MIN_BITRATE;
        } else if (networkSpeedMbps <= 5) {
            return (int) (networkSpeedMbps * 0.7) * 1000000; // 70% of network speed
        } else {
            return MAX_BITRATE;
        }
    }


    /**
     * Releases the ExoPlayer instance and associated resources.
     * This method removes listeners, releases the player, and releases the media session.*/
    private void releaseResources() {
        try {
            if (logPositionRunnable != null) {
                handler.removeCallbacks(logPositionRunnable);
            }
            if (player != null) { // Check if the player is not null
                player.removeListener(playbackStateListener); // Remove the playback state listener
                playbackStateListener = null;
                playerView.setPlayer(null); // Set the player view'splayer to null
                player.release(); // Release the player
                player = null; // Set the player to null
                playerView = null;
            }

            adEventListener = null;
            adErrorListener = null;
            if (palSdk != null) {
                palSdk = null; // Example method
            }
//            stopAdScheduling();
            adapter = null;
            videoPlaying = null;
            logPositionRunnable = null;
//            videos.clear();
//            playlistVideos.clear();
//            categories.clear();
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during player release
        }
    }

    /**
     * A listener for playback state changes in the ExoPlayer.* This listener handles events such as timeline changes, play/pause state changes, playback state changes, and player errors.
     */
    private class PlaybackStateListener implements Player.Listener {
        @Override
        public void onPlayWhenReadyChanged(boolean playWhenReady, int reason) {
            if (playWhenReady) { // If playback starts
                if (player.getCurrentPosition() > 0 || videoPlaying.isIs_live_streaming()) { // Check if not at the beginning or if it's live streaming
                    Analytics.event(Analytics.Events.CONTENT_RESUME, videoPlaying);
                }
            } else { // If playback pauses
                new AppAnalytics(GlobalVars.PAUSE_VIDEO, videoPlaying, pageModel).start(); // Send analytics event for video pause
                Analytics.event(Analytics.Events.CONTENT_PAUSE, videoPlaying);

            }
        }

        @Override
        public void onPlaybackStateChanged(int state) {
            switch (state) {
                case ExoPlayer.STATE_READY: // Player is ready
                    if (!alreadyStarted) { // Check if playback has already started
                        customPos = 0;
                        palSdk.sendPlaybackStart(); // Notify Google servers about playback start
                        alreadyStarted = true;
                        // showApplovinAd(); // Commented out: Show AppLovin ad
//                        registerView();
                        scheduleAds(null);
                        registerView();
                        Analytics.event(Analytics.Events.CONTENT_START, videoPlaying);// Player is buffering
                    }
                    Analytics.event(Analytics.Events.CONTENT_PLAY, videoPlaying);// Player is buffering
                    togglePlayerButton();
                    break;
                case ExoPlayer.STATE_ENDED: // Playback ended
                    Analytics.event(Analytics.Events.CONTENT_END, videoPlaying);
                    PlayerUtils.loadAds(player, videoPlaying, imaAdsLoader, mediaSourceFactory, playerView, player.getCurrentPosition()); // Load and display ads
                    PlayerUtils.sendVideoEnd(GlobalVars.reasonVideoEnd.VIDEO_END, player.getCurrentPosition(), player.getContentDuration(), videoPlaying, pageModel); // Send video end analytics
                    palSdk.sendPlaybackEnd(); // Notify Google servers about playback end
                    showDisclaimer(getNextOrPrevVideo(true)); // Show disclaimer for the next video
                    break;

                case Player.STATE_BUFFERING:
                    Analytics.event(Analytics.Events.CONTENT_BUFFERING, videoPlaying);// Player is buffering
                    // exo_buffering.setVisibility(View.VISIBLE); // Commented out: Show buffering indicator
                case Player.STATE_IDLE: // Player is idle
                    break;
            }
        }

        @Override
        public void onPlayerError(@NonNull PlaybackException e) { // Handle player error
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log the error
            new Network().checkInternet( () -> {
                if (GlobalFuncs.isPlayerDirectChannel()) { // Check if it's a direct channel
                    ErrorDialogs.showVideStreamError(TVPlayerActivity.this, () -> System.exit(1), () -> showDisclaimer(getNextOrPrevVideo(true)), videoPlaying.isIs_live_streaming()); // Show error dialog with exit option
                } else {
                    ErrorDialogs.showVideStreamError(TVPlayerActivity.this, TVPlayerActivity.this::finish, () -> showDisclaimer(getNextOrPrevVideo(true)), videoPlaying.isIs_live_streaming()); // Show error dialog with exit option
                }
                Analytics.event(Analytics.Events.CONTENT_PLAY_ERROR, videoPlaying);
                new AppAnalytics(GlobalVars.ERROR, videoPlaying, pageModel).start(); // Send analytics event for errorif (player.getCurrentPosition() > 0) { // Check if playback had started

            }, ()-> ErrorDialogs.noInternetError(TVPlayerActivity.this, ()->{
                PlayerUtils.sendVideoEnd(GlobalVars.reasonVideoEnd.PLAYER_ERROR, player.getCurrentPosition(), player.getDuration(), videoPlaying, pageModel); // Send video end analytics with error reason
                finishPlayer();
            }, () -> playVideo(videoPlaying, player.getCurrentPosition())));
         }
    }


    VideoCard getNextOrPrevVideo(boolean isNext) {
        int videoIndex = 0;
        for(VideoCard videoCard: playlistVideos) {
            if (videoCard.getId().equals(videoPlaying.getId())) {
                break;
            }
            videoIndex++;
        }
        if (isNext) {
            videoIndex++;
            if (videoIndex >= playlistVideos.size()) {
                android.util.Log.e("StepStep", "1");
                if (currentPlaylist != null) {
                    android.util.Log.e("StepStep", "2");
                    Map.Entry<PlayList, List<VideoCard>> next = PlayerUtils.getNextPlaylistAndVideos( currentPlaylist.getEntity_id());
                    if (next != null) {
                        currentPlaylist = next.getKey();
                        if (!next.getValue().isEmpty()) {
                            playlistVideos.addAll(next.getValue());
                        }
                    }
                }
            } else {
                videoIndex = 0;
            }
        } else {
            if (playlistVideos.isEmpty()) {
                return null;
            }

            videoIndex--;
            if (videoIndex == -1) {
                videoIndex = playlistVideos.size() - 1;
            }
        }
        if (videoIndex >= 0 && videoIndex < playlistVideos.size()) {
            android.util.Log.e("StepStep", "7");
            return playlistVideos.get(videoIndex);
        }
        return null;
    }



    void registerView() {
        if (viewRegistered) {
            return;
        }
        long loggingInterval = 1000; // 1 second
        logPositionRunnable = () -> {
            if (!viewRegistered) {
                try {
                    if (player != null && !isAdPlaying && player.getCurrentPosition() > 5000) {
                        Analytics.event(Analytics.Events.CONTENT_VIEW, videoPlaying);
                        viewRegistered = true;
                        handler.removeCallbacks(logPositionRunnable);
                    } else {
                        handler.postDelayed(logPositionRunnable, loggingInterval);
                    }

                } catch (Exception e) {
                    GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {
                    }.getClass().getEnclosingMethod()), e); // Log any errors during ad scheduling
                }
            }
        };
        handler.postDelayed(logPositionRunnable, loggingInterval);
    }

    private void resumeExoPlayer() {
        runOnUiThread(() -> {
            if (player != null && !player.isPlaying()) {
                player.play(); // Resume playback
            }
        });
    }
}

