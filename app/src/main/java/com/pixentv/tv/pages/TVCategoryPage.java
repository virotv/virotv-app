package com.pixentv.tv.pages;

import static com.pixentv.shared.utils.GlobalFuncs.showPageProgressLoader;

import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.pixentv.R;
import com.pixentv.shared.models.Analytics;
import com.pixentv.shared.utils.AppAnalytics;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;
import com.pixentv.tv.activities.TVHome;
import com.pixentv.tv.rowvideos.Categories;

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
        if (GlobalVars.categories != null) {
            FragmentManager fragmentManager = this.getParentFragmentManager();
            FragmentTransaction ft = Objects.requireNonNull(fragmentManager).beginTransaction();
            Categories ct = Categories.newInstance();
            ft.replace(R.id.categories, ct);
            ft.commit();
            showPageProgressLoader(((TVHome) requireActivity()), false);
        }
    }
}
