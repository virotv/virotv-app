package com.castify.mobile.activities;

import static com.castify.shared.utils.GlobalVars.adModel;
import static com.castify.shared.utils.GlobalVars.allVideos;
import static com.castify.shared.utils.GlobalVars.cwSPref;
import static com.castify.shared.utils.GlobalVars.mDevice;
import static com.castify.shared.utils.GlobalVars.reasonVideoEnd.EXIT_PLAYER;
import static com.castify.shared.utils.GlobalVars.reasonVideoEnd.PLAYER_ERROR;
import static com.castify.shared.utils.GlobalVars.reasonVideoEnd.SELECT_DIFF_VIDEO;
import static com.castify.shared.utils.GlobalVars.smallScreen;
import static com.castify.shared.utils.GlobalVars.tabletScreen;
import static com.castify.shared.utils.GlobalVars.xlargeScreen;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.app.PictureInPictureParams;
import android.app.RemoteAction;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.util.Log;
import android.util.Rational;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.helper.widget.Layer;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.constraintlayout.widget.Guideline;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.Lifecycle;
import androidx.media3.cast.CastPlayer;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultDataSourceFactory;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.ima.ImaAdsLoader;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.ui.AspectRatioFrameLayout;
import androidx.media3.ui.DefaultTimeBar;
import androidx.media3.ui.PlayerView;
import androidx.media3.ui.SubtitleView;
import androidx.media3.ui.TimeBar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.bosphere.fadingedgelayout.FadingEdgeLayout;
import com.castify.R;
import com.castify.mobile.adapters.PlayerVideosAdapter;
import com.castify.mobile.adapters.SearchableVideosAdapter;
import com.castify.mobile.fragments.RelatedVideos;
import com.castify.mobile.utils.ApplovinSDK;
import com.castify.mobile.utils.MobiDynamicViews;
import com.castify.mobile.utils.MobileUtils;
import com.castify.mobile.utils.OnSwipeTouchListener;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.ParentalControl;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCaption;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.PALSdk;
import com.castify.shared.utils.PlayerUtils;
import com.castify.shared.utils.WrapContentLinearLayoutManager;
import com.castify.tv.dialogs.AlertDialogs;
import com.castify.tv.dialogs.ErrorDialogs;
import com.castify.tv.dialogs.DialogMessage;
import com.castify.tv.utils.ColorCircleDrawable;
import com.connectsdk.device.ConnectableDevice;
import com.connectsdk.device.ConnectableDeviceListener;
import com.connectsdk.discovery.DiscoveryManager;
import com.connectsdk.discovery.DiscoveryManagerListener;
import com.connectsdk.service.DeviceService;
import com.connectsdk.service.capability.MediaControl;
import com.connectsdk.service.capability.MediaPlayer;
import com.connectsdk.service.capability.listeners.ResponseListener;
import com.connectsdk.service.command.ServiceCommandError;
import com.connectsdk.service.sessions.LaunchSession;
import com.google.ads.interactivemedia.v3.api.AdErrorEvent;
import com.google.ads.interactivemedia.v3.api.AdEvent;
import com.google.ads.interactivemedia.v3.api.ImaSdkFactory;
import com.google.android.gms.cast.framework.CastContext;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import org.apache.commons.lang3.time.DurationFormatUtils;
import org.jetbrains.annotations.NotNull;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;


@UnstableApi public class MobiPlayVideo extends AppCompatActivity implements PlayerVideosAdapter.OnVideoClickLister, SearchableVideosAdapter.OnVideoClickLister, ConnectableDeviceListener {
    final int SWIPE_UP = 1; // Constants for swipe directions
    final int SWIPE_DOWN = 2;
    final int FAST_FORWARD_REWIND_INTERVAL = 10000;
    public ImageButton prevVideo, nextVideo, fastForward , playBtn, castPause, castPlay, rewindBtn, pauseBtn, fullScreenControl, exitMoreDetails;
    public ImageView coverImage;
    TextView castMsg;
    Timer castTimer;
    public final List<ImageButton> fastRewindBtns = new ArrayList<>();
    public final List<ImageButton> fForwardBtns = new ArrayList<>();
    public final List<Animation> fastBtnsAnims = new ArrayList<>();
    public ConstraintLayout slidingLayout, fRewindBtnsHolder, rewindholder, fFowardBtnsHolder, fForwardHolder, fRewind, fForward;
    public TextView playerMsg;
    boolean hlsTried;
    public FadingEdgeLayout playerToolbarHolder;
    LinearLayout pMyListHolder;
    ImageView pListIcon;
    TextView pListText;
    public VideoCard videoOnPause, videoPlaying;
    long posAtCast;
    public static List<VideoCard> playlistVideos = new ArrayList<>();

    public static List<VideoCard> epgVideoCards = new ArrayList<>();
    View playbackControls;
    Guideline controlsGuideline;
    LinearLayout liveVideoView, videoTimingContainer, videoStatistics;
    ConstraintLayout mobileControls, moreDescription;
    final ConstraintSet constraintSet =  new ConstraintSet();
    Layer playerDetails;
    RecyclerView playerVideosRV, onFullScreenRelatedVideos;
    Guideline fullScreenGuidelineCollapsed, fullScreenGuidelineExpanded, castPlayViewGl;
    ScrollView videoStatScrollBar;

    PlayList currentPlaylist;
    VideoCard videoNext;
    private  DataSource.Factory dataSourceFactory;

    int  customPos = 0;
    long currentVideoPos = 0;
    TextView  videoTitle, videoDescription, toolbarTitle, moreDescriptionTxt, exo_duration, exo_position;
    DefaultTimeBar exo_progress;

    PageModel pageModel;
    Bundle bundle;
    Toolbar playerToolbar;
    boolean  isAdultContent;
    long onPausePosition=0;
    boolean wasPaused;

    PlayerVideosAdapter videoListOnLandscape;
    public SearchableVideosAdapter videoListOnPortrait;
    final int PLAY = 1;
    final int PAUSE = 2, RESUME = 3, NEXT = 4, PREV = 5, F_REWIND = 6, F_FORWARD = 7, STOP = 8;

    public MediaPlayer.LaunchListener listener;
    public LaunchSession castLaunchSession;
    public MediaControl castMediaControl;
    PALSdk palSdk;
    boolean alreadyStarted;
    ViewPager2 viewPager;
    TabLayout tabLayout;

    public  ConstraintLayout videoDetailsDialog, castPlayPauseHolder;
    ImageView castThumbnail;
    public LinearLayout dialogHolder;
    public VideoCard selectedVideoCard;
    public boolean isPipMode;
    boolean isFirstTime = true;

    public static String muVideoId, muPlaylistId;
    public static int muPageId;

    boolean setAdapter;

    private ScrollView videoExampleLayout;
    private OnVideoFragmentViewCreatedListener viewCreatedCallback;

    boolean isFFR = false;
    MenuItem castIcon, mobiSubtitle;

    DiscoveryManager discoveryManager;

    public ExoPlayer player;
    ImaSdkFactory sdkFactory;
    private Runnable adRunnable;
    private final Handler adHandler = new Handler(Looper.getMainLooper());

    AdEvent.AdEventListener adEventListener;
    private PlayerView playerView;




    private CastPlayer castPlayer;
    final PlaybackStateListener playbackStateListener = new PlaybackStateListener();

    private ImaAdsLoader imaAdsLoader;
    MediaSource.Factory mediaSourceFactory;

    public static boolean isAdPlaying;

    public CastContext castContext;

    DefaultTimeBar castProgress;
    TextView castPosition, castDuration;
    ConstraintLayout positionHolder;
    ProgressBar exo_buffering;

    /**
     * Called when a device is ready for casting.
     * @param device The device that is ready.
     */
    @Override
    public void onDeviceReady(ConnectableDevice device) {
        mDevice = device;
        castIcon.setIcon(R.drawable.baseline_cast_connected_24);
        MobileUtils.playCast(mDevice, videoPlaying, listener);
    }

