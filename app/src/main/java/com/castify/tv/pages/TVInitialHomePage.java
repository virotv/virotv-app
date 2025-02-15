package com.castify.tv.pages;

import static com.castify.shared.utils.GlobalFuncs.showPageProgressLoader;

import android.os.Bundle;
import android.transition.TransitionManager;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.bosphere.fadingedgelayout.FadingEdgeLayout;
import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.tv.activities.TVHome;
import com.castify.tv.rowvideos.InitialHomeVideos;
import com.castify.tv.utils.FontStyles;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TVInitialHomePage extends Fragment {
    // Layouts
    public LinearLayout videoStatistics;
    public FrameLayout  homeVideos;

    // Images
    final int MAX_LENGTH = 197;
    Bundle bundle;
    public View homeRootView;
    PageModel pageModel = null;

    public TVInitialHomePage() {}
    public static TVInitialHomePage newInstance() {
        return new TVInitialHomePage();
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View homeView =  inflater.inflate(R.layout.tv_home, container, false);
        homeRootView = homeView;
        try {
            bundle = getArguments();
            homeVideos = homeView.findViewById(R.id.homePageVideos);
            android.transition.Slide transition = new android.transition.Slide(Gravity.BOTTOM);
            transition.setDuration(300);
            loadData();
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return homeView;
    }


    @Override
    public void onResume() {
        super.onResume();
        AppAnalytics.trackScreens(requireContext(), pageModel);
    }



//    public void showDialog(VideoCard videoCard, PageModel pageModel, List<PlayList> categories) {
//        TVDynamicViews.loadVideoDetailsDialog(getContext(), videoDetailsDialog, dialogContainer, exitDetailsDialog, videoCard, pageModel, categories);
//        videoDetailsDialog.setVisibility(View.VISIBLE);
//
//    }

    public void loadData() {
        List<PlayList> homePlayList = new ArrayList<>();

            assert bundle != null;
            pageModel = bundle.getParcelable(GlobalVars.currentPageModelTag);
            if (pageModel != null) {
                if (pageModel.getCategoryIds() != null && pageModel.getCategoryIds().length > 0) {
                    List<PlayList> homeContainers = DataOrganizer.getPageContainer(pageModel.getPage_id());
                    PlayList homeContainer = homeContainers.get(0);
                    if (homeContainer != null) {
                        List<PlayList> homeCats = DataOrganizer.getContainerCategories(homeContainer);
                        homePlayList = new ArrayList<>();
                        homePlayList.add(homeContainer);
                        homePlayList.addAll(homeCats);

                    }
                }

                if (pageModel.getPlaylists() != null && pageModel.getPlaylists().length > 0) {
                    homePlayList.addAll(DataOrganizer.getPagePlaylists(pageModel));
                }
            }

            String categoryId = bundle.getString(GlobalVars.categoryId);
            PlayList category =  DataOrganizer.getCategory(categoryId);
            if (category != null) {
                homePlayList.addAll(DataOrganizer.getCategoryPlaylists(category));
            }


        FragmentManager fragmentManager = getParentFragmentManager();
        FragmentTransaction ft = fragmentManager.beginTransaction();

        InitialHomeVideos initialHomePage = InitialHomeVideos.newInstance();
        boolean finalIdHub = false;
        try {
            if ( bundle != null) {
                finalIdHub = bundle.getBoolean(GlobalVars.isHub);
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }

//        initialHomePage.initVars(this, homePlayList, pageModel, finalIdHub);
//        ft.replace(R.id.homeVideos, initialHomePage);
        ft.commit();
        showPageProgressLoader(((TVHome) requireActivity()), false);
    }
}
