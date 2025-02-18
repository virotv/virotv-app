package com.castify.shared.models;

import static com.castify.shared.utils.GlobalVars.APP_VERSION;
import static com.castify.shared.utils.GlobalVars.deviceData;
import static com.castify.shared.utils.GlobalVars.fbAnalytics;
import static com.castify.shared.utils.GlobalVars.geoData;

import static org.apache.commons.lang3.ClassUtils.getPackageName;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;

import com.castify.R;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.HttpConnect;
import com.castify.tv.dialogs.DialogMessage;

import org.joda.time.DateTime;
import org.json.JSONObject;

import java.util.Objects;

public class Analytics {
    public enum NavEvents {
        PAGE_HOME,
        PAGE_SEARCH,
        PAGE_FAVOURITES,
        PAGE_CATEGORIES,
        PAGE_CATEGORY_VIDEOS,
        PAGE_SHOWS,
        PAGE_MOVIES,
        PAGE_LIVE,
        PAGE_PLAYER,
        PAGE_DETAILS,
        PAGE_SPLASHSCREEN,
        PAGE_SETTINGS,
        PAGE_WATCH_HISTORY,
        PAGE_CONTACT_US,
        PAGE_TOS,
        PAGE_PRIVACY,
        PAGE_CONSENTS,
        PAGE_ABOUT,
        PAGE_USERCENTRICS,
        PAGE_BRIGHTDATA,
        PAGE_ACCOUNT
    }
    public enum ClickEvents {
        CLICK_PAGE,
        CLICK_CAROUSEL,
        CLICK_WATCH_NOW,
        CLICK_SEASONS,
        CLICK_SEASON,
        CLICK_ADD_FAVOURITES,
        CLICK_REMOVE_FAVOURITES,
        CLICK_TRAILER,
        CLICK_WATCH_HISTORY,
        CLICK_ABOUT,
        CLICK_CONTACT_US,
        CLICK_PRIVACY,
        CLICK_TOS,
        CLICK_MANAGE_CONSENTS,
        CLICK_CONSENTS,
        CLICK_ACCOUNT,
        CLICK_DIALOG_RETRY,
        CLICK_DIALOG_BACK,
        CLICK_DIALOG_EXIT,
        CLICK_SUGGESTION,
        CLICK_DIALOG_NO,
        CLICK_DIALOG_YES,
        CLICK_DIALOG_OK,
        CLICK_DIALOG_PLAY_NEXT,
        CLICK_TITLE,
        CLICK_PREVIOUS,
        CLICK_NEXT,
        CLICK_PAUSE,
        CLICK_PLAY,
        CLICK_CAPTIONS,
        CLICK_EPG,
        CLICK_FAST_FORWARD,
        CLICK_FAST_REWIND,
        CLICK_BACK,
        CLICK_ENABLE_BRIGHTDATA,
        CLICK_DISABLE_BRIGHTDATA,
    }
    public enum Events {
        CONTENT_PLAY,
        CONTENT_PAUSE,
        CONTENT_START,
        CONTENT_RESUME,
        CONTENT_END,
        CONTENT_PLAY_ERROR,
        CONTENT_BUFFERING,
        CONTENT_FAST_FORWARD,
        CONTENT_FAST_REWIND,
        CONTENT_SKIP,
        CONTENT_REWIND,
        CONTENT_LIKE,
        CONTENT_VIEW,
        CONTENT_EXIT,

        CONTENT_PREVIEW_START,
        CONTENT_PREVIEW_END,
        CONTENT_PREVIEW_ERROR,
        CONTENT_PREVIEW_BUFFERING,
        CONTENT_PREVIEW_EXIT,
        USERCENTRICS_ENABLED,
        USERCENTRICS_DISABLED,

        AD_BREAK_OPPORTUNITY,
        AD_REQUEST,
        AD_BUFFERING,
        AD_BREAK_STARTED,
        AD_IMPRESSION,
        AD_STARTED, //should be removed
        AD_COMPLETED,
        AD_BREAK_COMPLETED,
        AD_ERROR,
        CONTENT_AD_PAUSE,
        CONTENT_AD_RESUME,
        CONTENT_SEARCH,
        APP_ERROR,
        APP_OPEN,
        APP_EXIT,
    }


    private static String sessionUrl;
    private static String eventUrl;
    public static String apiKey;