    /**
     * Called when a device is disconnected.
     * @param device The device that was disconnected.
     */
    @Override
    public void onDeviceDisconnected(ConnectableDevice device) {
        castIcon.setIcon(R.drawable.baseline_cast_24);
        toggleCastControls(false);
        if (castTimer != null){
            castTimer.cancel();
        }
        setPlayerEvent(videoPlaying, PLAY, posAtCast);
    }

    /**
     * Called when pairing is required with a device.
     * @param device The device that requires pairing.
     * @param service The service that requires pairing.
     * @param pairingType The type of pairing that is required.
     */
    @Override
    public void onPairingRequired(ConnectableDevice device, DeviceService service, DeviceService.PairingType pairingType) {
        MobileUtils.getSendPair(this, service);
    }

    /**
     * Called when the capabilities ofa device have been updated.
     * @param device The device whose capabilities have been updated.
     * @param added The capabilities that have been added.
     * @param removed The capabilities that have been removed.
     */
    @Override
    public void onCapabilityUpdated(ConnectableDevice device, List<String> added, List<String> removed) {
        // Handle capability updates as needed
    }

    /**
     * Called when a connection to a device has failed.
     * @param device The device to which the connection failed.
     * @param error The error that occurred.
     */
    @Override
    public void onConnectionFailed(ConnectableDevice device, ServiceCommandError error) {
        castIcon.setIcon(R.drawable.baseline_cast_24);
    }


    public interface OnVideoFragmentViewCreatedListener {
        public void onVideoFragmentViewCreated();
    }
    LinearLayout maxBannerAdHolder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        palSdk = new PALSdk(this); //  init the pal sdk as early as possible
        MobileUtils.shouldStartActivity = false;
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION| View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        setContentView(R.layout.mobile_activity_play_video);
        initViews();
        initVars();
        initOthers();
        if (viewCreatedCallback != null) {
            viewCreatedCallback.onVideoFragmentViewCreated();
        }

        try {
           initCastTools();
            listener = new MediaPlayer.LaunchListener() {
                @Override
                public void onSuccess(MediaPlayer.MediaLaunchObject object) {
                    castLaunchSession = object.launchSession;
                    castMediaControl = object.mediaControl;
                    castMediaControl.seek(player.getCurrentPosition(), new ResponseListener<Object>() {
                        @Override
                        public void onSuccess(Object object) {
                            player.stop();
                        }

                        @Override
                        public void onError(ServiceCommandError error) {
                        }
                    });
                    isAdPlaying = false;
                    player.stop();
                    mobiSubtitle.setVisible(false);
                    castPlay.setVisibility(View.GONE);
                    castPause.setVisibility(View.VISIBLE);
                    GlobalFuncs.loadImage(videoPlaying.getThumbnail(), MobiPlayVideo.this, castThumbnail);
                    String msg = "Playing on " + mDevice.getFriendlyName();
                    castMsg.setText(msg);
                    castTimer = new Timer();
                    castMediaControl.getDuration(new MediaControl.DurationListener() {
                        @Override
                        public void onSuccess(Long pos) {
                            castProgress.setDuration(pos);
                            castDuration.setText(GlobalFuncs.getDurationString(pos.intValue() / 1000, false));
                        }

                        @Override
                        public void onError(ServiceCommandError error) {

                        }
                    });

                    castTimer.scheduleAtFixedRate(
                            new TimerTask() {
                                @Override
                                public void run() {
                                    castMediaControl.getPlayState(new MediaControl.PlayStateListener()
                                    {
                                        @Override
                                        public void onSuccess(MediaControl.PlayStateStatus state) {
                                            toggleCastControls();
                                            Log.e("StateStateState", state.name());
                                            if (state.name().equals("Playing")) {
                                                exo_buffering.setVisibility(View.GONE);
                                                castMediaControl.getPosition(new MediaControl.PositionListener() {
                                                    @Override
                                                    public void onSuccess(Long pos) {
                                                        posAtCast = pos;
                                                        castProgress.setPosition(pos);
                                                        castPosition.setText(GlobalFuncs.getDurationString(pos.intValue() / 1000, false));
                                                        Log.e("posAtCast", posAtCast+"");
                                                    }

                                                    @Override
                                                    public void onError(ServiceCommandError error) {

                                                    }
                                                });

                                            }
                                            else  if (state.name().equals("Buffering")) {
                                                exo_buffering.setVisibility(View.VISIBLE);
                                            }
                                            togglePlayPauseBtn(state.name().equals("Paused") ? PAUSE : PLAY );
                                        }

                                        @Override
                                        public void onError(ServiceCommandError error) {

                                        }
                                    });
                                }
                            }, 1000, 1000
                    );
                }

                @Override
                public void onError(ServiceCommandError error) {
                    toggleCastControls(false);
                }
            };
        }catch (Exception e){
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }

        maxBannerAdHolder = findViewById(R.id.maxBannerAdHolder);
        ApplovinSDK.applovinBannerAd( this, maxBannerAdHolder, GlobalVars.AdPoints.on_page_click);

