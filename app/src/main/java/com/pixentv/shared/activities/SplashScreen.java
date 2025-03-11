package com.pixentv.shared.activities;


import static com.pixentv.shared.utils.GlobalVars.*;
import static com.pixentv.tv.dialogs.ErrorDialogs.genError;
import static com.pixentv.tv.dialogs.ErrorDialogs.invalidFeedError;
import static com.pixentv.tv.dialogs.ErrorDialogs.noInternetError;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import com.applovin.sdk.AppLovinSdk;
import com.pixentv.R;
import com.pixentv.mobile.activities.MobiHome;
import com.pixentv.mobile.utils.AppOpenManager;
import com.pixentv.mobile.utils.MobileUtils;
import com.pixentv.shared.models.Analytics;
import com.pixentv.shared.models.Category;
import com.pixentv.shared.models.PlayList;
import com.pixentv.shared.models.Settings;
import com.pixentv.shared.models.plugins.ApplovinModel;
import com.pixentv.shared.utils.AppAnalytics;
import com.pixentv.shared.utils.DataOrganizer;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;
import com.pixentv.shared.utils.HttpConnect;
import com.pixentv.shared.utils.Network;
import com.pixentv.tv.activities.TVHome;
import com.pixentv.tv.dialogs.AlertDialogs;
import com.pixentv.tv.dialogs.DialogMessage;
import com.pixentv.tv.utils.TVDynamicViews;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.installations.FirebaseInstallations;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.imagekit.android.ImageKit;
import com.imagekit.android.entity.TransformationPosition;
import com.imagekit.android.entity.UploadPolicy;
import com.usercentrics.sdk.Usercentrics;
import com.usercentrics.sdk.UsercentricsOptions;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.security.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class SplashScreen extends FragmentActivity  {

    private final String TAG = getClass().getSimpleName();

    private ProgressBar splashScreenLoader;
    ImageView splashImage;

    final Gson gson = new GsonBuilder().excludeFieldsWithModifiers(Modifier.STATIC).create();

    String splashURL;

    boolean splashScreenShown;
    private FirebaseAnalytics mFirebaseAnalytics;
    @SuppressLint("SimpleDateFormat")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!isTaskRoot()
                && getIntent().hasCategory(Intent.CATEGORY_LAUNCHER)
                && getIntent().getAction() != null
                && getIntent().getAction().equals(Intent.ACTION_MAIN)) {
            finish();
            return;
        }
        fbAnalytics = FirebaseAnalytics.getInstance(this);

        requestWindowFeature(Window.FEATURE_NO_TITLE);

        setContentView(R.layout.shared_activity_splash_screen);
        splashImage = findViewById(R.id.splashImage);
        splashScreenLoader = findViewById(R.id.splashScreenLoader);
        appData = getSharedPreferences(Preferences.AppData.name(), Context.MODE_PRIVATE);
        splashImage.setImageResource(R.drawable.splash);
        splashScreenLoader.setVisibility(View.GONE);
        cwSPref = getSharedPreferences(Preferences.CW.name(), Context.MODE_PRIVATE);
        myListSPref = getSharedPreferences(Preferences.Favs.name(), Context.MODE_PRIVATE);
        brightDataPref = getSharedPreferences(Preferences.BrightSDK.name(), Context.MODE_PRIVATE);
        mySearchesPref = getSharedPreferences(Preferences.Searches.name(), Context.MODE_PRIVATE);
        watchHistoryPref = getSharedPreferences(Preferences.WatchHistory.name(), Context.MODE_PRIVATE);
        previousSearchList = getSharedPreferences(Preferences.PreviousSearches.name(), Context.MODE_PRIVATE);

        GlobalVars.appLaunched = true;
        View mDecorView = getWindow().getDecorView();
        mDecorView.setSystemUiVisibility(View.GONE);
        googleServicesAvailable = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this);
        MobileUtils.makeFullScreen(this);         // Make sure to set the mediation provider value to "max" to ensure proper functionality
        AppLovinSdk sdk = AppLovinSdk.getInstance( this );
        sdk.setMediationProvider( "max" );
        sdk.getSettings().setLocationCollectionEnabled(true);
        Log.e("usercen_settings_id", getString(R.string.usercentrics_settings_id));
        UsercentricsOptions uC = new UsercentricsOptions(getString(R.string.usercentrics_settings_id));
        Usercentrics.initialize(this, uC);
        Runnable internet = ()->{
            FirebaseInstallations.getInstance().getId().addOnSuccessListener(s -> installationId = s);
            ImageKit.Companion.init(
                    getApplicationContext(),
                    "public_cziO9RPvvT/gz7kta3/hzVPaH64=",
                    "https://ik.imagekit.io/030om0emf/",
                    TransformationPosition.PATH,
                    new UploadPolicy.Builder()
                            .requireNetworkType(UploadPolicy.NetworkType.ANY)
                            .maxRetries(3)
                            .build()
            );
            applovinModel = new ApplovinModel();
            applovinModel.setBannerAdUnitId("8b78ceca48982def");
            applovinModel.setAppOpenAdUnitId("abff39be367706d3");
            applovinModel.setInterstitialAdUnitId("e2fe1d0e1d4dcb78");
            new start(this).execute();
        };
        Runnable noInternet = ()->{
            noInternetError(this, this::finish, ()-> GlobalFuncs.restartApp(this));
        };
        new Network().checkInternet( internet, noInternet );

    }


    @Override
    protected void onResume() {
        super.onResume();
        AppAnalytics.trackScreens(this);
    }

    /**
     * start
     */
    private static class start extends AsyncTask<Void, Void, Integer> {
        @SuppressLint("StaticFieldLeak")
        final
        SplashScreen splashScreenCtxt;
        public AppOpenManager appOpenManager;
        start(SplashScreen splashScreenCtxt) {
            this.splashScreenCtxt = splashScreenCtxt;
        }

        @SuppressLint("SimpleDateFormat")
        @Override
        protected Integer  doInBackground(Void... voids) {
            String settingsUrl = "https://raw.githubusercontent.com/ayodorigan/pixent-tv-assets/refs/heads/main/settings.json";
            try {
                String resData = HttpConnect.getReqStr(settingsUrl, splashScreenCtxt);
                if (resData != null ) {
                    Gson gson = new Gson();
                    Type listType = new TypeToken<Settings>() {}.getType();
                    settings = gson.fromJson(resData, listType);
                }
            } catch (Exception e) {
                GlobalFuncs.logError(false,  Objects.requireNonNull(new Object() {
                }.getClass().getEnclosingMethod()), e);
                return feed_error;
            }


            String homeData = "https://cdn.jsdelivr.net/gh/ayodorigan/pixent-tv-assets/home.json";
            if (settings.isTest()){
                homeData = "https://raw.githubusercontent.com/ayodorigan/pixent-tv-assets/refs/heads/main/home_test.json";
            }
            try {
                String resData = HttpConnect.getReqStr(homeData, splashScreenCtxt);
                if (resData != null ) {
                    Gson gson = new Gson();
                    Type listType = new TypeToken<List<PlayList>>() {}.getType();
                    homePlaylists = gson.fromJson(resData, listType);
                }
            } catch (Exception e) {
                GlobalFuncs.logError(false,  Objects.requireNonNull(new Object() {
                }.getClass().getEnclosingMethod()), e);
                return feed_error;
            }


            String categoriesData = "https://cdn.jsdelivr.net/gh/ayodorigan/pixent-tv-assets/pixen_categories.json";
            settings.setTest(false);
            if (settings.isTest()){
                categoriesData = "https://raw.githubusercontent.com/ayodorigan/pixent-tv-assets/refs/heads/main/pixen_categories_test.json";
            }
            Log.e("categoriesData", categoriesData);

            if (categories.isEmpty()) {
                try {
                    String resData = HttpConnect.getReqStr(categoriesData, splashScreenCtxt);
                    if (resData != null ) {
                        Gson gson = new Gson();
                        Type listType = new TypeToken<List<Category>>() {}.getType();
                        categories = gson.fromJson(resData, listType);
                    }
                } catch (Exception e) {
                    GlobalFuncs.logError(false,  Objects.requireNonNull(new Object() {
                    }.getClass().getEnclosingMethod()), e);
                    return feed_error;
                }
            }
            return feed_ok;
        }



        @Override
        protected void onPostExecute(Integer val) {
            super.onPostExecute(val);
            try {
                Intent mainIntent = new Intent(splashScreenCtxt, MobiHome.class);
                if (GlobalFuncs.isATVDevice(splashScreenCtxt)) {
                    mainIntent = new Intent(splashScreenCtxt, TVHome.class);
                }
                Bundle bundle = new Bundle();
//                bundle.putParcelable(deepLinkVideo, GlobalFuncs.getVideo(deepLinkVideoId));
                mainIntent.putExtras(bundle);
                mainIntent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                hasHomeScreen = true;
                splashScreenCtxt.startActivity(mainIntent);
                splashScreenCtxt.finish();
                splashScreenCtxt.finish();
            } catch (Exception e) {
                GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {
                }.getClass().getEnclosingMethod()), e);
                genError(splashScreenCtxt, null, splashScreenCtxt::finish);
            }

