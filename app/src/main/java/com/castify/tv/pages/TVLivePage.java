package com.castify.tv.pages;

import static com.castify.shared.utils.GlobalFuncs.showPageProgressLoader;

import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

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
import com.castify.shared.utils.GlobalFuncs;
import com.castify.tv.activities.TVHome;
import com.castify.tv.rowvideos.LiveVideos;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TVLivePage extends Fragment {
    public ConstraintLayout liveVideos;
    PageModel pageModel = null;
    public TVLivePage() {}
    public static TVLivePage newInstance() {
        return new TVLivePage();
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View homeView =  inflater.inflate(R.layout.tv_menu_live, container, false);
        try {
            liveVideos = homeView.findViewById(R.id.liveVideos);
            android.transition.Slide transition = new android.transition.Slide(Gravity.BOTTOM);
            transition.setDuration(300);
            loadData();
            new Handler().postDelayed(() -> liveVideos.requestFocus(), 100);
            Analytics.navigation(Analytics.NavEvents.PAGE_LIVE);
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
        FragmentManager fragmentManager = getParentFragmentManager();
        FragmentTransaction ft = fragmentManager.beginTransaction();
        LiveVideos liveVideos = LiveVideos.newInstance();
        ft.replace(R.id.liveVideos, liveVideos);
        ft.commit();
        showPageProgressLoader(((TVHome) requireActivity()), false);
    }
}
