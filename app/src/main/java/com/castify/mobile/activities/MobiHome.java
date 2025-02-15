package com.castify.mobile.activities;

import static com.castify.shared.utils.GlobalVars.graphics;
import static com.castify.shared.utils.GlobalVars.homePageId;
import static com.castify.shared.utils.GlobalVars.mDevice;
import static com.castify.shared.utils.GlobalVars.plugins;
import static com.castify.shared.utils.GlobalVars.tabletScreen;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;
import androidx.mediarouter.app.MediaRouteButton;

import com.castify.R;
import com.castify.mobile.fragments.MobiAboutUs;
import com.castify.mobile.fragments.MobiHub;
import com.castify.mobile.fragments.MobiInitialHome;
import com.castify.mobile.utils.ApplovinSDK;
import com.castify.mobile.utils.MobileUtils;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.connectsdk.discovery.DiscoveryManager;
import com.connectsdk.discovery.provider.CastDiscoveryProvider;
import com.connectsdk.service.CastService;
import com.connectsdk.service.capability.MediaControl;
import com.connectsdk.service.capability.MediaPlayer;
import com.connectsdk.service.sessions.LaunchSession;
import com.google.android.material.navigation.NavigationView;
import com.usercentrics.sdk.Usercentrics;
import com.usercentrics.sdk.UsercentricsServiceConsent;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import kotlin.Unit;



public class MobiHome extends AppCompatActivity  implements  LifecycleEventObserver {
    NavigationView navigationView;
    int activePageId = -1;
    boolean doubleBackToExitPressedOnce = false;
    ImageView menuIcon;
    ImageView footerImg, bgShadow;
    public LinearLayout menuFooter;
    public DrawerLayout drawer;
    public  ActionBarDrawerToggle toggle;
    public Toolbar homeToolBar;
    final List<String> notSupportedPages = Arrays.asList("live", "store");
    MobiInitialHome initialHomeFrag;
    SwitchCompat switchCompat;
    Menu mobiMenu;
    MenuItem castIcon;
    public ImageButton homeBack;
    public  ImageView appToolbarLogo;
    public static boolean PLAYER_IS_MAXIMIZED;

    public static boolean showDrawerIcon;

    MediaRouteButton mediaRouteButton;

    public DiscoveryManager discoveryManager;

    public MediaPlayer.LaunchListener listener;
    public  LaunchSession castLaunchSession;
    public MediaControl castMediaControl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            com.castify.databinding.ActivityNewHomeBinding binding = com.castify.databinding.ActivityNewHomeBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());
            ProcessLifecycleOwner.get().getLifecycle().addObserver(this);