//            switch (val) {
//                case not_a_valid_feed:
//                    invalidFeedError(splashScreenCtxt, splashScreenCtxt::finish, ()-> GlobalFuncs.restartApp(splashScreenCtxt));
//                    break;
//                case  feed_error:
//                    feedGenError(splashScreenCtxt, splashScreenCtxt::finish, ()-> GlobalFuncs.restartApp(splashScreenCtxt));
//                    break;
//                case feed_ok:
//                    new FetchVideoData(splashScreenCtxt).execute();
//                    break;
//            }

        }


        /**
         * Get Channel Setting
         */
        void getChannelSetting() {
            try {
                // Set the URL for channel settings JSON file
                manifestModel.setChannel_settings_url("https://cdn.castify.ai/files/app/web/channel-settings/channel_settings.json");

                // Fetch the JSON object from the specified URL
                JsonObject channelSettings = HttpConnect.getReq(manifestModel.getChannel_settings_url(), splashScreenCtxt);

                // Check if the channelSettings JSON is not null and contains data
                if (channelSettings != null && channelSettings.size() > 0) {
                    // Get the plugins array from the channel settings JSON
                    JsonArray plugins = channelSettings.getAsJsonArray("plugins");

                    // Iterate through each plugin in the plugins array
                    for (JsonElement plugin : plugins) {
                        JsonObject pluginObj = plugin.getAsJsonObject();
                        String pluginName = pluginObj.get("name").getAsString(); // Get the name of the plugin

                        // Iterate through the available plugin templates
                        for (PLUGINTEMPLATES n : PLUGINTEMPLATES.values()) {
                            // Check if the plugin name matches the current template
                            if (n.name().equals(pluginName)) {
                                // Get the channels object from the plugin object
                                JsonObject channels = pluginObj.getAsJsonObject("channels");
                                // Get the specific channel settings using the channel hash
                                JsonObject channel = channels.getAsJsonObject(manifestModel.getChannel_hash());

                                // If the channel settings are found
                                if (channel != null) {
                                    // Enable the plugin by adding it to the global plugins map
                                    GlobalVars.plugins.put(pluginName, true);

                                    // Special handling for the Applovin plugin
                                    if (pluginName.equals(PLUGINTEMPLATES.applovin.name())) {
                                        applovinModel = splashScreenCtxt.gson.fromJson(GlobalFuncs.cleanString(String.valueOf(channel)), ApplovinModel.class);

                                        // Set the App Open Ad Unit ID if it exists
                                        if (channel.has("appOpenAdUnitId")) {
                                            applovinModel.setAppOpenAdUnitId(channel.get("appOpenAdUnitId").getAsString());
                                        }

                                        // Set the Interstitial Ad Unit ID if it exists
                                        if (channel.has("interstitialAdUnitId")) {
                                            applovinModel.setInterstitialAdUnitId(channel.get("interstitialAdUnitId").getAsString());
                                        }

                                        // Set the Banner Ad Unit ID if it exists
                                        if (channel.has("bannerAdUnitId")) {
                                            applovinModel.setBannerAdUnitId(channel.get("bannerAdUnitId").getAsString());
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // Init Applovin (if necessary, this part should go here)
            } catch (Exception e) {
                // Log any errors that occur during the process
                GlobalFuncs.logError(false, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
            }
        }
    }


    private static class FetchVideoData extends AsyncTask<Void, Void, String> {

        @SuppressLint("StaticFieldLeak")
        final

        SplashScreen splashScreen;
        FetchVideoData(SplashScreen splashScreen) {
            this.splashScreen = splashScreen;
        }


        @SuppressLint("CheckResult")
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            Analytics.navigation(Analytics.NavEvents.PAGE_SPLASHSCREEN);

            try {
                GlobalFuncs.resetGlobalVarContainers();
                appData.edit().putString("splash", manifestModel.getSplash_screen()).apply();
                if (!splashScreen.splashScreenShown && manifestModel != null && manifestModel.getSplash_screen() != null && !manifestModel.getSplash_screen().isEmpty()) {
                    splashScreen.splashScreenLoader.setVisibility(View.GONE);
//                    GlobalFuncs.setAppLogo(manifestModel.getSplash_screen(),splashScreen, splashScreen.splashImage);
//                    GlobalFuncs.loadThumbnailImage(manifestModel.getSplash_screen(), splashScreen, splashScreen.splashImage);
                    splashScreen.splashScreenShown = true;
                }
            }
            catch (Exception e) {
                GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
                genError(splashScreen, null, splashScreen::finish);
            }
        }


        @Override
        protected String doInBackground(Void... voids) {
            try {
                if (manifestModel == null) {
                    return "error";
                }

                feedMainData = HttpConnect.getReq(GlobalFuncs.getUserCountryContentFeed(), splashScreen);

                try {
                    if (feedMainData != null) {
                        String fd = String.valueOf(feedMainData);
//                        fd = fd.replaceAll("\\$\\{USER_COUNTRY}", geoData.getCountryName());
                        feedMainData = JsonParser.parseString(fd).getAsJsonObject();
                    }
                } catch (Exception e) {
                    GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
                }
                return "ok";

            } catch (Exception e) {
                GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
                return "error";
            }
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            if (s.equals("error")){
                invalidFeedError(splashScreen, ()->System.exit(1), ()-> GlobalFuncs.restartApp(splashScreen));
                return;
            }
            DataOrganizer.organizeData();
            GlobalFuncs.buildConstantMacros();
//            isLTR = TextUtilsCompat.getLayoutDirectionFromLocale(Locale.getDefault()) == ViewCompat.LAYOUT_DIRECTION_LTR ;
//            if (graphics != null && graphics.isRtl()) {
//                isLTR = false;
//            }

            // Get deep linking in android uri
            String deepLinkVideoId = null;
            Uri deepLinkingUri = splashScreen.getIntent().getData();
            if (deepLinkingUri != null) {
                List<String> uriParams = deepLinkingUri.getPathSegments();
                String srcQueryString  = deepLinkingUri.getQueryParameter("src");

                if (uriParams.size() > 0) {
                    deepLinkVideoId = uriParams.get(uriParams.size() -1 );
                }
                JsonObject deepLinkObject = new JsonObject();
                deepLinkObject.addProperty("is_deeplink", true);
                deepLinkObject.addProperty("content_id", deepLinkVideoId);
                deepLinkObject.addProperty("source", srcQueryString);
                String deviceInfo = constantMacros.get("DEVICE_INFO");
                if (GlobalFuncs.hasValue(deviceInfo)) {
                    JsonObject dInfo = splashScreen.gson.fromJson(deviceInfo, JsonObject.class);
                    dInfo.addProperty("source", deepLinkObject.toString());
                    constantMacros.put( "DEVICE_INFO",dInfo.toString());
                }
            }

            new AppAnalytics(null, null, null).start();
            if (allVideos.isEmpty())  {
                AlertDialogs.showOptionMessage(
                        splashScreen, DialogMessage.PAGE_DIALOG_NO_CHANNEL_CONTENT,
                        null,splashScreen::finish
                );
            } else {
                hasHomeScreen = graphics != null && GlobalFuncs.hasValue(graphics.getHomeScreen()) && Integer.parseInt(graphics.getHomeScreen()) > 0;
                if (hasHomeScreen) {
                    Intent mainIntent = new Intent(splashScreen, MobiHome.class);
                    if (GlobalFuncs.isATVDevice(splashScreen)) {
                        mainIntent = new Intent(splashScreen, TVHome.class);
                    }
                    Bundle bundle = new Bundle();
                    bundle.putParcelable(deepLinkVideo, GlobalFuncs.getVideo(deepLinkVideoId));
                    mainIntent.putExtras(bundle);
                    mainIntent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    hasHomeScreen = true;
                    splashScreen.startActivity(mainIntent);
                    splashScreen.finish();
                } else {
                    // Go direct to video PlayerUtils
                    try {
                        if (GlobalFuncs.isATVDevice(splashScreen)) {
//                            TVUtils.playVideo(splashScreen, null, typePlaylist, videos.entrySet().iterator().next().getValue().get(0), null,null,null);
                            TVDynamicViews.playVid(splashScreen, null, videos.entrySet().iterator().next().getValue().get(0), null, null, (String) null);
                        } else {
                            MobileUtils.playVideo(splashScreen, null, new ArrayList<>(), videos.entrySet().iterator().next().getValue().get(0), null);
                        }
                        splashScreen.finish();
                    } catch (Exception e) {
                        GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {
                        }.getClass().getEnclosingMethod()), e);
                        genError(splashScreen, null, splashScreen::finish);
                    }
                }
            }
        }
    }

    private void setDefaultFont(String staticTypefaceFieldName, String fontAssetName) {
        try {
            final Typeface customFontTypeface = Typeface.createFromAsset(getAssets(), fontAssetName);
            final Field defaultField = Typeface.class.getDeclaredField(staticTypefaceFieldName);
            defaultField.setAccessible(true);
            defaultField.set(null, customFontTypeface);
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }
}