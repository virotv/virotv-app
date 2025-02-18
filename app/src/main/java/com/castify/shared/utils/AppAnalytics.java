package com.castify.shared.utils;

import static com.castify.shared.utils.GlobalFuncs.logError;
import static com.castify.shared.utils.GlobalVars.APP_LAUNCHED;
import static com.castify.shared.utils.GlobalVars.CONTENT_SEARCH;
import static com.castify.shared.utils.GlobalVars.PAGE_CLICK;
import static com.castify.shared.utils.GlobalVars.START_VIDE0;
import static com.castify.shared.utils.GlobalVars.VIDEO_END;
import static com.castify.shared.utils.GlobalVars.beaconEvents;
import static com.castify.shared.utils.GlobalVars.fbAnalytics;
import static com.castify.shared.utils.GlobalVars.plugins;
import static com.castify.shared.utils.GlobalVars.sessionId;
import static com.castify.shared.utils.GlobalVars.urlSessionUrl;
import static com.castify.shared.utils.GlobalVars.urlVideo;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;

import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;

import org.json.JSONObject;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class AppAnalytics extends Thread {

    public static String TAG = "Beacon";

    @SuppressLint("StaticFieldLeak")
    private final String eventID;
    private String eventValue;
    private final VideoCard videoCard;
    private final PageModel pageModel;

    private static boolean sendGAnalytics;
     public AppAnalytics(String eventID, VideoCard videoCard, PageModel pageModel, String...eventValue) {
         this.eventID = eventID;
         this.videoCard = videoCard;
         this.pageModel = pageModel;
         if (eventValue.length > 0) {
             this.eventValue = eventValue[0];
         }
         sendGAnalytics = Boolean.TRUE.equals(plugins.get(GlobalVars.PLUGINTEMPLATES.analytics.name()));
     }

    @Override
    public void run() {
        try {
            // generate timestamp at once for all macros
//            trackVideoEvents(videoCard, pageModel);
//            sendUrlSessionEvent();
//            sendUrlEvent();
//            sendUrlVideoEvent();
        }  catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    private void sendUrlSessionEvent() {
        try {
            if(APP_LAUNCHED) {
                return;
            }
            Map<String, String> reqBody = new HashMap<>(GlobalFuncs.buildMacros(videoCard, pageModel, eventID));

            APP_LAUNCHED = true;
            String sessionUrl = GlobalFuncs.setMacros(GlobalVars.beaconModel.getUrl_session(), videoCard, pageModel, eventID);

            if (sessionUrl != null) {
                reqBody.put( "DATA_SOURCE_HASH", "yevtzf");
                HttpConnect.postReq(urlSessionUrl, "urlSession", new JSONObject(reqBody));
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    private void sendUrlEvent() {
        String beaconURL = GlobalFuncs.setMacros(GlobalVars.beaconModel.getUrl(), videoCard, pageModel, eventID);

        if (beaconURL != null && !beaconURL.isEmpty()) {
            //Format Beacon URL
            HttpConnect.postReq(beaconURL, "urlNormalBeacon", null);
//            Log.e("BeaconEventID", eventID + " - " + beaconEvents.get(eventID));

        }
    }



    /**
     * Sends a video event beacon based on the specified eventID.
     * This function constructs the request body using various inputs, adds necessary parameters,
     * and sends the beacon to a designated video beacon URL.
     * Events handled:
     * - VIDEO_END: Triggers a video start event in addition to sending the video end event.
     * - PAGE_CLICK: Includes the page title in the event if available.
     * - CONTENT_SEARCH: Tracks and includes the search event value.
     * Any errors encountered during execution are logged.
     */
    private void sendUrlVideoEvent() {
        try {
            // If the eventID is null or the app has not been launched, do not proceed.
            if(eventID == null || !APP_LAUNCHED) {
                return;
            }

            // Build the request body map with macros from videoCard, pageModel, and eventID.
            Map<String, String> reqBody = new HashMap<>(GlobalFuncs.buildMacros(videoCard, pageModel, eventID));

            // Add a static data source hash to the request body.
            reqBody.put("DATA_SOURCE_HASH", "7tkrb5");

            // If the event is VIDEO_END, also send a video start event.
            if (eventID.equals(VIDEO_END)) {
                sendVideoStart();
            }

            // If the event is PAGE_CLICK and pageModel is not null, add the page title to the request body.
            if (eventID.equals(PAGE_CLICK) && pageModel != null) {
                reqBody.put("EVENT_VALUE", pageModel.getMenu_title());
            }

            // If the event is CONTENT_SEARCH, add the event value to the request body and track the search event.
            if (eventID.equals(CONTENT_SEARCH)) {
                reqBody.put("EVENT_VALUE", eventValue);
                trackSearch(eventValue);
            }

            // Send the beacon with the constructed request body to the video beacon URL.
            HttpConnect.postReq(urlVideo, "videoBeaconUrl", new JSONObject(reqBody));

        } catch (Exception e) {
            // Log any errors encountered during the process.
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Sends a beacon to indicate the start of a video.
     * The request body is built using macros and includes a static data source hash.
     */
    void sendVideoStart() {
        Map<String, String> videoStartReqBody = new HashMap<>(GlobalFuncs.buildMacros(videoCard, pageModel, START_VIDE0));
        videoStartReqBody.put("DATA_SOURCE_HASH", "7tkrb5");
        HttpConnect.postReq(urlVideo, "videoBeaconUrl", new JSONObject(videoStartReqBody));
    }

    /**
     * Tracks screen views using Firebase Analytics.
     * Logs the screen name and class, and optionally includes additional information from PageModel.
     * This function only runs if Google Analytics tracking is enabled.
     *
     * @param context The context of the current screen.
     * @param pageModels Optional PageModel objects to provide additional data for tracking.
     */
    public static void trackScreens(Context context, PageModel... pageModels) {
//        try {
//            if (!sendGAnalytics) {return;}
//            Bundle bundle = defaultBundle(null, null, null);
//            bundle.putString(FirebaseAnalytics.Param.SCREEN_NAME, context.getClass().getName());
//            bundle.putString(FirebaseAnalytics.Param.SCREEN_CLASS, context.getClass().getSimpleName());
//            if (pageModels.length > 0) {
//                PageModel pageModel = pageModels[0];
//                bundle = defaultBundle(null, null, pageModel);
//                if (pageModel != null) {
//                    bundle.putString(FirebaseAnalytics.Param.SCREEN_NAME, pageModel.getMenu_title());
//                    bundle.putString(FirebaseAnalytics.Param.SCREEN_CLASS, context.getClass().getSimpleName());
//                }
//            }
//            if (fbAnalytics != null) {
//                fbAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle);
//            }
//        } catch (Exception e) {
//            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
//        }
    }

    /**
     * Tracks video events such as video start, video end, etc.
     * Sends the event along with the videoCard and pageModel information in a bundle.
     * Additionally, triggers ad event tracking if applicable.
     *
     * @param videoCard The video card associated with the event.
     * @param pageModel The page model where the video event is triggered.
     */
    private void trackVideoEvents(VideoCard videoCard, PageModel pageModel) {
        Bundle bundle = defaultBundle(eventID, videoCard, pageModel);
        if (eventID != null && eventID.equals(START_VIDE0)) {
            sendEvent(START_VIDE0, bundle);
        }
        sendEvent(eventID, bundle);
        trackAdEvents(eventID, videoCard, pageModel);
    }

    /**
     * Tracks ad-related events if the eventID corresponds to an ad event.
     * Sends the event with associated videoCard and pageModel information in a bundle.
     *
     * @param eventID The ID of the event being tracked.
     * @param videoCard The video card associated with the event.
     * @param pageModel The page model where the ad event is triggered.
     */
    public void trackAdEvents(String eventID, VideoCard videoCard, PageModel pageModel) {
        if (!GlobalVars.adEvents.contains(eventID)) {return;}
        Bundle bundle = defaultBundle(eventID, videoCard, pageModel);
        sendEvent(eventID, bundle);
    }

    /**
     * Tracks search events by logging the search keyword.
     * If the keyword is valid, the event is sent with the keyword included in the bundle.
     *
     * @param keyword The search keyword to be tracked.
     */
    public static void trackSearch(String keyword) {
        if (!GlobalFuncs.hasValue(keyword)) {return;}
        Bundle bundle = defaultBundle(CONTENT_SEARCH, null, null);
        bundle.putString("search_keyword", keyword);
        sendEvent(CONTENT_SEARCH, bundle);
    }

    /**
     * Creates a default bundle containing event, video, and page information.
     * This bundle is used for logging and tracking various events within the application.
     *
     * The bundle includes:
     * - User session ID
     * - Event ID and event name (if provided)
     * - Video details such as title, position, ID, event time, playlist ID, and category ID
     * - Page model ID (if provided)
     *
     * @param eventID The ID of the event being tracked.
     * @param videoCard The video card associated with the event, containing video details.
     * @param pageModel The page model where the event is triggered.
     * @return A populated Bundle object with all relevant event, video, and page data.
     */
    private static Bundle defaultBundle(String eventID, VideoCard videoCard, PageModel pageModel) {
        Bundle bundle = new Bundle();
        bundle.putString("user_session_id", sessionId);

        // If eventID is provided, include event details in the bundle
        if (GlobalFuncs.hasValue(eventID)) {
            bundle.putString("event_id", eventID);
            bundle.putString("event_name", beaconEvents.get(eventID));
        }

        // If videoCard is provided, include video details in the bundle
        if (videoCard != null) {
            videoCard.setEventTime(String.valueOf(Calendar.getInstance().getTime()));
            bundle.putString("video_title", videoCard.getTitle());
            bundle.putString("video_pos", String.valueOf(videoCard.getCurrentPlayPosition()));
            bundle.putString("video_id", videoCard.getId());
            bundle.putString("video_event_time", videoCard.getEventTime());

            PlayList videoPlaylist = DataOrganizer.getVideoPlaylist(videoCard);
            PlayList videoCategory = DataOrganizer.getPlaylistCategory(videoPlaylist);
            if (videoPlaylist != null) {
                bundle.putString("playlist_id", videoPlaylist.getEntity_id());
            }

            if (videoCategory != null) {
                bundle.putString("category_id", videoCategory.getEntity_id());
            }
        }

        // If pageModel is provided, include page details in the bundle
        if (pageModel != null) {
            bundle.putString("page_id", String.valueOf(pageModel.getPage_type_id()));
        }
        return bundle;
    }

    /**
     * Sends an event to Firebase Analytics using the provided eventID and bundle.
     * The event is only sent if Google Analytics tracking is enabled.
     *
     * @param eventID The ID of the event being tracked.
     * @param bundle The bundle containing event, video, and page data to be logged.
     */
    private static void sendEvent(String eventID, Bundle bundle) {
        if (!sendGAnalytics) {return;}
        String bcEvent = beaconEvents.get(eventID);
        if (bcEvent != null && fbAnalytics != null) {
            fbAnalytics.logEvent(bcEvent, bundle);
        }
    }
}
