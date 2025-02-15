package com.castify.tv.utils;

import static com.castify.shared.utils.GlobalVars.allVideos;
import static com.castify.shared.utils.GlobalVars.cwSPref;
import static com.castify.shared.utils.GlobalVars.myListSPref;
import static com.castify.shared.utils.GlobalVars.mySearchesPref;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentUris;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.tvprovider.media.tv.Channel;
import androidx.tvprovider.media.tv.PreviewProgram;
import androidx.tvprovider.media.tv.TvContractCompat;

import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.tv.activities.TVHome;
import com.castify.tv.pages.DetailsPage;
import com.usercentrics.sdk.UsercentricsServiceConsent;
import com.usercentrics.sdk.ui.tv.BannerSettings;
import com.usercentrics.sdk.ui.tv.UsercentricsBanner;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

import kotlin.Unit;

public class TVUtils {
    public static Runnable addToListFunc;
    public static boolean menuWasFocused = true;

    public static void  playDeepLinkedVideo(Context context) {
        try {
            Bundle bundle = ((Activity)context).getIntent().getExtras();
            if (bundle != null) {
                VideoCard deepLinkVideo = bundle.getParcelable(GlobalVars.deepLinkVideo);
                if (deepLinkVideo != null) {
                    int homePageId = GlobalFuncs.getHomePageId();
                    PageModel pageModel = GlobalFuncs.getPageByTypeID(homePageId);
//                    TVUtils.playVideo(context, pageModel, GlobalVars.playList, deepLinkVideo, null, null, null);
                }
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }

    }


    @SuppressLint("RestrictedApi")
    public static void homeScreenChannels(Context context) {
        try {
            if (!GlobalFuncs.isATVDevice(context)) {
                return;
            }

            if (GlobalVars.typePlaylist.isEmpty()) {
                return;
            }
            Random rand = new Random();
            int randomPlaylistIndex= rand.nextInt((GlobalVars.typePlaylist.size() -  1) + 1); // get random Video
            PlayList playList = GlobalVars.typePlaylist.get(randomPlaylistIndex);
            if (playList == null) {
                return;
            }
            Channel.Builder builder = new Channel.Builder();
            // Every channel you create must have the type TYPE_PREVIEW
            builder.setType(TvContractCompat.Channels.TYPE_PREVIEW)
                    .setDisplayName(playList.getName())
                    .setAppLinkIntentUri(Uri.parse("https://www.fashiontv.com/"))
                    .setAppLinkIconUri(Uri.parse(GlobalVars.graphics.getAppLogo()))
                    .setAppLinkPosterArtUri(Uri.parse(GlobalVars.graphics.getAppLogo()));
            Uri channelUri = context.getContentResolver().insert(TvContractCompat.Channels.CONTENT_URI, builder.build().toContentValues());
            long channelId = ContentUris.parseId(channelUri);
            context.getContentResolver().delete(TvContractCompat.buildChannelUri(channelId), null, null);

            context.getContentResolver().update(TvContractCompat.buildChannelUri(channelId),
                    builder.build().toContentValues(), null, null);

            TvContractCompat.requestChannelBrowsable(context, channelId);



            List<VideoCard> videoCards = GlobalVars.videos.get(playList);
            if (videoCards != null ) {
                for (VideoCard videoCard : videoCards) {
                    PreviewProgram.Builder pbuilder = new PreviewProgram.Builder();
                    pbuilder.setChannelId(channelId)
                            .setType(playList.getKeyword().equals(GlobalVars.movieCard) ? TvContractCompat.PreviewPrograms.TYPE_MOVIE : TvContractCompat.PreviewPrograms.TYPE_CHANNEL)
                            .setTitle(videoCard.getTitle())
                            .setDescription(videoCard.getDescription())
                            .setPosterArtUri(Uri.parse(videoCard.getThumbnail()))
                            .setIntentUri(Uri.parse(videoCard.getStreamURL()))
                            .setContentId(videoCard.getId())
                            .setInternalProviderId(videoCard.getId())
                            .setIntentUri(Uri.parse("tvrecommendations" + "://" + "com.castify/player/" + videoCard.getId()));
                    Uri programUri = context.getContentResolver().insert(TvContractCompat.PreviewPrograms.CONTENT_URI,
                            pbuilder.build().toContentValues());
//                    long programId = ContentUris.parseId(programUri);

                }
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    public static void hideDetailsDialog() {
        if (TVHome.videoDetailsDialog != null) {
            TVHome.videoDetailsDialog.setVisibility(View.GONE);
        }
    }


    public  static  void goToDetailsPage(FragmentManager fm, VideoCard videoCard, String playlistId, boolean...isDirectPlay) {
        DetailsPage fragment = DetailsPage.newInstance(videoCard, playlistId, isDirectPlay.length > 0 && isDirectPlay[0]);
        fm.beginTransaction()
                .replace(com.castify.R.id.main_layout, fragment)
                .addToBackStack(null)
                .commit();
    }

    public static  void setOnFocusBtn(Context context, Button btn) {
        btn.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    btn.setBackground(ContextCompat.getDrawable(context, R.drawable.rounded_button));
                    btn.setTextColor(Color.BLACK);
                } else {
                    btn.setBackgroundColor(Color.TRANSPARENT);
                    btn.setTextColor(Color.WHITE);
                }
            }
        });
    }

    public static void showTVUserCentric(Context context) {
        BannerSettings bs = new BannerSettings();
        UsercentricsBanner usercentricsBanner = new UsercentricsBanner(context, bs);
        Analytics.navigation(Analytics.NavEvents.PAGE_USERCENTRICS);
        usercentricsBanner.showFirstLayer(userCentricsConsentUserResponse -> {
            try {
                if (userCentricsConsentUserResponse != null) {
                    // Access the list of consents
                    List<UsercentricsServiceConsent> consents = userCentricsConsentUserResponse.getConsents();

                    // Check for "Accept All" or "Reject All"
                    boolean isAcceptAll = true;
                    boolean isRejectAll = true;

                    for (UsercentricsServiceConsent consent : consents) {
                        if (!Boolean.TRUE.equals(consent.getStatus())) {
                            isAcceptAll = false; // Not all consents are true
                        }
                        if (Boolean.TRUE.equals(consent.getStatus())) {
                            isRejectAll = false; // At least one consent is true
                        }
                    }

                    if (isAcceptAll) {
                        Analytics.event(Analytics.Events.USERCENTRICS_ENABLED, null, "all");
                    } else if (isRejectAll) {
                        Analytics.event(Analytics.Events.USERCENTRICS_DISABLED, null, "all");
                    } else {
                        for (UsercentricsServiceConsent consent : consents) {
                            String serviceName = consent.getTemplateId(); // Adjust for your model
                            Boolean status = consent.getStatus();

                            if (Boolean.TRUE.equals(status)) {
                                Analytics.event(Analytics.Events.USERCENTRICS_ENABLED, null, serviceName);
                            } else {
                                Analytics.event(Analytics.Events.USERCENTRICS_DISABLED, null, serviceName);
                            }
                        }
                    }
                } else {
                    Log.e("Response", "No response received from Usercentrics.");
                }
            } catch (Exception e) {
                GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
            }
            return Unit.INSTANCE;
        });
    }

}
