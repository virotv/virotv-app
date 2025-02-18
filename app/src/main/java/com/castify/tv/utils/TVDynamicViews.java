package com.castify.tv.utils;

import static com.castify.shared.utils.GlobalVars.menuBar;
import static com.castify.shared.utils.GlobalVars.no_internet;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.OptIn;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.media3.common.util.UnstableApi;

import com.castify.R;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.Network;
import com.castify.shared.utils.PlayerUtils;
import com.castify.tv.activities.TVHome;
import com.castify.tv.activities.TVPlayerActivity;
import com.castify.tv.dialogs.ErrorDialogs;

import java.util.ArrayList;
import java.util.List;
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
