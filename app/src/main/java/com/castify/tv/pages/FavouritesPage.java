package com.castify.tv.pages;

import static com.castify.shared.utils.GlobalFuncs.showPageProgressLoader;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.leanback.widget.HorizontalGridView;

import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.PlayerUtils;
import com.castify.tv.activities.TVHome;
import com.castify.tv.rowvideos.CategoryVideos;
import com.castify.tv.rowvideos.FavSuggestions;
import com.castify.tv.rowvideos.FavouritesVideos;
import com.castify.tv.rowvideos.InitialHomeVideos;
import com.castify.tv.utils.TVUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FavouritesPage extends Fragment  {
    public LinearLayout favFilters;
    public ConstraintLayout favPlaceHolder, favTopLayout;
    public Button allBtn;
    FrameLayout favVideos;
    public int selectedItem;
    public HorizontalGridView horizontalViewWithFocus;
    public FavouritesPage() {}
    public static FavouritesPage newInstance() {return new FavouritesPage();}


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view =  inflater.inflate(R.layout.tv_favourites_page, container, false);
        try {
            Analytics.navigation(Analytics.NavEvents.PAGE_FAVOURITES);
            allBtn = view.findViewById(R.id.allBtn);
            favTopLayout = view.findViewById(R.id.favTopLayout);
            Button moviesBtn = view.findViewById(R.id.moviesBtn);
            Button tvShowsBtn = view.findViewById(R.id.tvShowsBtn);
            favFilters = view.findViewById(R.id.favFilters);
            favPlaceHolder = view.findViewById(R.id.favPlaceHolder);
            favVideos = view.findViewById(R.id.favVideos);

            setOnFocusBtn(allBtn);
            setOnFocusBtn(moviesBtn);
            setOnFocusBtn(tvShowsBtn);

            FragmentManager fragmentManager = this.getParentFragmentManager();
            FragmentTransaction ft = Objects.requireNonNull(fragmentManager).beginTransaction();

            List<VideoCard> videoCards = DataOrganizer.getVideosByPrefIds(GlobalVars.myListSPref);
            if (!videoCards.isEmpty()) {
                favPlaceHolder.setVisibility(View.INVISIBLE);
                favFilters.setVisibility(View.VISIBLE);
                FavouritesVideos fv = new FavouritesVideos();
                fv.initVars(this, null);
                ft.replace(R.id.favVideos, fv);
                favTopLayout.setVisibility(View.GONE);
                int paddingStart = getResources().getDimensionPixelSize(R.dimen.screen_edge_padding_start);
                favVideos.setPadding(paddingStart, 0, 0, 0);
            } else {
                Log.e("hdedbjenkdm", selectedItem+"");
                favPlaceHolder.setVisibility(View.VISIBLE);
                favFilters.setVisibility(View.INVISIBLE);
                FavSuggestions favSuggestions = new FavSuggestions();
                favSuggestions.initVars(this);
                ft.replace(R.id.favVideos, favSuggestions);
                favTopLayout.setVisibility(View.VISIBLE);
                favVideos.setPadding(0, 0, 0, 0);
            }
            favFilters.setVisibility(View.GONE);
            ft.commit();
            showPageProgressLoader(((TVHome) requireActivity()), false);
            new Handler().postDelayed(() -> favVideos.requestFocus(), 100);

        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }return view;
    }


    @Override
    public void onResume() {
        super.onResume();
        AppAnalytics.trackScreens(null);
    }

    public  void setOnFocusBtn(Button btn) {
        Drawable icon = ContextCompat.getDrawable(requireContext(), R.drawable.icon_check);
        btn.setCompoundDrawablesWithIntrinsicBounds(icon, null, null, null);
        btn.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                btn.setTextColor(Color.BLACK);
            } else {
                btn.setTextColor(Color.WHITE);
            }
        });
    }
}
