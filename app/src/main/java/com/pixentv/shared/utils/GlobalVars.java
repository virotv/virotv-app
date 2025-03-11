    package com.pixentv.shared.utils;

    import android.content.SharedPreferences;
    import android.graphics.Color;

    import com.pixentv.shared.models.AdModel;
    import com.pixentv.shared.models.AppGraphics;
    import com.pixentv.shared.models.BeaconModel;
    import com.pixentv.shared.models.Category;
    import com.pixentv.shared.models.ChannelInfo;
    import com.pixentv.shared.models.DeviceData;
    import com.pixentv.shared.models.GeoData;
    import com.pixentv.shared.models.ManifestModel;
    import com.pixentv.shared.models.MenuBar;
    import com.pixentv.shared.models.PageItem;
    import com.pixentv.shared.models.PageModel;
    import com.pixentv.shared.models.PlayList;
    import com.pixentv.shared.models.RawFeedInfo;
    import com.pixentv.shared.models.Settings;
    import com.pixentv.shared.models.VideoCard;
    import com.pixentv.shared.models.graphics.MenuGraphics;
    import com.pixentv.shared.models.plugins.ApplovinModel;
    import com.connectsdk.device.ConnectableDevice;
    import com.google.firebase.analytics.FirebaseAnalytics;
    import com.google.gson.JsonObject;

    import java.util.ArrayList;
    import java.util.HashMap;
    import java.util.LinkedHashMap;
    import java.util.List;
    import java.util.Map;
    import java.util.Stack;

    public class GlobalVars {
    /**
     * Pre-data
     */
    public static final String ANDROID_TV_FEED = "https://logic.castify.ai/srv/logic/?hash=1rk064&pub_id=15297&rd=1&cad[channel_id]=zjoiicjvlj&cad[channel_output]=_manifest&cad[client_type]=1&cad[app_id]=com.androtv.highoctanetv&cad[ch_brand_name]=&cad[user_id]=[USER_ID]&cad[udid]=[DEVICE_ID]&cad[device_ifa]=[IDFA]&cad[device_mac]=[MAC_ADDRESS]&cad[ads_tracking]=[ADS_TRACKING]&cad[pub_req_id]=[REQUEST_ID]&cad[user_ip]=[EXTERNAL_IP]&cad[appversion]=[APP_VERSION]&cad[device_width]=[WIDTH]&cad[device_height]=[HEIGHT]&cad[app_name]=High+Octane&cad[app_bundle]=com.androtv.highoctanetv&cad[platform]=[PLATFORM]&cad[device_info]=[DEVICE_INFO]&cad[click_timstamp]=[TIMESTAMP]&cad[store_country]=[USER_COUNTRYNAME]&cad[language]=[LANGUAGE]";
    public static final String MOBILE_FEED = "[MOBILE_CHANNEL_FEED]";
    public static final String AMAZON_TV_FEED = "[AMAZON_TV_FEED]";
    public static final String CHANNEL_HOST_URL = "deep_link_host";
    public static final String enableShare = "SHARE_VIDEO";

    /**
     * Beacon Endpoints
     */
    public static final String urlSessionUrl = "https://castify-trk.playitviral.com/video/stats/ping.php?";
    public static final String urlVideo = "https://castify-trk.playitviral.com/video/stats/ping.php";
    public static String beaconUrl = "https://trk.playitviral.com/video/stats/ping.php?";

    /**
     * Gen Vars
     */
    public static int jsonVersion;
    public static String sessionId;
    public static int googleServicesAvailable;
    /**
     * Objects
     */
    public static boolean IS_TEST = true;
    public  static Map<String, List<VideoCard>> categoriesVideos = new HashMap<>();
    public  static List<Category> categories = new ArrayList<>();
    public  static Settings settings = new Settings();
    public  static List<PlayList> homePlaylists = new ArrayList<>();
    public  static  HashMap<String, List<VideoCard>> categoryMap;
    public static JsonObject logicData = new JsonObject();
    public static JsonObject feedMainData = new JsonObject();
    public static final Map<String, String> constantMacros = new HashMap<>();


    /**
     * Models
     */
    public static DeviceData deviceData = new DeviceData();
    public static GeoData geoData = new GeoData();
    public static BeaconModel beaconModel = null;
    public static ManifestModel manifestModel = new ManifestModel();
    public static RawFeedInfo rawFeedInfo = new RawFeedInfo();
    public static MenuBar menuBar = new MenuBar();
    public static ChannelInfo channelInfo = new ChannelInfo();
    public static AdModel adModel = new AdModel();
    public static AppGraphics graphics = new AppGraphics();
    public static MenuGraphics menuGraphics = new MenuGraphics();
    /**
     * Containers
     */
    public static final ArrayList<PageModel> pages = new ArrayList<>();
    public static List<VideoCard> allVideos = new ArrayList<>();
    public static List<VideoCard> contents = new ArrayList<>();
    public static List<VideoCard> bannerVideos = new ArrayList<>();
    public static final ArrayList<PlayList> playList = new ArrayList<>();
    public static List<PlayList> typeContainers = new ArrayList<>();
    public static List<PlayList> typeCategories = new ArrayList<>();
    public static List<PlayList> typePlaylist = new ArrayList<>();
    public static List<PageModel> allPages = new ArrayList<>();
    public static List<PlayList> allPlaylists = new ArrayList<>();
    public static ArrayList<PlayList> allVideoCategories = new ArrayList<>();
    public static Map<PlayList, List<VideoCard>> videos = new LinkedHashMap<>(); // Category and its videos
    public static Map<PageModel, List<PageItem>> menus = new LinkedHashMap<>();

    /**
     * Bundle Tags
     */
    public static final String selectedVideoToPlayTag = "video_to_play";
    public static final String currentPageModelTag = "pageModel";
    public static final String isDirectPlayTag = "isDirectPlayTag";
    public static final String currentPlayListTag = "playlist";
    public static final String playListVideos = "playlistVideos";
    public static final String currentPageID= "currentPageID";
    public static final String playlist= "playlistid";
    public static final String searchKeyWord = "searchKeyWord";
    public static final String categoriesTag = "categories";
    public static final String QUIT_MSG = "quitmsg";
    public static final String categoryId = "categoryId";
    public static final String deepLinkVideo = "deepLinkVideo";
    public static final String subContainer = "sub_container";
    public static final String screenMode = "screenMode";
    public static final String isHub = "isHub";
    public static final String cwPlayListId = "75475";
    public static final String bannerPlayListId = "56789";
    public static final String cwHeaderTitle = "Continue Watching";

    public static String BEACON_url;


    /**
     * Booleans
     */
    public static boolean keepScreenOn = false;
    public static boolean hasHomeScreen = false;

    /**
     * Macros
     */
    public static final String defaultMacro = "";
    public static String EXTERNAL_IP = defaultMacro;
    public static String INTERNAL_IP = defaultMacro;
    public static String DEVICE_INFO = defaultMacro;
    public static String USER_AGENT = defaultMacro;
    public static final String DEVICE_ID = defaultMacro;
    public static String COUNTRY = defaultMacro;
    public static String LANGUAGE = defaultMacro;
    public static String WIDTH = defaultMacro;
    public static String HEIGHT = defaultMacro;
    public static String PLATFORM = defaultMacro;
    public static final String APP_VERSION = "VERSION_NAME";
    public static final String CHANNEL_ID = "CHANNEL_ID";
    public static String installationId = null;

    public static boolean APP_LAUNCHED = false;
    public static FirebaseAnalytics fbAnalytics;

    // Children sensitive macros
    public static String M_ADDRESS = defaultMacro;
    public static String IDFA = defaultMacro;
    public static String IFA_TYPE = defaultMacro;
    public static String ADS_TRACKING = defaultMacro;


    /**
     * Beacon Events
     */
    public static final String START_VIDE0 = "29";
    public static final String PLAY_VIDEO = "21";
    public static final String PAUSE_VIDEO = "22";
    public static final String VIDEO_END = "32";
    public static final String CAROUSEL_CLICK = "23";
    public static final String APP_OPEN = "24";
    public static final String EXIT_APP = "25";
    public static final String CONTENT_SEARCH = "41";
    public static final String AD_BREAK_OPPORTUNITY = "31";
    public static final String AD_REQUEST = "26";
    public static final String AD_BREAK_STARTED = "43";
    public static final String AD_IMPRESSION = "27";
    public static final String AD_COMPLETE = "28";
    public static final String AD_BREAK_COMPLETED = "44";
    public static final String ERROR = "30";
    public static final String AD_ERROR = "33";
    public static final String PAGE_CLICK = "40";


    public static final ArrayList<String> adEvents = new ArrayList<String>(){
        {
            add(AD_BREAK_OPPORTUNITY);
            add(AD_REQUEST);
            add(AD_IMPRESSION);
            add(AD_COMPLETE);
            add(AD_ERROR);
            add(AD_BREAK_STARTED);
            add(AD_BREAK_COMPLETED);
        }
    };

    public static final Map<String, String>  beaconEvents = new HashMap<String, String>(){
        {
             put(APP_OPEN, "app_open");
            put(CAROUSEL_CLICK, "click_video");
            put(START_VIDE0, "start_video");
            put(PLAY_VIDEO, "play_video");
            put(PAUSE_VIDEO, "pause_video");
            put(VIDEO_END, "end_video");
            put(AD_BREAK_OPPORTUNITY, "ad_break_opportunity");
            put(AD_REQUEST, "ad_request");
            put(AD_IMPRESSION, "ad_impression");
            put(AD_COMPLETE, "ad_complete");
            put(AD_ERROR, "ad_error");
            put(CONTENT_SEARCH, "content_search");
            put(ERROR, "app_error");
            put(EXIT_APP, "exit_app");
            put(PAGE_CLICK, "page_click");
            put(AD_BREAK_STARTED, "ad_break_started");
            put(AD_BREAK_COMPLETED, "ad_break_ended");

        }
    };

    /**
     * Page IDs -> Now Dynamic
     */
    public static int homePageId = 1;
    public static int searchPageId = 2;


    /**
     * Category ContentTypes
     */
    public final static String categoryTypeStory = "story";
    public final static String categoryTypeParalaxBox = "paralaxBox";

    /**
     * Category ContentTypes
     */
    public final static String movieCard = "movie_carousel";


    /**
     * Dimens
     */
    public final static int headerPaddingStart = 20;
    public final static int carouselRadius = 8;


    /**
     * Screen Sizes
     */
    public final static int smallScreen = 160;
    public final static int normalScreen = 320;
    public final static int xlargeScreen = 480;
    public final static int tabletScreen = 600;


    /**
     * Colors
     */
    public final static int videoHomePlayColor = Color.parseColor("#8dffffff");
    public final static int playPauseBtnColor = Color.parseColor("#4dffffff");


    /**
     * Error feeds
     */
    public final static int not_a_valid_feed = 0;
    public final static int no_internet = 1;
    public final static int feed_error = 2;
    public final static int feed_ok = 3;


    public static SharedPreferences appData;
    public static SharedPreferences cwSPref;
    public static SharedPreferences watchHistoryPref;
    public static SharedPreferences previousSearchList;
    public static SharedPreferences myListSPref;
    public static SharedPreferences brightDataPref;
    public static SharedPreferences mySearchesPref;

    public static String[] recentVideosIds;

    public static boolean isLTR = true;
    public enum reasonVideoEnd {
        SELECT_DIFF_VIDEO,
        BACK_CLICK,
        BG_SENT,
        PLAYER_ERROR,
        VIDEO_NEXT,
        VIDEO_PREV,
        VIDEO_END,
        APP_CRASH,
        EXIT_PLAYER
    }
     public static boolean myListEnabled;

    public static final int BRIGHT_DATA_MENU_ID = 6789;

    public enum PLUGINTEMPLATES {
        brighData,

        analytics,
        applovin,
//        usercentrics
    }

    public static final Map<String, Boolean> plugins = new HashMap<String, Boolean>(){{
        put(PLUGINTEMPLATES.brighData.name(), false);
        put(PLUGINTEMPLATES.analytics.name(), false);
        put(PLUGINTEMPLATES.applovin.name(), false);
    }};

    public static ApplovinModel applovinModel;

    public static String noVideoFound = "No Videos Found";
    public static String firstRun = "firstRun";
    public static final String clientBrightDataEnabled = "clientBrightDataEnabled";

    public static boolean appLaunched = false;

    public enum Preferences {
        AppData,
        CW,
        Favs,
        BrightSDK,
        Searches,
        WatchHistory,
        PreviousSearches
    }
    public enum AdPoints {
        on_app_open,
        on_page_click,
        on_content_click,
        on_content_play
    }

    public static String TCF;

    public static  ConnectableDevice mDevice;

    public static Stack<Integer> adViewStack =  new Stack<>();

    public enum AdType {
        preRoll, midRoll, postRoll
    }

    public enum ContentTypes {
        banner, category, movie, continueWatching, normalContent, live
    }
}