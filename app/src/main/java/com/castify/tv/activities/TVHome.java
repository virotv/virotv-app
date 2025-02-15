
package com.castify.tv.activities;

import static com.castify.shared.models.Analytics.NavEvents.*;
import static com.castify.shared.utils.GlobalFuncs.showPageProgressLoader;
import static com.castify.tv.dialogs.AlertDialogs.confirmAppExit;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.Graphics;
import com.castify.tv.adapters.MenuListAdapter;
import com.castify.tv.pages.FavouritesPage;
import com.castify.tv.pages.SettingsPage;
import com.castify.tv.pages.TVCategoryPage;
import com.castify.tv.pages.TVHomePage;
import com.castify.tv.pages.TVLivePage;
import com.castify.tv.pages.TVSearchPage;
import com.castify.tv.rowvideos.InitialHomeVideos;
import com.castify.tv.utils.FocusAwareRecyclerView;
import com.castify.tv.utils.TVUtils;
import com.usercentrics.sdk.Usercentrics;
import com.usercentrics.sdk.UsercentricsServiceConsent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import kotlin.Unit;


public class TVHome extends FragmentActivity  implements MenuListAdapter.OnButtonClickListener, MenuListAdapter.OnFocusListener {
    // Views
    public PageModel homePageModel;
    public ImageView bgShadow;
    public RelativeLayout pageProgressBar;
    public static FragmentActivity screenSaverActivity;
    public ConstraintLayout menuBarPanel;
    public View selectedMenuItem;
    public FocusAwareRecyclerView menuItemsRV;
    MenuListAdapter menuListAdapter;
    public LinearLayout main_layout;
    public ConstraintLayout homeRootLayout;
    private boolean isRecyclerViewFocused = false;
    private TVHomePage tvHomePage;
    public ImageView appLogo;
    static Handler handler;
    static Runnable r;
    public static Runnable refreshHome;
    public static boolean shouldRefreshHome;
    List<String>  pages= new ArrayList<>();
    FragmentManager fragmentManager = getSupportFragmentManager();
    public static ConstraintLayout videoDetailsDialog;
    public TVHome newInstance(){
        return new TVHome();
    }

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.tv_activity_main);
            startIdleListener();
            new AppAnalytics( GlobalVars.APP_OPEN, null, null).start();
            Analytics.event(Analytics.Events.APP_OPEN, null);// Player is buffering
            initMainActivityViews();
            initUserCentrics();
            
