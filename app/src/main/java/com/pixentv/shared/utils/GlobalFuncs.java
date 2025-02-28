package com.pixentv.shared.utils;

import static android.content.Context.UI_MODE_SERVICE;
import static com.pixentv.shared.utils.GlobalVars.ADS_TRACKING;
import static com.pixentv.shared.utils.GlobalVars.APP_VERSION;
import static com.pixentv.shared.utils.GlobalVars.COUNTRY;
import static com.pixentv.shared.utils.GlobalVars.DEVICE_ID;
import static com.pixentv.shared.utils.GlobalVars.DEVICE_INFO;
import static com.pixentv.shared.utils.GlobalVars.EXTERNAL_IP;
import static com.pixentv.shared.utils.GlobalVars.HEIGHT;
import static com.pixentv.shared.utils.GlobalVars.IDFA;
import static com.pixentv.shared.utils.GlobalVars.IFA_TYPE;
import static com.pixentv.shared.utils.GlobalVars.INTERNAL_IP;
import static com.pixentv.shared.utils.GlobalVars.LANGUAGE;
import static com.pixentv.shared.utils.GlobalVars.M_ADDRESS;
import static com.pixentv.shared.utils.GlobalVars.PLATFORM;
import static com.pixentv.shared.utils.GlobalVars.START_VIDE0;
import static com.pixentv.shared.utils.GlobalVars.USER_AGENT;
import static com.pixentv.shared.utils.GlobalVars.VIDEO_END;
import static com.pixentv.shared.utils.GlobalVars.WIDTH;
import static com.pixentv.shared.utils.GlobalVars.adModel;
import static com.pixentv.shared.utils.GlobalVars.allPlaylists;
import static com.pixentv.shared.utils.GlobalVars.allVideoCategories;
import static com.pixentv.shared.utils.GlobalVars.allVideos;
import static com.pixentv.shared.utils.GlobalVars.beaconEvents;
import static com.pixentv.shared.utils.GlobalVars.channelInfo;
import static com.pixentv.shared.utils.GlobalVars.constantMacros;
import static com.pixentv.shared.utils.GlobalVars.defaultMacro;
import static com.pixentv.shared.utils.GlobalVars.deviceData;
import static com.pixentv.shared.utils.GlobalVars.geoData;
import static com.pixentv.shared.utils.GlobalVars.graphics;
import static com.pixentv.shared.utils.GlobalVars.installationId;
import static com.pixentv.shared.utils.GlobalVars.isLTR;
import static com.pixentv.shared.utils.GlobalVars.logicData;
import static com.pixentv.shared.utils.GlobalVars.menuBar;
import static com.pixentv.shared.utils.GlobalVars.menus;
import static com.pixentv.shared.utils.GlobalVars.pages;
import static com.pixentv.shared.utils.GlobalVars.playList;
import static com.pixentv.shared.utils.GlobalVars.sessionId;
import static com.pixentv.shared.utils.GlobalVars.typeCategories;
import static com.pixentv.shared.utils.GlobalVars.typeContainers;
import static com.pixentv.shared.utils.GlobalVars.videos;

import android.app.Activity;
import android.app.Dialog;
import android.app.UiModeManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.PictureDrawable;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.OptIn;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.leanback.widget.BaseGridView;
import androidx.leanback.widget.HorizontalGridView;
import androidx.leanback.widget.Presenter;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.common.util.Util;
import androidx.swiperefreshlayout.widget.CircularProgressDrawable;

import com.annimon.stream.Collectors;
import com.annimon.stream.Stream;
import com.bosphere.fadingedgelayout.FadingEdgeLayout;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.pixentv.R;
import com.pixentv.shared.models.Analytics;
import com.pixentv.shared.models.AppGraphics;
import com.pixentv.shared.models.DeviceData;
import com.pixentv.shared.models.GeoData;
import com.pixentv.shared.models.PageItem;
import com.pixentv.shared.models.PageModel;
import com.pixentv.shared.models.ParentalControl;
import com.pixentv.shared.models.PlayList;
import com.pixentv.shared.models.VideoCaption;
import com.pixentv.shared.models.VideoCard;
import com.pixentv.shared.models.graphics.PageGraphics;
import com.pixentv.tv.activities.TVHome;
import com.pixentv.tv.dialogs.DialogMessage;
import com.pixentv.tv.utils.FontStyles;
import com.pixentv.tv.utils.GlideApp;
import com.pixentv.tv.utils.SvgSoftwareLayerSetter;
import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.usercentrics.sdk.BannerSettings;
import com.usercentrics.sdk.UsercentricsBanner;

import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

import kotlin.Unit;

public class GlobalFuncs {

    public static String TAG = "GlobalFuncs";

