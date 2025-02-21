package com.pixentv.mobile.activities;

import android.content.res.Configuration;
import android.os.Bundle;import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pixentv.R;
import com.pixentv.mobile.adapters.AllCategoriesAdapter;
import com.pixentv.mobile.fragments.MobiInitialHome;
import com.pixentv.shared.models.PageModel;
import com.pixentv.shared.models.PlayList;
import com.pixentv.shared.models.VideoCard;
import com.pixentv.shared.utils.DataOrganizer;
import com.pixentv.shared.utils.GlobalVars;
import com.pixentv.shared.utils.WrapContentLinearLayoutManager;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Activity to display all categories for a given page
 */
public class AllCategories extends AppCompatActivity implements AllCategoriesAdapter.OnCatListener {
    RecyclerView allCategoriesRV;
    List<VideoCard> myListVideos;
    ConstraintLayout myListRootLayout;
    PageModel pageModel;
    public Toolbar allCategoriesToolbar;
    MobiInitialHome initialHomeFrag;

    /**
     * Called when the activity is starting.
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mobile_activity_all_categories);
        allCategoriesRV = findViewById(R.id.allCategoriesRV);
        myListRootLayout = findViewById(R.id.myListRootLayout);
        myListVideos = DataOrganizer.getMyListPlaylist();
        allCategoriesToolbar = findViewById(R.id.allCategoriesToolbar);
        setSupportActionBar(allCategoriesToolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        Objects.requireNonNull(getSupportActionBar()).setDisplayShowHomeEnabled(true);
        Objects.requireNonNull(getSupportActionBar()).setTitle("Categories");
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            pageModel = bundle.getParcelable(GlobalVars.currentPageModelTag);
            if (pageModel != null ) {
                // Get categories for the current page
                List<PlayList> pageCategories = new ArrayList<>();
                List<PlayList> pageContainers  = DataOrganizer.getPageContainer(pageModel.getPage_id());
                if (pageContainers.size() > 0) {
                    PlayList pageContainer = pageContainers.get(0);
                    pageCategories = DataOrganizer.getPageChildCategories(pageContainer);
                }
                if (pageCategories.size() == 0) {
                    pageCategories = DataOrganizer.getPageCategories(pageModel);
                }

                // Set up RecyclerView to display categories
                AllCategoriesAdapter adp = new AllCategoriesAdapter(this, pageCategories, this);
                LinearLayoutManager linearLayoutManager = new WrapContentLinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
                allCategoriesRV.setLayoutManager(linearLayoutManager);
                allCategoriesRV.setAdapter(adp);
            }
        }
    }



    /**
     * Called by the system when the device configuration changes while your
     * activity is running.
     * @param newConfig The new device configuration.
     */
    @Override
    public void onConfigurationChanged(@NonNull @NotNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    /**
     * Called when the activity has detected the user's press of the back
     * key.
     */
    @Override
    public void onBackPressed() {
        if(initialHomeFrag !=null && initialHomeFrag.dialogHolder.getVisibility() == View.VISIBLE) {
            initialHomeFrag.dialogHolder.setVisibility(View.GONE);
            return;
        }
        Objects.requireNonNull(getSupportActionBar()).setTitle("Categories");
        super.onBackPressed();
    }

    /**
     * This hook is called whenever an item in your options menu is selected.
     * @param item The menu item that was selected.
     * @return boolean Return false to allow normal menu processing to
     *         proceed, true to consume it here.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { // Handle up navigation
            Objects.requireNonNull(getSupportActionBar()).setTitle("Categories");
            super.onBackPressed();
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Handle click events on category items
     * @param pos The position of the clicked item
     * @param view The clicked view
     * @param category The PlayList associated with the clicked category
     */
    @Override
    public void OnCatClickListener(int pos, View view, PlayList category) {
        initialHomeFrag = new MobiInitialHome();
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        Bundle bundle = new Bundle();
        bundle.putString(GlobalVars.currentPlayListTag, category.getEntity_id());
        bundle.putInt(GlobalVars.currentPageModelTag, pageModel.getPage_type_id()); // parse the page model to the video player page
        bundle.putBoolean("is_a_cat", true);
        initialHomeFrag.setArguments(bundle)    ;
        ft.addToBackStack(null);
        ft.replace(R.id.myListRootLayout, initialHomeFrag).commit(); // Replace layout with fragment displaying category content
        Objects.requireNonNull(getSupportActionBar()).setTitle("Category - " + category.getName());
    }
}