//            ApplovinSDK.applovinAppOpen(this);
            new AppAnalytics( GlobalVars.APP_OPEN, null, null).start();
            drawer = binding.drawerLayout;
            navigationView = binding.navView;
            homeToolBar = binding.appBarNewHome.homeToolBar;
            toggle = new ActionBarDrawerToggle(
                    this, drawer, binding.appBarNewHome.homeToolBar,
                    R.string.navigation_drawer_open,
                    R.string.navigation_drawer_close);
            setSupportActionBar(binding.appBarNewHome.homeToolBar);
            DiscoveryManager.init(getApplicationContext());
            DiscoveryManager.getInstance().registerDeviceService(CastService.class, CastDiscoveryProvider.class);
            DiscoveryManager.getInstance().start();

            Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(false);

            drawer.addDrawerListener(toggle);
            toggle.syncState();
            buildMenu();
            homePageId = GlobalFuncs.getHomePageId();
            loadPage(homePageId);

            View headerLayout = navigationView.getHeaderView(0);
            menuIcon = headerLayout.findViewById(R.id.menuIcon);
            footerImg = findViewById(R.id.footerImg);
            menuFooter = findViewById(R.id.menuFooter);
            bgShadow = findViewById(R.id.bgShadow);

            appToolbarLogo = findViewById(R.id.appToolbarLogo);
            homeBack = findViewById(R.id.homeBack);
            homeBack.setVisibility(View.GONE);
            homeBack.setOnClickListener(view -> {
                backPressed();
            });

            GlobalFuncs.configStatusBar(this, Color.TRANSPARENT);
            try {
                if (GlobalVars.menuBar != null) {
                    GlobalFuncs.loadImage(GlobalVars.menuBar.getMenu_icon(), this, footerImg);
                }

                if (graphics != null) {
                    GlobalFuncs.setAppLogo(GlobalVars.graphics.getAppLogo(), this, appToolbarLogo);
                    GlobalFuncs.loadImage(GlobalVars.graphics.getAppLogo(), this, menuIcon);
                    GlobalFuncs.setAppLogo(GlobalVars.graphics.getAppLogo(), this, appToolbarLogo);

                }
            } catch (Exception e) {
                GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
            }

            navigationView.setNavigationItemSelectedListener(item -> {
                loadPage(item.getItemId());
                drawer.closeDrawer(GravityCompat.START);
                return false;
            });


            //play deeplink video
            playDeepLinkedVideo();

            //Hide menu item if they are not there
            if (GlobalVars.menus.isEmpty()) {
                binding.appBarNewHome.homeToolBar.setNavigationIcon(null);
                setDrawerLayoutEnable(false);
            }

                Usercentrics.isReady(
                        (status) -> {
                            Usercentrics.getInstance().getTCFData((tcf)->{
                                String tcfString = tcf.getTcString();
                                GlobalVars.TCF = tcfString;
                                GlobalVars.constantMacros.put("consent", tcfString);
                                return Unit.INSTANCE;
                            });

                            boolean shouldCollectConsent = status.getShouldCollectConsent();
                            if (shouldCollectConsent) {
                                GlobalFuncs.showConsent(this);
                            } else {
                                List<UsercentricsServiceConsent> consents = Usercentrics.getInstance().getConsents();
                                for (UsercentricsServiceConsent consent : consents) {
                                    String consentName = consent.getDataProcessor();
                                    for (GlobalVars.PLUGINTEMPLATES pt : GlobalVars.PLUGINTEMPLATES.values()) {
                                        if (consentName.toLowerCase().contains(pt.name())) {
                                            GlobalVars.plugins.put(pt.name(), consent.getStatus()); // this will enable to collect the consent
                                        }
                                    }
                                }
                            }
                            return Unit.INSTANCE;
                        },
                        (error) -> {
                            Log.e("Error on Init", "error", error);
                            return Unit.INSTANCE;
                        }
                );


            OnBackPressedCallback onBackPressedCallback = new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    backPressed();
                }
            };
            getOnBackPressedDispatcher().addCallback(this,onBackPressedCallback);
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }


    /**
     * Plays video from deep link if available
     */
    void  playDeepLinkedVideo() {
        Bundle bundle= getIntent().getExtras();
        if (bundle != null) {
            VideoCard deepLinkVideo = bundle.getParcelable(GlobalVars.deepLinkVideo);
            if (deepLinkVideo != null) {
                MobileUtils.playVideo(this, GlobalFuncs.getAVideoPlaylist(deepLinkVideo), null, deepLinkVideo, null);
            }
        }
    }

    /**
     * Handle configuration changes, such as screen orientation changes
     * @param newConfig The new device configuration
     */@Override
    public void onConfigurationChanged(@NonNull @NotNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        int orientation = newConfig.orientation;
        configOrientation(orientation);
    }

    /**
     * Initialize the contents of the Activity's standard options menu.
     * @param menu The options menu in which youplace your items.
     * @return You must return true for the menu to be displayed;
     *         if you return false it will not be shown.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to theaction bar if it is present.
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.mobile_menu, menu);
        this.mobiMenu = menu;
        MenuItem myList = menu.findItem(R.id.action_my_list);
//        userConsent.setVisible(true);
        // Show "My List" option if it is enabled in settings
        myList.setVisible(GlobalVars.myListEnabled);
        return true;
    }

    /**
     * This hook is called whenever an item in your options menu is selected.
     * @param item The menu item thatwas selected.
     * @return boolean Return false to allow normal menu processing to
     *         proceed, true to consume it here.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.app_bar_search) { // Handle search action
            Intent intent = new Intent(this, MobiSearch.class);
            startActivity(intent);
            return true;
        }

//        if (id == R.id.media_route_menu_item) { // Handle cast action
//            if (GlobalVars.mDevice != null && GlobalVars.mDevice.isConnected()) {
//                AlertDialogs.showOptionMessage(this, "Cast", "Casting to " + GlobalVars.mDevice.getFriendlyName(), "Cancel", "Disconnect", null, ()-> GlobalVars.mDevice.disconnect());
//            } else {
//                if (discoveryManager != null && discoveryManager.getAllDevices().isEmpty()) {
//                    discoveryManager.start();
//                }
//                MobileUtils.showCastDevices(this, MobiHome.this, discoveryManager);
//            }
//            return true;
//        }

        if (id == R.id.action_my_list) { // Handle "My List" action
            if(initialHomeFrag.dialogHolder.getVisibility() == View.VISIBLE) {
                initialHomeFrag.dialogHolder.setVisibility(View.GONE);
            }
            Intent intent = new Intent(this, MyList.class);
            startActivity(intent);
            return true;
        }

        if (id == R.id.user_consent) { // Handle user consent action
            GlobalFuncs.showConsent(this);
            return true;
        }

        if (drawer != null && item.getItemId() == android.R.id.home) { // Handle drawer toggle
            if (drawer.isDrawerOpen(GravityCompat.START)) {
                drawer.closeDrawer(GravityCompat.START);
            } else {
                drawer.openDrawer(GravityCompat.START);
            }
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Called when the activity will start interacting with the user.
     */
    @Override
    protected void onResume() {super.onResume();
    }

    /**
     * Perform any final cleanup before an activity is destroyed.
     */
    @Override
    protected void onDestroy() {super.onDestroy();
        if (mDevice != null) { // Disconnect from cast device if connected
            mDevice.disconnect();
            mDevice = null;
            discoveryManager.stop();
        }
    }

    /**
     * Handle back button press events
     */public void backPressed() {
        if (initialHomeFrag.dialogHolder.getVisibility() == View.VISIBLE) {
            initialHomeFrag.dialogHolder.setVisibility(View.GONE);
            return;
        }


        if (!toggle.isDrawerIndicatorEnabled()) { // Handle back press when drawer is not the top level fragment
            getSupportFragmentManager().popBackStack();
            homeBack.setVisibility(View.GONE);
            setDrawerLayoutEnable(true);
            toggle.setDrawerIndicatorEnabled(true);
            return;
        }

        if (getSupportFragmentManager().getBackStackEntryCount() > 1) { // Handle back press with fragments in back stack
            getSupportFragmentManager().popBackStack();
            return;
        }

        if (doubleBackToExitPressedOnce) { // Exit app on second back press
            new AppAnalytics(GlobalVars.EXIT_APP, null, null).start();
            finish();
            System.exit(0);
            return;
        }

        // Show toast message on first back press
        this.doubleBackToExitPressedOnce = true;
        GlobalFuncs.toast(this, "Press BACK again to exit");
        new Handler(Looper.getMainLooper()).postDelayed(() -> doubleBackToExitPressedOnce = false, 2000);
    }

    /**
     * Configure screen orientation based on device configuration
     * @param orientation The current screen orientation
     */
    void configOrientation(int orientation) {
        if (orientation == Configuration.ORIENTATION_LANDSCAPE && GlobalFuncs.getScreenWidth(this)  < tabletScreen ) {
            menuFooter.setVisibility(View.GONE);
        } else {
            menuFooter.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Build the navigation menu based on available pages
     */
    void buildMenu() {
        navigationView.setItemIconTintList(null);
        Menu menu = navigationView.getMenu();
        menu.clear();

        for (PageModel pageModel : GlobalVars.allPages) {
            try {
                if (menu.findItem(pageModel.getPage_type_id()) != null) { // Skip if menu item already exists
                    continue;
                }
                // Add menu item if it is supported
                if (!notSupportedPages.contains(pageModel.getPage_client_class().toLowerCase()) && !notSupportedPages.contains(pageModel.getMenu_title().toLowerCase())) {
                    menu.add(0, pageModel.getPage_type_id(), 0, pageModel.getMenu_title());
                    GlobalFuncs.setResource(pageModel.getPage_menu_icon(), this, menu.findItem(pageModel.getPage_type_id()), 100, 100);
                }
            } catch (Exception e) {
                GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
            }
        }
    }

    /**
     * Load the specified page into the content frame
     * @param pageId The ID of the page to load
     */void loadPage(int pageId) {
        boolean stop = false;
        Fragment fragment = null;
        PageModel pageModel = DataOrganizer.getPage(null, null, pageId, pageId);
        boolean displayHome = false;
        boolean displayAbout = false;boolean displaySearch = false;

        if (pageModel != null &&  (pageModel.getPage_client_class() != null && !pageModel.getPage_client_class().isEmpty())) {
            // Determine which type of page to display based on page class
            switch (pageModel.getPage_client_class() ) {
                case "home":
                case "Global":
                case "live":
                case "Gaming":
                    displayHome = true;
                    break;
                case "about":
                    displayAbout = true;
                    break;
                case "store":
                    break;
                case "search":
                    displaySearch = true;
                    break;
                case "hub":
                    fragment = new MobiHub();
                    break;
            }
        }

        // Load appropriate fragment or start activity based on page ID
        if (pageId == homePageId || pageId == 10 || pageId == 15 || pageId == 16 || displayHome) {
            initialHomeFrag = new MobiInitialHome();
            fragment = initialHomeFrag;
        } else if (pageId == 2 || displaySearch) {
            Intent intent = new Intent(this, MobiSearch.class);
            GlobalVars.searchPageId = pageId;
            Bundle bundle = new Bundle();
            bundle.putInt(GlobalVars.currentPageID, pageId);
            startActivity(intent);
            stop = true;
            return;
        } else if (pageId == 5 || displayAbout) {
            fragment = new MobiAboutUs();
        }

        activePageId = pageId;
        if (stop) {
            return;
        }

        if (fragment != null ) {
            new AppAnalytics(GlobalVars.PAGE_CLICK, null, pageModel).start();
            FragmentManager fm =getSupportFragmentManager();
            FragmentTransaction ft = fm.beginTransaction();
            Bundle bundle = new Bundle();
            bundle.putInt(GlobalVars.currentPageID, pageId);
            fragment.setArguments(bundle);
            ft.addToBackStack(null);
            ft.replace(R.id.mobile_content_frame, fragment).commit(); // Replace content frame with selected fragment
        }
    }

    /**
     * Enable or disable the drawer layout
     * @param show True to enable, false to disable
     */
    public void setDrawerLayoutEnable(boolean show) {
        try {
            if (show) {
                // Drawer will be open through swipe by user
                drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
            } else {
                // User will not be able to open Drawer but it can be open from application programmatically
                drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    /**
     * Called when the lifecycle state changes
     * @param lifecycleOwner The LifecycleOwner that triggered the event
     * @param event The event that occurred
     */
    @Override
    public void onStateChanged(@NonNull LifecycleOwner lifecycleOwner, @NonNull Lifecycle.Event event) {
        switch (event) {
            case ON_START:
//            case ON_RESUME:
                Log.e("onStateddChanged", "true");
                ApplovinSDK.applovinAppOpen(this);
                break;
            case ON_STOP:
                break;
        }
    }
}