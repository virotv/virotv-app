package com.castify.tv.pages;

import static com.castify.shared.utils.GlobalFuncs.showPageProgressLoader;

import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.PlayerUtils;
import com.castify.tv.activities.TVHome;
import com.castify.tv.rowvideos.InitialHomeVideos;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TVHomePage extends Fragment {
    Bundle bundle;
    public View homeRootView;
    PageModel pageModel = null;
    InitialHomeVideos initialHomePage;

    public TVHomePage() {}
    public static TVHomePage newInstance() {
        return new TVHomePage();
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View homeView =  inflater.inflate(R.layout.tv_home, container, false);
        homeRootView = homeView;
        try {
            Analytics.navigation(Analytics.NavEvents.PAGE_HOME);
            bundle = getArguments();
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

    public void loadData() {
        List<PlayList> homePlayList = DataOrganizer.getAllPlaylists();
        FragmentManager fragmentManager = getParentFragmentManager();
        FragmentTransaction ft = fragmentManager.beginTransaction();

        initialHomePage = InitialHomeVideos.newInstance();
        boolean finalIdHub = false;
        try {
            if ( bundle != null) {
                finalIdHub = bundle.getBoolean(GlobalVars.isHub);
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }

        initialHomePage.initVars(this, pageModel, finalIdHub);
        ft.replace(R.id.homePageVideos, initialHomePage);
        ft.commit();
        showPageProgressLoader(((TVHome) requireActivity()), false);
    }
    public  void notifyAdapterChanged() {
        initialHomePage.notifyAdapterChanged();
    }

    public  void setSelectedRowPos(int pos) {
        initialHomePage.setSelectedRowPos(pos);
    }

    public  int getSelectedRowPos() {
        return initialHomePage.getSelectedRowPos();
    }
}
