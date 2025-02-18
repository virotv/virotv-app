package com.castify.mobile.utils;

import static com.castify.shared.utils.GlobalVars.adViewStack;
import static com.castify.shared.utils.GlobalVars.applovinModel;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;

import com.applovin.mediation.MaxAd;
import com.applovin.mediation.MaxAdFormat;
import com.applovin.mediation.MaxAdListener;
import com.applovin.mediation.MaxAdViewAdListener;
import com.applovin.mediation.MaxError;
import com.applovin.mediation.ads.MaxAdView;
import com.applovin.mediation.ads.MaxAppOpenAd;
import com.applovin.mediation.ads.MaxInterstitialAd;
import com.applovin.sdk.AppLovinSdk;
import com.applovin.sdk.AppLovinSdkUtils;
import com.castify.mobile.activities.MobiPlayVideo;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.GlobalVars;

import java.util.Arrays;

public class ApplovinSDK {

    private static final String TAG = "ApplovinSDK";

    /**
     * Initialize Applovin SDK
     * @param context - Context
     */
    public ApplovinSDK(Context context) {
        AppLovinSdk.initializeSdk(context);
    }


    /**
     * Renders Applovin Ads if the ad point matches
     * @param ac - Activity
     */
    public static void applovinAppOpen(Context ac) {
        if (true)return;

        if (applovinModel == null || applovinModel.getAppOpenAdUnitId() == null){
            return;
        }

        MaxAppOpenAd finalmaxAppOpenAd = new MaxAppOpenAd(GlobalVars.applovinModel.getAppOpenAdUnitId(), ac);
        MaxAdListener maxAdListener = new MaxAdListener() {

            @Override
            public void onAdLoaded(@NonNull MaxAd maxAd) {
                finalmaxAppOpenAd.showAd();
            }

            @Override
            public void onAdDisplayed(@NonNull MaxAd maxAd) {

            }

            @Override
            public void onAdHidden(@NonNull MaxAd maxAd) {
                Log.e("Applovinnn", "onAdHidden");

            }

            @Override
            public void onAdClicked(@NonNull MaxAd maxAd) {
                Log.e("Applovinnn", "onAdClicked");

            }

            @Override
            public void onAdLoadFailed(@NonNull String s, @NonNull MaxError maxError) {
                Log.e("Applovinnn", "onAdLoadFailed-- " + maxError.getMessage());

            }

            @Override
            public void onAdDisplayFailed(@NonNull MaxAd maxAd, MaxError maxError) {
                Log.e("onAdLoadFailed", maxError.getMessage());
                finalmaxAppOpenAd.loadAd();
            }

        };
        finalmaxAppOpenAd.setListener(maxAdListener);
        finalmaxAppOpenAd.loadAd();
    }


