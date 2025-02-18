package com.castify.mobile.utils;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.OptIn;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.util.UnstableApi;

import com.castify.mobile.activities.MobiPlayVideo;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCaption;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.connectsdk.core.MediaInfo;
import com.connectsdk.core.SubtitleInfo;
import com.connectsdk.device.ConnectableDevice;
import com.connectsdk.device.ConnectableDeviceListener;
import com.connectsdk.device.DevicePicker;
import com.connectsdk.discovery.DiscoveryManager;
import com.connectsdk.discovery.DiscoveryManagerListener;
import com.connectsdk.discovery.provider.CastDiscoveryProvider;
import com.connectsdk.service.CastService;
import com.connectsdk.service.DeviceService;
import com.connectsdk.service.capability.MediaPlayer;
import com.connectsdk.service.command.ServiceCommandError;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@OptIn(markerClass = UnstableApi.class)

public class MobileUtils {
    public static boolean  shouldStartActivity;
    public static List<VideoCard> searchedVideos = new ArrayList<>();


    /**
     * Play Video
     * @param context - Context
     * @param playList - PlayList
     * @param videoCards - VideoCards
     * @param selectedVideoCard - VideoCard
     * @param pageModel -PageModel
     */
    public static void  playVideo(Context context, PlayList playList, List<VideoCard> videoCards, VideoCard selectedVideoCard, PageModel pageModel) {
        try {
            shouldStartActivity = true;
            Intent playVideoIntent = new Intent(context, MobiPlayVideo.class);
            Bundle bundle = new Bundle();
            bundle.putString(GlobalVars.currentPlayListTag, playList != null ? playList.getEntity_id() : "");
//            bundle.putParcelableArrayList(GlobalVars.playListVideos, videoCards1);
            bundle.putString(GlobalVars.selectedVideoToPlayTag, selectedVideoCard.getId());
//            bundle.putParcelable(GlobalVars.currentPageModelTag,  pageModel); // parse the page model to the video player page
            if (  pageModel != null) {
                bundle.putInt(GlobalVars.currentPageModelTag, pageModel.getPage_type_id()); // parse the page model to the video player page
//                MobiPlayVideo.muPageId = playList != null ? pageModel.getPage_id() : -1;
            }
//            MobiPlayVideo.muVideoId = selectedVideoCard.getId();
//            MobiPlayVideo.muPlaylistId = playList != null ? playList.getEntity_id() : "";
            playVideoIntent.putExtras(bundle);
            context.startActivity(playVideoIntent);
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }


    /**
     * Make Activity Full Screen
     * @param activity - Activity
     */
    public static  void makeFullScreen(Activity activity) {
       try {
           View mDecorView = activity.getWindow().getDecorView();
           mDecorView.setSystemUiVisibility(View.GONE);
           if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
               activity.getWindow().getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
           }
           if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P){
               activity.getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                       WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
           }
//        activity.getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION| View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
           activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
//        activity.requestWindowFeature(Window.FEATURE_NO_TITLE);
           activity.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

       } catch (Exception e) {
           GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
       }
    }


    /**
     * Show Cast Devices
     * @param activity - Activity
     * @param listener - ConnectableDeviceListener
     * @param discoveryManager - DiscoveryManager
     */
    public static void showCastDevices(Activity activity, ConnectableDeviceListener listener, DiscoveryManager...discoveryManager) {
//        if (discoveryManager.length > 0 && discoveryManager[0] != null && discoveryManager[0].getAllDevices().isEmpty()) {
//            castDiscoverDevices();
//        }
        DevicePicker devicePicker = new DevicePicker(activity);
        AlertDialog dialog = devicePicker.getPickerDialog("Cast to", (adapterView, view, i, l) -> {
            GlobalVars.mDevice = (ConnectableDevice) adapterView.getItemAtPosition(i);
            GlobalVars.mDevice.addListener(listener);
            GlobalVars.mDevice.connect();
        });
        dialog.show();
    }


    /**
     * Cast Discover Devices
     * @return DiscoveryManager
     */
    public static DiscoveryManager castDiscoverDevices() {
        DiscoveryManager discoveryManager = DiscoveryManager.getInstance();
        discoveryManager.start();
        return discoveryManager;
    }

    @OptIn(markerClass = UnstableApi.class) public static  void  playCast(ConnectableDevice castDevice, VideoCard videoCard, MediaPlayer.LaunchListener listener) {
        String mimeType = MimeTypes.APPLICATION_MP4;

        if (GlobalFuncs.hasValue(videoCard.getContent_type()) && videoCard.getContent_type().equals("audio")) {
            mimeType = MimeTypes.BASE_TYPE_AUDIO;
        }


        if (videoCard.isUse_hls() || videoCard.getStreamURL().endsWith("m3u8".toLowerCase())) {
            mimeType = MimeTypes.APPLICATION_M3U8;
        }

        MediaInfo mediaInfo = new MediaInfo.Builder(videoCard.getStreamURL(),mimeType)
                .setTitle(videoCard.getTitle())
                .setDescription(videoCard.getDescription())
                .setIcon(videoCard.getThumbnail())
                .build();

        try {
            if ( videoCard.getCaptions() != null ) {
                SubtitleInfo subtitleInfo = null;
                try {
                    for (VideoCaption videoCaption :videoCard.getCaptions()) {
                        subtitleInfo = new SubtitleInfo.Builder(
                                videoCaption.getSrc())
                                .setMimeType(MimeTypes.TEXT_VTT)
                                .setLabel(videoCaption.getLabel())
                                .setLanguage(videoCaption.getSrclang())
                                .build();
                        break;
                    }
                } catch (Exception e) {
                    GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
                }

                if (subtitleInfo != null) {
                    mediaInfo = new MediaInfo.Builder(videoCard.getStreamURL(), mimeType)
                            .setTitle(videoCard.getTitle())
                            .setDescription(videoCard.getDescription())
                            .setIcon(videoCard.getThumbnail())
                            .setSubtitleInfo(subtitleInfo)
                            .build();
                }
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        castDevice.getCapability(MediaPlayer.class).playMedia(mediaInfo, false, listener);
    }

    public static void getSendPair(Context ctx, DeviceService service) {
        final EditText taskEditText = new EditText(ctx);
        AlertDialog dialog = new AlertDialog.Builder(ctx)
                .setTitle("Cast")
                .setMessage("Enter the pairing key")
                .setView(taskEditText)
                .setPositiveButton("Reset", (dialog1, which) -> {
                    if (taskEditText.getText() != null) {
                        service.sendPairingKey(taskEditText.getText().toString());
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();
    }

}
