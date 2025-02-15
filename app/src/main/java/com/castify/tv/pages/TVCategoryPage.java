package com.castify.tv.pages;

import static com.castify.shared.utils.GlobalFuncs.showPageProgressLoader;

import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.PageItem;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.graphics.PageGraphics;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.tv.activities.TVHome;
import com.castify.tv.adapters.CategoryAdapter;
import com.castify.tv.rowvideos.Categories;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TVCategoryPage extends Fragment  {
    ConstraintLayout categoriesContainer;
    public TVCategoryPage() {}
    public static TVCategoryPage newInstance() {
        return new TVCategoryPage();
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View catPage =  inflater.inflate(R.layout.tv_cat_page, container, false);
        categoriesContainer = catPage.findViewById(R.id.categories);
        try {
            Analytics.navigation(Analytics.NavEvents.PAGE_CATEGORIES);
            GlobalFuncs.showPageProgressLoader((TVHome) requireActivity(), false);
            loadCategories();
            new Handler().postDelayed(() -> categoriesContainer.requestFocus(), 100);
            } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }return catPage;
    }

    @Override
    public void onResume() {
        super.onResume();
        AppAnalytics.trackScreens(requireContext(), null);
    }


    public void loadCategories() {
        List<PlayList> allCategories = DataOrganizer.getAllCategories();
        if (allCategories != null) {
            List<PlayList> categories = new ArrayList<>();
            for (PlayList playList : allCategories) {
                try {
                    if (playList.getPlaylist_ids() == null || playList.getPlaylist_ids().length == 0 || playList.getName() == null ||  playList.getName().isEmpty()) {
                        continue;
                    }
                    playList.setBgImage(R.drawable.carousel_category_default);
                    categories.add(playList);
                } catch (Exception e) {
                    GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {
                    }.getClass().getEnclosingMethod()), e);
                }
            }
            if (categories.isEmpty()) {
                return;
            }
            FragmentManager fragmentManager = this.getParentFragmentManager();
            FragmentTransaction ft = Objects.requireNonNull(fragmentManager).beginTransaction();
            Categories ct = Categories.newInstance();
            ct.initVars(categories);
            ft.replace(R.id.categories, ct);
            ft.commit();
            showPageProgressLoader(((TVHome) requireActivity()), false);
        }
    }
}
