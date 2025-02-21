package com.pixentv.tv.utils;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;

import com.pixentv.R;
import com.pixentv.shared.models.PageModel;
import com.pixentv.shared.models.VideoCard;
import com.pixentv.shared.utils.AppAnalytics;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;
import com.pixentv.tv.activities.TVPlayerActivity;

import java.util.Objects;

public class TVDynamicViews {

    @OptIn(markerClass = UnstableApi.class) public static void playVid (Context ctx, ActivityResultLauncher<Intent> activityLauncher, VideoCard videoCard, PageModel pageModel, String playListId, String...searchKeyword) {
        try {
            Intent intent = new Intent(ctx,  TVPlayerActivity.class);
            intent.putExtra(GlobalVars.selectedVideoToPlayTag, videoCard.getId());
            Log.e("selectedVideoToPlayTag", videoCard.getId());
            intent.putExtra(GlobalVars.currentPageModelTag,  pageModel);
            intent.putExtra(GlobalVars.playlist, playListId);
//            if ( categories != null){
//                intent.putExtra(GlobalVars.categoriesTag, new ArrayList<>(categories));
//            }
            if (searchKeyword !=null && searchKeyword.length > 0) {
//                intent.putExtra(GlobalVars.searchKeyWord, searchKeyword[0].trim());
            }
//            if (activityLauncher != null ) {
//                activityLauncher.launch(intent);
//            } else {
                ctx.startActivity(intent);
//            }
            new AppAnalytics(GlobalVars.CAROUSEL_CLICK, videoCard, pageModel).start();
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }
}
