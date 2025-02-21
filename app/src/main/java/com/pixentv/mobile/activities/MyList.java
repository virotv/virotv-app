package com.pixentv.mobile.activities;

import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pixentv.R;
import com.pixentv.mobile.adapters.SearchableVideosAdapter;
import com.pixentv.mobile.utils.MobiDynamicViews;
import com.pixentv.shared.models.PageModel;
import com.pixentv.shared.models.VideoCard;
import com.pixentv.shared.utils.AppAnalytics;
import com.pixentv.shared.utils.DataOrganizer;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;
import com.pixentv.shared.utils.WrapContentLinearLayoutManager;
import com.pixentv.tv.dialogs.AlertDialogs;
import com.pixentv.tv.dialogs.DialogMessage;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MyList extends AppCompatActivity implements SearchableVideosAdapter.OnVideoClickLister {
    RecyclerView myListRV;
    List<VideoCard> myListVideos;
    SearchableVideosAdapter adapter;
    ConstraintLayout myListRootLayout;
    PageModel pageModel;

    LinearLayout dialogHolder;
    Toolbar my_list_toolbar;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mobile_activity_mylist);

        myListRV = findViewById(R.id.myListRV);
        myListRootLayout = findViewById(R.id.myListRootLayout);
        dialogHolder = findViewById(R.id.dialogHolder);
        my_list_toolbar = findViewById(R.id.my_list_toolbar);
        setSupportActionBar(my_list_toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        Objects.requireNonNull(getSupportActionBar()).setDisplayShowHomeEnabled(true);
        Objects.requireNonNull(getSupportActionBar()).setTitle(R.string.my_list);

        myListVideos = DataOrganizer.getMyListPlaylist();
        if (myListVideos.isEmpty())  {
            DialogMessage message = DialogMessage.CUSTOM_MESSAGE;
            message.setDynamicMessage("My Favourites", "No Videos added yet", null, "OK");
            AlertDialogs.showOptionMessage(
                    this,message,
                    null,this::finish
            );
            return;
        }

        GlobalFuncs.configStatusBar(this, Color.TRANSPARENT);
        new AppAnalytics(GlobalVars.PAGE_CLICK, null, pageModel).start();
       loadData();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public void onRestart() {
        super.onRestart();
        loadData();
    }

    /**
     * OnClickVideoLister
     * @param position
     * @param view
     * @param videoCard
     */
    @Override
    public void OnClickVideoLister(int position, View view, VideoCard videoCard) {
        ArrayList<Runnable> funcs = new ArrayList<>();
        funcs.add(null);
        funcs.add(()-> {
            myListVideos = DataOrganizer.getMyListPlaylist();
            loadData();
            if (myListVideos.isEmpty())  {
                dialogHolder.setVisibility(View.GONE);
                DialogMessage message = DialogMessage.CUSTOM_MESSAGE;
                message.setDynamicMessage("My Favourites", "You have cleared all videos", null, "OK");

                AlertDialogs.showOptionMessage(
                        this,message,
                        null,this::finish
                );
                return;
            }
        });

        MobiDynamicViews.videoInfoDialog(this,  getWindow().getDecorView().getRootView(), null, videoCard,  myListVideos, pageModel,  funcs);
    }


    /**
     * OnConfigurationChanged
     * @param newConfig - The new device configuration
     */
    @Override
    public void onConfigurationChanged(@NonNull @NotNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }


    /**
     * Loads and sets up data for the RecyclerView used to display searchable videos.
     */
    void loadData(){
        adapter = new SearchableVideosAdapter(this,  this); // Initialize the adapter for the RecyclerView
        pageModel = DataOrganizer.getPage(null, "search",-1, -1); // Retrieve page data for search results (likely from a data source)
        LinearLayoutManager layoutManager = new WrapContentLinearLayoutManager(this); // Create a LinearLayoutManager for vertical scrolling
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL); // Explicitly set orientation to vertical
        myListRV.setLayoutManager(layoutManager); // Set the layout manager for the RecyclerView
        myListRV.setAdapter(adapter); // Set the adapter to provide data to the RecyclerView
    }
}