    /**
     * Sets an icon resource to a MenuItem using a URL.
     *
     * @param iconUrl  The URL of the icon to load.
     * @param context  The context for Glide.
     * @param imageView The MenuItem to which the icon will be set.
     * @param width    The desired width of the icon (not used here).
     * @param height   The desired height of the icon (not used here).
     */
    public static void setResource(String iconUrl, Context context, MenuItem imageView, int width, int height) {
        try {
            if (!hasValue(iconUrl)) {
                return;
            }
            Glide.with(context)
                    .load(iconUrl)
                    .centerInside()
                    .into(new CustomTarget<Drawable>() {
                        @Override
                        public void onResourceReady(@NonNull Drawable resource, @Nullable Transition<? super Drawable> transition) {
                            // Set the loaded drawable as the icon of the MenuItem
                            imageView.setIcon(resource);
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            // Handle the clearing of the load if necessary
                        }
                    });
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Sets the app logo in an ImageView using a URL.
     *
     * @param logoURL  The URL of the logo to load.
     * @param context  The context for Glide.
     * @param imageView The ImageView to set the logo in.
     */
    public static void setAppLogo(String logoURL, Context context, ImageView imageView) {
        try {
            if (!hasValue(logoURL)) {
                return;
            }

            // If the URL ends with "svg", use a special method to set the SVG image
            if (logoURL.endsWith("svg")) {
                GlobalFuncs.setSvgImg(context.getApplicationContext(), logoURL, imageView);
                return;
            }

            // Set up request options with a default error drawable
            RequestOptions options = new RequestOptions()
                    .error(R.drawable.screen_shadow);

            // Load the logo URL into the ImageView using Glide
            Glide.with(context.getApplicationContext())
                    .load(logoURL)
                    .apply(options)
                    .into(imageView);

        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Loads a thumbnail image into an ImageView using a URL.
     *
     * @param logoURL  The URL of the thumbnail to load.
     * @param context  The context for Glide.
     * @param imageView The ImageView to set the thumbnail in.
     */
    public static void loadThumbnailImage(String logoURL, Context context, ImageView imageView) {
        try {
            if (!hasValue(logoURL)) {
                return;
            }

            // Create and configure a CircularProgressDrawable for use as a placeholder
            CircularProgressDrawable circularProgressDrawable = new CircularProgressDrawable(context);
            circularProgressDrawable.setStrokeWidth(5f);
            circularProgressDrawable.setCenterRadius(10f);
            circularProgressDrawable.setColorSchemeColors(Color.parseColor("#FFFFFF"), Color.parseColor("#000000"));
            circularProgressDrawable.start();

            // Set up a RequestBuilder to load a default thumbnail as a fallback
            RequestBuilder<Bitmap> requestBuilder = Glide.with(context.getApplicationContext()).asBitmap();
            RequestOptions reOptions = RequestOptions.overrideOf(1080, 920);
            reOptions.fitCenter();
            requestBuilder.load(GlobalVars.graphics.getDefaultThumbnail());

            // Load the thumbnail URL into the ImageView using Glide
            GlideApp.with(context.getApplicationContext())
                    .asBitmap()
                    .load(logoURL)
                    .apply(reOptions)
                    .error(requestBuilder)
                    .placeholder(circularProgressDrawable)
                    .into(imageView);
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Loads an image into an ImageView using a URL.
     *
     * @param logoURL  The URL of the image to load.
     * @param context  The context for Glide.
     * @param imageView The ImageView to set the image in.
     */
    public static void  loadImage(String logoURL, Context context, ImageView imageView) {
        try {
            if (!hasValue(logoURL)) {
                return;
            }

            // Create and configure a CircularProgressDrawable for use as a placeholder
            CircularProgressDrawable circularProgressDrawable = new CircularProgressDrawable(context);
            circularProgressDrawable.setStrokeWidth(5f);
            circularProgressDrawable.setCenterRadius(10f);
            circularProgressDrawable.setColorSchemeColors(Color.parseColor("#FFFFFF"), Color.parseColor("#000000"));
            circularProgressDrawable.start();

            // Set up a RequestBuilder to load a default thumbnail as a fallback
            RequestBuilder<Bitmap> requestBuilder = Glide.with(context.getApplicationContext()).asBitmap();
            requestBuilder.load(GlobalVars.graphics.getDefaultThumbnail());

            // Load the image URL into the ImageView using Glide
            GlideApp.with(context.getApplicationContext())
                    .asBitmap()
                    .load(logoURL)
                    .error(requestBuilder)
                    .placeholder(circularProgressDrawable)
                    .into(imageView);
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Sets up the page title and optionally a side image on a given view.
     *
     * @param view          The view containing the title elements.
     * @param pageModel     The model containing page data.
     * @param context       The context for setting fonts and loading images.
     * @param setSideImage  Whether to set a side image on the page.
     * @param pageGraphics  The graphics settings for the page.
     */
    public static void setUpPageTitle(View view, PageModel pageModel, Context context, boolean setSideImage, PageGraphics pageGraphics) {
        try {
            // Find and configure the title TextViews
            TextView appName = view.findViewById(R.id.appName);
            TextView separator = view.findViewById(R.id.separator);
            TextView pageTile = view.findViewById(R.id.pageTile);
            int textSize = 20;
            FontStyles.setFontArimoBold(textSize, context, separator, false);
            FontStyles.setFontArimoBold(textSize, context, appName, true);
            FontStyles.setFontArimoBold(textSize, context, pageTile, false);
            appName.setFocusable(true);

            // Set focusability based on page type
            if (pageModel != null && (pageModel.getPage_type_id() == 1 || pageModel.getPage_type_id() == 2)) {
                appName.setFocusable(false);
            }

            // Set the app name if available in the graphics settings
            if (GlobalFuncs.hasValue(graphics.getAppName())) {
                appName.setText(graphics.getAppName());
            }
            appName.requestFocus();

            // Set the page title and separator if available in the page model
            if (pageModel != null && pageModel.getMenu_title() != null) {
                pageTile.setText(pageModel.getMenu_title());
                separator.setText("|");
            }

            // Set text colors based on page graphics settings
            if (pageGraphics != null && GlobalFuncs.hasValue(pageGraphics.getText_color())) {
                appName.setTextColor(Color.parseColor(pageGraphics.getText_color()));
                pageTile.setTextColor(Color.parseColor(pageGraphics.getText_color()));
                separator.setTextColor(Color.parseColor(pageGraphics.getText_color()));
            }

            // Optionally set a side image on the page
            if (setSideImage) {
                ImageView sideImage = view.findViewById(R.id.sideImage);
                if (sideImage != null) {
                    GlobalFuncs.setAppLogo(pageModel == null ? null : pageModel.getPage_image(), context, sideImage);
                }
            }
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }


    private static final int ANIMATION_DURATION = 500;

    /**
     * Animates a view to become visible by fading it in.
     *
     * @param view The view to be shown.
     */
    public static void animateShowView(View view) {
        try {
            // Set the view visibility to visible
            view.setVisibility(View.VISIBLE);

            // Animate the view's alpha to 1 (fully visible) over the duration specified
            view.animate()
                    .alpha(1f)
                    .setDuration(ANIMATION_DURATION)
                    .setListener(null);
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Hides a view by setting its visibility to GONE without animation.
     *
     * @param view The view to be hidden.
     */
    public static void animateHideHide(View view) {
        // Note: Animation code is commented out, currently just setting visibility to GONE
//        view.animate()
//                .alpha(0f)
//                .setDuration(ANIMATION_DURATION)
//                .setListener(new AnimatorListenerAdapter() {
//                    @Override
//                    public void onAnimationEnd(Animator animation) {
        view.setVisibility(View.GONE);
//                    }
//                });
    }

    /**
     * Converts a duration in seconds to a formatted string (HH:mm:ss or mm:ss).
     *
     * @param seconds        The total duration in seconds.
     * @param includeHrDigits Whether to include hours in the formatted string, even if zero.
     * @return The formatted duration string.
     */
    public static String getDurationString(int seconds, boolean includeHrDigits) {
        try {
            // Calculate hours, minutes, and remaining seconds
            int hours = seconds / 3600;
            int minutes = (seconds % 3600) / 60;
            seconds = seconds % 60;

            // Format the string depending on whether hours should be included
            if (hours > 0 || includeHrDigits) {
                return twoDigitString(hours) + ":" + twoDigitString(minutes) + ":" + twoDigitString(seconds);
            }

            // Return minutes and seconds if hours are not included
            String duration = (twoDigitString(minutes) + ":" + twoDigitString(seconds)).trim();
            duration = duration.replaceAll("\\s+", ""); // Remove any extra spaces
            return duration;
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return "";
    }

    public static String formatDuration(int seconds) {
        // Calculate hours, minutes, and seconds
        int hours = seconds / 3600;
        int minutes = (seconds % 3600) / 60;
        int secs = seconds % 60;

        // Build the formatted string based on the values
        StringBuilder timeString = new StringBuilder();

        if (hours > 0) {
            timeString.append(hours).append("h ");
        }
        if (minutes > 0) {
            timeString.append(minutes).append("mins ");
        }
        if (secs > 0 && hours == 0) { // Only show seconds if less than 1 hour
            timeString.append(secs).append("s");
        }

        return timeString.toString().trim();
    }


    /**
     * Converts a number to a two-digit string (e.g., 5 becomes "05").
     *
     * @param number The number to convert.
     * @return The two-digit string representation of the number.
     */
    private static String twoDigitString(int number) {
        if (number == 0) {
            return "00";
        }

        if (number / 10 == 0) {
            return "0" + number; // Prefix single-digit numbers with '0'
        }

        return String.valueOf(number);
    }


//    public static PlayList query(String )

    /**
     * Gets the container for a given pageID.
     * @param pageID The ID of the page.
     * @return  The container for the page, or null if not found.
     */
    public static PlayList getContainer(int pageID) {
        try {
            // Iterate through the list of typeContainers to find the one containing the given pageID
            for (PlayList container : typeContainers) {
                if (Arrays.asList(container.getPage_ids()).contains(String.valueOf(pageID))) {
                    return container; // Return the container if the pageID is found
                }
            }
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return null; // Return null if no matching container is found
    }

    /**
     * Gets the categories that contain a given container.
     * @param container The container to search for categories.
     * @return  A list of categories that contain the given container, or null if not found.
     */
    public static List<PlayList> getContainerCategories(PlayList container) {
        // Return null if the container is null
        if (container == null) return null;

        // Filter the typeCategories list to find categories that match the container's entity_id
        return (Stream.of(GlobalVars.typeCategories)
                .filter(category -> Arrays.asList(category.getParent_category_ids()).contains(container.getEntity_id())))
                .collect(Collectors.toList());
    }


    /**
     * Gets the categories that contain a given video.
     * @param categories The list of categories to search.
     * @return  A list of categories that contain the given video, or null if not found.
     */
    public static List<PlayList> getCategoryContents(List<PlayList> categories) {
        List<PlayList> categoryContents = new ArrayList<>();
        try {
            // Return an empty list if the categories list is null or empty
            if (categories == null || categories.size() == 0) {
                return categoryContents;
            }

            // Iterate through each category to find matching content playlists
            for (PlayList category : categories) {
                for (PlayList content : allPlaylists) {
                    if (content.getChildren_category_ids() != null && content.getChildren_category_ids().length > 0) {
                        if (Arrays.asList(content.getParent_category_ids()).contains(category.getEntity_id())) {
                            categoryContents.add(content); // Add matching content to the list
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return categoryContents; // Return the list of category contents
    }

    /**
     * Gets the videos that belong to a given playlist.
     * @param contents The list of playlists to search.
     * @return  A map of playlists to their corresponding video cards, or null if not found.
     */
    public static Map<PlayList, List<VideoCard>> getPlaylistVideos(List<PlayList> contents) {
        Map<PlayList, List<VideoCard>> playLists = new LinkedHashMap<>();
        try {
            // Return an empty map if the contents list is null or empty
            if (contents == null || contents.size() == 0) {
                return playLists;
            }

            // Iterate through each content playlist to find and add its videos
            for (PlayList content : contents) {
                List<VideoCard> playListVideos = new ArrayList<>();
                if (content.getItemIds() != null && content.getItemIds().length > 0) {
                    for (String videoId : content.getItemIds()) {
                        VideoCard video = getVideo(videoId); // Get the video by its ID
                        if (video != null) {
                            playListVideos.add(video); // Add the video to the playlist's video list
                        }
                    }
                    if (playListVideos.size() > 0) {
                        playLists.put(content, playListVideos); // Add the content and its videos to the map
                    }
                }
            }
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return playLists; // Return the map of playlists and their videos
    }


    /**
     * Gets a video by its ID.
     * @param videoCard The ID of the video.
     * @return  The video with the given ID, or null if not found.
     */
    public static PlayList getAVideoPlaylist(VideoCard videoCard) {
        try {
            // Iterate through the list of all playlists to find the one containing the given videoCard
            for (PlayList playlist : allPlaylists) {
                if (Arrays.asList(playlist.getItemIds()).contains(videoCard.getId())) {
                    return playlist; // Return the playlist if the videoCard is found
                }
            }
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return null; // Return null if no matching playlist is found
    }


    /**
     * Gets the screen resolution.
     * @param context The context.
     * @return  An array containing the width and height of the screen, or null if not found.
     */
    private static int[] getScreenResolution(Context context) {
        int width = -1, height = -1;
        try {
            // Obtain the WindowManager service from the context
            WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            // Get the default display from the WindowManager
            Display display = wm.getDefaultDisplay();
            // Create a DisplayMetrics object to retrieve the display's resolution
            DisplayMetrics metrics = new DisplayMetrics();
            display.getMetrics(metrics);
            // Assign the width and height in pixels
            width = metrics.widthPixels;
            height = metrics.heightPixels;
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        // Return the screen resolution as an array [width, height]
        return new int[]{width, height};
    }

    /**
     * Extracts macros from a given context.
     * @param context The context.
     */
    @OptIn(markerClass = UnstableApi.class)
    public static void extractMacros(Context context) {
        try {
            // Extract the external IP address
            EXTERNAL_IP = GlobalFuncs.getExternalIpAddress();
        } catch (Exception e) {
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }

        try {
            // Get and set the screen width and height
            WIDTH = String.valueOf(getScreenResolution(context)[0]);
            HEIGHT = String.valueOf(getScreenResolution(context)[1]);
        } catch (Exception e) {
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }

        try {
            // Get and set the device's default language
            LANGUAGE = Locale.getDefault().getDisplayLanguage();
        } catch (Exception e) {
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }

        try {
            // Get and set the device's country code
            COUNTRY = context.getResources().getConfiguration().locale.getCountry();
        } catch (Exception e) {
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }

        try {
            // Get and set the user agent string for the app
            USER_AGENT = Util.getUserAgent(context, context.getString(R.string.app_name));
        } catch (Exception e) {
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }

        try {
            // Get and set the device model information
            DEVICE_INFO = Build.MODEL;
        } catch (Exception e) {
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }

        // Get and set the internal IP address
        INTERNAL_IP = getLocalIpAddress();
        // Get and set the platform information (AndroidTV, AmazonTV, etc.)
        PLATFORM = getPlatform(context);

        // Get and set the MAC address or installation ID
        M_ADDRESS = getMA();
        M_ADDRESS = !M_ADDRESS.isEmpty() ? M_ADDRESS : installationId;

        // Check if the Android version is above Lollipop MR1 for handling advertising ID
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.LOLLIPOP_MR1) {
            new Thread(() -> {
                try {
                    if (isAmazonTV(context) || isKindle()) {
                        // Handle Amazon TV/Kindle specific ad tracking and ID retrieval
                        ContentResolver cr = context.getContentResolver();
                        ADS_TRACKING = String.valueOf(Settings.Secure.getInt(cr, "limit_ad_tracking") != 0);
                        IDFA = Settings.Secure.getString(cr, "advertising_id");
                        IFA_TYPE = "afai";
                    } else {
                        // Handle general Android device ad tracking and ID retrieval
                        AdvertisingIdClient.Info advertisingIdInfo = AdvertisingIdClient.getAdvertisingIdInfo(context);
                        ADS_TRACKING = String.valueOf(advertisingIdInfo.isLimitAdTrackingEnabled());
                        if (!advertisingIdInfo.isLimitAdTrackingEnabled()) {
                            IDFA = advertisingIdInfo.getId();
                            IFA_TYPE = "aaid";
                        }
                    }
                } catch (Exception e) {
                    logError(true, Objects.requireNonNull(new Object() {
                    }.getClass().getEnclosingMethod()), e);
                }
            }).start();
        }
    }

    /**
     * Gets the MAC address of the device.
     * @return  The MAC address of the device, or an empty string if not found.
     */
    public static String getMA() {
        try {
            // Get all network interfaces on the device
            List<NetworkInterface> all = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface nif : all) {
                // Filter to find the WLAN interface (wireless)
                if (!nif.getName().equalsIgnoreCase("wlan0")) continue;

                // Get the MAC address from the interface
                byte[] macBytes = nif.getHardwareAddress();
                if (macBytes == null) {
                    return "";
                }

                // Convert the MAC address bytes to a readable string
                StringBuilder res1 = new StringBuilder();
                for (byte b : macBytes) {
                    res1.append(String.format("%02X:", b));
                }

                if (res1.length() > 0) {
                    res1.deleteCharAt(res1.length() - 1);
                }

                return String.valueOf(res1);
            }
        } catch (Exception e) {
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return "";
    }

    /**
     * Gets the platform of the device.
     * @param context The context.
     * @return  The platform of the device, or null if not found.
     */
    public static String getPlatform(Context context) {
        String PLATFORM = null;
        try {
            // Determine the platform based on the type of device (Amazon TV, Kindle, Android TV, etc.)
            if (isAmazonTV(context)) {
                PLATFORM = "AmazonTV";
            } else if (isAmazonTV(context)) {
                PLATFORM = "AmazonTablet";
            } else {
                if (isATVDevice(context)) {
                    PLATFORM = "AndroidTV";
                } else {
                    PLATFORM = "AndroidMobile";
                }
            }
        } catch (Exception e) {
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return PLATFORM;
    }

    /**
     * Gets the local IP address of the device.
     * @return  The local IP address of the device, or null if not found.
     */
    public static String getLocalIpAddress() {
        try {
            // Iterate through all network interfaces to find the local IP address
            for (Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces(); en.hasMoreElements();) {
                NetworkInterface intf = en.nextElement();
                for (Enumeration<InetAddress> enumIpAddr = intf.getInetAddresses(); enumIpAddr.hasMoreElements();) {
                    InetAddress inetAddress = enumIpAddr.nextElement();
                    if (!inetAddress.isLoopbackAddress() && inetAddress instanceof Inet4Address) {
                        // Return the IP address if it is not a loopback address and is an IPv4 address
                        return inetAddress.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return null;
    }


    /**
     * Checks if the device is an Amazon TV.
     * @param context The context.
     * @return  True if the device is an Amazon TV, false otherwise.
     */
    public static boolean isAmazonTV(Context context) {
        final String AMAZON_FEATURE_FIRE_TV = "amazon.hardware.fire_tv";
        return context.getPackageManager().hasSystemFeature(AMAZON_FEATURE_FIRE_TV) && isATVDevice(context);
    }


    /**
     * Checks if the device is a Kindle.
     * @return  True if the device is a Kindle, false otherwise.
     */
    public static boolean isKindle(){
        final String AMAZON = "Amazon";
        final String KINDLE_FIRE = "Kindle Fire";

        return (Build.MANUFACTURER.equals(AMAZON) && Build.MODEL.equals(KINDLE_FIRE) ) || Build.MODEL.startsWith("KF");
    }


    /**
     * Gets the external IP address of the device.
     * @return  The external IP address of the device, or null if not found.
     */
    public static String getExternalIpAddress() {
        try {
            URL myIP = new URL("https://checkip.amazonaws.com");
            BufferedReader in = null;
            try {
                in = new BufferedReader(new InputStreamReader(myIP.openStream()));
                return in.readLine();
            } finally {
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (Exception e) {
             logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }

        return null;
    }

    /**
     * Checks if the provided string is not null and not empty.
     *
     * @param string The string to be checked.
     * @return The original string if it is not null and not empty, otherwise an empty string.
     */
    public static String checkString(String string) {
        if (string != null && !string.isEmpty()) {
            return string;
        }
        return "";
    }

    /**
     * Changes the layout direction of the activity to Right-to-Left (RTL) if it is not already Left-to-Right (LTR).
     *
     * @param activity The activity whose layout direction is to be changed.
     */
    public static void changeToTRL(Activity activity) {
        if (!isLTR) {
            activity.getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
    }

    /**
     * Retrieves a PageModel by its page ID from the menus map.
     *
     * @param pageID The ID of the page to be retrieved.
     * @return The PageModel corresponding to the given page ID, or null if not found.
     */
    public static PageModel getPageByID(int pageID) {
        try {
            // Iterate through the keys (PageModels) in the menus map to find the one with the matching pageID
            for (PageModel pageModel : menus.keySet()) {
                if (pageModel.getPage_id() == pageID) {
                    return pageModel;
                }
            }
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return null;
    }

    /**
     * Retrieves a PageModel by its page type ID from the menus map.
     *
     * @param pageTypeID The type ID of the page to be retrieved.
     * @return The PageModel corresponding to the given page type ID, or null if not found.
     */
    public static PageModel getPageByTypeID(int pageTypeID) {
        try {
            // Iterate through the keys (PageModels) in the menus map to find the one with the matching pageTypeID
            for (PageModel pageModel : menus.keySet()) {
                if (pageModel.getPage_type_id() == pageTypeID) {
                    return pageModel;
                }
            }
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return null;
    }

    /**
     * Checks if the provided string has a value (i.e., is not null and not empty).
     *
     * @param val The string to be checked.
     * @return True if the string is not null and not empty, false otherwise.
     */
    public static boolean hasValue(String val) {
        return val != null && !val.isEmpty();
    }


    /**
     * Displays a confirmation dialog with customizable options for the user.
     * @param context        The context in which the dialog should be displayed.
     * @param noBtnFunc      The Runnable to execute when the "No" button is clicked.
     * @param yesBtnFunc     The Runnable to execute when the "Yes" button is clicked.
     * @param showImgView    Optional parameter to show or hide the image view in the dialog.
     */
    public static void getUserOption(Context context, DialogMessage dialogMessage, Runnable noBtnFunc, Runnable yesBtnFunc, boolean... showImgView) {
        try {
            ((Activity) context).runOnUiThread(() -> {
                // Create and set up the dialog
                Dialog dialog = new Dialog(context);
                dialog.setContentView(R.layout.shared_msg_dialog);
                CardView dialogCard = dialog.findViewById(R.id.dialogCard);
                Analytics.navigation(null, dialogMessage);
                if (isATVDevice(context)) {
                    dialogCard.setMinimumWidth(0);
                    dialogCard.setMinimumHeight(0);
                }

                if (dialogMessage.equals(DialogMessage.PAGE_DIALOG_APP_EXIT)) {
                    Objects.requireNonNull(dialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                    dialogCard.setForeground(ContextCompat.getDrawable(context, R.drawable.card_border_unfocused));
                } else {
                    dialogCard.setForeground(null);
                    Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    dialogCard.setForeground(ContextCompat.getDrawable(context, R.drawable.epg_border_focused));
                }
                Button yesBtn = dialog.findViewById(R.id.dialogYes);
                Button noBtn = dialog.findViewById(R.id.dialogNo);
                TextView dialogTitle = dialog.findViewById(R.id.dialogTitle);
                TextView dialogMsg = dialog.findViewById(R.id.dialogMsg);
                if (dialogMessage.equals(DialogMessage.PAGE_DIALOG_APP_EXIT)) {
                    noBtn.requestFocus();
                }

                yesBtn.setOnFocusChangeListener((view, b) -> {
                    if (b) {
                        yesBtn.setBackgroundResource(R.drawable.item_focus_background);
                        yesBtn.setTextColor(Color.BLACK);
                    } else {
                        yesBtn.setBackgroundResource(R.drawable.epg_list_focus);
                        yesBtn.setTextColor(Color.WHITE);}
                });

                noBtn.setOnFocusChangeListener((view, b) -> {
                    if (b) {
                        noBtn.setBackgroundResource(R.drawable.item_focus_background);
                        noBtn.setTextColor(Color.BLACK);
                    } else {
                        noBtn.setBackgroundResource(R.drawable.epg_list_focus);
                        noBtn.setTextColor(Color.WHITE);}
                });

                // Set the dialog's title and message
                dialogTitle.setText(dialogMessage.getTitle());
                dialogMsg.setText(dialogMessage.getMessage());
                noBtn.setText(dialogMessage.getNoActionTxt());
                yesBtn.setText(dialogMessage.getYesActionTxt());

                // Show or hide the image view based on the optional parameter
//                if (showImgView != null && showImgView.length > 0 && showImgView[0]) {
//                    brightDataImgView.setVisibility(View.VISIBLE);
//                } else {
//                    brightDataImgView.setVisibility(View.GONE);
//                }

                // Hide the dialog header if the title is null
//                if (dialogTittleTxt == null) {
//                    dialogTitle.setVisibility(View.GONE);
//                }

                // Hide the "No" button if its text is null
                if (dialogMessage.getNoActionTxt() == null) {
                    noBtn.setVisibility(View.GONE);
                }

                // Hide the "Yes" button and adjust padding if its text is null
                if (dialogMessage.getYesActionTxt() == null) {
                    yesBtn.setVisibility(View.GONE);
                }

                // Set the focus to the appropriate button
                if (yesBtn.getVisibility() == View.VISIBLE) {
                    yesBtn.requestFocus();
                } else {
                    noBtn.requestFocus();
                }

                dialog.setOnKeyListener((dialogInterface, keyCode, event) -> {
                    if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                        if (noBtnFunc != null) {
                            if(dialogMessage.equals(DialogMessage.NO_INTERNET) || dialogMessage.equals(DialogMessage.PAGE_DIALOG_APP_LAUNCH_ERROR)){
                                noBtnFunc.run();
                                return true;
                            }
                        }
                    }
                    return false; // Let the default behavior handle it
                });

                // Set the "No" button click listener
                noBtn.setOnClickListener(view -> {
                    dialog.dismiss();
                    try {
                        if(dialogMessage.equals(DialogMessage.PAGE_DIALOG_CONTENT_PLAY_ERROR)){
                            Analytics.click(Analytics.ClickEvents.CLICK_DIALOG_BACK, null, DialogMessage.PAGE_DIALOG_CONTENT_PLAY_ERROR.name());
                        } else if(dialogMessage.equals(DialogMessage.PAGE_DIALOG_APP_LAUNCH_ERROR)){
                            Analytics.click(Analytics.ClickEvents.CLICK_DIALOG_EXIT, null, DialogMessage.PAGE_DIALOG_APP_LAUNCH_ERROR.name());
                        } else if( dialogMessage.equals(DialogMessage.PAGE_DIALOG_LIVE_STREAM_ERROR) ){
                            Analytics.click(Analytics.ClickEvents.CLICK_DIALOG_EXIT, null, DialogMessage.PAGE_DIALOG_LIVE_STREAM_ERROR.name());
                        } else if(dialogMessage.equals(DialogMessage.NO_INTERNET)){
                            Analytics.click(Analytics.ClickEvents.CLICK_DIALOG_EXIT, null, DialogMessage.NO_INTERNET.name());
                        } else if(dialogMessage.equals(DialogMessage.PAGE_DIALOG_APP_EXIT)){
                            Analytics.click(Analytics.ClickEvents.CLICK_DIALOG_NO, null, DialogMessage.PAGE_DIALOG_APP_EXIT.name());
                        }
                    } catch (Exception e) {
                        // Log the error with method details if an exception occurs
                        logError(true, Objects.requireNonNull(new Object() {
                        }.getClass().getEnclosingMethod()), e);
                    }
                    if (noBtnFunc != null) {
                        noBtnFunc.run();
                    }
                });

                // Set the "Yes" button click listener
                yesBtn.setOnClickListener(view -> {
                    dialog.dismiss();
                    try {
                        if(dialogMessage.equals(DialogMessage.PAGE_DIALOG_CONTENT_PLAY_ERROR)){
                            Analytics.click(Analytics.ClickEvents.CLICK_DIALOG_PLAY_NEXT, null, DialogMessage.PAGE_DIALOG_CONTENT_PLAY_ERROR.name());
                        } else  if(dialogMessage.equals(DialogMessage.PAGE_DIALOG_APP_LAUNCH_ERROR)){
                            Analytics.click(Analytics.ClickEvents.CLICK_DIALOG_RETRY, null, DialogMessage.PAGE_DIALOG_APP_LAUNCH_ERROR.name());
                        } else  if(dialogMessage.equals(DialogMessage.PAGE_DIALOG_LIVE_STREAM_ERROR)){
                            Analytics.click(Analytics.ClickEvents.CLICK_DIALOG_RETRY, null, DialogMessage.PAGE_DIALOG_LIVE_STREAM_ERROR.name());
                        } else  if(  dialogMessage.equals(DialogMessage.NO_INTERNET)){
                            Analytics.click(Analytics.ClickEvents.CLICK_DIALOG_RETRY, null, DialogMessage.NO_INTERNET.name());
                        } else  if(dialogMessage.equals(DialogMessage.PAGE_DIALOG_APP_EXIT)){
                            Analytics.click(Analytics.ClickEvents.CLICK_DIALOG_YES, null, DialogMessage.PAGE_DIALOG_APP_EXIT.name());
                            Analytics.navigation(Analytics.NavEvents.PAGE_USERCENTRICS);
                        } else  if(dialogMessage.equals(DialogMessage.PAGE_DIALOG_NO_CHANNEL_CONTENT)){
                            Analytics.click(Analytics.ClickEvents.CLICK_DIALOG_OK, null, DialogMessage.PAGE_DIALOG_NO_CHANNEL_CONTENT.name());
                        }
                    }catch (Exception e) {
                        // Log the error with method details if an exception occurs
                        logError(true, Objects.requireNonNull(new Object() {
                        }.getClass().getEnclosingMethod()), e);
                    }

                    if (yesBtnFunc != null) {
                        yesBtnFunc.run();
                    }
                });

                // Check if the activity is finishing before showing the dialog
                try {
                    if (((Activity) context).isFinishing()) {
                        return;
                    }
                } catch (Exception ignored) {
                }

                dialog.show();

            });
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Checks if the current player is in direct channel mode.
     *
     * @return True if the player is in direct channel mode, false otherwise.
     */
    public static boolean isPlayerDirectChannel() {
        return graphics != null && GlobalFuncs.hasValue(graphics.getHomeScreen()) && Integer.parseInt(graphics.getHomeScreen()) <= 0;
    }

    /**
     * Cleans up the video card's title and description by removing escape characters.
     *
     * @param videoCard The VideoCard object to be cleaned.
     * @return The cleaned VideoCard object.
     */
    public VideoCard cleanVideoString(VideoCard videoCard) {
        try {
            // Replace escaped single quotes and double quotes in the description
            if (videoCard.getDescription().contains("\\'")) {
                videoCard.setDescription(videoCard.getDescription().replace("\\'", "'"));
            }

            if (videoCard.getDescription().contains("\\\"")) {
                videoCard.setDescription(videoCard.getDescription().replace("\\\"", "\""));
            }

            // Replace escaped single quotes and double quotes in the title
            if (videoCard.getTitle().contains("\\'")) {
                videoCard.setTitle(videoCard.getTitle().replace("\\'", "'"));
            }

            if (videoCard.getTitle().contains("\\\"")) {
                videoCard.setTitle(videoCard.getTitle().replace("\\\"", "\""));
            }

        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return videoCard;
    }

    /**
     * Shows or hides the page progress loader.
     *
     * @param activity The activity containing the progress loader.
     * @param show     True to show the progress loader, false to hide it.
     */
    public static void showPageProgressLoader(TVHome activity, boolean show) {
        try {
            // Return if the activity or progress bar is null
            if (activity == null || activity.pageProgressBar == null) {
                return;
            }
            // Show or hide the progress bar based on the 'show' parameter
            if (show) {
                activity.pageProgressBar.setVisibility(View.VISIBLE);
            } else {
                activity.pageProgressBar.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Searches for videos based on a keyword.
     *
     * @param keyWord The keyword to search for.
     * @return A list of VideoCard objects that match the search keyword.
     */
    public static List<VideoCard> searchVideo(String keyWord) {
        List<VideoCard> searchedVideos = new ArrayList<>(GlobalVars.allVideos);
        if (keyWord == null || keyWord.isEmpty()) {
            return searchedVideos;
        }
        keyWord = keyWord.trim();
        String finalKeyWord = keyWord;
        return (Stream.of(searchedVideos).filter((videoCard) -> videoCard.getTitle().toLowerCase().contains(finalKeyWord.toLowerCase())
                || videoCard.getPlaylistName() != null && videoCard.getPlaylistName().toLowerCase().contains(finalKeyWord.toLowerCase())
        )).collect(Collectors.toList());
    }

    /**
     * Retrieves a VideoCard object by its video ID.
     *
     * @param videoId The ID of the video to be retrieved.
     * @return The VideoCard object with the matching ID, or null if not found.
     */
    public static VideoCard getVideo(String videoId) {
        List<VideoCard> allVideos = getAllVideos();
        return (Stream.of(allVideos).filter(videoCard -> videoCard.getId().toLowerCase().equals(videoId))).findFirst().orElse(null);
    }

    /**
     * Checks if the device is an Android TV.
     *
     * @param aContext The context to check the device type.
     * @return True if the device is an Android TV, false otherwise.
     */
    public static boolean isATVDevice(Context aContext) {
        UiModeManager uiModeManager = (UiModeManager) aContext.getSystemService(UI_MODE_SERVICE);
        return uiModeManager.getCurrentModeType() == Configuration.UI_MODE_TYPE_TELEVISION;
    }



    /**
     * Retrieves the page type ID for the "Home" page.
     *
     * @return The page type ID of the "Home" page, or -1 if not found.
     */
    public static int getHomePageId() {
        try {
            // Iterate through the entries in the menus map to find the "Home" page
            for (Map.Entry<PageModel, List<PageItem>> menuModel : GlobalVars.menus.entrySet()) {
                if (menuModel.getKey().getMenu_title().equalsIgnoreCase("Home")) {
                    return menuModel.getKey().getPage_type_id(); // Return the page type ID of the "Home" page
                }
            }
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return -1; // Return -1 if the "Home" page is not found
    }

    /**
     * Sets the background image for the specified layout.
     *
     * @param context   The context for loading resources.
     * @param layout    The layout whose background is to be set.
     * @param bgShadow  The ImageView used as a background shadow (optional).
     * @param url       The URL of the image to be set as the background.
     */
    public static void setBackground(Context context, View layout, ImageView bgShadow, String url) {
        try {
            // Check if the URL is valid, otherwise use the default background image
            if (!hasValue(url)) {
                url = GlobalFuncs.checkString(GlobalVars.graphics == null ? null : GlobalVars.graphics.getBackgroundImg());
            }

            // If no valid URL is found, set a black background color
            if (!hasValue(url)) {
                layout.setBackground(null);
                layout.setBackgroundColor(Color.parseColor("#000000"));
                return;
            }

            // Hide the shadow if it exists
            if (bgShadow != null) {
                bgShadow.setVisibility(View.GONE);
            }

            // Load the image from the URL and set it as the background of the layout
            Glide.with(context)
                    .load(url).centerCrop()
                    .into(new CustomTarget<Drawable>() {
                        @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN)
                        @Override
                        public void onResourceReady(@NonNull Drawable resource, @Nullable Transition<? super Drawable> transition) {
                            layout.setBackground(resource);
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            // Handle any cleanup if necessary when the image load is cleared
                        }
                    });
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Retrieves the screen width in dp (density-independent pixels).
     *
     * @param context The context used to access resources.
     * @return The screen width in dp.
     */
    public static int getScreenWidth(Context context) {
        return context.getResources().getConfiguration().smallestScreenWidthDp;
    }

    /**
     * Resizes a drawable to the specified width and height.
     *
     * @param context The context used to access resources.
     * @param image   The drawable to be resized.
     * @param width   The desired width of the resized drawable.
     * @param height  The desired height of the resized drawable.
     * @return The resized drawable.
     */
    public static Drawable resizeDrawable(Context context, Drawable image, int width, int height) {
        // Convert the drawable to a bitmap, resize it, and return it as a new drawable
        Bitmap b = ((BitmapDrawable) image).getBitmap();
        Bitmap bitmapResized = Bitmap.createScaledBitmap(b, width, height, false);
        return new BitmapDrawable(context.getResources(), bitmapResized);
    }

    /**
     * Sets the text for a video duration TextView, or indicates that the video is a live stream.
     *
     * @param durationTxtView The TextView where the duration will be displayed.
     * @param videoCard       The VideoCard object containing the video details.
     * @param justSet         Optional parameter to just set the duration text without modification.
     */
    public static void setVideoDurationTxt(TextView durationTxtView, VideoCard videoCard, boolean... justSet) {
        try {
            // Return if the TextView is null
            if (durationTxtView == null) {
                return;
            }
            String duration;

            // Check if the video is a live stream and set the duration text accordingly
            if (videoCard.isIs_live_streaming()) {
                duration = "Live";
                durationTxtView.setBackgroundColor(Color.parseColor("#FF0000")); // Set the background color to red for live streams
                durationTxtView.setPadding(10, 0, 10, 0);
            } else {
                // Just set the duration text if the optional parameter is provided
                if (justSet.length > 0 && justSet[0]) {
                    durationTxtView.setText(videoCard.getVideoDuration());
                    return;
                }

                // Parse the duration and set it in the TextView, or hide the TextView if the duration is invalid
                int dur = Integer.parseInt(videoCard.getVideoDuration());
                if (dur <= 0) {
                    durationTxtView.setVisibility(View.GONE);
                    return;
                }
                duration = GlobalFuncs.getDurationString(dur, false); // Convert the duration to a formatted string
                durationTxtView.setBackgroundColor(Color.parseColor("#000000")); // Set the background color to black for recorded videos
            }

            // Set the duration text in the TextView
            durationTxtView.setText(duration);

        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Sets an SVG image in an ImageView using a URL.
     *
     * @param context The context for loading resources.
     * @param imgUrl  The URL of the SVG image to be loaded.
     * @param view    The ImageView in which to set the SVG image.
     */
    public static void setSvgImg(Context context, String imgUrl, ImageView view) {
        try {
            // Check if the image URL is valid
            if (!hasValue(imgUrl)) {
                return;
            }

            // Create a request builder for loading the SVG image as a PictureDrawable
            RequestBuilder<PictureDrawable> requestBuilder = GlideApp.with(context).as(PictureDrawable.class).listener(new SvgSoftwareLayerSetter());

            // Load the SVG image and set it in the ImageView
            requestBuilder.diskCacheStrategy(DiskCacheStrategy.DATA).load(imgUrl).into(new CustomTarget<PictureDrawable>(35, 35) {
                @Override
                public void onResourceReady(@NonNull PictureDrawable resource, @Nullable Transition<? super PictureDrawable> transition) {
                    view.setImageDrawable(resource); // Set the SVG image in the ImageView
                }

                @Override
                public void onLoadCleared(@Nullable Drawable placeholder) {
                    // Handle any cleanup if necessary when the image load is cleared
                }
            });
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Displays video statistics such as views, likes, category, and duration in a LinearLayout.
     *
     * @param context          The context for creating views.
     * @param videoCard        The VideoCard object containing the video details.
     * @param videoStatistics  The LinearLayout where the statistics will be displayed.
     */
    public static void showVideoStatistics(Context context, VideoCard videoCard, LinearLayout videoStatistics) {
        try {
            if (videoCard == null) {
                return;
            }
            videoStatistics.removeAllViews();

            // Show video views
            if (videoCard.getViews() > 0) {
                videoStatistics.addView(statisticsView(context, ContextCompat.getDrawable(context, R.drawable.icon_review), null, formatCounts(String.valueOf(videoCard.getViews())), "#ECF0F1"));
            }

            // Show Video likes
            if (!GlobalFuncs.checkString(videoCard.getLikes()).isEmpty() && Integer.parseInt(videoCard.getLikes()) > 0) {
                videoStatistics.addView(statisticsView(context, ContextCompat.getDrawable(context, R.drawable.icon_likes), null, formatCounts(videoCard.getLikes()), "#ECF0F1"));
            }

            // Show the category where the video belongs
            if (GlobalFuncs.hasValue(videoCard.getCategory())) {
                videoStatistics.addView(statisticsView(context, ContextCompat.getDrawable(context, R.drawable.icon_category), null, videoCard.getCategory(), "#ECF0F1"));
            } else {
                PlayList videoPlaylist = DataOrganizer.getVideoPlaylist(videoCard);
                if (videoPlaylist != null && GlobalFuncs.hasValue(videoPlaylist.getName())) {
                    videoStatistics.addView(statisticsView(context, ContextCompat.getDrawable(context, R.drawable.icon_category), null, videoPlaylist.getName(), "#ECF0F1"));
                }
            }


            // show the duration of the video
            if (videoCard.isIs_live_streaming()) {
                videoStatistics.addView(statisticsView(context, ContextCompat.getDrawable(context, R.drawable.icon_duration_video), null, "Live", "#ECF0F1"));
            } else {
                // show the duration of the video
                if (!GlobalFuncs.checkString(videoCard.getVideoDuration()).isEmpty() && Integer.parseInt(videoCard.getVideoDuration()) > 0) {
                    videoStatistics.addView(statisticsView(context, ContextCompat.getDrawable(context, R.drawable.icon_duration_video), null, GlobalFuncs.getDurationString(Integer.parseInt(videoCard.getVideoDuration()), false), "#ECF0F1"));
                }
            }

            try {
                // Show parental control
                if (videoCard.getParental_control() != null && videoCard.getParental_control().size() > 0) {
                    ParentalControl parentalControl = videoCard.getParental_control().get(0);
                    if (parentalControl != null) {
                        if (GlobalFuncs.hasValue(parentalControl.getDescription())) {
                            videoStatistics.addView(statisticsView(context, null, "https://cdn.castify.ai/files/app/parentControl.png", parentalControl.getDescription(), "#ffd700"));
                        } else {
                            if (GlobalFuncs.hasValue(parentalControl.getTitle())) {
                                videoStatistics.addView(statisticsView(context, null, "https://cdn.castify.ai/files/app/parentControl.png",  (parentalControl.getTitle()).replace("PG", "") + "+", "#ffd700"));
                            }
                        }
                    }
                }
            } catch (Exception e) {
                 logError(true,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
            }


            // Only show three view and if they 4 or more remove the trailing one
            if (videoStatistics.getChildCount() >= 4) {
                videoStatistics.removeViewAt(videoStatistics.getChildCount() - 1);
            }
        } catch (Exception e) {
             logError(true,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Creates a view that displays statistics with an icon and text.
     *
     * @param context  The context to use for creating views.
     * @param icon     The drawable icon to be displayed.
     * @param iconURL  The URL of the icon to be loaded, if icon is not provided.
     * @param value    The text value to be displayed.
     * @param color    The color of the text value.
     * @return A LinearLayout containing an ImageView and TextView with the provided statistics.
     */
    static View statisticsView(Context context, Drawable icon, String iconURL, String value, String color) {
        try {
            // Create and configure a TextView to display the value
            TextView textView = new TextView(context);
            textView.setText(value);
            textView.setTextColor(Color.parseColor(color));
            textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            textView.setMaxLines(1);

            // Set layout parameters for the TextView
            LinearLayout.LayoutParams textViewLayoutParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            textView.setLayoutParams(textViewLayoutParams);

            // Apply custom font styling to the TextView
            FontStyles.setFontArimoBold(-1, context, textView, false);

            // If the value is "Live", set the text color to red
            if (value.equals("Live")) {
                textView.setTextColor(Color.RED);
            }

            // Create and configure an ImageView to display the icon
            LinearLayout.LayoutParams imageViewLayoutParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            ImageView imageView = new ImageView(context);

            // Set the icon from the drawable if provided, otherwise load it from URL
            if (icon != null) {
                imageView.setImageDrawable(icon);
            }
            if (iconURL != null) {
                loadImage(iconURL, context, imageView);
            }

            // Configure the ImageView appearance
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imageViewLayoutParams.gravity = Gravity.CENTER;
            imageView.setLayoutParams(imageViewLayoutParams);
            imageView.setPaddingRelative(0, 0, 5, 0);
            imageView.setScaleType(ImageView.ScaleType.FIT_XY);

            // Set size parameters for the ImageView
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(30, 30);
            imageView.setLayoutParams(layoutParams);

            // Create a LinearLayout to hold both the ImageView and TextView
            LinearLayout.LayoutParams layoutLayoutParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            layoutLayoutParams.setMarginEnd(10);
            LinearLayout layout = new LinearLayout(context);
            layout.setLayoutParams(layoutLayoutParams);
            layout.setBackground(ContextCompat.getDrawable(context, R.drawable.corner_radius));
            layout.setOrientation(LinearLayout.HORIZONTAL);
            layout.addView(imageView);
            layout.addView(textView);
            layout.setGravity(Gravity.START);

            return layout;
        } catch (Exception e) {
            // Log the error in case of exception
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
        return null;
    }

    /**
     * Formats a count value into a human-readable string (e.g., "1.2K", "3M").
     *
     * @param counts The string representation of the count to be formatted.
     * @return The formatted count string.
     */
    private static String formatCounts(String counts) {
        try {
            // Parse the count and initialize formatting variables
            float count = Float.parseFloat(counts);
            DecimalFormat df = null;
            String noType = "";

            // Determine the appropriate format and unit based on the count value
            if (count >= 1000 && count < 10000) {
                count = count / 1000;
                df = new DecimalFormat("#.#");
                df.setRoundingMode(RoundingMode.DOWN);
                noType = "K";
            }
            if (count >= 10000 && count < 1000000) {
                count = count / 10000;
                df = new DecimalFormat("#");
                noType = "K";
            }
            if (count >= 1000000 && count < 10000000) {
                count = count / 1000000;
                df = new DecimalFormat("#.#");
                noType = "M";
            }
            if (count >= 10000000) {
                count = count / 10000000;
                df = new DecimalFormat("#");
                noType = "M";
            }

            // Return the formatted count string
            if (df != null) {
                df.setRoundingMode(RoundingMode.DOWN);
                return df.format(count) + noType;
            }

        } catch (Exception e) {
            // Log the error in case of exception
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
        return counts;
    }

    /**
     * Sets the details of a video carousel, including title, description, and images.
     *
     * @param context                  The context to use for creating views.
     * @param pageGraphics             The PageGraphics object containing style information.
     * @param videoCard                The VideoCard object containing video information.
     * @param duration                 The TextView to display the video duration.
     * @param title_text               The TextView to display the video title.
     * @param videoDescription         The TextView to display the video description.
     * @param card_image               The ImageView to display the video thumbnail.
     * @param parentalControlImgView   The ImageView to display the parental control image.
     * @param isEpg                    A variable argument indicating if it's an EPG view.
     */
    public static void setCarouselDetails(Context context, PageGraphics pageGraphics, VideoCard videoCard, TextView duration, TextView title_text, TextView videoDescription, ImageView card_image, ImageView parentalControlImgView, boolean...isEpg) {
        try {
            if (videoCard == null) {
                return;
            }

            // Set the video duration if available
            if (duration != null) {
                setVideoDurationTxt(duration, videoCard, false);
                FontStyles.setFontArimoBold(-1, context, duration, false);
            }

            // If the video is live streaming, update the duration text
            if (videoCard.isIs_live_streaming()) {
                setVideoDurationTxt(duration, videoCard, false);
            }

            // Load and set the video thumbnail image
            if (card_image != null) {
                GlobalFuncs.loadImage(videoCard.getThumbnail(), card_image.getContext(), card_image);
                card_image.setClipToOutline(true);
                if (isEpg.length > 0 && isEpg[0]) {
                    card_image.setBackground(null);
                } else {
                    card_image.setBackground(ContextCompat.getDrawable(context, R.drawable.carousel_image_corner_radius));
                }
            }

            // Set the video title text and color
            if (title_text != null) {
                title_text.setText(videoCard.getTitle());
                title_text.setTextColor(Color.parseColor(GlobalVars.graphics.getTextColor()));
                if (pageGraphics != null && pageGraphics.getText_color() != null && !pageGraphics.getText_color().isEmpty()) {
                    title_text.setTextColor(Color.parseColor(pageGraphics.getText_color()));
                }
//                FontStyles.setFontArimoBold(-1, context, title_text, false);
            }

            // Set the video description text
            if (videoDescription != null) {
                videoDescription.setText(videoCard.getDescription());
//                FontStyles.setFontArimoBold(-1, context, videoDescription, false);
            }

            // Load and set the parental control image if available
            if (videoCard.getParental_control() != null && !videoCard.getParental_control().isEmpty() && parentalControlImgView != null) {
                ParentalControl parentalControl = videoCard.getParental_control().get(0);
                GlobalFuncs.loadThumbnailImage(parentalControl.getImage(), context, parentalControlImgView);
            }
        } catch (Exception e) {
            // Log the error in case of exception
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Shares a video via an intent.
     *
     * @param context   The context to use for creating the share intent.
     * @param videoCard The VideoCard object containing video information.
     */
    public static void shareVideo(Context context, VideoCard videoCard) {
        try {
            // Create the video URL and set up the share intent
            String videoUrl = "https://" + GlobalVars.CHANNEL_HOST_URL + "/watch/" + videoCard.getId();
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, videoUrl);

            // Start the share activity
            context.startActivity(Intent.createChooser(shareIntent, "Share Video"));
        } catch (Exception e) {
            // Log the error in case of exception
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Styles a FadingEdgeLayout with specified length and bottom size.
     *
     * @param fadingEdgeLayout The FadingEdgeLayout to style.
     * @param length           The length of the fading edge.
     * @param bottomSize       The size of the bottom fading edge.
     */
    public static void styleFadingLayout(FadingEdgeLayout fadingEdgeLayout, int length, int bottomSize) {
        try {
            // Check if the FadingEdgeLayout is null
            if (fadingEdgeLayout == null) {
                return;
            }
            // Set the fading edges and lengths
            fadingEdgeLayout.setFadeEdges(false, true, true, false);
            fadingEdgeLayout.setFadingEdgeLength(length);
            fadingEdgeLayout.setFadeSizes(0, 0, bottomSize, 0);
            // Set the background color to black
            fadingEdgeLayout.setBackgroundColor(Color.BLACK);
        } catch (Exception e) {
            // Log the error in case of exception
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Sets up a HorizontalGridView with specific alignment and offsets.
     *
     * @param parent The parent ViewGroup containing the HorizontalGridView.
     * @param view   The HorizontalGridView to set up.
     */
    public static void setUpRowList(ViewGroup parent, HorizontalGridView view) {
        try {
            // Check if the HorizontalGridView is null
            if (view == null) {
                return;
            }
            // Set window alignment and offset parameters
            view.setWindowAlignment(BaseGridView.WINDOW_ALIGN_BOTH_EDGE);
            view.setWindowAlignmentOffsetPercent(0f);
            view.setItemAlignmentOffsetPercent(0f);
            view.setWindowAlignmentOffset(parent.getResources().getDimensionPixelSize(R.dimen.lb_browse_padding_start));
//            view.setWindowAlignmentOffset(parent.getResources().getDimensionPixelSize(5));
        } catch (Exception e) {
            // Log the error in case of exception
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Configures the status bar of the activity with a specified color.
     *
     * @param context The activity context to apply the status bar configuration.
     * @param color   The color to set for the status bar.
     */
    public static void configStatusBar(Activity context, int color) {
        try {
            // Get the window of the activity and set flags for no limits layout
            Window window = context.getWindow();
            window.setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);

            // Set the status bar color
            window.setStatusBarColor(color);
        } catch (Exception e) {
            // Log the error in case of exception
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
    }

    /**
     * Makes a TextView resizable by expanding or collapsing based on the max number of lines.
     *
     * @param tv          The TextView to make resizable.
     * @param maxLine     The maximum number of lines to display before expanding.
     * @param expandText  The text to show when the view is collapsed (e.g., "more").
     * @param color       The color of the expand/collapse text.
     */
    public static void makeTextViewResizable(final TextView tv, final int maxLine, final String expandText, String color) {
        try {
            // Post a runnable to the TextView's message queue to make it resizable
            tv.post(() -> {
                int lineCount = tv.getLineCount();

                // If there are lines to resize, proceed with the logic
                if (lineCount >= 1) {
                    // Store the original text in a tag if it's not already stored
                    if (tv.getTag() == null) {
                        tv.setTag(tv.getText());
                    }

                    // Get the ViewTreeObserver for the TextView to listen for global layout changes
                    ViewTreeObserver vto = tv.getViewTreeObserver();
                    vto.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {

                        @SuppressWarnings("deprecation")
                        @Override
                        public void onGlobalLayout() {
                            try {
                                // Initialize variables for text and line end index
                                String text;
                                int lineEndIndex;
                                ViewTreeObserver obs = tv.getViewTreeObserver();
                                obs.removeGlobalOnLayoutListener(this);

                                // Determine how many lines to display and where to truncate the text
                                if (maxLine == 0) {
                                    lineEndIndex = tv.getLayout().getLineEnd(0);
                                    text = tv.getText().subSequence(0, lineEndIndex - expandText.length() + 1) + " " + "<font color=\"#" + color + "\">" + expandText + "</font>";
                                } else if (maxLine > 0 && tv.getLineCount() >= maxLine) {
                                    lineEndIndex = tv.getLayout().getLineEnd(maxLine - 1);
                                    text = tv.getText().subSequence(0, lineEndIndex - expandText.length() + 1) + " " + "<font color=\"#" + color + "\">" + expandText + "</font>";
                                } else {
                                    lineEndIndex = tv.getLayout().getLineEnd(tv.getLayout().getLineCount() - 1);
                                    text = tv.getText().subSequence(0, lineEndIndex) + " " + "<font color=\"#" + color + "\">" + expandText + "</font>";
                                }

                                // Set the resized text with HTML formatting and enable link movement
                                tv.setText(Html.fromHtml(text));
                                tv.setMovementMethod(LinkMovementMethod.getInstance());
                            } catch (Exception e) {
                                // Log the error in case of exception
                                logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                            }
                        }
                    });
                }
            });
        } catch (Exception e) {
            // Log the error in case of exception
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
    }




    public static void logError(boolean sendBeacon, Method method, Exception e) {
       try {
           if (e == null && method != null) {
               return;
           }

           assert method != null;
           String methodName = method.getName();
           Log.e(methodName, "Error", e);
           if (!sendBeacon) {
               return;
           }
//           StringWriter sw = new StringWriter();
//           PrintWriter pw = new PrintWriter(sw);
//           String sStackTrace = String.valueOf(sw); // stack trace as a string
//           String beaconURL = GlobalFuncs.setMacros(GlobalVars.beaconModel.getUrl_video(), null, null, GlobalVars.ERROR);
//           beaconURL = replaceString(beaconURL, "[EVENT_VALUE]", sStackTrace);
       } catch (Exception exception) {
           Log.e("Error", "Error", exception);
       }
    }

    public static void resetGlobalVarContainers() {
        try {
            playList.clear();
            typeContainers.clear();
            allPlaylists.clear();
            typeCategories.clear();
            videos.clear();
            allVideoCategories.clear();
            videos.clear();
            menus.clear();
            allVideos.clear();
            pages.clear();
        } catch (Exception e) {
             GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }


    /**
     * Sets the logic data such as device data and geo data from logic url request response
     */
    public static void setLogicData() {
        if (logicData == null) {
            return;
        }
        Gson gson = new GsonBuilder().excludeFieldsWithModifiers(Modifier.STATIC).create();
        // set the device data
        try {
            JsonObject deviceDataObj = logicData.getAsJsonObject("requestData").getAsJsonObject("deviceData");
            JsonObject uaData = deviceDataObj.getAsJsonObject("uaData");
            deviceData = gson.fromJson(String.valueOf(uaData), DeviceData.class);
            deviceData.setIp(String.valueOf(deviceDataObj.get("ip").getAsString()));
            if (deviceDataObj.get("deviceIfa") != null) {
                deviceData.setDeviceIfa(String.valueOf(deviceDataObj.get("deviceIfa").getAsString()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }


        // set the geo data
        try {
            JsonObject geoDataObj = logicData.getAsJsonObject("requestData").getAsJsonObject("geoData");
            if (geoDataObj != null) {
                JsonObject connectionTypeGeoData = geoDataObj.getAsJsonObject("connectionTypeGeoData");
                if (connectionTypeGeoData != null) {
                    geoData.setConnectionType(String.valueOf(connectionTypeGeoData.get("connectionType").getAsString()));
                }

                JsonObject cityGeoData = geoDataObj.getAsJsonObject("cityGeoData");
                if (cityGeoData != null) {
                    geoData = gson.fromJson(String.valueOf(cityGeoData), GeoData.class);
                }

                JsonObject ispGeoData = geoDataObj.getAsJsonObject("ispGeoData");
                if (ispGeoData !=null) {
                    geoData.setIspId(String.valueOf(ispGeoData.get("ispId").getAsString()));
                    geoData.setIspName(String.valueOf(ispGeoData.get("ispName").getAsString()));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Get the feed data related with the user's location
     */

    public static String getUserCountryContentFeed() {
        String content_feed_url;

        if (logicData == null || GlobalVars.manifestModel == null ) {
            return null;
        }
        content_feed_url = GlobalVars.manifestModel.getContent_feed_url();

        try {
            if (geoData == null || geoData.getCountryIsoCode() == null || GlobalVars.manifestModel.getMulti_geo_content() == null) {
                return content_feed_url;
            }
            JsonObject country = GlobalVars.manifestModel.getMulti_geo_content().getAsJsonObject(geoData.getCountryIsoCode());
            if (country == null || country.isJsonNull()) {
                country = GlobalVars.manifestModel.getMulti_geo_content().getAsJsonObject("all");
            }
            content_feed_url = String.valueOf(country.get("content_feed_url").getAsString());
        } catch (Exception e) {

            GlobalFuncs.logError(false,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);         }
        return content_feed_url;
    }

    public static boolean isNotFTV() {
        return true;//channelInfo.getFamily_hash() == null || channelInfo.getFamily_hash().isEmpty() ||  !channelInfo.getFamily_hash().equals("4fpgggl6py");
    }



    public static String cleanString(String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        s = s.replaceAll("\\s", "");
        return s;
    }



    public static AppGraphics configureGraphics(AppGraphics parentGraphic, AppGraphics childGraphic) {
        try {
            if ( childGraphic == null) {
                return parentGraphic;
            }


            // Set menu graphics
            if(!hasValue(childGraphic.getTop_image_close_menu()) && hasValue(parentGraphic.getTop_image_close_menu())) {
                childGraphic.setTop_image_close_menu(parentGraphic.getAppLogo());
            }

            if(!hasValue(childGraphic.getTop_image_open_menu()) && hasValue(parentGraphic.getTop_image_open_menu())) {
                childGraphic.setTop_image_open_menu(parentGraphic.getAppLogo());
            }
            if(!hasValue(childGraphic.getBottom_image_close_menu()) && hasValue(parentGraphic.getBottom_image_close_menu())) {
                childGraphic.setBottom_image_close_menu(parentGraphic.getWatermark_image());
            }


            if(!hasValue(childGraphic.getMenu_background_color()) && hasValue(parentGraphic.getMenu_background_color())) {
                childGraphic.setMenu_background_color(parentGraphic.getBackground_color());
            }
            if(!hasValue(childGraphic.getMenu_background_opacity()) && hasValue(parentGraphic.getMenu_background_opacity())) {
                childGraphic.setMenu_background_opacity(parentGraphic.getMenu_background_opacity());
            }
            if(!hasValue(childGraphic.getMenu_text_color()) && hasValue(parentGraphic.getTextColor())) {
                childGraphic.setMenu_text_color(parentGraphic.getTextColor());
            }
            if(!hasValue(childGraphic.getMenu_text_color_hover()) && hasValue(parentGraphic.getMainColor())) {
                childGraphic.setMenu_text_color_hover(parentGraphic.getMainColor());
            }


            if(!hasValue(childGraphic.getMenu_text_color_hover()) && hasValue(parentGraphic.getMainColor())) {
                childGraphic.setMenu_text_color_hover(parentGraphic.getMainColor());
            }

            if(!hasValue(childGraphic.getMenu_text_color_selected()) && hasValue(parentGraphic.getMainColor())) {
                childGraphic.setMenu_text_color_selected(parentGraphic.getMainColor());
            }


            // set categories graphics
            if(!hasValue(childGraphic.getActive_color()) && hasValue(parentGraphic.getMenu_text_color_hover())) {
                childGraphic.setActive_color(parentGraphic.getMenu_text_color_hover());
            }


            if(!hasValue(childGraphic.getBackgroundImg()) && hasValue(parentGraphic.getBackgroundImg())) {
                childGraphic.setBackgroundImg(parentGraphic.getBackgroundImg());
            }


            if(!hasValue(childGraphic.getBackground_color()) && hasValue(parentGraphic.getMenu_background_color())) {
                childGraphic.setBackground_color(parentGraphic.getMenu_background_color());
            }


            if(!hasValue(childGraphic.getText_color()) && hasValue(parentGraphic.getMenu_text_color())) {
                childGraphic.setTextColor(parentGraphic.getMenu_text_color());
            }


            if(!hasValue(childGraphic.getSelected_color()) && hasValue(parentGraphic.getMenu_text_color_selected())) {
                childGraphic.setSelected_color(parentGraphic.getMenu_text_color_selected());
            }


            if(!hasValue(childGraphic.getRound_image()) && hasValue(parentGraphic.getRound_image())) {
                childGraphic.setRound_image(parentGraphic.getRound_image());
            }

        } catch (Exception e) {
             logError(true,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }

        return childGraphic;
    }

    public static void setPageBg(Context context, View view, PageModel pageModel) {
        GlobalFuncs.setBackground(context, view, null, getPageBg(pageModel));
    }

    public static String getPageBg( PageModel pageModel) {
        String imageUrl = graphics != null ? graphics.getBackgroundImg() : null;
        if (pageModel != null && hasValue(pageModel.getPage_background_image())) {
            imageUrl = pageModel.getPage_background_image();
        }
        return imageUrl;
    }


    public static String setConstantMacros(String url) {
       try {
           if (url == null) {
               return "";
           }

//        for (Map.Entry<String, String> macro: constantMacros.entrySet()){
//            url = replaceString(url, String.format("[%s]", macro.getKey()), cleanMacro(macro.getKey()));
//        }
           url = replaceString(url, "[SESSION_ID]", cleanMacro(sessionId));
           url = replaceString(url, "[BRAND_NAME]", graphics == null ? "Null" : cleanMacro(graphics.getBrandName()));
           url = replaceString(url, "[APP_NAME]", graphics == null ? "Null" : cleanMacro(graphics.getAppName()));
           url = replaceString(url, "[CHANNEL_HASH]", channelInfo == null ? "Null" : cleanMacro(channelInfo.getHash()));
           url = replaceString(url, "[PUBLISHER_ID]", channelInfo == null ? "Null" : cleanMacro(channelInfo.getPub_id()));
           url = replaceString(url, "[APP_BUNDLE]", channelInfo == null ? "Null" : cleanMacro(channelInfo.getApp_bundle()));
           url = replaceString(url, "[APP_ID]", channelInfo == null ? "Null" : cleanMacro(channelInfo.getApp_id()));
           url = replaceString(url, "[VAST_ID]", adModel == null ? "Null" : cleanMacro(adModel.getVastID()));
           url = replaceString(url, "[PLAYER_ID]", "Exoplayer");

           url = replaceString(url, "[EXTERNAL_IP]", cleanMacro(EXTERNAL_IP));
           url = replaceString(url, "[REQ_IP]", cleanMacro(EXTERNAL_IP));
           url = replaceString(url, "[APP_VERSION]", cleanMacro(APP_VERSION));
           url = replaceString(url, "[PLATFORM]", cleanMacro(PLATFORM));
           url = replaceString(url, "[DEVICE_INFO]", cleanMacro(DEVICE_INFO));
           url = replaceString(url, "[USER_AGENT]", cleanMacro(deviceData.getUserAgent()));
           url = replaceString(url, "[USER_ID]", cleanMacro(null));
           url = replaceString(url, "[DEVICE_ID]", cleanMacro(DEVICE_ID));
           url = replaceString(url, "[IDFA]", cleanMacro(IDFA));
           url = replaceString(url, "[IFA]", cleanMacro(IDFA));
           url = replaceString(url, "[IFA_TYPE]", cleanMacro(IFA_TYPE));
           url = replaceString(url, "[ADS_TRACKING]", cleanMacro(String.valueOf(ADS_TRACKING)));
           url = replaceString(url, "[ADS_TRACKING_NUM]", String.valueOf(ADS_TRACKING != null ? 1 : 0));
           url = replaceString(url, "[COUNTRY]", cleanMacro(COUNTRY));
           url = replaceString(url, "[LANGUAGE]", cleanMacro(LANGUAGE));
           url = replaceString(url, "[DEFAULT_LANGUAGE]", cleanMacro(LANGUAGE));
           url = replaceString(url, "[WIDTH]", cleanMacro(String.valueOf(WIDTH)));
           url = replaceString(url, "[HEIGHT]", cleanMacro(String.valueOf(HEIGHT)));
           url = replaceString(url, "[MAC_ADDRESS]", cleanMacro(M_ADDRESS));

           url = replaceString(url, "[DEVICE_TYPE]", cleanMacro(deviceData.getDeviceType()));
           url = replaceString(url, "[OS_NAME]", cleanMacro(deviceData.getOsName()));
           url = replaceString(url, "[UA_FAMILY]", cleanMacro(deviceData.getUaFamily()));
           url = replaceString(url, "[OS_FAMILY]", cleanMacro(deviceData.getOsFamily()));
           url = replaceString(url, "[COUNTRY]", cleanMacro(geoData.getCountryIsoCode()));
           url = replaceString(url, "[CITY]", cleanMacro(geoData.getCity()));
           url = replaceString(url, "[ISP]", cleanMacro(geoData.getIspName()));
           url = replaceString(url, "[CARRIER_ID]", cleanMacro(geoData.getIspId()));
           url = replaceString(url, "[CONNECTION_TYPE]", cleanMacro(geoData.getConnectionType()));
           url = replaceString(url, "[REGION]", cleanMacro(geoData.getRegion()));
           url = replaceString(url, "[CARRIER_ID]", cleanMacro(geoData.getIspId()));
           url = replaceString(url, "[ADMANAGER_ID]", cleanMacro(IFA_TYPE));
           url = replaceString(url, "[USER_LAT]", cleanMacro(constantMacros.get("USER_LAT")));
           url = replaceString(url, "[USER_LON]", cleanMacro(constantMacros.get("USER_LON")));


           url = replaceString(url, " ", "%20");

       }catch (Exception e) {
           logError(true,  Objects.requireNonNull(new Object() {
           }.getClass().getEnclosingMethod()), e);
       }
        return url;
    }

    public static String setMacros(String url, VideoCard videoCard, PageModel pageModel, String eventID) {
        if (url == null || url.isEmpty()) {
            return "";
        }

        String TIMESTAMP = null;

        try {
            SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
            Date date = new Date();
            TIMESTAMP = formatter.format(date);
        } catch (Exception e) {
            logError(true,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        String REQUEST_ID = String.valueOf((int) (Math.random() * (100000000 - 1000000 + 1) + 1000000)); // get random request id
        String CACHEBUSTER = String.valueOf((int) (Math.random() * (100000000 - 1000000 + 1) + 1000000)); // get random category



        url = replaceString(url, "[TIMESTAMP]", cleanMacro(TIMESTAMP));
        url = replaceString(url, "[CACHEBUSTER]", cleanMacro(CACHEBUSTER));
        url = replaceString(url, "[PAGE_ID]", pageModel == null ? defaultMacro : cleanMacro(String.valueOf(pageModel.getPage_id())));
        url = replaceString(url, "[REQUEST_ID]", cleanMacro(REQUEST_ID));
        url = replaceString(url, "[VIDEO_TITLE]", videoCard == null ? defaultMacro : cleanMacro(videoCard.getTitle()));
        url = replaceString(url, "[CATEGORY_ID]", videoCard == null ? defaultMacro : cleanMacro(videoCard.getId()));
        url = replaceString(url, "[PLACEMENT_ID]", videoCard == null ? defaultMacro : cleanMacro(videoCard.getId()));
        url = replaceString(url, "[CAROUSEL_ID]", videoCard == null ? defaultMacro : cleanMacro(videoCard.getId()));
        url = replaceString(url, "[VIDEO_CONTENT_ID]", videoCard == null ? defaultMacro : cleanMacro(videoCard.getId()));
        url = replaceString(url, "[VIDEO_TRG_SEC]", videoCard == null ? defaultMacro : cleanMacro(String.valueOf(videoCard.getCurrentPlayPosition())));
        url = replaceString(url, "[VIDEO_CONTENT_TRIGGER_SECONDS]", videoCard == null ? defaultMacro : cleanMacro(String.valueOf(videoCard.getCurrentPlayPosition())));
        url = replaceString(url, "[EVENT_ID]", cleanMacro(eventID));

        url = replaceString(url, "[START_DATETIME]", videoCard == null ? defaultMacro : cleanMacro(videoCard.getEpgStartTime()));
        url = replaceString(url, "[END_DATETIME]", videoCard == null ? defaultMacro : cleanMacro(videoCard.getEpgEndTime()));
        url = replaceString(url, "[CONTENT_SESSION_ID]", videoCard == null ? defaultMacro : cleanMacro(videoCard.getContentSessionID()));
        url = replaceString(url, "[TCF]", videoCard == null ? defaultMacro : cleanMacro(GlobalVars.TCF));
//        url = replaceString(url,"[IAB_CATEGORIES]",videoCard == null ? defaultMacro : checkMacro(String.valueOf(videoCard.getCurrentPlayPosition())));
        url = replaceString(url, " ", "%20");
        return url;
    }

    static String replaceString(String initial, String whatToReplace, String replacement) {
        try {
            initial = initial.replace(whatToReplace, replacement);
            return initial;
        } catch (Exception e) {
            logError(true,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return initial;
    }

    public static String cleanMacro(String macro) {
        return macro != null && !macro.isEmpty() ? macro : defaultMacro;
    }

    public static void buildConstantMacros() {

        constantMacros.put( "SESSION_ID", cleanMacro(sessionId));
        constantMacros.put( "BRAND_NAME", graphics == null ? "Null" : cleanMacro(graphics.getBrandName()));
        constantMacros.put( "APP_NAME", graphics == null ? "Null" : cleanMacro(graphics.getAppName()));
        constantMacros.put( "CHANNEL_HASH", channelInfo == null ? "Null" : cleanMacro(channelInfo.getHash()));
        constantMacros.put( "PUBLISHER_ID", channelInfo == null ? "Null" : cleanMacro(channelInfo.getPub_id()));
        constantMacros.put( "APP_ID", channelInfo == null ? "Null" : cleanMacro(channelInfo.getApp_id()));
        constantMacros.put( "VAST_ID", adModel == null ? "Null" : cleanMacro(adModel.getVastID()));
        constantMacros.put( "CHANNEL_ID", adModel == null ? "Null" : cleanMacro(channelInfo.getApp_id()));
        constantMacros.put( "APP_BUNDLE", adModel == null ? "Null" : cleanMacro(channelInfo.getApp_bundle()));

        constantMacros.put( "INTERNAL_IP", cleanMacro(INTERNAL_IP));
        constantMacros.put( "EXTERNAL_IP", cleanMacro(EXTERNAL_IP));
        constantMacros.put( "REQ_IP", cleanMacro(EXTERNAL_IP));
        constantMacros.put( "APP_VERSION", cleanMacro(APP_VERSION));
        constantMacros.put( "PLATFORM", cleanMacro(PLATFORM));
        constantMacros.put( "USER_AGENT", cleanMacro(deviceData.getUserAgent()));
        constantMacros.put( "USER_ID", cleanMacro(null));
        constantMacros.put( "DEVICE_ID", cleanMacro(DEVICE_ID));
        constantMacros.put( "IFA_TYPE", cleanMacro(IFA_TYPE));
        constantMacros.put( "ADS_TRACKING", cleanMacro(String.valueOf(ADS_TRACKING)));
        constantMacros.put( "ADS_TRACKING_NUM", String.valueOf(ADS_TRACKING != null ? 1 : 0));
        constantMacros.put( "LANGUAGE", cleanMacro(LANGUAGE));
        constantMacros.put( "DEFAULT_LANGUAGE", cleanMacro(LANGUAGE));
        constantMacros.put( "WIDTH", cleanMacro(String.valueOf(WIDTH)));
        constantMacros.put( "HEIGHT", cleanMacro(String.valueOf(HEIGHT)));
        constantMacros.put( "MAC_ADDRESS", cleanMacro(M_ADDRESS));
        constantMacros.put( "USER_DEVICE_ID", cleanMacro(M_ADDRESS));
        constantMacros.put( "APP_VER", cleanMacro(APP_VERSION));
        constantMacros.put( "ADMANAGER_ID", cleanMacro(IFA_TYPE));

        constantMacros.put( "SUPPLY_ID", "1079");
        constantMacros.put( "APP_CATGORY", "NoCat");
        constantMacros.put( "APP_CATEGORY", "NoCat");
        constantMacros.put( "PLAYER_TYPE", "Exoplayer");
        constantMacros.put( "PLAYER_ID", "Exoplayer");
        constantMacros.put( "RAW_DATA_SOURCE", "oo_ctv");

        constantMacros.put( "DEVICE_TYPE", deviceData.getDeviceType());
        if (deviceData != null) {
            constantMacros.put( "OS_NAME", cleanMacro(deviceData.getOsName()));
            constantMacros.put( "UA_FAMILY", cleanMacro(deviceData.getUaFamily()));
            constantMacros.put( "OS_FAMILY", cleanMacro(deviceData.getOsFamily()));
            constantMacros.put( "IDFA", cleanMacro(deviceData.getDeviceIfa()));
            constantMacros.put( "IFA", cleanMacro(deviceData.getDeviceIfa()));
        }


        constantMacros.put( "USER_CITY", cleanMacro(geoData.getCity()));
        constantMacros.put( "USER_CITYGEONAMEID", cleanMacro(geoData.getCityGeoNameId()));
        constantMacros.put( "USER_COUNTRYISOCODE", cleanMacro(geoData.getCountryIsoCode()));
        constantMacros.put( "USER_COUNTRYNAME", cleanMacro(geoData.getCountryName()));
        constantMacros.put( "USER_REGIONNAME", cleanMacro(geoData.getRegionName()));
        constantMacros.put( "USER_REGION", cleanMacro(geoData.getRegion()));
        constantMacros.put( "USER_LON", cleanMacro(String.valueOf(geoData.getLon())));
        constantMacros.put( "USER_LAT", cleanMacro(String.valueOf(geoData.getLat())));
        constantMacros.put( "USER_TIMEZONE", cleanMacro(geoData.getTimeZone()));
        constantMacros.put( "USER_CONTINENTCODE", cleanMacro(geoData.getContinentCode()));
        constantMacros.put( "USER_CONNCTIONTYPE", cleanMacro(geoData.getConnectionType()));
        constantMacros.put( "USER_ISP_ID", cleanMacro(geoData.getIspId()));
        constantMacros.put( "USER_ISP_NAME", cleanMacro(geoData.getIspName()));

        constantMacros.put( "DEVICE_INFO", String.valueOf(logicData.getAsJsonObject("requestData").getAsJsonObject("deviceData")));

    }


    public static Map<String, String>  buildMacros( VideoCard videoCard, PageModel pageModel, String eventID) {
        Map<String, String> dynamicMacros = new HashMap<>();
        DateTime currentTime = new DateTime(DateTimeZone.UTC);
        String REQUEST_ID = String.valueOf((int) (Math.random() * (100000000 - 1000000 + 1) + 1000000)); // get random request id
        String CACHEBUSTER = String.valueOf((int) (Math.random() * (100000000 - 1000000 + 1) + 1000000));// get random category

        dynamicMacros.put( "TIMESTAMP", String.valueOf(currentTime));
        dynamicMacros.put( "CACHEBUSTER", cleanMacro(CACHEBUSTER));
        dynamicMacros.put( "REQUEST_ID", cleanMacro(REQUEST_ID));
        dynamicMacros.put( "EVENT", eventID);
        dynamicMacros.put( "EVENT_VALUE", beaconEvents.get(eventID));

        if ( videoCard != null ) {
            if (eventID.equals(START_VIDE0)) {
                if (videoCard.getCurrentPlayPosition() < 0) {
                    videoCard.setCurrentPlayPosition(0);
                }

                // Since start video is also sent at the video_end beacon, set the timestamp as the start time as ell
                dynamicMacros.put( "START_DATETIME", cleanMacro(videoCard.getContentStartTime()));
                dynamicMacros.put( "END_DATETIME", null);
            }

            if (eventID.equals(VIDEO_END)) {
                dynamicMacros.put( "START_DATETIME", null);
                dynamicMacros.put( "END_DATETIME", cleanMacro(videoCard.getContentEndTime()));
            }


            PlayList videoPlaylist = DataOrganizer.getVideoPlaylist(videoCard);
            PlayList videoCategory = DataOrganizer.getPlaylistCategory(videoPlaylist);
            if (pageModel == null ) {
                pageModel = DataOrganizer.getPageModel(videoCard, videoPlaylist);
            }

            dynamicMacros.put( "VIDEO_TITLE",  cleanMacro(videoCard.getTitle()));
            dynamicMacros.put( "PLACEMENT_ID",  cleanMacro(videoCard.getId()));
            dynamicMacros.put( "VIDEO_CONTENT_ID",  cleanMacro(videoCard.getId()));
            dynamicMacros.put( "VIDEO_TRG_SEC",  cleanMacro(String.valueOf(videoCard.getCurrentPlayPosition())));
            dynamicMacros.put( "VIDEO_CONTENT_TRIGGER_SECONDS",  cleanMacro(String.valueOf(videoCard.getCurrentPlayPosition())));
            dynamicMacros.put( "PAGE_ID", pageModel == null ? defaultMacro : cleanMacro(String.valueOf(pageModel.getPage_id())));
            dynamicMacros.put( "CONTENT_SESSION_ID",  cleanMacro(videoCard.getContentSessionID()));
            dynamicMacros.put("CAROUSEL_ID", videoPlaylist == null ? defaultMacro : cleanMacro(videoPlaylist.getEntity_id()));
            dynamicMacros.put("PLAYLIST_ID", videoPlaylist == null ? defaultMacro : cleanMacro(videoPlaylist.getEntity_id()));
            dynamicMacros.put("CATEGORY_ID", videoCategory == null ? defaultMacro : cleanMacro(videoCategory.getEntity_id()));
        }
        dynamicMacros.putAll(constantMacros);
        return dynamicMacros;
    }




    public static int getColorWithOpacity(String hexCode, int opacityPercentage) {
        hexCode = hexCode.replace("#", "");
        String percentage = "";
        switch (opacityPercentage) {
            case 100:
                percentage = "FF";
                break;
            case 95:
                percentage = "F2";
                break;
            case 90:
                percentage = "E6";
                break;
            case 85:
                percentage = "D9";
                break;
            case 80:
                percentage = "CC";
                break;
            case 75:
                percentage = "BF";
                break;
            case 70:
                percentage = "B3";
                break;
            case 65:
                percentage = "A6";
                break;
            case 60:
                percentage = "99";
                break;
            case 55:
                percentage = "8C";
                break;
            case 50:
                percentage = "80";
                break;
            case 45:
                percentage = "73";
                break;
            case 40:
                percentage = "66";
                break;
            case 35:
                percentage = "59";
                break;
            case 30:
                percentage = "4D";
                break;
            case 25:
                percentage = "40";
                break;
            case 20:
                percentage = "33";
                break;
            case 15:
                percentage = "26";
                break;
            case 10:
                percentage = "1A";
                break;
            case 5:
                percentage = "0D";
                break;

        }
        hexCode = "#" + percentage + hexCode;
        hexCode = hexCode.toLowerCase();
        return Color.parseColor(hexCode);
    }

    public static int getOrientation(Context context, boolean isPortrait) {
        if (isPortrait) {
            return Configuration.ORIENTATION_PORTRAIT;
        }
        return Configuration.ORIENTATION_LANDSCAPE;
    }

    public static boolean isPortraitOrientation(Context context) {
       return context.getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE;
    }



    public static void focusToView(View originKey, View viewToFocus, int keyDirection, View...viewToHide) {
        originKey.setOnKeyListener((view, i, keyEvent) -> {
            if (keyEvent.getAction() == KeyEvent.ACTION_DOWN && i == keyDirection) {
                if (viewToFocus != null) {
                    viewToFocus.requestFocus();
                    if (viewToHide != null && viewToHide.length > 0) {
                        viewToHide[0].setVisibility(View.GONE);
                    }
                    return true;
                } else {
                    originKey.requestFocus();
                    return true;
                }
            }
            return false;
        });
    }

    public static MediaItem.SubtitleConfiguration buildSubtitleConfig(VideoCard videoCard) {
        if (videoCard.getCaptions() == null || videoCard.getCaptions().size() == 0){
            return null;
        }

        for (VideoCaption videoCaption :videoCard.getCaptions()) {
            return new MediaItem.SubtitleConfiguration.Builder(
                    Uri.parse(videoCaption.getSrc()))
                    .setMimeType(MimeTypes.TEXT_VTT)
//                    .setLabel(videoCaption.getLabel())
                    .setLanguage(videoCaption.getSrclang())
                    .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                    .build();
        }
        return null;
    }

    public static Drawable drawableFromUrl(String url)  {
        try {
            Bitmap x;

            HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
            connection.connect();
            InputStream input = connection.getInputStream();

            x = BitmapFactory.decodeStream(input);
            return new BitmapDrawable(Resources.getSystem(), x);
        }catch (Exception e) {
            logError(true,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return  null;
    }

    public static String getAppName(Context context) {
        return context.getResources().getString(R.string.app_name);
    }

    public static String getScreenName(Context context) {
        return context.getClass().getName();
    }


    public static void runOnNewThread(Runnable runnable) {
        new Thread(runnable).start();
    }

    public static void toast(Context context, String msg) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();

    }



    public static int genRandomNum(int max, int min) {
        return (int)Math.floor(Math.random()*(max-min+1)+min);
    }

    public static long convertToSec(String time) {
        String[] timeSplit = time.split(":");
        return Long.parseLong(timeSplit[0]) * 60 * 60 +  Long.parseLong(timeSplit[1]) * 60 + Long.parseLong(timeSplit[2]);
    }


    public static void showConsent(Context ctx) {
        try {
            BannerSettings bannerSettings = new BannerSettings();
            UsercentricsBanner banner = new UsercentricsBanner(ctx, bannerSettings);
            banner.showFirstLayer((userCentricsConsentUserResponse) -> {
                return Unit.INSTANCE;
            });
        } catch (Exception e) {
            logError(true,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }

    public static  void setPlayPauseFocus(ImageButton imageButton) {
        int hoverColor = GlobalFuncs.getColorWithOpacity(menuBar.getMenu_text_color_hover(), 0);
        int textColor = GlobalFuncs.getColorWithOpacity(menuBar.getMenu_text_color(), 0);

        imageButton.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                DrawableCompat.setTint(imageButton.getDrawable(), hoverColor);
            } else {
                DrawableCompat.setTint(imageButton.getDrawable(), textColor);
            }
        });
    }

    public static void hideKeyboard(Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        //Find the currently focused view, so we can grab the correct window token from it.
        View view = activity.getCurrentFocus();
        //If no view currently has focus, create a new one, just so we can grab a window token from it
        if (view == null) {
            view = new View(activity);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    public static void getCastOptions(Context context, Runnable castPlayFun, Runnable playDeviceFunc, Runnable playListFunc) {
        try {
            ((Activity) context).runOnUiThread(() -> {
                Dialog dialog = new Dialog(context);
                dialog.setContentView(R.layout.play_cast_dialog);
                Button castPlayHolder = dialog.findViewById(R.id.castPlayHolder);
                Button devicePlayHolder = dialog.findViewById(R.id.devicePlayHolder);
//                Button playListAddHolder = dialog.findViewById(R.id.playListAddHolder);
                if (castPlayFun == null) {
                    castPlayHolder.setVisibility(View.GONE);
                }

                if (castPlayFun == null) {
                    devicePlayHolder.setVisibility(View.GONE);
                }

//                if (castPlayFun == null) {
//                    playListAddHolder.setVisibility(View.GONE);
//                }

                castPlayHolder.setOnClickListener(view -> {
                    dialog.dismiss();
                    assert castPlayFun != null;
                    castPlayFun.run();
                });

                devicePlayHolder.setOnClickListener(view -> {
                    dialog.dismiss();
                    playDeviceFunc.run();
                });

//                playListAddHolder.setOnClickListener(view -> {
//                    playDeviceFunc.run();
//                });

                try {
                    if (((Activity) context).isFinishing()) {
                        return;
                    }
                } catch (Exception ignored) {
                }

                dialog.show();

            });
        } catch (Exception e) {
            logError(true,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }

    }


    public static void restartApp(Context context){
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            System.exit(0); // Ensures the app restarts cleanly
        }
    }



    public static List<VideoCard> getRandomVideos(List<VideoCard> playlistVideos, int count) {
        Random random = new Random();
        Set<Integer> selectedIndices = new HashSet<>();
        List<VideoCard> randomVideos = new ArrayList<>();

        while (selectedIndices.size() < Math.min(count, playlistVideos.size())) {
            int randomIndex = random.nextInt(playlistVideos.size());
            if (selectedIndices.add(randomIndex)) { // Add index if it's not already in the set
                randomVideos.add(playlistVideos.get(randomIndex));
            }
        }

        return randomVideos;
    }

    public static <K, V> Map.Entry<K, V> getRandomEntry(Map<K, V> map) {
        if (map == null || map.isEmpty()) return null;

        List<Map.Entry<K, V>> entryList = new ArrayList<>(map.entrySet());
        Random random = new Random();
        int randomIndex = random.nextInt(entryList.size());

        return entryList.get(randomIndex);
    }


    public  static  void keepScreenOn( Activity activity, boolean keepOn) {
        GlobalVars.keepScreenOn = keepOn;
        if (keepOn) {
            activity.onUserInteraction();
            activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

    }

    public static Activity getActivityFromContext(Context context) {
        if (context instanceof Activity) {
            return (Activity) context;
        } else if (context instanceof ContextWrapper) {
            return getActivityFromContext(((ContextWrapper) context).getBaseContext());
        }
        return null; // Return null if no Activity is found
    }

    public static String formatStrings(String str) {
            // Split the string by "_"
            String[] parts = str.split("_");
            StringBuilder formattedString = new StringBuilder();

            for (int i = 0; i < parts.length; i++) {
                // Capitalize the first letter of each part and append
                formattedString.append(parts[i].substring(0, 1).toUpperCase())
                        .append(parts[i].substring(1).toLowerCase());

                // Add a space between words (but not after the last word)
                if (i < parts.length - 1) {
                    formattedString.append(" ");
                }
            }

        return formattedString.toString();
    }

    public static void clearKeyListenerForItem(Presenter.ViewHolder itemViewHolder) {
        if (itemViewHolder != null && itemViewHolder.view != null) {
            itemViewHolder.view.setOnKeyListener(null);
        }
    }



    public static void parseJSON(String json) {
        Gson gson = new Gson();

        Type mapType = new TypeToken<HashMap<String, List<VideoCard>>>(){}.getType();
        GlobalVars.categoryMap = gson.fromJson(json, mapType);

        // Log category names
        for (String category : GlobalVars.categoryMap.keySet()) {
            Log.d("CATEGORY", "Category: " + category + " | Videos: " + GlobalVars.categoryMap.get(category).size());
        }
    }

    public  static  List<VideoCard> getAllVideos() {
        List<VideoCard> allVideos = new ArrayList<>();
        try {
            for (PlayList homePlaylist : GlobalVars.homePlaylists) {
                if (homePlaylist.getVideos() != null && !homePlaylist.getVideos().isEmpty()) {
                    allVideos.addAll(homePlaylist.getVideos());
                }
            }

            for (List<VideoCard> videos : GlobalVars.categoriesVideos.values()) {
                if (!videos.isEmpty()) {
                    allVideos.addAll(videos);
                }
            }
        } catch (Exception e) {
            // Log the error with method details if an exception occurs
            logError(true, Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return allVideos;
    }
}