    /**
     * Renders Applovin Ads if the ad point matches
     * @param ac - Activity
     * @param adPoint - When an ad is supposed to be rendered
     */
    @OptIn(markerClass = UnstableApi.class) public static void applovinInterAd(Activity ac, GlobalVars.AdPoints adPoint, int pageId, VideoCard videoCard, ExoPlayer...videoPlayer) {
        if (true)return;
        if (applovinModel == null || (applovinModel.getAdPoints() !=null && !Arrays.asList(applovinModel.getAdPoints()).contains(adPoint.name()))){
            return;
        }
        if (pageId > 0 && adViewStack.contains(pageId)) {
            return;
        }

        MaxInterstitialAd maxInterstitialAd = new MaxInterstitialAd(applovinModel.getInterstitialAdUnitId(), ac);
        if (adPoint.equals(GlobalVars.AdPoints.on_app_open)) {
            maxInterstitialAd = new MaxInterstitialAd(applovinModel.getAppOpenAdUnitId(), ac);
        }
//        VideoCard videoCard = null;
//        if (videoCard.length > 0) {
//            videoCard = videoCards[0];
//        }
        MaxInterstitialAd finalMaxInterstitialAd = maxInterstitialAd;
        MaxAdListener maxAdListener = new MaxAdListener() {

            @Override
            public void onAdLoaded(MaxAd maxAd) {
                finalMaxInterstitialAd.showAd();
                new AppAnalytics(GlobalVars.AD_BREAK_OPPORTUNITY, videoCard, null).start();
                new AppAnalytics(GlobalVars.AD_BREAK_STARTED, videoCard, null).start();
                if ( videoPlayer.length > 0 ){
                    videoPlayer[0].pause();
                }
            }

            @Override
            public void onAdDisplayed(MaxAd maxAd) {
                if (!adViewStack.contains(pageId)) {
                    adViewStack.push(pageId);
                }
                if ( videoPlayer.length > 0 ){
                    videoPlayer[0].pause();
                }
                new AppAnalytics(GlobalVars.AD_IMPRESSION, videoCard, null).start();
            }

            @Override
            public void onAdHidden(MaxAd maxAd) {
                if(videoPlayer.length > 0){
                    videoPlayer[0].play();
                }
                new AppAnalytics(GlobalVars.AD_COMPLETE, videoCard, null).start();
                new AppAnalytics(GlobalVars.AD_BREAK_COMPLETED, videoCard, null).start();
            }

            @Override
            public void onAdClicked(MaxAd maxAd) {

            }

            @Override
            public void onAdLoadFailed(String s, MaxError maxError) {
                if(videoPlayer.length > 0){
                    videoPlayer[0].play();
                }
                new AppAnalytics(GlobalVars.AD_ERROR, videoCard, null).start();
            }

            @Override
            public void onAdDisplayFailed(MaxAd maxAd, MaxError maxError) {
                if(videoPlayer.length > 0){
                    videoPlayer[0].play();
                }
                new AppAnalytics(GlobalVars.AD_ERROR, videoCard, null).start();
            }

        };
        maxInterstitialAd.setListener(maxAdListener);

        if ( videoPlayer.length > 0  && videoPlayer[0].isPlaying()){
            return;
        }
        maxInterstitialAd.loadAd();
        Analytics.event(Analytics.Events.AD_REQUEST, videoCard);// Player is buffering
        new AppAnalytics(GlobalVars.AD_REQUEST, videoCard, null).start();
    }


    /**
     *  Renders Applovin Banner Ads if the ad point matches
     * @param ac ac
     */
    public static void applovinBannerAd(Context ac, LinearLayout maxBannerAdHolder, GlobalVars.AdPoints adPoints) {
        if (true)return;
        if (applovinModel == null ){return;}
        MaxAdView adView = new MaxAdView(applovinModel.getBannerAdUnitId(), ac);
        adView.setListener(new MaxAdViewAdListener() {
            @Override
            public void onAdExpanded(MaxAd maxAd) {}

            @Override
            public void onAdCollapsed(MaxAd maxAd) {}

            @Override
            public void onAdLoaded(MaxAd maxAd) {
                maxBannerAdHolder.setAlpha(0f);
                maxBannerAdHolder.setVisibility(View.VISIBLE);
                maxBannerAdHolder.animate().alpha(1f).setDuration(1000).setListener(null);
            }

            @Override
            public void onAdDisplayed(MaxAd maxAd) {

            }

            @Override
            public void onAdHidden(MaxAd maxAd) {
                maxBannerAdHolder.animate().alpha(1f).setDuration(1000).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        maxBannerAdHolder.setVisibility(View.GONE);
                    }
                });
            }

            @Override
            public void onAdClicked(MaxAd maxAd) {}

            @Override
            public void onAdLoadFailed(String s, MaxError maxError) {
                Log.e("onAdLoadFailed", maxError.getMessage());
            }

