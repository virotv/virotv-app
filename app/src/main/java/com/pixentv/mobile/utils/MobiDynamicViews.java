package com.pixentv.mobile.utils;

import android.content.Context;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.OptIn;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.media3.common.util.Log;
import androidx.media3.common.util.UnstableApi;

import com.pixentv.R;
import com.pixentv.shared.models.PageModel;
import com.pixentv.shared.models.PlayList;
import com.pixentv.shared.models.VideoCard;
import com.pixentv.shared.utils.AppAnalytics;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;
import com.pixentv.shared.utils.PlayerUtils;
import com.pixentv.tv.utils.ColorCircleDrawable;
import com.pixentv.tv.utils.FontStyles;

import java.util.ArrayList;
import java.util.List;

public class MobiDynamicViews {
    @OptIn(markerClass = UnstableApi.class) @SafeVarargs

    /*
      Video Info Dialog gives option to play the video
     */
    public static void videoInfoDialog(Context ctx, View view, PlayList selectedPlaylist, VideoCard selectedVideoCard, List<VideoCard> selectedVideoRelated, PageModel pageModel, ArrayList<Runnable>...func) {
        ImageButton videoPlay = view.findViewById(R.id.videoPlay);
        LinearLayout myListHolder = view.findViewById(R.id.myListHolder);


        if (GlobalVars.myListEnabled) {

            myListHolder.setClickable(true);
            myListHolder.setVisibility(View.VISIBLE);
            ImageView listIcon = view.findViewById(R.id.listIcon);
            TextView listText = view.findViewById(R.id.listText);
            if (PlayerUtils.inMyList(selectedVideoCard)) {
                listText.setText(R.string.remove_from_favourites);
                listIcon.setImageDrawable(ContextCompat.getDrawable(ctx, R.drawable.baseline_playlist_remove_24));
            } else {
                listText.setText(R.string.add_to_favourites);
                listIcon.setImageDrawable(ContextCompat.getDrawable(ctx, R.drawable.baseline_playlist_add_24));
            }
            myListHolder.setOnClickListener(view12 -> {
                if (PlayerUtils.inMyList(selectedVideoCard)) {
                    PlayerUtils.deleteFromMyList(selectedVideoCard);
                    GlobalFuncs.toast(ctx, "Removed from List");
                    listText.setText(R.string.add_to_favourites);
                    listIcon.setImageDrawable(ContextCompat.getDrawable(ctx, R.drawable.baseline_playlist_add_24));
                } else {
                    PlayerUtils.addTMyList(selectedVideoCard);
                    GlobalFuncs.toast(ctx, "Added to List");
                    listText.setText(R.string.remove_from_favourites);
                    listIcon.setImageDrawable(ContextCompat.getDrawable(ctx, R.drawable.baseline_playlist_remove_24));
                }
                if (func.length > 0 &&  func[0].size() > 1 && func[0].get(1) != null) {
                    func[0].get(1).run();
                }
            });
        } else {
            myListHolder.setVisibility(View.GONE);
        }
        ImageView thumbnailImage = view.findViewById(R.id.dialogThumbnailImage);
        TextView videoTitle = view.findViewById(R.id.dialogVideoTitle);
        TextView videoDesc = view.findViewById(R.id.videoDesc);
        ConstraintLayout videoDetailsDialog = view.findViewById(R.id.videoDetailsDialog);
        LinearLayout videoStatisticsHolder = view.findViewById(R.id.videoStatisticsHolder);
        LinearLayout dialogHolder = view.findViewById(R.id.dialogHolder);
        FontStyles.setFontArimoBold(-1, ctx, videoTitle, true);
        FontStyles.setFontArimoBold(-1, ctx, videoDesc, false);
        dialogHolder.setOnClickListener((v)-> dialogHolder.setVisibility(View.GONE));

        videoDetailsDialog.setOnClickListener((v)->{});
        videoPlay.setBackground(new ColorCircleDrawable(GlobalVars.videoHomePlayColor));
        videoPlay.setOnClickListener(view1 -> {
            Runnable playDeviceFunc = ()->{
                if (func.length > 0 &&  func[0].get(0) != null) {
                    func[0].get(0).run();
                }else {
                    if (selectedVideoCard != null) {
                        List<VideoCard> filteredVideos = new ArrayList<>();
                        if (selectedVideoRelated.size() > 10) {
                            filteredVideos = selectedVideoRelated.subList(0, 10);
                        }
                        MobileUtils.playVideo(ctx, selectedPlaylist, filteredVideos, selectedVideoCard, pageModel);
                    }
                }
                dialogHolder.setVisibility(View.GONE);
            };
            playDeviceFunc.run();
//             if (GlobalVars.mDevice != null && GlobalVars.mDevice.isConnected()) {
//                     if (ctx instanceof MobiPlayVideo) {
//                         MobileUtils.playCast(GlobalVars.mDevice, selectedVideoCard, ((MobiPlayVideo)ctx).listener);
//                         return;
//                     }
//
//                     Runnable castPlayFun = null;
//                    if (ctx instanceof  MobiHome) {
//                        castPlayFun = ()-> MobileUtils.playCast(GlobalVars.mDevice, selectedVideoCard, ((MobiHome)ctx).listener);
//                    }
//
//                    if (ctx instanceof MobiSearch) {
//                        castPlayFun = ()-> MobileUtils.playCast(GlobalVars.mDevice, selectedVideoCard, ((MobiSearch)ctx).listener);
//                    }
//                    if (castPlayFun != null) {
//                        GlobalFuncs.getCastOptions(ctx, castPlayFun, playDeviceFunc,null);
//                        dialogHolder.setVisibility(View.GONE);
//                    }
//                } else {
//                playDeviceFunc.run();
//            }
        });

        new AppAnalytics( GlobalVars.CAROUSEL_CLICK, selectedVideoCard,  pageModel).start();
        GlobalFuncs.showVideoStatistics(ctx, selectedVideoCard, videoStatisticsHolder);
        thumbnailImage.setScaleType(ImageView.ScaleType.FIT_XY);
        Log.e("selectedVideoCard",selectedVideoCard.getThumbnail());
//        Glide.get(ctx).setLogLevel(Log.DEBUG);
        GlobalFuncs.loadImage(selectedVideoCard.getThumbnail(), ctx, thumbnailImage);
        videoTitle.setText(selectedVideoCard.getTitle());
        videoDesc.setText(selectedVideoCard.getDescription());
        dialogHolder.setVisibility(View.VISIBLE);
    }
}
