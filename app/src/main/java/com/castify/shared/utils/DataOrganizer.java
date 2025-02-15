package com.castify.shared.utils;

import static com.castify.shared.utils.GlobalFuncs.logError;
import static com.castify.shared.utils.GlobalFuncs.setConstantMacros;
import static com.castify.shared.utils.GlobalVars.BEACON_url;
import static com.castify.shared.utils.GlobalVars.adModel;
import static com.castify.shared.utils.GlobalVars.allPages;
import static com.castify.shared.utils.GlobalVars.allPlaylists;
import static com.castify.shared.utils.GlobalVars.allVideos;
import static com.castify.shared.utils.GlobalVars.beaconModel;
import static com.castify.shared.utils.GlobalVars.channelInfo;
import static com.castify.shared.utils.GlobalVars.contents;
import static com.castify.shared.utils.GlobalVars.feedMainData;
import static com.castify.shared.utils.GlobalVars.geoData;
import static com.castify.shared.utils.GlobalVars.graphics;
import static com.castify.shared.utils.GlobalVars.jsonVersion;
import static com.castify.shared.utils.GlobalVars.manifestModel;
import static com.castify.shared.utils.GlobalVars.menuBar;
import static com.castify.shared.utils.GlobalVars.menus;
import static com.castify.shared.utils.GlobalVars.myListEnabled;
import static com.castify.shared.utils.GlobalVars.playlist;
import static com.castify.shared.utils.GlobalVars.recentVideosIds;
import static com.castify.shared.utils.GlobalVars.showMenu;
import static com.castify.shared.utils.GlobalVars.typeCategories;
import static com.castify.shared.utils.GlobalVars.typeContainers;
import static com.castify.shared.utils.GlobalVars.typePlaylist;
import static com.castify.shared.utils.GlobalVars.videos;

import android.content.SharedPreferences;
import android.util.Log;
import android.widget.Switch;

