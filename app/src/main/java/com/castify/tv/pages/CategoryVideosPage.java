package com.castify.tv.pages;

import static com.castify.shared.utils.GlobalFuncs.showPageProgressLoader;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.Category;
import com.castify.shared.models.PlayList;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.tv.activities.TVHome;
import com.castify.tv.rowvideos.CategoryVideos;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CategoryVideosPage extends Fragment  {
    public FrameLayout catVideos;
    Category selectedCategory;
    TextView categoryTitle;
    public ImageView bgImage;
    public CategoryVideosPage() {}
    public void initVars(Category selectedCategory) {
        this.selectedCategory = selectedCategory;
    }
    public static CategoryVideosPage newInstance() {
        return new CategoryVideosPage();
    }
    Animation fadeIn, fadeOut;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View catPage =  inflater.inflate(R.layout.tv_cat_videos_page, container, false);
        try {
            Analytics.navigation(Analytics.NavEvents.PAGE_CATEGORY_VIDEOS);
            catVideos = catPage.findViewById(R.id.catVideos);
            categoryTitle = catPage.findViewById(R.id.categoryTitle);
            bgImage = catPage.findViewById(R.id.bgImage);
            categoryTitle.setText(selectedCategory.getName());
            GlobalFuncs.showPageProgressLoader((TVHome) requireActivity(), false);
            // Load animations
            fadeIn = AnimationUtils.loadAnimation(requireContext(), R.anim.fade_in);
            fadeOut = AnimationUtils.loadAnimation(requireContext(), R.anim.fade_out);
            // Start fade-in animation
            bgImage.startAnimation(fadeIn);
            // Set fade-out animation to start after fade-in
            loadCategoryVideos();
            new Handler().postDelayed(()-> {
                catVideos.requestFocus();
            }, 50);
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }return catPage;
    }

    @Override
    public void onResume() {
        super.onResume();
        AppAnalytics.trackScreens(requireContext(), null);
    }

    public  void changeBgImage(String url) {
        bgImage.startAnimation(fadeOut);
        fadeOut.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationEnd(Animation animation) {
                GlobalFuncs.loadImage(url, requireContext(), bgImage);
                // Start fade-in animation
                bgImage.startAnimation(fadeIn);
            }

            @Override
            public void onAnimationStart(Animation animation) {}

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });
    }

    public void loadCategoryVideos() {
        catVideos.setVisibility(View.VISIBLE);
        FragmentManager fragmentManager = this.getParentFragmentManager();
        FragmentTransaction ft = Objects.requireNonNull(fragmentManager).beginTransaction();
        CategoryVideos cv = CategoryVideos.newInstance();
        Bundle bundle = new Bundle();
        bundle.putString("title", "CategoryVideos".toLowerCase());
        cv.setArguments(bundle);
        cv.initVars( this, selectedCategory);
        ft.replace(R.id.catVideos, cv);
        ft.commit();
        showPageProgressLoader(((TVHome) requireActivity()), false);

//        List<PlayList> playLists = DataOrganizer.getCategoryPlaylists(this.selectedCategory);
//        if (playLists != null) {
//            List<PlayList> cleanedCategories = new ArrayList<>();
//            for (PlayList playList : playLists) {
//                try {
//                    if (playList.getItemIds() == null || playList.getItemIds().length == 0) {
//                        continue;
//                    }
//                    cleanedCategories.add(playList);
//                } catch (Exception e) {
//                    GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {
//                    }.getClass().getEnclosingMethod()), e);
//                }
//            }
//            if (cleanedCategories.isEmpty()) {
//                return;
//            }
//
//        }
    }
}