            @Override
            public void onAdDisplayFailed(MaxAd maxAd, MaxError maxError) {
                maxBannerAdHolder.animate().alpha(1f).setDuration(1000).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        maxBannerAdHolder.setVisibility(View.GONE);
                    }
                });
            }
        });

        // Stretch to the width of the screen for banners to be fully functional
        int width = ViewGroup.LayoutParams.MATCH_PARENT;

        // Get the adaptive banner height.
        int heightDp = MaxAdFormat.BANNER.getAdaptiveSize( (Activity) ac ).getHeight();
        int heightPx = AppLovinSdkUtils.dpToPx( ac, heightDp );

        adView.setLayoutParams( new FrameLayout.LayoutParams( width, heightPx ) );
        adView.setExtraParameter( "adaptive_banner", "true" );
//        adView.setLocalExtraParameter( "adaptive_banner_width", 400 );
//        adView.getAdFormat().getAdaptiveSize( 50, ac ).getHeight(); // Set your ad height to this value

        // Set background or background color for banners to be fully functional
        adView.setBackgroundColor( Color.TRANSPARENT );

        maxBannerAdHolder.addView( adView );

        // Load the ad
        adView.loadAd();
    }


    /**
     *  Renders Applovin Banner Ads if the ad point matches
     * @param ac ac
     */
    public static void applovinTVBannerAd(Context ac, LinearLayout maxBannerAdHolder, GlobalVars.AdPoints adPoints) {
        if (applovinModel == null ){return;}

        MaxAdView adView = new MaxAdView(applovinModel.getBannerAdUnitId(), ac);
        adView.setListener(new MaxAdViewAdListener() {
            @Override
            public void onAdExpanded(MaxAd maxAd) {}

            @Override
            public void onAdCollapsed(MaxAd maxAd) {}

            @OptIn(markerClass = UnstableApi.class) @Override
            public void onAdLoaded(MaxAd maxAd) {
//                if (!MobiPlayVideo.isAdPlaying) {
//                    maxBannerAdHolder.setAlpha(0f);
//                    maxBannerAdHolder.setVisibility(View.VISIBLE);
//                    maxBannerAdHolder.animate().alpha(1f).setDuration(1000).setListener(null);
//                }
            }

            @Override
            public void onAdDisplayed(MaxAd maxAd) {

            }

            @Override
            public void onAdHidden(MaxAd maxAd) {
                maxBannerAdHolder.animate().alpha(1f).setDuration(1000).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        maxBannerAdHolder.setVisibility(View.GONE);
                    }
                });
            }

            @Override
            public void onAdClicked(MaxAd maxAd) {}

            @Override
            public void onAdLoadFailed(String s, MaxError maxError) {
                Log.e("onAdLoadFailed", maxError.getMessage());
            }

            @Override
            public void onAdDisplayFailed(MaxAd maxAd, MaxError maxError) {
                maxBannerAdHolder.animate().alpha(1f).setDuration(1000).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        maxBannerAdHolder.setVisibility(View.GONE);
                    }
                });
            }
        });

        // Stretch to the width of the screen for banners to be fully functional
        int width = ViewGroup.LayoutParams.MATCH_PARENT;

        // Get the adaptive banner height.
        int heightDp = MaxAdFormat.BANNER.getAdaptiveSize( (Activity) ac ).getHeight();
        int heightPx = AppLovinSdkUtils.dpToPx( ac, heightDp );

        adView.setLayoutParams( new FrameLayout.LayoutParams( width, heightPx ) );
        adView.setExtraParameter( "adaptive_banner", "true" );
//        adView.setLocalExtraParameter( "adaptive_banner_width", 400 );
//        adView.getAdFormat().getAdaptiveSize( 50, ac ).getHeight(); // Set your ad height to this value

        // Set background or background color for banners to be fully functional
        adView.setBackgroundColor( Color.TRANSPARENT );

        maxBannerAdHolder.addView( adView );

        // Load the ad
        adView.loadAd();
    }

}