import com.annimon.stream.Collectors;
import com.annimon.stream.Stream;
import com.castify.shared.models.AdModel;
import com.castify.shared.models.AppGraphics;
import com.castify.shared.models.BeaconModel;
import com.castify.shared.models.ChannelInfo;
import com.castify.shared.models.MenuBar;
import com.castify.shared.models.PageItem;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.Restrictions;
import com.castify.shared.models.VideoCard;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DataOrganizer {

    /**
     * Json Main Keys
     */
    public static final String MENU_KEY = "menu";
    public static final String CONTENT_key = "content";
    public static final String INFO_key = "Info";
    public static final String AD_Key = "Ads";
    public static final String GRAPHIC_key = "graphic";
    public static final String PlaylistKey = "playlists";
    public static final String BEACON_key = "beacon";
    public static final String CATEGORIES_Key = "categories";

    static final Gson gson = new GsonBuilder().excludeFieldsWithModifiers(Modifier.STATIC).create();

    public static  void organizeData() {

        // get the json version
        jsonVersion = getJsonVersion();

        // get channel info object
        channelInfo = getChannelInfo();

        // Get beacon urk
        beaconModel = getBeaconModel();

        // get graphic object
        graphics = getGraphicObject();

        // get the ad Object
        adModel = getAdObject();

        menuBar = getMenuBar();

        // get all the pages
        allPages = getAllPages();

        // bind pages with page items
        menus = bindPageItems();

        // get all the contents of the playlist object/node
        allPlaylists = getPlaylistObject();

        contents = getAllContents();

        // get all the videos @ once
        allVideos = getAllVideoContents();


        // get all the categories
        typeCategories = getAllCategories();

        // filter out only the playlist
        typePlaylist = getAllPlaylists();

        // bind all the videos in to their playlists
        videos = bindAllPlaylistVideos();

    }


    /**
     * Retrieves channel information from the JSON data.
     *
     * @return ChannelInfo object containing channel details or null if an error occurs.
     */
    public static ChannelInfo getChannelInfo() {
        if (feedMainData == null || !feedMainData.has(INFO_key)) {
            // Return null if feedMainData is null or doesn't contain the expected key
            return null;
        }
        try {
            // Attempt to extract the channel information from the JSON
            JsonObject info = feedMainData.getAsJsonObject(INFO_key);
            return gson.fromJson(String.valueOf(info), ChannelInfo.class);
        } catch (Exception e) {
            // Log any errors that occur during parsing
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
        return null;
    }

    /**
     * Retrieves the JSON version from the data.
     *
     * @return int representing the JSON version, or 0 if an error occurs.
     */
    public static int getJsonVersion() {
        try {
            if (feedMainData == null || !feedMainData.has(INFO_key)) {
                // Return 0 if feedMainData is null or doesn't contain the expected key
                return 0;
            }
            // Extract the JSON version from the 'class' field in the info object
            JsonObject info = feedMainData.getAsJsonObject(INFO_key);
            String version = String.valueOf(info.get("class").getAsString());
            if (!version.isEmpty()) {
                // Parse and return the version as an integer
                return Integer.parseInt(version);
            }
        } catch (Exception e) {
            // Log any errors that occur during version extraction
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
        return 0; // Return 0 if an error occurs
    }

    /**
     * Retrieves the MenuBar object from the JSON data.
     *
     * @return MenuBar object or null if an error occurs.
     */
    public static MenuBar getMenuBar() {
        if (feedMainData == null || !feedMainData.has(MENU_KEY)) {
            // Return null if feedMainData is null or doesn't contain the expected key
            return null;
        }

        try {
            // Attempt to extract the menu data and parse it into a MenuBar object
            JsonObject menu = feedMainData.getAsJsonObject(MENU_KEY);
            MenuBar menuBar = gson.fromJson(String.valueOf(menu), MenuBar.class);
            if (menuBar != null) {
                // Set the global variable showMenu based on the parsed data
                showMenu = Boolean.parseBoolean(menuBar.getMenu_open());
                return menuBar;
            }
        } catch (Exception e) {
            // Log any errors that occur during parsing
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
        return null; // Return null if an error occurs
    }

    /**
     * Retrieves all the pages defined in the JSON data.
     *
     * @return List of PageModel objects representing all pages.
     */
    public static List<PageModel> getAllPages() {
        List<PageModel> allPages = new ArrayList<>();
        if (feedMainData == null || !feedMainData.has(MENU_KEY)) {
            // Return an empty list if feedMainData is null or doesn't contain the expected key
            return allPages;
        }
        JsonArray orderPages = null;
        try {
            JsonObject menuBar = feedMainData.getAsJsonObject(MENU_KEY);
            if (menuBar.has("order_pages")) {
                // Retrieve ordered pages if available
                orderPages = menuBar.getAsJsonArray("order_pages");
            }
            switch (jsonVersion) {
                case 3:
                case 4:
                case 5:
                    try {
                        // Extract the pages array and parse it into a list of PageModel objects
                        JsonArray pages = menuBar.getAsJsonArray("pages");
                        Type type = new TypeToken<ArrayList<PageModel>>() {}.getType();
                        allPages = gson.fromJson(String.valueOf(pages), type);
                    } catch (Exception e) {
                        // Log any errors that occur during parsing
                        logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                    }
                    break;

                case 7:
                    try {
                        // Extract and parse each page object in version 7 of the JSON
                        JsonObject pagesObj = menuBar.getAsJsonObject("pages");
                        for (String pageKey : pagesObj.keySet()) {
                            PageModel pageModel = gson.fromJson(String.valueOf(pagesObj.get(pageKey)), PageModel.class);
                            if (pageModel != null) {
                                allPages.add(pageModel);
                            }
                        }
                    } catch (Exception e) {
                        // Log any errors that occur during parsing
                        logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                    }
                    break;
            }
        } catch (Exception e) {
            // Log any errors that occur during the overall process
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }

        return allPages; // Return the list of pages (empty if errors occurred)
    }


    /**
     * Retrieves a specific PageModel based on the provided parameters.
     * It first checks if the pageModel is not null, then updates the client class, page ID, and type ID.
     * The method attempts to find the page by client class, type ID, or page ID in the list of all pages.
     *
     * @param pageModel The initial PageModel object (can be null).
     * @param pageClientClass The client class of the page.
     * @param pageTypeId The type ID of the page.
     * @param pageId The ID of the page.
     * @return The corresponding PageModel object or null if not found.
     */
    public static PageModel getPage(PageModel pageModel, String pageClientClass, int pageTypeId, int pageId) {
        if (feedMainData == null) {
            return null;
        }
        if (pageModel != null) {
            pageClientClass = pageModel.getPage_client_class();
            pageId = pageModel.getPage_id();
            pageTypeId = pageModel.getPage_type_id();
        }
        try {
            pageModel = null;
            if (pageClientClass != null ) {
                String finalPageClientClass = pageClientClass;
                pageModel = Stream.of(allPages).filter(page -> page.getPage_client_class().equals(finalPageClientClass)).findFirstOrElse(null);
            }

            if (pageModel == null && pageTypeId > 0 ) {
                int finalPageTypeId = pageTypeId;
                pageModel =  Stream.of(allPages).filter(page -> page.getPage_type_id() == finalPageTypeId).findFirstOrElse(null);

            }

            if (pageModel == null && pageId > 0 ) {
                int finalPageId = pageId;
                pageModel = Stream.of(allPages).filter(page -> page.getPage_id() == finalPageId).findFirstOrElse(null);

            }
        } catch (Exception e) {
              logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return pageModel;
    }

    public static  List<VideoCard> getVideosByPrefIds(SharedPreferences pref) {
        List<String> myLists = PlayerUtils.getContentsFromPrefSortedByTime(pref);
        List<VideoCard> videos = new ArrayList<>();
        for (String videoId : myLists) {
            VideoCard videoCard = Stream.of(allVideos).filter(v -> v.getId().equals(videoId)).findFirst().orElse(null);
            if (videoCard != null ) {
                videos.add(videoCard);
            }
        }
        return videos;
    }


    /**
     * Retrieves all containers that are of type "category" and have a level ID of 0.
     * Containers are typically high-level organizational units in the application's data structure.
     *
     * @return List of PlayList objects representing all containers, or null if an error occurs.
     */
    public static List<PlayList> getAllContainers() {
        try {
            // Retrieve the list of all playlists
            List<PlayList> categories = allPlaylists;

            // Filter the playlists to include only those with a level ID of 0 and type "category"
            return Stream.of(categories)
                    .filter(category -> category.getLevel_id() == 0 &&
                            category.getType() != null &&
                            category.getType().equals("category"))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            // Log any errors that occur during filtering
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }

        // Return null if an error occurs
        return null;
    }


    /**
     * Retrieves all categories based on the current JSON version.
     * Categories are typically organized units within the application's data structure.
     *
     * @return List of PlayList objects representing all categories, or null if feedMainData is unavailable.
     */
    public static List<PlayList> getAllCategories() {
        // Initialize an empty list to hold the categories
        List<PlayList> allCategories = new ArrayList<>();

        // Return null if feedMainData is not available
        if (feedMainData == null) {
            return null;
        }

        // Switch between different JSON versions to handle the data appropriately
        switch (jsonVersion) {
            case 3:
            case 4:
            case 5:
                try {
                    // For JSON versions 3, 4, and 5, filter playlists by level ID and type to get categories
                    List<PlayList> categories = allPlaylists;
                    return Stream.of(categories)
                            .filter(category -> category.getLevel_id() == 1 &&
                                    category.getType().equals("category"))
                            .collect(Collectors.toList());
                } catch (Exception e) {
                    // Log any errors that occur during the filtering process
                    logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
                break;

            case 7:
                try {
                    // For JSON version 7, retrieve categories from the categories key in the JSON data
                    if (feedMainData.has(CATEGORIES_Key)) {
                        JsonObject categoriesObj = feedMainData.getAsJsonObject(CATEGORIES_Key);

                        // Iterate over each category key in the JSON object
                        for (String categoryKey : categoriesObj.keySet()) {
                            // Parse the category data and add it to the list if it's not restricted
                            PlayList category = gson.fromJson(String.valueOf(categoriesObj.get(categoryKey)), PlayList.class);
                            if (category != null && !isRestricted(category.getRestrictions())) {
                                allCategories.add(category);
                            }
                        }
                    }
                } catch (Exception e) {
                    // Log any errors that occur during the parsing process
                    logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
                break;
        }

        // Return the list of categories (empty if no categories were found or an error occurred)
        return allCategories;
    }

    /**
     * Retrieves all playlist objects based on the current JSON version.
     * The method processes and filters the playlists based on the specific requirements
     * of each JSON version, ensuring that only valid and unrestricted playlists are included.
     *
     * @return List of PlayList objects representing all playlists, or an empty list if no valid playlists are found.
     */
    public static List<PlayList> getPlaylistObject() {
        // Initialize an empty list to hold the playlists
        List<PlayList> allPlaylists = new ArrayList<>();

        allPlaylists.add(PlayerUtils.setupBanner());
        allPlaylists.add(PlayerUtils.getCW());

        // Return the empty list if feedMainData is null or doesn't contain the PlaylistKey
        if (feedMainData == null || !feedMainData.has(PlaylistKey)) {
            return allPlaylists;
        }

        // Define the type for the Gson deserialization
        Type type = new TypeToken<ArrayList<PlayList>>(){}.getType();

        // Switch between different JSON versions to handle the data appropriately
        switch (jsonVersion) {
            case 3:
            case 4:
            case 5:
                try {
                    // For JSON versions 3, 4, and 5, parse the playlists from the JSON array
                    JsonArray playlists = feedMainData.getAsJsonArray(PlaylistKey);
                    allPlaylists = gson.fromJson(String.valueOf(playlists), type);

                    // Filter out playlists that do not have any item IDs
                    List<PlayList> filteredPlaylists = Stream.of(allPlaylists)
                            .filter(playlist -> playlist.getItemIds() != null && playlist.getItemIds().length > 0)
                            .collect(Collectors.toList());

                    // If there are any valid filtered playlists, use them
                    if (filteredPlaylists != null && !filteredPlaylists.isEmpty()) {
                        allPlaylists = filteredPlaylists;
                    }
                } catch (Exception e) {
                    // Log any errors that occur during the parsing and filtering process
                    logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
                break;

            case 7:
                try {
                    // For JSON version 7, retrieve the playlists from the JSON object
                    JsonObject playlists = feedMainData.getAsJsonObject(PlaylistKey);
                    for (String playlistKey : playlists.keySet()) {
                        // Parse each playlist from the JSON data
                        PlayList playList = gson.fromJson(String.valueOf(playlists.get(playlistKey)), PlayList.class);

                        // If the playlist is valid and not restricted, configure it and add it to the list
                        if (playList != null && !isRestricted(playList.getRestrictions())) {
                            // Add the playlist to the list if it has valid item IDs
                            if (playList.getItemIds() != null && playList.getItemIds().length > 0) {
                                allPlaylists.add(playList);
                            }
                        }
                    }
                } catch (Exception e) {
                    // Log any errors that occur during the parsing and filtering process
                    logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
                break;
        }

        // Remove any restricted playlists from the final list
        List<PlayList> restrictedPlaylist = Stream.of(allPlaylists)
                .filter(playList -> isRestricted(playList.getRestrictions()))
                .collect(Collectors.toList());
        if (restrictedPlaylist != null && !restrictedPlaylist.isEmpty()) {
            allPlaylists.removeAll(restrictedPlaylist);
        }
//         Return the final list of playlists
        return allPlaylists;
    }

    /**
     * Retrieves all playlists based on the current JSON version.
     * The method filters and processes playlists to include only those with valid item IDs and types,
     * and excludes any restricted playlists.
     *
     * @return List of PlayList objects representing all playlists, or an empty list if no valid playlists are found.
     */
    public static List<PlayList> getAllPlaylists() {
        List<PlayList> allPlaylists = new ArrayList<>();

        // Return an empty list if feedMainData is null
        if (feedMainData == null) {
            return allPlaylists;
        }

        // Switch between different JSON versions to handle the data appropriately
        switch (jsonVersion) {
            case 3:
            case 4:
            case 5:
                try {
                    // For JSON versions 3, 4, and 5, filter playlists by type "contents" and valid item IDs
                    List<PlayList> categories = GlobalVars.allPlaylists;
                    allPlaylists = Stream.of(categories)
                            .filter(category -> category.getType() != null &&
                                    category.getType().equals("contents") &&
                                    category.getItemIds() != null &&
                                    category.getItemIds().length > 0)
                            .collect(Collectors.toList());
                } catch (Exception e) {
                    // Log any errors that occur during the filtering process
                    logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
                break;

            case 7:
                try {
                    // For JSON version 7, retrieve playlists from the JSON object
                    JsonObject playlistsObj = feedMainData.getAsJsonObject(PlaylistKey);
                    for (String s : playlistsObj.keySet()) {
                        String playlistKey = String.valueOf(s);
                        PlayList playList = gson.fromJson(String.valueOf(playlistsObj.get(playlistKey)), PlayList.class);

                        // Configure the playlist if it's valid and not restricted
                        if (playList != null) {
//                            configCwOrMyList(playList);
                            if (playList.getItemIds() != null &&
                                    playList.getItemIds().length > 0 &&
                                    !isRestricted(playList.getRestrictions())) {
                                allPlaylists.add(playList);
                            }
                        }
                    }
                } catch (Exception e) {
                    // Log any errors that occur during the filtering process
                    logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
                break;
        }

        // Remove any restricted playlists from the final list
        if (allPlaylists != null) {
            List<PlayList> restrictedPlaylists = Stream.of(allPlaylists)
                    .filter(playlist -> isRestricted(playlist.getRestrictions()))
                    .collect(Collectors.toList());
            if (restrictedPlaylists != null && !restrictedPlaylists.isEmpty()) {
                allPlaylists.removeAll(restrictedPlaylists);
            }
        }

        // Return the final list of playlists
        return allPlaylists;
    }

    /**
     * Retrieves the playlist that contains a specific video card.
     * The method searches through all playlists to find the one that includes the given video card's ID.
     *
     * @param videoCard The VideoCard object to find in the playlists.
     * @return The PlayList object containing the video card, or null if not found.
     */
    public static PlayList getVideoPlaylist(VideoCard videoCard) {
        // Return null if the videoCard is null
        if (videoCard == null) {
            return null;
        }

        // Search through all playlists to find the one containing the video card's ID
        return Stream.of(allPlaylists)
                .filter(playList -> Arrays.asList(playList.getItemIds()).contains(videoCard.getId()))
                .findFirstOrElse(null);
    }


    /**
     * Retrieves all video content based on the current JSON version.
     * This method processes and filters video content data from the application's data structure,
     * excluding any restricted videos.
     *
     * @return List of VideoCard objects representing all video contents, or an empty list if no valid videos are found.
     */
    public static List<VideoCard> getAllContents() {
        List<VideoCard> allVideoContents = new ArrayList<>();

        // Define the type for the Gson deserialization
        Type type = new TypeToken<List<VideoCard>>(){}.getType();

        // Return an empty list if feedMainData is null or doesn't contain the CONTENT_key
        if (feedMainData == null || !feedMainData.has(CONTENT_key)) {
            return allVideoContents;
        }

//         Switch between different JSON versions to handle the data appropriately
        switch (jsonVersion) {
            case 3:
            case 4:
            case 5:
                try {
                    // For JSON versions 3, 4, and 5, parse the video content from the JSON array
                    JsonArray playlists = feedMainData.getAsJsonArray(CONTENT_key);
                    allVideoContents = gson.fromJson(String.valueOf(playlists), type);
                } catch (Exception e) {
                    // Log any errors that occur during the parsing process
                    logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
                break;

            case 7:
                try {
                    // For JSON version 7, retrieve video content from the JSON object
                    JsonObject videoObj = feedMainData.getAsJsonObject(CONTENT_key);
                    for (String videoKey : videoObj.keySet()) {
                        try {
                            // Parse each video card from the JSON data
                            VideoCard videoCard = gson.fromJson(String.valueOf(videoObj.get(videoKey)), VideoCard.class);

                            // Add the video card to the list if it's valid
                            if (videoCard != null) { // && !isRestricted(videoCard.getRestrictions())) {
                                allVideoContents.add(videoCard);
                            }
                        } catch (Exception e) {
                            // Log the videoKey that caused an error and the error itself
                            Log.e("videoKey", videoKey);
                            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                        }
                    }
                } catch (Exception e) {
                    // Log any errors that occur during the parsing process
                    logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
                break;
        }

//         Remove any restricted videos from the final list
        List<VideoCard> restrictedVideos = Stream.of(allVideoContents)
                .filter(videoCard -> isRestricted(videoCard.getRestrictions()))
                .collect(Collectors.toList());
        if (restrictedVideos != null && !restrictedVideos.isEmpty()) {
            allVideoContents.removeAll(restrictedVideos);
        }
        // Return the final list of video contents
        return allVideoContents;
    }


    /**
     * Retrieves all video content based on the current JSON version.
     * This method processes and filters video content data from the application's data structure,
     * excluding any restricted videos.
     *
     * @return List of VideoCard objects representing all video contents, or an empty list if no valid videos are found.
     */
    public static List<VideoCard> getAllVideoContents() {
        List<VideoCard> allVideoContents = new ArrayList<>();
        if (feedMainData == null || !feedMainData.has(CONTENT_key)) {
            return allVideoContents;
        }

        for (PlayList playList : allPlaylists) {
            if (playList.getEntity_id().equals(GlobalVars.cwPlayListId) || playList.getEntity_id().equals(GlobalVars.bannerPlayListId)) {
                continue;
            }
            for (String videoId : playList.getItemIds()) {
               List<VideoCard> playlistVideos = Stream.of(contents).filter((videoCard) -> videoCard.getId().equals(videoId)).toList();
                allVideoContents.addAll(playlistVideos);
            }
        }

        return allVideoContents;
    }

    public static PlayList getCategory(String categoryEntityId) {
        try {
            List<PlayList> categories = typeCategories;

            // Return the category matching the provided entity ID, or null if not found
            if (categories != null) {
                return Stream.of(categories)
                        .filter(category -> category.getEntity_id().toLowerCase().equals(categoryEntityId))
                        .findFirstOrElse(null);
            }
        } catch (Exception e) {
            // Log any errors that occur during the retrieval process
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }

        return null; // Return null if an error occurs or the category is not found
    }

    /**
     * Retrieves the category associated with a specific playlist.
     * The method searches through all categories to find the one that either has the playlist as a parent or
     * contains the playlist's entity ID, depending on the JSON version.
     *
     * @param playList The PlayList object for which to find the associated category.
     * @return The PlayList object representing the category, or null if not found.
     */
    public static PlayList getPlaylistCategory(PlayList playList) {
        try {
            // Return null if typeCategories or playList is null
            if (typeCategories == null || playList == null) {
                return null;
            }

            // Switch between different JSON versions to handle the data appropriately
            switch (jsonVersion) {
                case 3:
                case 4:
                case 5:
                    try {
                        // For JSON versions 3, 4, and 5, find the category where the playlist is a parent
                        return Stream.of(typeCategories)
                                .filter(category -> playList.getParent_category_ids() != null &&
                                        Arrays.asList(playList.getParent_category_ids()).contains(category.getEntity_id()))
                                .findFirstOrElse(null);
                    } catch (Exception e) {
                        // Log any errors that occur during the retrieval process
                        logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                    }
                    break;

                case 7:
                    try {
                        // For JSON version 7, find the category that contains the playlist's entity ID
                        return Stream.of(typeCategories)
                                .filter(category -> category.getPlaylist_ids() != null &&
                                        Arrays.asList(category.getPlaylist_ids()).contains(playList.getEntity_id()))
                                .findFirstOrElse(null);
                    } catch (Exception e) {
                        // Log any errors that occur during the retrieval process
                        logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                    }
                    break;
            }
        } catch (Exception e) {
            // Log any errors that occur during the overall process
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }

        return null; // Return null if an error occurs or the category is not found
    }


    /**
     * Retrieves a specific playlist based on its entity ID.
     * The method searches through all available playlists to find the one matching the specified entity ID,
     * while also configuring certain playlist features.
     *
     * @param playlistEntityId The entity ID of the playlist to retrieve.
     * @return The PlayList object representing the playlist, or null if not found.
     */
    public static PlayList getAPlaylist(String playlistEntityId) {
        try {
            List<PlayList> playLists = allPlaylists;

            // Filter the playlists to find the one with the matching entity ID
            return Stream.of(playLists)
                    .filter(playList -> {
                        // Check if the playlist has valid item IDs and matches the given entity ID
                        return playList.getItemIds() != null &&
                                playList.getItemIds().length > 0 &&
                                playList.getEntity_id().toLowerCase().equals(playlistEntityId);
                    })
                    .findFirstOrElse(null);

        } catch (Exception e) {
            // Log any errors that occur during the retrieval process
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }

        return null; // Return null if an error occurs or the playlist is not found
    }

    /**
     * Retrieves all playlists associated with a specific category.
     * The method processes the category based on the current JSON version to find all associated playlists.
     *
     * @param category The PlayList object representing the category.
     * @return List of PlayList objects representing the playlists in the category, or an empty list if none are found.
     */
    public static List<PlayList> getCategoryPlaylists(PlayList category) {
        ArrayList<PlayList> categoryPlaylists = new ArrayList<>();

        // Return an empty list if feedMainData or category is null
        if (feedMainData == null || category == null) {
            return categoryPlaylists;
        }

        // Switch between different JSON versions to handle the data appropriately
        switch (jsonVersion) {
            case 3:
            case 4:
            case 5:
                try {
                    List<PlayList> playLists = typePlaylist;

                    // Filter and return playlists that belong to the category
                    return Stream.of(playLists)
                            .filter(playList -> playList.getItemIds() != null &&
                                    playList.getItemIds().length > 0 &&
                                    Arrays.asList(playList.getParent_category_ids()).contains(category.getEntity_id()))
                            .collect(Collectors.toList());
                } catch (Exception e) {
                    // Log any errors that occur during the retrieval process
                    logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
                break;

            case 7:
                try {
                    // For JSON version 7, retrieve playlists associated with the category
                    String[] playlistId = category.getPlaylist_ids();
                    for (String playListId : playlistId) {
                        PlayList playList = getAPlaylist(playListId);

                        // Configure and add the playlist to the list if it has valid item IDs
                        if (playList != null) {
//                            configCwOrMyList(playList);
                            if (playList.getItemIds() != null && playList.getItemIds().length > 0) {
                                categoryPlaylists.add(playList);
                            }
                        }
                    }
                } catch (Exception e) {
                    // Log any errors that occur during the retrieval process
                    logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
                break;
        }

        // Return the list of playlists associated with the category
        return categoryPlaylists;
    }

    /**
     * Retrieves all categories associated with a specific page.
     * The method processes the page based on the current JSON version to find all associated categories.
     *
     * @param page The PageModel object representing the page.
     * @return List of PlayList objects representing the categories in the page, or an empty list if none are found.
     */
    public static List<PlayList> getPageCategories(PageModel page) {
        List<PlayList> pageCategories = new ArrayList<>();

        try {
            // Switch between different JSON versions to handle the data appropriately
            switch (jsonVersion) {
                case 3:
                case 4:
                case 5:
                    // Get the containers for the page and find the associated categories
                    List<PlayList> pageContainers = DataOrganizer.getPageContainer(page.getPage_id());
                    PlayList pageContainer = pageContainers.get(0);

                    // Filter and add categories that belong to the container
                    if (typeCategories.size() > 0) {
                        pageCategories = Stream.of(typeCategories)
                                .filter(category -> Arrays.asList(category.getParent_category_ids()).contains(pageContainer.getEntity_id()))
                                .collect(Collectors.toList());
                    }
                    break;

                case 7:
                    // For JSON version 7, retrieve categories associated with the page
                    String[] categoryIds = page.getCategoryIds();
                    for (String categoryId : categoryIds) {
                        PlayList playList = getCategory(categoryId);
                        if (playList != null) {
                            pageCategories.add(playList);
                        }
                    }
                    break;
            }
        } catch (Exception e) {
            // Log any errors that occur during the retrieval process
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }

        // Return the list of categories associated with the page
        return pageCategories;
    }

    /**
     * Retrieves the child categories of a given parent category.
     * The method processes the parent category based on the current JSON version to find all associated child categories.
     *
     * @param parentCategory The PlayList object representing the parent category.
     * @return List of PlayList objects representing the child categories, or an empty list if none are found.
     */
    public static List<PlayList> getPageChildCategories(PlayList parentCategory) {
        List<PlayList> childCategories = new ArrayList<>();

        // Return an empty list if the parent category is null
        if (parentCategory == null) {
            return childCategories;
        }

        try {
            // Switch between different JSON versions to handle the data appropriately
            switch (jsonVersion) {
                case 3:
                case 4:
                case 5:
                    // For JSON versions 3, 4, and 5, find child categories based on parent category IDs
                    return Stream.of(GlobalVars.typeCategories)
                            .filter(category -> Arrays.asList(category.getParent_category_ids()).contains(parentCategory.getEntity_id()))
                            .collect(Collectors.toList());
                case 7:
                    // For JSON version 7, retrieve child categories based on children category IDs
                    String[] childrenCategoryIds = parentCategory.getChildren_category_ids();
                    for (String categoryId : childrenCategoryIds) {
                        PlayList playList = getCategory(categoryId);
                        if (playList != null) {
                            childCategories.add(playList);
                        }
                    }
                    break;
            }
        } catch (Exception e) {
            // Log any errors that occur during the retrieval process
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }

        // Return the list of child categories associated with the parent category
        return childCategories;
    }

    /**
     * Retrieves all playlists associated with a specific page.
     * The method processes the page based on the current JSON version to find all associated playlists.
     *
     * @param page The PageModel object representing the page.
     * @return List of PlayList objects representing the playlists in the page, or an empty list if none are found.
     */
    public static List<PlayList> getPagePlaylists(PageModel page) {
        if (page == null) {
            return new ArrayList<>();
        }

        List<PlayList> pagePlayLists = new ArrayList<>();

        // Switch between different JSON versions to handle the data appropriately
        switch (jsonVersion) {
            case 3:
            case 4:
            case 5:
                try {
                    // Get the categories associated with the page
                    List<PlayList> categories = getPageCategories(page);

                    if (!categories.isEmpty()) {
                        // If the page has categories, get the associated playlists
                        pagePlayLists = GlobalFuncs.getCategoryContents(categories);
                    } else {
                        // If no categories are found, return all playlists
                        pagePlayLists = allPlaylists;
                    }
                } catch (Exception e) {
                    // Log any errors that occur during the retrieval process
                    logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
                break;

            case 7:
                try {
                    String[] categoryIds = page.getCategoryIds();

                    if (categoryIds != null && categoryIds.length > 0) {
                        // Get playlists associated with categories
                        for (String categoryId : categoryIds) {
                            PlayList playList = getAPlaylist(categoryId);
                            if (playList != null) {
                                pagePlayLists.add(playList);
                            }
                        }
                    } else {
                        // Get all playlists without categories (supports version 4 as well)
                        String[] playlistIds = page.getPlaylists();
                        for (String playListId : playlistIds) {
                            PlayList playList = getAPlaylist(playListId);
                            if (playList != null) {
                                pagePlayLists.add(playList);
                            }
                        }
                    }
                } catch (Exception e) {
                    // Log any errors that occur during the retrieval process
                    logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
                break;
        }

        // Return the list of playlists associated with the page
        return pagePlayLists;
    }

    /**
     * Retrieves a specific video content based on its ID.
     * The method searches through all available videos to find the one matching the specified video content ID.
     *
     * @param videoContentId The ID of the video content to retrieve.
     * @return The VideoCard object representing the video content, or null if not found.
     */
    public static VideoCard getAVideoContent(String videoContentId) {
        for (VideoCard videoCard : allVideos) {
            if (videoCard.getId().equals(videoContentId)) {
                return videoCard;
            }
        }
        // Return null if the video content is not found
        return null;
    }

    /**
     * Retrieves all videos associated with a specific playlist.
     * The method processes the playlist to find and configure all associated videos.
     *
     * @param playList The PlayList object representing the playlist.
     * @return List of VideoCard objects representing the videos in the playlist, or an empty list if none are found.
     */
    public static List<VideoCard> getPlayListVideos(PlayList playList) {
        List<VideoCard> playlistVideoContents = new ArrayList<>();

        // Return an empty list if the playlist is null
        if (playList == null) {
            return playlistVideoContents;
        }

        try {
            String[] videoItemIds = playList.getItemIds();
            if (videoItemIds != null) {
                // Retrieve and configure each video in the playlist
                for (String videoId : videoItemIds) {
                    VideoCard videoCard = getAVideoContent(videoId);
                    if (videoCard != null) {
                        videoCard.setPlaylistName(playList.getName());
                        videoCard.setPlaylistId(playList.getEntity_id());
                        playlistVideoContents.add(videoCard);
                    }
                }
            }
        } catch (Exception e) {
            // Log any errors that occur during the retrieval process
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }

        // Return the list of videos associated with the playlist
        return playlistVideoContents;
    }

    /**
     * Retrieves all containers associated with a specific page.
     * The method processes the page based on the current JSON version to find all associated containers.
     *
     * @param pageID The ID of the page for which to find the containers.
     * @return List of PlayList objects representing the containers in the page, or an empty list if none are found.
     */
    public static List<PlayList> getPageContainer(int pageID) {
        List<PlayList> pageContainers = new ArrayList<>();

        try {
            // Switch between different JSON versions to handle the data appropriately
            switch (jsonVersion) {
                case 3:
                case 4:
                case 5:
                    // Find containers associated with the page ID
                    for (PlayList container : typeContainers) {
                        if (Arrays.asList(container.getPage_ids()).contains(String.valueOf(pageID))) {
                            pageContainers.add(container);
                        }
                    }
                    break;

                case 7:
                    // For JSON version 7, retrieve containers based on category IDs
                    PageModel pageModel = getPage(null, null, pageID, pageID);
                    if (pageModel != null) {
                        String[] categoryIds = pageModel.getCategoryIds();
                        if (categoryIds != null) {
                            for (String categoryId : categoryIds) {
                                PlayList playList = getCategory(categoryId);
                                if (playList != null) {
                                    pageContainers.add(playList);
                                }
                            }
                        }
                    }
                    break;
            }
        } catch (Exception e) {
            // Log any errors that occur during the retrieval process
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }

        // Return the list of containers associated with the page
        return pageContainers;
    }


    /**
     * Binds all videos to their respective playlists.
     * This method processes all playlists and associates each with its videos, filtering out empty or invalid playlists.
     *
     * @return A map where each key is a PlayList and the value is a list of associated VideoCard objects.
     */
    public static Map<PlayList, List<VideoCard>> bindAllPlaylistVideos() {
        Map<PlayList, List<VideoCard>> playLists = new LinkedHashMap<>();
        try {
            List<PlayList> allPlaylists = GlobalVars.allPlaylists;
            // Iterate through all playlists to bind their videos
            for (PlayList playList : allPlaylists) {
                if (playList.getEntity_id().equals(GlobalVars.bannerPlayListId)){
                    playList.setItemIds(getBannerIds());
                }

                if (playList.getEntity_id().equals(GlobalVars.cwPlayListId)){
                    playLists.put(playList, new ArrayList<>());
                } else if (playList.getItemIds() != null && playList.getItemIds().length > 0) {
                    List<VideoCard> playListVideos = getPlayListVideos(playList);
                    if (!playListVideos.isEmpty()) {
                        playLists.put(playList, playListVideos);
                    }
                }
            }
        } catch (Exception e) {
            // Log any errors that occur during the binding process
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
        return playLists;
    }

    public static String[] getBannerIds() {
        String[] cwIds = new String[0];

        if (!allVideos.isEmpty()) {
            GlobalVars.bannerVideos = GlobalFuncs.getRandomVideos(allVideos, 6);
        }

        if (!GlobalVars.bannerVideos.isEmpty()) {
            cwIds = GlobalVars.bannerVideos.stream().map(VideoCard::getId).toArray(String[]::new);
        }
        return  cwIds;
    }

    /**
     * Retrieves all videos in the user's "My List" playlist.
     *
     * @return List of VideoCard objects representing the videos in "My List."
     */
    public static List<VideoCard> getMyListPlaylist() {
        List<VideoCard> videoCards = new ArrayList<>();
        try {
            String[] contentIds = PlayerUtils.fetchMyListIds();

            // Iterate through all videos to find those in "My List"
            for (String contentId : contentIds) {
                for (VideoCard videoCard : allVideos) {
                    if (videoCard.getId().equals(contentId)) {
                        videoCards.add(videoCard);
                    }
                }
            }
        } catch (Exception e) {
            // Log any errors that occur during the retrieval process
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
        return videoCards;
    }

    /**
     * Binds all videos to their respective playlists for a specific page.
     * This method processes playlists associated with a specific page and associates each with its videos.
     *
     * @param pageModel The PageModel object representing the page.
     * @return A map where each key is a PlayList and the value is a list of associated VideoCard objects.
     */
    public static Map<PlayList, List<VideoCard>> bindPagePlaylistVideos(PageModel pageModel) {
        Map<PlayList, List<VideoCard>> playLists = new LinkedHashMap<>();
        try {
            List<PlayList> pagePlaylists = getPagePlaylists(pageModel);

            // Iterate through all page playlists to bind their videos
            for (PlayList playList : pagePlaylists) {
//                configCwOrMyList(playList);
                if (playList.getItemIds() != null && playList.getItemIds().length > 0) {
                    List<VideoCard> playListVideos = getPlayListVideos(playList);
                    if (!playListVideos.isEmpty()) {
                        playLists.put(playList, playListVideos);
                    }
                }
            }
        } catch (Exception e) {
            // Log any errors that occur during the binding process
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
        return playLists;
    }

    /**
     * Binds all videos to their respective playlists for a specific category.
     * This method processes playlists associated with a specific category and associates each with its videos.
     *
     * @param category The PlayList object representing the category.
     * @return A map where each key is a PlayList and the value is a list of associated VideoCard objects.
     */
    public static Map<PlayList, List<VideoCard>> bindCategoryPlaylistVideos(PlayList category) {
        Map<PlayList, List<VideoCard>> playLists = new LinkedHashMap<>();
        try {
            List<PlayList> pagePlaylists = getCategoryPlaylists(category);

            // Iterate through all category playlists to bind their videos
            for (PlayList playList : pagePlaylists) {
//                configCwOrMyList(playList);
                if (playList.getItemIds() != null && playList.getItemIds().length > 0) {
                    List<VideoCard> playListVideos = getPlayListVideos(playList);
                    if (!playListVideos.isEmpty()) {
                        playLists.put(playList, playListVideos);
                    }
                }
            }
        } catch (Exception e) {
            // Log any errors that occur during the binding process
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
        return playLists;
    }

    /**
     * Retrieves all categories associated with a specific container.
     * The method searches through all available categories to find those that belong to the specified container.
     *
     * @param container The PlayList object representing the container.
     * @return List of PlayList objects representing the categories in the container, or null if the container is null.
     */
    public static List<PlayList> getContainerCategories(PlayList container) {
        if (container == null) {
            return null;
        }
        // Filter and return categories that belong to the container
        return Stream.of(GlobalVars.typeCategories)
                .filter(category -> Arrays.asList(category.getParent_category_ids()).contains(container.getEntity_id()))
                .collect(Collectors.toList());
    }

    /**
     * Binds all items to their respective pages.
     * This method processes pages and associates each with its page items.
     *
     * @return A map where each key is a PageModel and the value is a list of associated PageItem objects.
     */
    public static Map<PageModel, List<PageItem>> bindPageItems() {
        Map<PageModel, List<PageItem>> menus = new LinkedHashMap<>();
        try {
            // Iterate through all pages to bind their items
            for (PageModel pageModel : allPages) {
                List<PageItem> pageItems = new ArrayList<>();
                PageItem[] items = pageModel.getItems();
                if (items != null && items.length > 0) {
                    menus.put(pageModel, new ArrayList<>(Arrays.asList(items)));
                }
                menus.put(pageModel, pageItems);
            }
        } catch (Exception e) {
            // Log any errors that occur during the binding process
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
        return menus;
    }

    /**
     * Retrieves the AdModel object from the application's data structure.
     * This method processes and configures the ad data, setting macros as needed.
     *
     * @return The AdModel object representing the ad data, or null if no ad data is available.
     */
    public  static AdModel getAdObject() {
        if (feedMainData == null || !feedMainData.has(AD_Key) ) {
            return null;
        }
        try {
            JsonObject adData = feedMainData.getAsJsonObject(AD_Key);

            //Get Ads
            if (adData.keySet().iterator().hasNext()) {
                AdModel adModel = gson.fromJson(String.valueOf(adData), AdModel.class);
                if (adModel != null) {
                    adModel.setVastURL(setConstantMacros(adModel.getVastURL()));
                }
                return adModel;

            }

        } catch ( Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return  null;
    }


    /**
     * Retrieves the graphical assets for the application.
     * This method processes and returns the graphics data from the application's data structure.
     *
     * @return The AppGraphics object representing the graphical assets, or null if no graphics data is available.
     */
    public static AppGraphics getGraphicObject() {
        // Check if the feedMainData is available and contains the GRAPHIC_key
        if (feedMainData == null || !feedMainData.has(GRAPHIC_key)) {
            return null;
        }
        try {
            JsonObject graphicsData = feedMainData.getAsJsonObject(GRAPHIC_key);

            // Retrieve and return the graphics data if available
            if (graphicsData.keySet().iterator().hasNext()) {
                return gson.fromJson(String.valueOf(graphicsData), AppGraphics.class);
            }
        } catch (Exception e) {
            // Log any errors that occur during the retrieval process
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }

        // Return null if an error occurs or no graphics data is available
        return null;
    }

    /**
     * Retrieves the beacon model for the application.
     * This method processes and configures the beacon data, setting URLs with the appropriate macros.
     *
     * @return The BeaconModel object representing the beacon data, or a new BeaconModel if no beacon data is available.
     */
    public static BeaconModel getBeaconModel() {
        BeaconModel beaconModel = new BeaconModel();

        try {
            // Check if the manifest contains beacon data
            if (manifestModel.getBeacons() != null) {
                beaconModel = manifestModel.getBeacons();
                if (beaconModel != null) {
                    // Configure the beacon URLs with the appropriate macros
                    beaconModel.setUrl_session(setConstantMacros(beaconModel.getUrl_session()));
                    beaconModel.setUrl(setConstantMacros(beaconModel.getUrl()));
                    beaconModel.setUrl_video(setConstantMacros(beaconModel.getUrl_video()));
                    BEACON_url = beaconModel.getUrl();
                }
                return beaconModel;
            }

            // If the manifest doesn't contain beacon data, check the feedMainData
            if (feedMainData == null || !feedMainData.has(BEACON_key)) {
                return beaconModel;
            }

            // Retrieve and configure the beacon data from feedMainData
            JsonObject beaconData = feedMainData.getAsJsonObject(BEACON_key);
            beaconModel = gson.fromJson(String.valueOf(beaconData), BeaconModel.class);
            if (beaconModel != null) {
                beaconModel.setUrl_session(setConstantMacros(beaconModel.getUrl_session()));
                beaconModel.setUrl(setConstantMacros(beaconModel.getUrl()));
                beaconModel.setUrl_video(setConstantMacros(beaconModel.getUrl_video()));
                BEACON_url = beaconModel.getUrl();
            }
        } catch (Exception e) {
            // Log any errors that occur during the retrieval process
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }

        // Return the configured or newly created BeaconModel object
        return beaconModel;
    }

    /**
     * Determines if an object is restricted based on geographic restrictions.
     * This method checks the current user's country against any whitelist or blacklist restrictions.
     *
     * @param restrictedObject The JSON object containing restriction data.
     * @return True if the object is restricted, false otherwise.
     */
    public static boolean isRestricted(JsonObject restrictedObject) {
        boolean isRestricted = false;
        String currentCountry = geoData.getCountryIsoCode();
        if (restrictedObject != null) {
            try {
                if (restrictedObject.has("geos")) {
                    JsonObject geo = restrictedObject.getAsJsonObject("geos");
                    Restrictions restrictions = gson.fromJson(String.valueOf(geo), Restrictions.class);
                    if (restrictions != null) {
                        if (restrictions.getWhitelist_countries() != null && restrictions.getWhitelist_countries().length > 0) {
                            // Restricted if the current country is not in the whitelist
                            isRestricted = !Arrays.asList(restrictions.getWhitelist_countries()).contains(currentCountry);
                        } else if (restrictions.getBlack_countries() != null && restrictions.getBlack_countries().length > 0) {
                            // Restricted if the current country is in the blacklist
                            isRestricted = Arrays.asList(restrictions.getBlack_countries()).contains(currentCountry);
                        }
                    }
                }
            } catch (Exception e) {
                // Log any errors that occur during the restriction check
                GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
            }
        }

        // Return the result of the restriction check
        return isRestricted;
    }

    /**
     * Retrieves the page model associated with a specific video or playlist.
     * This method finds the page model by matching the video or playlist to its associated page.
     *
     * @param videoCard The VideoCard object representing the video.
     * @param videoPlaylist The PlayList object representing the playlist.
     * @return The PageModel object associated with the video or playlist, or null if not found.
     */
    public static PageModel getPageModel(VideoCard videoCard, PlayList videoPlaylist) {
        try {
            PlayList playList = (videoPlaylist != null) ? videoPlaylist : getVideoPlaylist(videoCard);
            if (playList != null) {
                // Switch between different JSON versions to handle the data appropriately
                switch (jsonVersion) {
                    case 3:
                    case 4:
                    case 5:
                        // Find the page model associated with the playlist's page IDs
                        for (PageModel pageModel : allPages) {
                            if (Arrays.asList(playList.getPage_ids()).contains(String.valueOf(pageModel.getPage_id()))) {
                                return pageModel;
                            }
                        }
                        break;

                    case 7:
                        // For JSON version 7, find the page model associated with the playlist's entity ID
                        for (PageModel pageModel : allPages) {
                            if (pageModel.getPlaylists() != null && pageModel.getPlaylists().length > 0) {
                                if (Arrays.asList(pageModel.getPlaylists()).contains(playList.getEntity_id())) {
                                    return pageModel;
                                }
                            }
                        }
                        break;
                }
            }
        } catch (Exception e) {
            // Log any errors that occur during the retrieval process
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }

        // Return null if the page model is not found or an error occurs
        return null;
    }
}