        OnBackPressedCallback onBackPressedCallback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                backPressed();
            }
        };
        getOnBackPressedDispatcher().addCallback(this,onBackPressedCallback);

    }


    /**
     * Toggles the visibility of Chromecast controls.
     * @param show If true, shows the controls; if false, hides them.If no parameter is passed, toggles the visibility.
     */
    void toggleCastControls(boolean... show) {
        if (show != null && show.length > 0) { // Handle explicit show/hide request
            if (show[0]) {
                castPlayPauseHolder.setVisibility(View.VISIBLE); // Show cast controls
            } else {
                castPlayPauseHolder.setVisibility(View.GONE); // Hide cast controls
            }
            return;
        }
        // Toggle visibility based on current state and PIP mode
        if (castPlayPauseHolder.getVisibility() == View.GONE && !isPipMode) {
            playerToolbarHolder.setVisibility(View.VISIBLE); // Show player toolbar
            castIcon.setVisible(true); // Show cast icon
            castPlayPauseHolder.setVisibility(View.VISIBLE); // Show cast controls
        }

        if(castPlayPauseHolder.getVisibility() == View.VISIBLE && isPipMode) {
            castPlayPauseHolder.setVisibility(View.GONE); // Hide cast controls in PIP mode
        }
    }

    /**
     * Loads and plays the specified video.
     * @param videoItem The video to load.
     * @param currentVideoPos Thestarting position for playback.
     * @param sendBeacon Whether to send a video end beacon for the previously playing video.
     */
    @OptIn(markerClass = UnstableApi.class)
    public void loadVideo(VideoCard videoItem, long currentVideoPos, boolean... sendBeacon) {

        if ((player != null && player.getCurrentPosition() > 0 && player.getCurrentPosition() < player.getDuration()) && (sendBeacon == null || sendBeacon.length < 1)) {
        sendVideoEnd(SELECT_DIFF_VIDEO); // Send video end beacon if switching videos
    }
        if (videoItem == null) {
            return; // Do nothing if video item is null
        }

        if (!GlobalFuncs.hasValue(videoItem.getContentSessionID())) {
            videoItem.setContentSessionID(String.valueOf(new Date().getTime())); // Generatecontent session ID if not present
        }

        // Check if video supports PAL and generate ad nonce if needed
        if (!GlobalFuncs.hasValue(videoItem.getNonce())) {
            palSdk.generateAdNonce(videoItem);
            return;
        }

        videoPlaying = videoItem; // Store the currently playing video
        DateTime currentTime = new DateTime(DateTimeZone.UTC);
        videoPlaying.setContentStartTime(currentTime.toString()); // Set video start time
        if (videoPlaying.isIs_live_streaming()) {
            player.seekTo(0); // Seek to beginning for live streams
        }
        if (GlobalFuncs.hasValue(videoPlaying.getNonce())) {
            // Update ad URL with PAL nonce
            String AD_URL = adModel.getVastURL();
            AD_URL = AD_URL.replace("[PAL_STRING]", videoPlaying.getNonce());
            adModel.setVastURL(AD_URL);
        }
        videoPlaying = videoItem;
        new AppAnalytics(GlobalVars.AD_REQUEST, videoPlaying, null).start(); // Track ad request
        VideoCaption activeVideoCaption = getActiveVideoCaption(-1);
        player.setMediaItem(PlayerUtils.buildMediaItem(videoItem, false), currentVideoPos); // Set media item for ExoPlayer
        player.prepare(); // Prepare ExoPlayer for playback
        player.setPlayWhenReady(true); // Start playback when ready
        castIcon.setVisible(false); // Hide cast icon
        playerView.hideController(); // Hide player controls
        if (GlobalVars.mDevice != null && GlobalVars.mDevice.isConnected()) {
            MobileUtils.playCast(GlobalVars.mDevice, videoItem, listener); // Start Chromecast playback if connected
        }
        customPos = 0;
        alreadyStarted = false;
        new AppAnalytics(GlobalVars.AD_REQUEST, videoPlaying, null).start(); // Track ad request
        setPlayingVideoDetails(); // Update video details in UI
    }


    /**
     * Initializes views in the layout.
     */
    @OptIn(markerClass = UnstableApi.class)
    void initViews() {
        // Find and store references to various views in the layout
        videoTitle = findViewById(R.id.videoTitle);
        videoDescription = findViewById(R.id.videoDescription);
        playerVideosRV = findViewById(R.id.playerVideosRV);
        slidingLayout =findViewById(R.id.slidingLayout);
        mobileControls = findViewById(R.id.mobileControls);
        playerDetails = findViewById(R.id.playerDetails);
        playerView = findViewById(R.id.mobile_player_view);
        coverImage = findViewById(R.id.coverImage);
        dialogHolder = findViewById(R.id.dialogHolder);
        fRewindBtnsHolder = findViewById(R.id.fastRewindBtns);
        rewindholder = findViewById(R.id.rewindholder);
        fForwardHolder = findViewById(R.id.fForwardHolder);
        fFowardBtnsHolder = findViewById(R.id.fFowardBtnsHolder);
        fRewind = findViewById(R.id.fRewind);
        fForward = findViewById(R.id.fForward);
        pMyListHolder = findViewById(R.id.pMyListHolder);
        pListIcon = findViewById(R.id.pListIcon);
        pListText = findViewById(R.id.pListText);

        // ... (Initialization of other views) ...

        castPlayPauseHolder = findViewById(R.id.castPlayPauseHolder);
        castThumbnail = findViewById(R.id.castThumbnail);
        castPlay = findViewById(R.id.cast_play);
        castPause = findViewById(R.id.cast_pause);
        castMsg = findViewById(R.id.castMsg);
        castProgress = findViewById(R.id.castProgress);
        positionHolder = findViewById(R.id.positionHolder);
        castPosition = findViewById(R.id.castPosition);
        castDuration = findViewById(R.id.castDuration);
        exo_buffering = findViewById(androidx.media3.ui.R.id.exo_buffering);

        playBtn = findViewById(R.id.exo_play);
        pauseBtn = findViewById(R.id.exo_play_pause);
        castPlay = findViewById(R.id.cast_play);
        castPause = findViewById(R.id.cast_pause);
        castProgress = findViewById(R.id.castProgress);
        prevVideo = findViewById(R.id.custom_exo_prev);
        nextVideo = findViewById(R.id.custom_exo_next);


        pauseBtn = findViewById(R.id.exo_play_pause);
        prevVideo = findViewById(R.id.custom_exo_prev);
        nextVideo = findViewById(R.id.custom_exo_next);
        fastForward = findViewById(androidx.media3.ui.R.id.exo_ffwd);

        fastRewindBtns.add(findViewById(R.id.r3));
        fastRewindBtns.add(findViewById(R.id.r2));
        fastRewindBtns.add(findViewById(R.id.r1));

        fForwardBtns.add(findViewById(R.id.ff3));
        fForwardBtns.add(findViewById(R.id.ff2));
        fForwardBtns.add(findViewById(R.id.ff1));

        fullScreenControl = findViewById(R.id.fullScreenControl);
        onFullScreenRelatedVideos = findViewById(R.id.onFullScreenRelatedVideos);
        liveVideoView = findViewById(R.id.liveVideoView);
        videoTimingContainer = findViewById(R.id.videoTimingContainer);
        exo_progress = findViewById(R.id.exo_progress);
        exo_duration = findViewById(R.id.exo_duration);
        exo_position = findViewById(R.id.exo_position);

        playerMsg = findViewById(R.id.playerMsg);
        fullScreenGuidelineCollapsed = findViewById(R.id.fullScreenGuidelineCollapsed);
        fullScreenGuidelineExpanded = findViewById(R.id.fullScreenGuidelineExpanded);
        playerToolbar = findViewById(R.id.playerToolbar);
        toolbarTitle = findViewById(R.id.toolbarTitle);
        castPlayViewGl = findViewById(R.id.castPlayViewGl);
        playerToolbarHolder = findViewById(R.id.playerToolbarHolder);
        moreDescription = findViewById(R.id.moreDescription);
        moreDescriptionTxt = findViewById(R.id.moreDescriptionTxt);
        exitMoreDetails = findViewById(R.id.exitMoreDetails);
        videoStatistics = findViewById(R.id.videoStatistics);
        videoStatScrollBar = findViewById(R.id.videoStatScrollBar);
        controlsGuideline = findViewById(R.id.controlsGuideline);
        viewPager = findViewById(R.id.view_pager);
        tabLayout = findViewById(R.id.tab_layout);

        playBtn.setBackground(new ColorCircleDrawable(GlobalVars.playPauseBtnColor)); // Set background for play button
        pauseBtn.setBackground(new ColorCircleDrawable(GlobalVars.playPauseBtnColor)); // Set background for pause button
        castPlay.setBackground(new ColorCircleDrawable(GlobalVars.playPauseBtnColor)); // Set background for cast play button
        castPause.setBackground(new ColorCircleDrawable(GlobalVars.playPauseBtnColor)); // Set background for cast pause button

        playBtn.setVisibility(View.GONE); // Hide play button initially
        ViewGroup adViewGroup = (ViewGroup) playerView.findViewById(androidx.media3.ui.R.id.exo_ad_overlay); // Get ad overlay view group

        // Set controller visibility listener for player view
        playerView.setControllerVisibilityListener((PlayerView.ControllerVisibilityListener) visibility -> {
            playerToolbarHolder.setVisibility(visibility); // Show/hide player toolbar based on controller visibility
        });

        // Set click listeners for cast play/pause buttons
        castPlay.setOnClickListener(view -> {
            togglePlayPauseBtn(PLAY);
        });
        castPause.setOnClickListener(view -> {
            togglePlayPauseBtn(PAUSE);
        });

        // Set scrub listener for cast progress bar
        castProgress.addListener(new TimeBar.OnScrubListener() {
            @Override
            public void onScrubStart(TimeBar timeBar, long position) {
                // Handle scrub start
            }

            @Override
            public void onScrubMove(TimeBar timeBar, long pos) {
                castPosition.setText(GlobalFuncs.getDurationString((int) pos / 1000, false)); // Update position text while scrubbing
            }

            @Override
            public void onScrubStop(TimeBar timeBar, long position, boolean canceled) {
                castMediaControl.seek(position, new ResponseListener<Object>() { // Seek to position on Chromecast when scrubbing stops
                    @Override
                    public void onSuccess(Object object) {
                        // Handle successful seek
                    }

                    @Override
                    public void onError(ServiceCommandError error) {
                        // Handle seek error
                    }
                });
            }
        });
        PlayerUtils.configureSubtitleView(playerView); // Configure subtitle view for ExoPlayer
    }

    /**
     * Initializes variables used for video playback.
     */
    @OptIn(markerClass = UnstableApi.class) @SuppressLint("ClickableViewAccessibility")
    void initVars() {
        bundle = getIntent().getExtras(); // Get bundlefrom intent
        String videoId = bundle.getString(GlobalVars.selectedVideoToPlayTag); // Get video ID
        String playlistId = bundle.getString(GlobalVars.currentPlayListTag); // Get playlist ID
        int pageId = bundle.getInt(GlobalVars.currentPlayListTag); // Get page ID

        // Set touch listeners for fast forward/rewind swipe controls
        fForward.setOnTouchListener(new OnSwipeTouchListener(this, true) {
            public void onSwipeTop() {
                swipeControls(SWIPE_UP);
            }

            public void onSwipeBottom() {
                swipeControls(SWIPE_DOWN);
            }
        });

        fRewind.setOnTouchListener(new OnSwipeTouchListener(this, false) {
            public void onSwipeTop() {
                swipeControls(SWIPE_UP);
            }

            public void onSwipeBottom() {
                swipeControls(SWIPE_DOWN);
            }
        });

        // Set click listener for "My List" button
        pMyListHolder.setOnClickListener(view -> {
            if (PlayerUtils.inMyList(videoPlaying)) {
                PlayerUtils.deleteFromMyList(videoPlaying);
                GlobalFuncs.toast(this, "Removed from List");
                pListText.setText(R.string.add_to_favourites);
                pListIcon.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.baseline_playlist_add_24));
            } else {
                PlayerUtils.addTMyList(videoPlaying);
                GlobalFuncs.toast(this, "Added to List");
                pListText.setText(R.string.remove_from_favourites);
                pListIcon.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.baseline_playlist_remove_24));
            }
        });

        // Set click listeners for next/previous video buttons
        nextVideo.setOnClickListener(v -> setPlayerEvent(null, NEXT));
        prevVideo.setOnClickListener(v -> setPlayerEvent(null, PREV));

        // Hide "More Description" button initially
        moreDescription.setVisibility(View.INVISIBLE);
        moreDescription.setOnClickListener(v -> {
        });

        showDisclaimer(); // Show disclaimer if necessary
        fRewindBtnsHolder.setVisibility(View.INVISIBLE); // Hide fast rewind buttons initially
        fFowardBtnsHolder.setVisibility(View.INVISIBLE); // Hide fast forward buttons initially

        // Create animations for fast forward/rewind buttons
        for (int x = 0; x < 4; x++) {
            Animation animation = new AlphaAnimation(1, 0); // Change visibility from visible to invisible
            animation.setDuration(150); // 150ms duration for each animation cycle
            animation.setInterpolator(new LinearInterpolator());
            animation.setRepeatCount(1); // Repeat once
            animation.setRepeatMode(Animation.REVERSE); // Reverse animation after completion
            fastBtnsAnims.add(animation);
        }

        // Set ad event listener
        adEventListener = adEvent -> {
            switch (adEvent.getType()) {
                case AD_BREAK_FETCH_ERROR:
                    new AppAnalytics(GlobalVars.AD_ERROR, videoPlaying, pageModel).start();
//                    scheduleAds("AD_BREAK_FETCH_ERROR");
                    break;

                case CONTENT_PAUSE_REQUESTED:
                    new AppAnalytics(GlobalVars.PAUSE_VIDEO, videoPlaying, pageModel).start();
                    new AppAnalytics(GlobalVars.AD_BREAK_STARTED, videoPlaying, pageModel).start();
                    break;

                case CONTENT_RESUME_REQUESTED:
                    new AppAnalytics(GlobalVars.PLAY_VIDEO, videoPlaying, pageModel).start();
                    break;

                case AD_BREAK_STARTED:
                    new AppAnalytics(GlobalVars.AD_BREAK_STARTED, videoPlaying, pageModel).start();
                    break;

                case STARTED:
                    isAdPlaying = true;
                    playerView.hideController();
                    new AppAnalytics(GlobalVars.AD_IMPRESSION, videoPlaying, pageModel).start();
                    break;

                case COMPLETED:
                    isAdPlaying = false;
                    new AppAnalytics(GlobalVars.AD_COMPLETE, videoPlaying, pageModel).start();
                    break;case ALL_ADS_COMPLETED:
                    Objects.requireNonNull(playerView.getAdViewGroup()).removeAllViews();
                    new AppAnalytics(GlobalVars.AD_BREAK_COMPLETED, videoPlaying, pageModel).start();
                    isAdPlaying = false;
//                    scheduleAds("ALL_ADS_COMPLETED");
                    break;
                default:
                    break;
            }
        };
        dataSourceFactory = new DefaultDataSourceFactory(this, GlobalVars.USER_AGENT); // Create data source factory for ExoPlayer
    }


    /**
     * Retrieves data for the specified video, playlist, and page.
     * @param videoId The ID of the video.
     *@param playlistId The ID of the playlist.
     * @param pageId The ID of the page.
     */
    void getData (String videoId, String playlistId, int  pageId) {
        if (videoId == null) {return;}
        videoPlaying = DataOrganizer.getAVideoContent(videoId);
        currentPlaylist = DataOrganizer.getAPlaylist(playlistId);
        pageModel = DataOrganizer.getPage(null, null, -1, pageId);
        MobiPlayVideo.muVideoId = null;
        MobiPlayVideo.muPageId = -1;
        MobiPlayVideo.muPlaylistId = null;
    }

    /**
     * Initializes other components like the player toolbar and listeners.
     */
    void initOthers(){
        if (playerToolbar != null) {
            setSupportActionBar(playerToolbar);
            Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }


        fullScreenControl.setOnClickListener(v -> {
            if (GlobalFuncs.isPortraitOrientation(this)) {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
            } else {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            }
            configOrientation(getResources().getConfiguration().orientation);
        });


        playerToolbarHolder.setFadeEdges(true, true, false, false);
        playerToolbarHolder.setFadingEdgeLength(0);
        playerToolbarHolder.setFadeSizes(0, 0, 0, 0);
//        playerToolbarHolder.setBackgroundColor(Color.parseColor("#40000000"));



        videoDescription.setOnClickListener(v -> moreDescription.setVisibility(View.VISIBLE));
        exitMoreDetails.setOnClickListener(v -> moreDescription.setVisibility(View.GONE));

        // hide moreDescription panel on the beginning of the page
        moreDescription.setVisibility(View.GONE);
    }


    /**
     * Toggles the visibility of the player controls.
     */
    public void toggleControllerVisibility() {
        if (playerView.isControllerFullyVisible()) {
            playerView.hideController();  // Hide controller if it's visible and the screen is tapped
            swipeControls(SWIPE_DOWN); // Always show controls when the player view is made visible
        } else {
            playerView.showController(); // Showcontroller if it's hidden
            swipeControls(SWIPE_UP);
        }
    }

    /**
     * Handles fast forward and rewind functionality.
     * @param isFastForward True for fast forward, false for rewind.
     */public void fastForwardRewind(boolean isFastForward) {
        if (isFastForward) {
            fFowardBtnsHolder.setVisibility(View.VISIBLE); // Show fast forward buttons container
            for (ImageButton fastBtn : fForwardBtns) {
                fastBtn.setVisibility(View.VISIBLE); // Show individual fast forward buttons
            }
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                setPlayerEvent(videoPlaying, F_FORWARD); // Perform fast forward action
                animateFastBtns(fForwardBtns, 0); // Animate fast forward buttons
            }, 200);
        } else {
            fRewindBtnsHolder.setVisibility(View.VISIBLE); // Show fast rewind buttons container
            for (ImageButton fastBtn : fastRewindBtns) {
                fastBtn.setVisibility(View.VISIBLE); // Show individual fast rewind buttons
            }new Handler(Looper.getMainLooper()).postDelayed(() -> {
                setPlayerEvent(videoPlaying, F_REWIND); // Perform fast rewind action
                animateFastBtns(fastRewindBtns, 0); // Animate fast rewind buttons
            }, 200);
        }
    }

    /**
     * Animates the fast forward/rewind buttons sequentially.
     * @param fastBtns The list of fast forward/rewind buttons.* @param btnIndex The index of the button to animate.
     */
    public void animateFastBtns(List<ImageButton> fastBtns, int btnIndex) {
        if (btnIndex >= fastBtns.size()) {
            fRewindBtnsHolder.setVisibility(View.INVISIBLE); // Hide fastrewind buttons container
            fFowardBtnsHolder.setVisibility(View.INVISIBLE); // Hide fast forward buttons container
            return;
        }
        Animation anim = fastBtnsAnims.get(fastBtns.indexOf(fastBtns.get(btnIndex))); // Get animation for the current button
        fastBtns.get(btnIndex).startAnimation(anim); // Start animation
        fastBtns.get(btnIndex).setVisibility(View.VISIBLE); // Ensure button is visible

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            anim.cancel(); // Cancel animation
            fastBtns.get(btnIndex).setVisibility(View.INVISIBLE); // Hide button after animation
            animateFastBtns(fastBtns, btnIndex + 1); // Animate the next button
        }, 200);
    }

    /**
     * Shows the disclaimer if the video is not adult content.
     */
    void showDisclaimer(){
        try {
            if (videoPlaying != null && videoPlaying.getParental_control() != null && videoPlaying.getParental_control().size() > 0) {
                ParentalControl parentalControl = videoPlaying.getParental_control().get(0);
                if (parentalControl.getTitle() != null) {
                    if (parentalControl.getTitle().equals("18")) {
                        isAdultContent = true;
                        DialogMessage message = DialogMessage.CUSTOM_MESSAGE;
                        message.setDynamicMessage("DISCLAIMER", getResources().getString(R.string.disclaimer), "Go back", "Continue");

                        AlertDialogs.showOptionMessage(
                                this,message,
                                this::finish, ()->{
                                    isAdultContent = false;
                                    onStart();}
                        );
                    }
                }
            }
        }catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }
    /**
     * Handles back button press.
     */
    public void backPressed() {
        if (dialogHolder.getVisibility() == View.VISIBLE){
            dialogHolder.setVisibility(View.GONE);
            return;
        }
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            mobileControls.setVisibility(View.VISIBLE);
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            configOrientation(Configuration.ORIENTATION_PORTRAIT);
            return;
        }
        if (!isPipMode ) {//&& GlobalFuncs.isPortraitOrientation(this)) {
            startPictureInPictureWithRatio();
        }
    }


    /**
     * Called by the system when the device configuration changeswhile your component is running.
     * @param newConfig The new device configuration.
     */
    @Override
    public void onConfigurationChanged(@NonNull @NotNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);// Call the superclass method to handle default configuration changes
        int orientation =newConfig.orientation; // Get the new screen orientation
        configOrientation(orientation); // Call a method to handle orientation change (likely adjusting the layout)
    }


    /**
     * Configures the layout and UI elements based on the screen orientation.
     * @param orientation The current screen orientation (Configuration.ORIENTATION_LANDSCAPE or Configuration.ORIENTATION_PORTRAIT).
     */
    void configOrientation(int orientation) {
        try {
            if (orientation == Configuration.ORIENTATION_LANDSCAPE) { // Handle landscape orientation
                maxBannerAdHolder.setVisibility(View.GONE); // Hide banner ad holder
                onFullScreenRelatedVideos.setVisibility(View.VISIBLE); // Show related videos
                videoStatScrollBar.setVisibility(View.GONE); // Hide video stats scrollbar
                playerDetails.setVisibility(View.GONE); // Hide player details
                fullScreenControl.setImageResource(R.drawable.video_fullscreen_exit); // Change full-screen icon to exit full-screen
                getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN); // Enter full-screen mode
                getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION| View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY); // Hide navigation bar
                fullScreenGuidelineCollapsed.setGuidelineEnd(30); // Adjust layout guideline
                castPlayViewGl.setGuidelinePercent(1); // Adjust cast play view guideline
                configureScreens( true); // Configure screens for landscape
                controlsGuideline.setGuidelinePercent(.95f); // Adjust controls guideline
            } else { // Handle portrait orientation
                maxBannerAdHolder.setVisibility(View.VISIBLE); // Show banner ad holder
                onFullScreenRelatedVideos.setVisibility(View.GONE); // Hide related videos
                videoStatScrollBar.setVisibility(View.VISIBLE); // Show video stats scrollbar
                playerDetails.setVisibility(View.VISIBLE); // Show player details
                fullScreenControl.setImageResource(R.drawable.video_full_screen); // Change full-screen icon to enter full-screen
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN); // Exit full-screen mode
                fullScreenGuidelineCollapsed.setGuidelineEnd(0); // Adjust layout guideline
                castPlayViewGl.setGuidelinePercent((float) 0.3); // Adjust cast play view guideline
                configureScreens( false); // Configure screens for portrait
                controlsGuideline.setGuidelinePercent(1); // Adjust controls guideline
            }
        }catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e ); // Log any errors
        }
    }


    /**
     * Configures the layout for landscape or portrait orientation.
     * @param isLandScape True if the device is in landscape orientation,false otherwise.
     */
    void configureScreens(boolean isLandScape) {
        try {
            if (isLandScape) {
                int screenSize = GlobalFuncs.getScreenWidth(this);
                // Adjust layout based on screen size
                if (screenSize >= tabletScreen) {fullScreenGuidelineExpanded.setGuidelinePercent(0.75f);
                } else if (screenSize >= xlargeScreen) {
                    fullScreenGuidelineExpanded.setGuidelinePercent(0.65f);
                } else if (screenSize >= smallScreen) {
                    fullScreenGuidelineExpanded.setGuidelinePercent(0.45f);
                }
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }}


    /**
     * Loads related videos for the current video.
     */
    void loadOnFullScreenVideos() {
        try {
            if (onFullScreenRelatedVideos == null) {
                return; //Do nothing if the RecyclerView for related videos is not present
            }
            // Set up adapter and layout manager for related videos RecyclerView
            videoListOnLandscape = new PlayerVideosAdapter(this, this, playlistVideos, true, R.layout.mobi_video_card_multiple, videoPlaying);LinearLayoutManager linearLayoutManager = new WrapContentLinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
            onFullScreenRelatedVideos.setLayoutManager(linearLayoutManager); // Set the layout manager for horizontal scrolling
            onFullScreenRelatedVideos.setAdapter(videoListOnLandscape); // Set the adapter to provide data to the RecyclerView
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e); // Log any errors during the process
        }
    }


    /**
     * Loads the video cards for the current video.
     */
    @SuppressWarnings("unchecked")
    void loadVideoCards() {
        try {
            if (currentPlaylist != null) {
                playlistVideos = GlobalVars.videos.get(this.currentPlaylist);
            } else {
                playlistVideos = (List<VideoCard>) bundle.getSerializable(GlobalVars.playListVideos);
            }

            if (playlistVideos == null || playlistVideos.isEmpty()) {
                playlistVideos = allVideos;
            }

            if (!MobileUtils.searchedVideos.isEmpty()) {
                playlistVideos = MobileUtils.searchedVideos;
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }

    }


    /**
     * Sets the video details in the UI.
     */
    @OptIn(markerClass = UnstableApi.class) public void setPlayingVideoDetails() {
       try {
           loadVideoCards();
//           hidePlayerControls();
           videoTitle.setText(videoPlaying.getTitle());
           videoDescription.setText(videoPlaying.getDescription());
           moreDescriptionTxt.setText(videoPlaying.getDescription());
//           toolbarTitle.setText(videoPlaying.getTitle());
           exo_duration.setText(DurationFormatUtils.formatDuration(Integer.parseInt(videoPlaying.getVideoDuration())* 1000L, "H:mm:ss", true));
           exo_progress.setDuration(Integer.parseInt(videoPlaying.getVideoDuration())* 1000L);
           if (GlobalFuncs.hasValue(videoPlaying.getDescription())) {
               GlobalFuncs.makeTextViewResizable(videoDescription, videoDescription.getMaxLines(), "...Read More", "F15d36");
           }
           moreDescription.setVisibility(View.GONE);
           if (GlobalVars.myListEnabled) {
               pMyListHolder.setVisibility(View.VISIBLE);
               if (PlayerUtils.inMyList(videoPlaying)) {
                   pListText.setText(R.string.remove_from_favourites);
                   pListIcon.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.baseline_playlist_remove_24));
               } else {
                   pListText.setText(R.string.add_to_favourites);
                   pListIcon.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.baseline_playlist_add_24));
               }
           }
           if (videoPlaying.isIs_live_streaming()) {
               liveVideoView.setVisibility(View.VISIBLE);
               videoTimingContainer.setVisibility(View.GONE);
               exo_progress.setVisibility(View.GONE);
           } else  {
               exo_progress.setVisibility(View.VISIBLE);
               liveVideoView.setVisibility(View.GONE);
               videoTimingContainer.setVisibility(View.VISIBLE);
           }

           if (!playlistVideos.isEmpty()) {
               videoNext = getNextOrPrevVideo(true);
               GlobalFuncs.showVideoStatistics(this, videoPlaying, videoStatistics);

               new Thread(()-> {
                   epgVideoCards = PlayerUtils.getEpgData(videoPlaying);
                   runOnUiThread(() -> {
                       tabLayout.removeAllTabs();
                       // Add title in array list
                       ArrayList<String> tabs=new ArrayList<>(0);
                       tabs.add("More Videos");
                       // Setup tab layout
                       if (!epgVideoCards.isEmpty() && !tabs.contains("EPG")) {
                           tabs.add(0, "EPG");
                       }
                       prepareViewPager(viewPager, tabs);
                       int videoIndex = getVideoIndexFromPlaylist(videoPlaying.getId());
                       if (videoListOnPortrait != null ) {
                           videoListOnPortrait.selectedVideo = videoIndex;
                       }

                       if (videoListOnLandscape != null) {
                           videoListOnLandscape.selectedVideo = videoIndex;
                       }
                   });

               }).start();
           } else  {
               setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
           }
           loadOnFullScreenVideos();
       } catch (Exception e) {
           GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
       }

    }

    /**
     * Configures the player view.
     * @param menu- The menu to be inflated.
     * @return - True if the menu is inflated successfully, false otherwise.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        try {
            // Inflate the menu; this adds items to the action bar if it is present.
            getMenuInflater().inflate(R.menu.player_menu, menu);
            MenuItem shareVideo = menu.findItem(R.id.shareVideo);
//            if (enableShare.trim().isEmpty() || !CHANNEL_HOST_URL.contains("deep")) {
                shareVideo.setVisible(false);
//            }
            castIcon = menu.findItem(R.id.media_route_menu_item);
            if (GlobalVars.mDevice != null && GlobalVars.mDevice.isConnected()) {
                castIcon.setIcon(R.drawable.baseline_cast_connected_24);
            }
            mobiSubtitle = menu.findItem(R.id.mobiSubtitle);
            if (videoPlaying != null && videoPlaying.getCaptions() == null || Objects.requireNonNull(videoPlaying).getCaptions().size() == 0) {
                mobiSubtitle.setVisible(false);
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
       return super.onCreateOptionsMenu(menu);
    }


    /**
     * Handles menu item clicks.
     * @param item - The selected menu item.
     * @return - True if the menu item is handled, false otherwise.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        try {
            int id = item.getItemId();

            if (id == android.R.id.home) {
                backPressed();
            } else if (id == R.id.shareVideo) {
                GlobalFuncs.shareVideo(this, videoPlaying);
            } else if (id== R.id.mobiSubtitle) {
                SubtitleView subtitleView = playerView.getSubtitleView();
                if (subtitleView != null) {
                    if (subtitleView.getVisibility() == View.VISIBLE) {
                        subtitleView.setVisibility(View.INVISIBLE);
                        item.setIcon(R.drawable.ic_baseline_closed_caption_disabled_24);
                        GlobalFuncs.toast(this, "Subtitles turned Off");
                    } else {
                        item.setIcon(R.drawable.ic_baseline_closed_caption_on_24);
                        subtitleView.setVisibility(View.VISIBLE);
                        GlobalFuncs.toast(this, "Subtitles turned On");
                    }
                }
            } else if (id == R.id.media_route_menu_item) {
                if (GlobalVars.mDevice != null && GlobalVars.mDevice.isConnected()) {
                    DialogMessage dialogMessage = DialogMessage.CUSTOM_MESSAGE;
                    dialogMessage.setDynamicMessage("Cast", "Casting to " + GlobalVars.mDevice.getFriendlyName(), "Disconnect", "Cancel");
                    AlertDialogs.showOptionMessage(this, dialogMessage, null, ()-> GlobalVars.mDevice.disconnect());
                } else {
                    MobileUtils.showCastDevices(this, MobiPlayVideo.this);
                }
                return true;
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return super.onOptionsItemSelected(item);
    }


    /**
     * Handles video list item clicks.
     * @param position - The position of the clicked item.
     * @param view - The clicked view.
     * @param videoCard - The clicked video card.
     */
    @Override
    public void OnClickVideoLister(int position, View view, VideoCard videoCard) {
        try {
            selectedVideoCard = videoCard;
            ArrayList<Runnable> funcs = new ArrayList<>();
            funcs.add(()-> selectVideo(videoCard));
            MobiDynamicViews.videoInfoDialog(this,  getWindow().getDecorView().getRootView(), null, selectedVideoCard,  null, pageModel, funcs);
        }catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }


    /**
     * Selects the specified video card.
     * @param selectedVideoCard - The selected video card.
     */
    @OptIn(markerClass = UnstableApi.class) public void selectVideo(VideoCard selectedVideoCard){
        try {
            setPlayerEvent(selectedVideoCard, PLAY);

        }catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }
    @Override
    public void onStart() {
        super.onStart();
        if (videoOnPause!=null) {
            return;
        }
        try {
            if (isAdultContent) {
                return;
            }
            getData(muVideoId, muPlaylistId, muPageId);
            initLocalPlayer();
            if (!playlistVideos.isEmpty()) {
                for (VideoCard videoCard : playlistVideos) {
                    if (videoCard.getId().equals(videoPlaying.getId())) {
                        videoPlaying = videoCard;
                        break;
                    }
                }
            }
            maxBannerAdHolder.setVisibility(View.VISIBLE);
            setPlayerEvent(videoPlaying, PLAY);
        }catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }


    /**
     * Called when the activity is first created.
     */
    @Override
    public void onResume() {
        super.onResume();
        try {
            if (isFirstTime) {
                isFirstTime = false;
            } else {
                AppAnalytics.trackScreens(this);

                if (isPipMode) {
                    if (MobileUtils.shouldStartActivity) {
                        setAdapter = true;
                        videoOnPause = null;
                        onStart();
                    }
                } else {
                    setPlayerEvent(videoOnPause, RESUME, currentVideoPos);
                }
                isPipMode = false;
            }
        }catch (Exception e) {
            finishAffinity();
        }
    }

    /**
     * Called when the activity is paused.
     */
    @Override
    public void onPause() {
        super.onPause();
        videoOnPause = videoPlaying;
        if (!isPipMode) {
            setPlayerEvent(videoPlaying, PAUSE);
        }
    }

    /**
     * Called when the activity is stopped.
     */
    @Override
    public void onStop() {
        super.onStop();
        if (isPipMode) {
            MobileUtils.searchedVideos.clear();
            finish();
        }
    }


    /**
     * Called when the activity is destroyed.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        releasePlayer();
    }


    /**
     * Handles player events.
     */
    public class PlaybackStateListener implements Player.Listener {
        @Override
        public void onPlayWhenReadyChanged(boolean playWhenReady, int reason) {
            try {
                boolean playRemote  = castPlayer != null && castPlayer.isCastSessionAvailable();
                if ((playRemote ? castPlayer : player).getCurrentPosition() > 0) {
                    if (playWhenReady) {
                        new AppAnalytics(GlobalVars.PLAY_VIDEO, videoPlaying, pageModel).start();
                    } else {
                        wasPaused = true;
                        new AppAnalytics(GlobalVars.PAUSE_VIDEO, videoPlaying, pageModel).start();
                    }
                }
            }catch (Exception e) {
                GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
            }
        }

        @Override
        public void onPositionDiscontinuity(Player.PositionInfo oldPosition, Player.PositionInfo newPosition, int reason) {
            Player.Listener.super.onPositionDiscontinuity(oldPosition, newPosition, reason);

        }

        @Override
        public void onPlaybackStateChanged(int state) {
            switch (state) {
                case ExoPlayer.STATE_READY:
                    playerMsg.setText(null);
                    if (player.isPlaying() && castPlayPauseHolder.getVisibility() == View.VISIBLE) {
                        toggleCastControls(false);
                    }

                    if(!alreadyStarted) {
                        alreadyStarted = true;
                        if (discoveryManager != null && !discoveryManager.getAllDevices().isEmpty()) {
                            castIcon.setVisible(true);
                        }
                        scheduleAds(null);
                        palSdk.sendPlaybackStart(); // let the google servers know that the stream has started playing
                    }
                    break;
                case ExoPlayer.STATE_ENDED:
                    PlayerUtils.sendVideoEnd(GlobalVars.reasonVideoEnd.VIDEO_END, player.getCurrentPosition(), player.getDuration(), videoPlaying, pageModel);
                    player.setMediaItem(PlayerUtils.buildMediaItem(  videoPlaying, false),  player.getCurrentPosition());
                    palSdk.sendPlaybackEnd();// let the google servers know that the stream has finished playing
                    PlayerUtils.loadAds(player, videoPlaying, imaAdsLoader, mediaSourceFactory, playerView, player.getCurrentPosition()); // Load and display ads
                    PlayerUtils.deleteContentFromPrefByKey(cwSPref, videoPlaying.getId()); // Delete content window (CW) data
                    setPlayerEvent(videoNext, NEXT);
                    break;
                case Player.STATE_BUFFERING:
                case Player.STATE_IDLE:
                    break;
            }
        }

        @Override
        public void onSurfaceSizeChanged(int width, int height) {
        }


        @Override
        public void onPlayerError(@NonNull PlaybackException e) {
            try {
                if (!hlsTried) {
                    player.setMediaItem(PlayerUtils.buildMediaItem( videoPlaying, true));
                } else {
                    playerMsg.setText(null);
                    GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
                    if (GlobalFuncs.isPlayerDirectChannel()) { // Exit if home screen is 0
                        ErrorDialogs.showVideStreamError(MobiPlayVideo.this, () -> System.exit(1), null);
                    } else {
                        ErrorDialogs.showVideStreamError(MobiPlayVideo.this, ()->{
                            player.play();
//                            player.setMediaItem(PlayerUtils.buildMediaItem( videoPlaying, false));
                        }, () -> setPlayerEvent(null, NEXT));
                    }
                    new AppAnalytics(GlobalVars.ERROR, videoPlaying, pageModel).start();
                    if (player.getCurrentPosition() > 0) {
                        sendVideoEnd(PLAYER_ERROR);
                    }
                }
            } catch (Exception error) {
                GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), error );
            }
        }
    }

    /**
     * Loads the video from the playlist.
     * @param videoId - The ID of the video to load.
     * @return - The loaded video card, or null if not found.
     */
    VideoCard getVideoFromPlaylist(String videoId) {
        for (VideoCard videoCard : playlistVideos){
            if (videoCard.getId().equals(videoId)) {
                return videoCard;
            }
        }
        return null;
    }

    /**
     * Gets the index of the video in the playlist.
     * @param videoId - The ID of the video to get the index of.
     * @return - The index of the video in the playlist, or -1 if not found.
     */
    int getVideoIndexFromPlaylist(String videoId) {
        int videoIndex = -1;
        for (VideoCard videoCard : playlistVideos){
            ++videoIndex;
            if (videoCard.getId().equals(videoId)) {
               break;
            }
        }
        return videoIndex;
    }

    /**
     * Handles swipe gestures.
     * @param direction - The direction of the swipe.
     */
    void swipeControls(int direction)  {
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {
            return;
        }

        switch (direction) {
            case SWIPE_UP :
                if (playlistVideos == null || playlistVideos.isEmpty()) {
                    return;
                }
                constraintSet.clone(slidingLayout);
                constraintSet.applyTo(slidingLayout);
                constraintSet.clear(R.id.onFullScreenRelatedVideos, ConstraintSet.TOP);
                constraintSet.connect(R.id.onFullScreenRelatedVideos, ConstraintSet.TOP, R.id.fullScreenGuidelineExpanded, ConstraintSet.BOTTOM);
                constraintSet.applyTo(slidingLayout);
                mobileControls.setVisibility(View.GONE);
                break;

            case SWIPE_DOWN:
                constraintSet.clone(slidingLayout);
                constraintSet.applyTo(slidingLayout);
                constraintSet.clear(R.id.onFullScreenRelatedVideos, ConstraintSet.BOTTOM);
                constraintSet.connect(R.id.onFullScreenRelatedVideos, ConstraintSet.TOP, R.id.fullScreenGuidelineCollapsed, ConstraintSet.BOTTOM);
                constraintSet.applyTo(slidingLayout);
                mobileControls.setVisibility(View.VISIBLE);
                break;
        }
    }


    /**
     * Handles player events.
     * @param videoCard - The video card to handle the event for.
     * @param eventID - The ID of the event to handle.
     * @param pos - The position of the player.
     */
    @OptIn(markerClass = UnstableApi.class) public void setPlayerEvent(VideoCard videoCard, int eventID, long...pos) {
        try {
            boolean playRemote  = false;
            switch (eventID) {
                case PLAY:
                    loadVideo(videoCard, pos != null && pos.length > 0 ? pos[0] : 0);
                    break;

                case PAUSE:
                    if (!playRemote) {
                        player.pause();
                    }
                    break;

                case RESUME:
                    player.play();

                case NEXT:
                    loadVideo(videoNext, 0);
                    break;

                case PREV:
                    int prevIndex = playlistVideos.indexOf(videoPlaying) - 1;
                    if ( prevIndex >= 0) {
                        loadVideo( playlistVideos.get(prevIndex), 0);
                    } else {
                        GlobalFuncs.toast(this, "This is the first video");
                    }
                    break;

                case F_REWIND:
                    if (!videoPlaying.isIs_live_streaming()) {
                        if ((player.getCurrentPosition() - FAST_FORWARD_REWIND_INTERVAL) >= 0) {
                            player.seekTo((player.getCurrentPosition() - FAST_FORWARD_REWIND_INTERVAL));
                        }
                    }
                    break;

                case F_FORWARD:
                    if (!videoPlaying.isIs_live_streaming()) {
                        if ((player.getCurrentPosition() + FAST_FORWARD_REWIND_INTERVAL) <= Integer.parseInt(videoPlaying.getVideoDuration()) * 1000) {
                            player.seekTo((player.getCurrentPosition() + FAST_FORWARD_REWIND_INTERVAL));
                        }
                    }
                    break;

                case STOP:
                    player.stop();

            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }

    }

    /**
     * Toggles the play/pause button.
     * @param status - The status of the play/pause button.
     */
    void togglePlayPauseBtn(int status) {
        if (castLaunchSession != null) {
            if (status == PLAY) {
                castMediaControl.play(new ResponseListener<Object>() {
                    @Override
                    public void onSuccess(Object object) {
                        castPause.setVisibility(View.VISIBLE);
                        castPlay.setVisibility(View.GONE);
                    }

                    @Override
                    public void onError(ServiceCommandError error) {
                        Log.e("ServiceCommandError", "", error);

                    }
                });
            } else  {
                castMediaControl.pause(new ResponseListener<Object>() {
                    @Override
                    public void onError(ServiceCommandError error) {
                        Log.e("ServiceCommandError", "", error);

                    }

                    @Override
                    public void onSuccess(Object object) {
                        castPause.setVisibility(View.GONE);
                        castPlay.setVisibility(View.VISIBLE);
                    }
                });

            }
        }
    }

    /**
     * Sends the video end event.
     * @param reasonVideoEnd - The reason for the video end.
     */
    void sendVideoEnd(GlobalVars.reasonVideoEnd  reasonVideoEnd) {
        try {
//            boolean playRemote  = castPlayer != null && castPlayer.isCastSessionAvailable();
            long pos = player.getCurrentPosition();
            PlayerUtils.sendVideoEnd(reasonVideoEnd, Long.parseLong(String.valueOf(pos)), player.getDuration(), videoPlaying, pageModel, this);
            palSdk.sendPlaybackEnd();// let the google servers know that the stream has finished playing
        }  catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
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

            if (randomIntervalInMillis >= videoDuration) {
                return;
            }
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



    /**
     * Prepares the view pager.
     * @param viewPager - The view pager to prepare.
     * @param tabs - The tabs to add to the view pager.
     */
    private void prepareViewPager(ViewPager2 viewPager, ArrayList<String> tabs) {
        // Initialize main adapter
        MainAdapter adapter = new MainAdapter(this);
        if (tabs.size() == 1) {
            tabLayout.setVisibility(View.GONE);
        } else  {
            tabLayout.setVisibility(View.VISIBLE);
        }

        for(String tab : tabs) {
            Bundle bundle=new Bundle();
            bundle.putParcelable("pageModel", pageModel);
            bundle.putParcelable("videoPlaying", videoPlaying);
            bundle.putParcelable(GlobalVars.currentPageModelTag,  pageModel); // parse the page model to the video player page
            bundle.putSerializable("playList", currentPlaylist);
            if (tab.equals("EPG")) {
                bundle.putBoolean("isEpg", true);
                bundle.putParcelableArrayList("videoCards", (ArrayList<? extends Parcelable>) epgVideoCards);
            }
            adapter.addFragment(RelatedVideos.newInstance(bundle),tab);

        }

        viewPager.setAdapter(adapter);
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) ->  tab.setText(tabs.get(position))
        ).attach();
    }

    /**
     * Main adapter for the view pager.
     */
    private static class MainAdapter extends FragmentStateAdapter {
        ArrayList<Fragment> fragmentArrayList= new ArrayList<>();
        ArrayList<String> stringArrayList=new ArrayList<>();
        public void addFragment(Fragment fragment, String s) {
            // Add fragment
            fragmentArrayList.add(fragment);
            // Add title
            stringArrayList.add(s);
        }

        public MainAdapter(FragmentActivity fa) {
            super(fa);
        }


        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return fragmentArrayList.get(position);
        }

        @Override
        public int getItemCount() {
            return fragmentArrayList.size();
        }
    }

    /**
     * Handles picture in picture mode.
     */
    @Override
    public void onPictureInPictureModeChanged(boolean isInPictureInPictureMode) {
        if (getLifecycle().getCurrentState() == Lifecycle.State.CREATED) {
            //when user click on Close button of PIP this will trigger.
            finishAndRemoveTask();
            return;
        }
        super.onPictureInPictureModeChanged(isInPictureInPictureMode);
    }

    /**
     * Handles picture in picture mode.
     */
    public void startPictureInPictureWithRatio() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            try {
                PackageManager packageManager = getApplicationContext().getPackageManager();
                boolean supportsPIP =
                        packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE);
                if( !supportsPIP ) {
                    finish();
                    return;
                }
            } catch (Exception e) {
                GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
            }


            isPipMode = true;
            PendingIntent broadcast = PendingIntent.getBroadcast(this,  true?0:1,
                    new Intent("PIP_PLAY_PAUSE_PLAYER"),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            Icon icon;
//            if (localPlayer.isPlaying()) {
                icon = Icon.createWithResource(this, androidx.leanback.R.drawable.lb_ic_pause);
//            } else {
//                icon = Icon.createWithResource(this, R.drawable.lb_ic_play);
//            }
            RemoteAction remoteAction = new RemoteAction(icon, "", "", broadcast);

            List<RemoteAction> actions = new ArrayList<>();
            actions.add(remoteAction);
            PictureInPictureParams params = new PictureInPictureParams.Builder()
//                    .setActions(actions)
                    .setAspectRatio(new Rational(16, 9)).build();
            this.enterPictureInPictureMode(params);
            playerView.hideController();
            castPlayPauseHolder.setVisibility(View.GONE);
            playerToolbarHolder.setVisibility(View.GONE);
            maxBannerAdHolder.setVisibility(View.GONE);
        }
    }

    /**
     * Initializes the local player.
     */
    public void initLocalPlayer() {
        if (player != null) {
            return;
        }

        AdErrorEvent.AdErrorListener adErrorListener = adErrorEvent -> {
            isAdPlaying = false;
//            scheduleAds("AD_ERROR");
            new AppAnalytics(GlobalVars.AD_ERROR, videoPlaying, pageModel).start();
        };
        imaAdsLoader = new ImaAdsLoader.Builder(this).setAdEventListener(adEventListener).setPlayAdBeforeStartPosition(true).setAdErrorListener(adErrorListener).build();
        DefaultLoadControl.Builder loadBuilder = new DefaultLoadControl.Builder();
        final int loadControlStartBufferMs = 1500;
        loadBuilder.setBufferDurationsMs(DefaultLoadControl.DEFAULT_MIN_BUFFER_MS, DefaultLoadControl.DEFAULT_MAX_BUFFER_MS, loadControlStartBufferMs, DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS);
        mediaSourceFactory = new DefaultMediaSourceFactory(dataSourceFactory)
                .setAdsLoaderProvider(unusedAdTagUri -> imaAdsLoader).setAdViewProvider(playerView);
        player = new ExoPlayer.Builder(this).setLoadControl(loadBuilder.build()).setMediaSourceFactory(mediaSourceFactory).build();
        sdkFactory = ImaSdkFactory.getInstance();
        imaAdsLoader = new ImaAdsLoader.Builder(this).setAdEventListener(adEventListener).setPlayAdBeforeStartPosition(true).setAdErrorListener(adErrorListener).build();
         playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT);
        playerView.setPlayer(player);
        imaAdsLoader.setPlayer(player);
        playerView.setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS);
        player.addListener(playbackStateListener);
    }

    /**
     * Releases the player.
     */
    public void releasePlayer() {
        try {
            sendVideoEnd(EXIT_PLAYER);
            if (player != null) {
                imaAdsLoader.setPlayer(null);
                playerView.setPlayer(null);
                player.release();
                player.removeListener(playbackStateListener);
                player = null;
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    /**
     * Gets the active video caption.
     * @param captionIndex - The index of the caption to get.
     * @return - The active video caption, or null if not found.
     */
    VideoCaption getActiveVideoCaption(int captionIndex) {
        try {
            if (videoPlaying.getCaptions() == null || videoPlaying.getCaptions().isEmpty()){
                return null;
            }
            if (captionIndex == -1) {
                for (VideoCaption vC:videoPlaying.getCaptions()) {
                    if (vC.getSrclang().equals("en")) {
                        return  vC;
                    }
                }
                captionIndex = 0;
            }
            return videoPlaying.getCaptions().get(captionIndex);
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return  null;
    }


    /**
     * Initializes the discovery manager.
     */
    public void initCastTools(){
        discoveryManager = DiscoveryManager.getInstance();
        if (discoveryManager == null) {
            DiscoveryManager.init(getApplicationContext());
            discoveryManager = DiscoveryManager.getInstance();
            discoveryManager.start();
        }
        discoveryManager.addListener(new DiscoveryManagerListener() {
            @Override
            public void onDeviceAdded(DiscoveryManager manager, ConnectableDevice device) {
                if (castIcon == null) {
                    return;
                }
                castIcon.setVisible(true);
            }

            @Override
            public void onDeviceUpdated(DiscoveryManager manager, ConnectableDevice device) {
                if (castIcon == null) {
                    return;
                }
                castIcon.setVisible(manager == null || !manager.getAllDevices().isEmpty());
            }

            @Override
            public void onDeviceRemoved(DiscoveryManager manager, ConnectableDevice device) {
                if (castIcon == null) {
                    return;
                };
                castIcon.setVisible(manager == null || !manager.getAllDevices().isEmpty());
            }

            @Override
            public void onDiscoveryFailed(DiscoveryManager manager, ServiceCommandError error) {
                if (castIcon == null) {
                    return;
                };
                castIcon.setVisible(false);

            }
        });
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
}


