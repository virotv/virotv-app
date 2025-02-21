package com.pixentv.mobile.activities;

import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pixentv.R;
import com.pixentv.mobile.adapters.SearchableVideosAdapter;
import com.pixentv.mobile.utils.ApplovinSDK;
import com.pixentv.mobile.utils.MobiDynamicViews;
import com.pixentv.mobile.utils.MobileUtils;
import com.pixentv.shared.models.PageModel;
import com.pixentv.shared.models.VideoCard;
import com.pixentv.shared.utils.AppAnalytics;
import com.pixentv.shared.utils.DataOrganizer;
import com.pixentv.shared.utils.DeviceUtils;
import com.pixentv.shared.utils.ExtraLayout;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;
import com.connectsdk.service.capability.MediaControl;
import com.connectsdk.service.capability.MediaPlayer;
import com.connectsdk.service.command.ServiceCommandError;
import com.connectsdk.service.sessions.LaunchSession;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public class MobiSearch extends AppCompatActivity implements SearchableVideosAdapter.OnVideoClickLister {

    RecyclerView searchRV;
    SearchView search;
    TextView searchCount;
    ImageButton backBtn;
    List<VideoCard> searchResult;
    SearchableVideosAdapter adapter;
    ConstraintLayout searchRootLayout;
    PageModel pageModel;

    public  ConstraintLayout videoDetailsDialog;
    public LinearLayout dialogHolder;
    public VideoCard selectedVideoCard;

    public MediaPlayer.LaunchListener listener;
    public LaunchSession castLaunchSession;
    public MediaControl castMediaControl;

    /**
     *  onCreate
     * @param savedInstanceState Bundle
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mobile_activity_search);
        searchRV = findViewById(R.id.searchRV);
        search = findViewById(R.id.search);
        searchCount = findViewById(R.id.searchCount);
        backBtn = findViewById(R.id.backBtn);
        searchRootLayout = findViewById(R.id.myListRootLayout);
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            int pageId = bundle.getInt(GlobalVars.currentPageID);
            pageModel = DataOrganizer.getPage(null, null, 0, pageId);
        }

        adapter = new SearchableVideosAdapter(this, this, pageModel, GlobalFuncs.searchVideo(null), null);

        search.setActivated(true);
        search.setQueryHint("Type video title here");
        search.onActionViewExpanded();
        search.setIconified(false);
        search.clearFocus();

        listener = new MediaPlayer.LaunchListener() {
            @Override
            public void onSuccess(MediaPlayer.MediaLaunchObject object) {
                castLaunchSession = object.launchSession;
                castMediaControl = object.mediaControl;
            }

            @Override
            public void onError(ServiceCommandError error) {
                Log.d("App Tag", "Play media failure: " + error);
            }
        };

        pageModel = DataOrganizer.getPage(null, "search",-1, -1);
        GlobalFuncs.configStatusBar(this, Color.TRANSPARENT);
        new AppAnalytics(GlobalVars.PAGE_CLICK, null, pageModel).start();

        backBtn.setOnClickListener(v -> finish());
        search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchResult = GlobalFuncs.searchVideo(newText);
                adapter.setFilter(searchResult);
                String s = null;

                if (newText.isEmpty()) {
                    searchCount.setText(null);
                    return false;
                }

                if (searchResult.size() == 0) {
                    s = getResources().getString(R.string.video_not_found);
                }else if (searchResult.size() == 1 ) {
                    s = searchResult.size() + " Video Found" ;
                } else {
                    if (newText.length() >= 2) {
                         s = searchResult.size() + " Videos Found" ;
                    }
                }

                if(newText.length() > 3 && searchResult.size() == 0) {
                    GlobalFuncs.runOnNewThread(() -> new AppAnalytics( GlobalVars.CONTENT_SEARCH, null, null, newText).start());
                }
                searchCount.setText(s);

                return false;
            }
        });

        GlobalFuncs.setPageBg(this, searchRootLayout, pageModel)    ;

        setScreenConfig();
        ApplovinSDK.applovinInterAd(this, GlobalVars.AdPoints.on_page_click, pageModel != null? pageModel.getPage_id() : GlobalVars.searchPageId, null);
        ApplovinSDK.applovinBannerAd( this, findViewById(R.id.maxBannerAdHolder), GlobalVars.AdPoints.on_page_click);

//        GlobalFuncs.changeToTRL(this);
    }


    /**
     *  OnClickVideoLister
     * @param position int
     * @param view View
     * @param videoCard VideoCard
     */
    @Override
    public void OnClickVideoLister(int position, View view, VideoCard videoCard) {

        if (searchResult == null || searchResult.size() == 0) {
            searchResult = GlobalFuncs.searchVideo("");
        }
        videoCard = searchResult.get(position);

        MobileUtils.searchedVideos = searchResult;
//        if (searchResult.size() > 20) {
//            searchResult = searchResult.subList(0, 10);
//        }
        selectedVideoCard = videoCard;
        GlobalFuncs.hideKeyboard(this);
        MobiDynamicViews.videoInfoDialog(this, getWindow().getDecorView().getRootView(), null, selectedVideoCard,  searchResult, pageModel);
    }



    /**
     *  onConfigurationChanged
     * @param newConfig Configuration
     */
    @Override
    public void onConfigurationChanged(@NonNull @NotNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        setScreenConfig();
    }


    /**
     *  setScreenConfig
     */
    void setScreenConfig(){
        ExtraLayout layoutManager = new ExtraLayout(this);
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        layoutManager.setExtraLayoutSpace(2 *   DeviceUtils.getScreenHeight(this));
        searchRV.setLayoutManager(layoutManager);
        searchRV.setAdapter(adapter);
    }

    /**
     *  onResume
     */
    @Override
    protected void onResume() {
        super.onResume();
        AppAnalytics.trackScreens(this);
    }
}
