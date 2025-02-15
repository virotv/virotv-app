package com.castify.shared.utils;

import static com.castify.shared.utils.DataOrganizer.GRAPHIC_key;

import com.castify.shared.models.AppGraphics;
import com.castify.shared.models.MenuBar;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.castify.shared.models.graphics.CategoryGraphics;
import com.castify.shared.models.graphics.ContentGraphics;
import com.castify.shared.models.graphics.MenuGraphics;
import com.castify.shared.models.graphics.PageGraphics;
import com.castify.shared.models.graphics.PlaylistGraphics;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import java.lang.reflect.Modifier;
import java.util.Objects;

public class Graphics {
    static final Gson gson = new GsonBuilder().excludeFieldsWithModifiers(Modifier.STATIC).create();
    public static AppGraphics getAppGraphics(JsonObject feedMainData) {
        AppGraphics appGraphics = null;

        try {
            if (feedMainData != null && feedMainData.has(GRAPHIC_key)) {
                JsonObject graphicsData = feedMainData.getAsJsonObject(GRAPHIC_key);
                // Get Graphics Data
                if (graphicsData.keySet().iterator().hasNext()) {
                    appGraphics =  gson.fromJson(String.valueOf(graphicsData), AppGraphics.class);
                }
            }

        }catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return  appGraphics;
    }

    public static MenuGraphics getMenuGraphics(MenuBar menuBar) {
        MenuGraphics getMenuGraphics = null;
        try {
            if ( menuBar != null && menuBar.getGraphics() != null) {
                getMenuGraphics = gson.fromJson(String.valueOf(menuBar.getGraphics()), MenuGraphics.class);
            }
        }catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return getMenuGraphics;
    }


    public static PageGraphics getPageGraphics(PageModel pageModel) {
        PageGraphics pageGraphics = null;
        try {
            if ( pageModel != null && pageModel.getGraphic() != null) {
                pageGraphics = gson.fromJson(String.valueOf(pageModel.getGraphic()), PageGraphics.class);
            }
        }catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return pageGraphics;
    }


    public static CategoryGraphics getCategoryGraphics(PlayList category) {
        CategoryGraphics categoryGraphics = null;
        try {
            if ( category != null && category.getGraphic() != null) {
                categoryGraphics = gson.fromJson(String.valueOf(category.getGraphic()), CategoryGraphics.class);
            }
        }catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return categoryGraphics;
    }


    public static PlaylistGraphics getPlaylistGraphic(PlayList playList) {
        PlaylistGraphics playlistGraphics = null;
        if ( playList != null && playList.getGraphic() != null) {
            playlistGraphics = gson.fromJson(String.valueOf(playList.getGraphic()), PlaylistGraphics.class);
        }
        return playlistGraphics;
    }


    public ContentGraphics getMenuGraphics(VideoCard videoCard) {
        ContentGraphics contentGraphics = null;
        if ( videoCard != null && videoCard.getGraphic() != null) {
            contentGraphics = gson.fromJson(String.valueOf(videoCard.getGraphic()), ContentGraphics.class);
        }
        return contentGraphics;
    }

}