//            Change to RTL if true
            GlobalFuncs.changeToTRL(this);
            GlobalVars.menuGraphics = Graphics.getMenuGraphics(GlobalVars.menuBar);
            buildMenuItems();
            TVUtils.homeScreenChannels(this);
            TVUtils.playDeepLinkedVideo(this);
            fragmentManager.addOnBackStackChangedListener(() -> {
                // Get the currently visible fragment
                List<Fragment> fragments = fragmentManager.getFragments();
                for (Fragment fragment : fragments) {
                    try {
                        if (fragment != null && fragment.isVisible()) {
                            Bundle bundle = fragment.getArguments();
                            if (bundle != null) {
                                String title = fragment.getArguments().getString("title");
                                int pos = pages.indexOf(title);
                                if (pos > -1 ) {
                                    menuListAdapter.setSelectedPosition(pos);
                                    menuItemsRV.getChildAt(pos).setEnabled(true);
                                }
                            }
                            break;
                        }
                    } catch (Exception e) {
                        GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e ); // Log any errors
                    }
                }
            });

            // Set up the OnBackPressedDispatcher to handle fragment back stack
            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    try {
                        if ( menuListAdapter.getSelectedPosition() == pages.indexOf("Home")) { // check if its home page
                            int backStackEntryCount = fragmentManager.getBackStackEntryCount();
                            if (backStackEntryCount > 0) { // If there are fragments in the back stack
                                fragmentManager.popBackStack(); // Pop the last fragment
                                return;
                            }
                            if (!needToGoToTop()){ // if on the first row
                                if (!menuItemsRV.hasFocus()){ // if menu is not focused
                                    menuBarPanel.setVisibility(View.VISIBLE); // show menu
                                    menuItemsRV.getChildAt(menuListAdapter.getSelectedPosition()).requestFocus(); // focus the selected item
                                    return;
                                }
                                confirmAppExit(TVHome.this); // show exit dialog
                            }
                        } else {
                            List<Fragment> fragments = fragmentManager.getFragments();
                            if (fragments.size() > 1) {
                                boolean shouldFocusMenu = false;
                                // check if any fragment is visible and is for the menu or in page
                                for (Fragment fragment : fragments) {
                                    try {
                                        if (fragment != null && fragment.isVisible()) {
                                            Bundle bundle = fragment.getArguments();
                                            if (bundle != null) {
                                                String title = fragment.getArguments().getString("title");
                                                if (pages.contains(title)) {    // if its in the menu
                                                    shouldFocusMenu = true; // focus the menu else dont but pop
                                                    break;
                                                }
                                            }
                                            break;
                                        }
                                    } catch (Exception e) {
                                        GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {
                                        }.getClass().getEnclosingMethod()), e); // Log any errors
                                    }
                                }

                                if (!shouldFocusMenu) { // If not in the menu
                                    fragmentManager.popBackStack(); // Pop the last fragment
                                } else {
                                    // Not on the Home Page
                                    int backStackEntryCount = fragmentManager.getBackStackEntryCount();

                                    // Case 4: Focus back to the menu if not already focused
                                    if (!menuItemsRV.hasFocus()) {
                                        menuItemsRV.getChildAt(menuListAdapter.getSelectedPosition()).requestFocus();
                                        return;
                                    }

                                    // Case 5: Pop all fragments except the root (Home)
                                    for (int i = 0; i < backStackEntryCount; i++) {
                                        fragmentManager.popBackStack();
                                    }

                                    // Ensure Home menu item is focused after popping fragments
                                    menuListAdapter.setSelectedPosition(pages.indexOf("Home"));
                                    menuItemsRV.getChildAt(menuListAdapter.getSelectedPosition()).requestFocus();
                                }
                            }

                        }
                    } catch (Exception e) {
                        GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
                    }
                }
            });
            loadPage("home", true);
        }catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }
    /**
     * Starts the timer for screensaver and listens for any interactions with the app from the user.
     * Restarts when user interacts the app
     */
    void startIdleListener() {
        Intent intent = new Intent(this, TVScreenSaver.class);
        handler = new Handler();
        r = () -> {
            if (GlobalVars.keepScreenOn) {
                return;
            }
            startActivity(intent);
        };
        startHandler();
    }

    /**
     * Initializes all the main activity view
     */
    void initMainActivityViews() {
        main_layout = findViewById(R.id.main_layout);
//        menuSearch = findViewById(R.id.menuSearch);
        homeRootLayout = findViewById(R.id.homeRootLayout);
        bgShadow = findViewById(R.id.bgShadow);

        if (!GlobalVars.showMenu) {
            return;
        }

        pageProgressBar = findViewById(R.id.pageProgressBar);
        menuBarPanel = findViewById(R.id.menuBarPanel);
        menuBarPanel.setBackground(null);
        menuItemsRV = findViewById(R.id.menuItemsRV);
        appLogo = findViewById(R.id.appLogo);
        main_layout.setNextFocusUpId(menuBarPanel.getId());
        menuBarPanel.setNextFocusDownId(main_layout.getId());
        menuBarPanel.setNextFocusRightId(menuBarPanel.getId());
        GlobalFuncs.loadImage(GlobalVars.graphics.getAppLogo(), this, appLogo);
    }


    /**
     * Builds and configures the menu items displayed in the navigation drawer.
     */
    private void buildMenuItems() {
        try {
            if (!GlobalVars.showMenu) {
                return; // Do not build menu items if the menu is not supposed to be shown
            }

            if (GlobalVars.allVideos.size() > 10) {
                pages.add( "Search");
            }

            pages.add("Home");

            for (PageModel pageModel : GlobalVars.allPages) { // Iterate through all available pages
                if (pageModel.getPage_title() == null || pageModel.getPage_title().isEmpty()) {
                    continue;
                }
                if (pageModel.getPage_client_class().equals("multiCategories")) {
                    pages.add( "Categories");
                }
            }

            for (VideoCard videoCard : GlobalVars.allVideos) {
                if (videoCard.isIs_live_streaming()) {
                    pages.add( "Live");
                    break;
                }
            }

            pages.add( "Favourites");
            pages.add( "Settings");

            // Set up the RecyclerView
            menuItemsRV.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            menuListAdapter = new MenuListAdapter(this,  pages, this, this);
            menuItemsRV.setAdapter(menuListAdapter);

        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e ); // Log any errors
        }
    }




    // Call Back method  to get the Message form other Activity
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode==23) {
            String quitMsg = data.getStringExtra(GlobalVars.QUIT_MSG);
            assert quitMsg != null;
                new AppAnalytics( GlobalVars.EXIT_APP, null, homePageModel).start();
                try {
                    Thread.sleep(2000);
                }catch (Exception ignored) {}
                finish();
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        AppAnalytics.trackScreens(this, homePageModel);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (refreshHome != null && shouldRefreshHome) {
            refreshHome.run();
            shouldRefreshHome = false;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Analytics.event(Analytics.Events.APP_EXIT, null);
    }

    @Override
    public void onUserInteraction() {
        // TODO Auto-generated method stub
        super.onUserInteraction();
        stopHandler();//stop first and then start
        startHandler();
    }

    public static void stopHandler() {
        if (handler == null) {
            return;
        }
        handler.removeCallbacks(r);
        if (screenSaverActivity != null) {
            screenSaverActivity.finish();
        }
    }

    public static void startHandler() {
       try {
           if (GlobalVars.graphics.getScreen_saver_time_on() > 0) {
               long sec = Long.parseLong(String.valueOf(GlobalVars.graphics.getScreen_saver_time_on()));
//               sec = 3;
               long milliSecs = TimeUnit.SECONDS.toMillis(sec);
               handler.postDelayed(r, milliSecs);
           }
       } catch (Exception e) {
           GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
       }
    }



    /**
     * Loads and displays the specified page within the main layout.
     */
    private void loadPage(String title, boolean...isFirstLoad) {
        try {
            FragmentManager fm = getSupportFragmentManager(); // Getthe fragment manager
            FragmentTransaction ft = fm.beginTransaction(); // Begin a fragment transaction
            Fragment page = null; // Initialize the page fragment
            switch (title.toLowerCase()) {
                case "home":
                    InitialHomeVideos.selectedRowPos = 0;
                    InitialHomeVideos.clickedItemPos = 0;
                    tvHomePage =  new TVHomePage(); // Create an instance of the initial home page
                    page = tvHomePage;
                    if (isFirstLoad.length == 0) {
                        Analytics.click(Analytics.ClickEvents.CLICK_PAGE, PAGE_HOME);
                    }
                    break;
                case "search":
                    Analytics.click(Analytics.ClickEvents.CLICK_PAGE, Analytics.NavEvents.PAGE_SEARCH);
                    page =  TVSearchPage.newInstance();
                    break;
                case "favourites":
                    Analytics.click(Analytics.ClickEvents.CLICK_PAGE, Analytics.NavEvents.PAGE_FAVOURITES);
                    page =  FavouritesPage.newInstance();
                    break;
                case "settings":
                    Analytics.click(Analytics.ClickEvents.CLICK_PAGE, Analytics.NavEvents.PAGE_SETTINGS);
                    page = new SettingsPage();
                    break;
                case "categories":
                    Analytics.click(Analytics.ClickEvents.CLICK_PAGE, Analytics.NavEvents.PAGE_CATEGORIES);
                    page = new TVCategoryPage(); //
                    break;
                case "live":
                    Analytics.click(Analytics.ClickEvents.CLICK_PAGE, Analytics.NavEvents.PAGE_LIVE);
                    page = new TVLivePage();
                    break;
                case "shows":
                    Analytics.click(Analytics.ClickEvents.CLICK_PAGE, PAGE_SHOWS);
                    break;
                case "movies":
                    Analytics.click(Analytics.ClickEvents.CLICK_PAGE, PAGE_MOVIES);
                    break;
                default:
                    break;
            }

            if (page != null) {
                showPageProgressLoader(this, true); // Show a progress loader
                Bundle bundle  = new Bundle();
                bundle.putString("title", title);
                page.setArguments(bundle);
                ft.replace(main_layout.getId(), page); // Replace the current fragment with the new page
                if (!title.equalsIgnoreCase("home")) { // Check for home page
                    ft.addToBackStack(title); // Add transaction to back stack with page title
                }

                ft.commit(); // Commit the transaction
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e ); // Log any errors
        }
    }


    @Override
    public void menuSelected(View button, String title) {
        selectedMenuItem = button;
        loadPage(title, false);
    }

    void initUserCentrics() {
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
                        TVUtils.showTVUserCentric(this);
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
                    Log.e("ErrorOnInit", "error", error);
                    return Unit.INSTANCE;
                }
        );
    }

    public boolean needToGoToTop(){
        try {
            menuBarPanel.setVisibility(View.VISIBLE);
            if (tvHomePage.getSelectedRowPos() > 0) {
                InitialHomeVideos.selectedRowPos = 0;
                InitialHomeVideos.clickedItemPos = 0;
                InitialHomeVideos.selectedItemPos = 0;
                tvHomePage.setSelectedRowPos(0);
                return true;
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return  false;
    }

    @Override
    public void onMenuFocused(boolean hasFocus) {
        if (hasFocus) {
            if (!isRecyclerViewFocused) {
                isRecyclerViewFocused = true;
                int pos = menuListAdapter.getSelectedPosition();
                if (pos > -1 && pos < menuItemsRV.getChildCount()){
                    menuItemsRV.getChildAt(pos).requestFocus();
                }
            }
        } else {
           handler.postDelayed(()->{
               // Check if no items are focused
               boolean anyItemHasFocus = false;
               for (int i = 0; i < menuItemsRV.getChildCount(); i++) {
                   View child = menuItemsRV.getChildAt(i);
                   if (child != null && child.hasFocus()) {
                       anyItemHasFocus = true;
                       break;
                   }
               }
               if (!anyItemHasFocus) {
                   isRecyclerViewFocused = false;
               }
           }, 100);
        }
    }

    private int getMenuItemFocusPos() {
        int pos = -1;
        for (int i = 0; i < menuItemsRV.getChildCount(); i++) {
            View child = menuItemsRV.getChildAt(i);
            if (child != null && child.hasFocus()) {
                pos = i;
                break;
            }
        }
        return pos;
    }

    private int getMenuItemSelected() {
        int pos = menuListAdapter.getSelectedPosition();
        return pos;
    }
}