    private static final String EVENT_TYPE = "event_type";
    private static final String SESSION_ID = "session_id";
    private static final String TIME = "time";
    public static void sendSession(Context context) {
        sessionUrl = context.getString(R.string.session_url);
        eventUrl = context.getString(R.string.event_url);
        apiKey = context.getString(R.string.api_key);
        new Thread(()->{
            Bundle bundle = new Bundle();
            bundle.putString(EVENT_TYPE, "session");
            bundle.putString(SESSION_ID, GlobalVars.sessionId);
            bundle.putString("app_version",  APP_VERSION);
            bundle.putString("brand_id", GlobalVars.CHANNEL_ID);
            try {
                bundle.putString("user_device_id", deviceData.getDeviceId());
                bundle.putString("app_name", context.getString(R.string.app_name));
                bundle.putString("app_bundle", getPackageName(Analytics.class, null));
                bundle.putString("country", geoData.getCountryName());
                bundle.putString("os_name", deviceData.getOsName());
                if(GlobalFuncs.isATVDevice(context)) {
                    bundle.putString("device_type", "Android TV");
                } else {
                    bundle.putString("device_type", "Android Mobile");
                }
            } catch (Exception e) {
                GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
            }
            bundle.putString(TIME, DateTime.now().toString());
            fbAnalytics.logEvent("session", bundle);
//            HttpConnect.authenticatedPostReq(sessionUrl, "session", convertBundleToJson(bundle));
        }).start();
    }

    public static void navigation(NavEvents event, DialogMessage...dialog) {
        new Thread(()->{
            Bundle bundle = new Bundle();
            bundle.putString(SESSION_ID, GlobalVars.sessionId);
            bundle.putString(EVENT_TYPE, "navigation" );
            if (dialog.length > 0) {
                bundle.putString("page_name", dialog[0].name());
                Log.e("G-Event", dialog[0].name());
            } else {
                bundle.putString("page_name", event.name());
                Log.e("G-Event", event.name());
            }
            bundle.putString("time", DateTime.now().toString());
            fbAnalytics.logEvent("navigation", bundle);
//            HttpConnect.authenticatedPostReq(eventUrl, "session", convertBundleToJson(bundle));
        }).start();
    }

    public static void click(ClickEvents clickEvent, NavEvents event, String...customSrc) {
        new Thread(()->{
            Log.e("G-Event", clickEvent.name());
            Bundle bundle = new Bundle();
            bundle.putString(SESSION_ID, GlobalVars.sessionId);
            bundle.putString(EVENT_TYPE, "click" );
            if (event != null) {
                bundle.putString("source", event.name());
            }

            if (customSrc.length > 0) {
                bundle.putString("source", customSrc[0]);
            }
            bundle.putString("click_name", clickEvent.name());
            bundle.putString("time", DateTime.now().toString());
            fbAnalytics.logEvent("click", bundle);
//            HttpConnect.authenticatedPostReq(eventUrl, "session", convertBundleToJson(bundle));
        }).start();
    }

    public static void event(Events event, VideoCard videoCard, String...eventVal) {
        new Thread(()-> {
            Log.e("G-Event", event.name());
            Bundle bundle = new Bundle();
            bundle.putString(SESSION_ID, GlobalVars.sessionId);
            bundle.putString(EVENT_TYPE, "event" );
            bundle.putString("event_name", event.name());
            if (videoCard != null ) {
                bundle.putString("content_id", videoCard.getId());
                bundle.putString("content_session_id", videoCard.getContentSessionID());
                bundle.putString("content_title", videoCard.getTitle());
                bundle.putString("playlist_id", videoCard.getPlaylistId());
                bundle.putString("category_id", videoCard.getCategory());
            }
            if (eventVal.length > 0) {
                bundle.putString("event_value", eventVal[0]);
            }
            bundle.putString(TIME, DateTime.now().toString());
            fbAnalytics.logEvent("event", bundle);
//            HttpConnect.authenticatedPostReq(eventUrl, "session", convertBundleToJson(bundle));
        }).start();
    }

    public static JSONObject convertBundleToJson(Bundle bundle) {
        JSONObject jsonObject = new JSONObject();
        if (bundle != null) {
            for (String key : bundle.keySet()) {
                try {
                    jsonObject.put(key, bundle.get(key));
                } catch (Exception e) {
                    GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
            }
        }
        return jsonObject;
    }
}
