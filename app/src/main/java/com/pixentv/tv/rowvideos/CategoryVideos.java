

package com.pixentv.tv.rowvideos;

import static com.pixentv.shared.utils.GlobalVars.categoriesVideos;
import static com.pixentv.shared.utils.GlobalVars.settings;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.leanback.app.VerticalGridSupportFragment;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.FocusHighlight;
import androidx.leanback.widget.OnItemViewClickedListener;
import androidx.leanback.widget.OnItemViewSelectedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;
import androidx.leanback.widget.VerticalGridView;

import com.pixentv.shared.models.Analytics;
import com.pixentv.shared.models.Category;
import com.pixentv.shared.models.VideoCard;
import com.pixentv.shared.utils.AppAnalytics;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;
import com.pixentv.shared.utils.HttpConnect;
import com.pixentv.tv.activities.TVHome;
import com.pixentv.tv.pages.CategoryVideosPage;
import com.pixentv.tv.presenters.ContentCardDefault;
import com.pixentv.tv.presenters.CustomVerticalGridPresenter;
import com.pixentv.tv.utils.TVUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CategoryVideos extends VerticalGridSupportFragment {
    final int COL_NUM = 3;
    private final String TAG = CategoryVideos.class.getSimpleName();
    private ArrayObjectAdapter mAdapter;
    Category category;
    CategoryVideosPage categoryVideosPage;
    public static int clickedItemPos;
    VerticalGridView gridView;

    public CategoryVideos() {}

    public void initVars(CategoryVideosPage categoryVideosPage, Category category) {
        this.categoryVideosPage = categoryVideosPage;
        this.category = category;
    }

    public static CategoryVideos newInstance() {
        return new CategoryVideos();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        gridView = requireView().findViewById(androidx.leanback.R.id.browse_grid);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupRowAdapter();
        setupEventListeners();
    }


    @Override
    public void setSelectedPosition(int position) {
        super.setSelectedPosition(position);
    }

    private void setupRowAdapter() {
        try {
            CustomVerticalGridPresenter gridPresenter = new CustomVerticalGridPresenter(FocusHighlight.ZOOM_FACTOR_NONE, false, 30f);
            gridPresenter.setShadowEnabled(false);
            gridPresenter.setNumberOfColumns(COL_NUM);
            setGridPresenter(gridPresenter);
            mAdapter = new ArrayObjectAdapter(new ContentCardDefault(-1, -1, true, true));
            mAdapter.setHasStableIds(true);
            setAdapter(mAdapter);
            loadRows();
        } catch (Exception e) {
            GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
    }

    private void loadRows() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            List<VideoCard> videoCards = getCategoryVideos();

            handler.post(() -> {
                if (videoCards != null) {
                    for (VideoCard videoCard : videoCards) {
                        mAdapter.add(videoCard);
                    }
                    setSelectedPosition(clickedItemPos);
                }
            });
        });
    }

    private  List<VideoCard> getCategoryVideos() {
        if (category != null && GlobalVars.categoriesVideos.get(category.getId()) != null && !Objects.requireNonNull(GlobalVars.categoriesVideos.get(category.getId())).isEmpty()) {
            return  GlobalVars.categoriesVideos.get(category.getId());
        }
        List<VideoCard> videoCards = new ArrayList<>();
        try {
            String homeData = "https://cdn.jsdelivr.net/gh/ayodorigan/pixent-tv-assets/" + category.getPath();
            if (settings.isTest()){
                homeData = "https://raw.githubusercontent.com/ayodorigan/pixent-tv-assets/refs/heads/main/" + category.getPath();
                homeData = homeData.replace(".json", "_test.json");
            }
            String resData = HttpConnect.getReqStr(homeData, requireContext());
            if (resData != null ) {
                Log.e("categoriesVideos", categoriesVideos.size() + "");
                Gson gson = new Gson();
                Type listType = new TypeToken<List<VideoCard>>() {}.getType();
                videoCards = gson.fromJson(resData, listType);

//                Collections.shuffle(videoCards);
                GlobalVars.categoriesVideos.put(category.getId(), videoCards);
            }
        } catch (Exception e) {
            GlobalFuncs.logError(false,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
        return  videoCards;
    }

    private void setupEventListeners() {
        setOnItemViewClickedListener(new ItemViewClickedListener());
        setOnItemViewSelectedListener(new ItemViewSelectedListener());
    }

    public final class ItemViewClickedListener implements OnItemViewClickedListener {
        @Override
        public void onItemClicked(Presenter.ViewHolder itemViewHolder, Object item,
                                  RowPresenter.ViewHolder rowViewHolder, Row row) {
            try {
                if (item instanceof VideoCard) {
                    VideoCard videoCard = (VideoCard) item;
                    clickedItemPos = mAdapter.indexOf(item);
                    TVUtils.goToDetailsPage(getParentFragmentManager(), videoCard, null);
                    Analytics.click(Analytics.ClickEvents.CLICK_CAROUSEL, Analytics.NavEvents.PAGE_CATEGORY_VIDEOS);
                    new AppAnalytics(GlobalVars.CAROUSEL_CLICK, (VideoCard) item, null).start();
                }

            } catch (Exception e) {
                GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {
                }.getClass().getEnclosingMethod()), e);
            }
        }
    }

    public final class ItemViewSelectedListener implements OnItemViewSelectedListener {
        private Presenter.ViewHolder previousItemViewHolder;
        @Override
        public void onItemSelected(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
            if (!(item instanceof VideoCard)) return;

            VideoCard selectedVideoCard = (VideoCard) item;
            categoryVideosPage.changeBgImage(selectedVideoCard.getThumbnail());

            try {
                // Clear the listener for the previous item
                if (previousItemViewHolder != null && previousItemViewHolder != itemViewHolder) {
                    GlobalFuncs.clearKeyListenerForItem(previousItemViewHolder);
                }
                // Update the previous ViewHolder
                previousItemViewHolder = itemViewHolder;

                // Get the selected position
                int pos = gridView.getSelectedPosition();

                // Set OnKeyListener for the selected view
                itemViewHolder.view.setOnKeyListener((v, keyCode, event) -> {
                    if (event.getAction() == KeyEvent.ACTION_DOWN) {
                        // Handle DPAD_UP for the first row
                        if (keyCode == KeyEvent.KEYCODE_DPAD_UP && pos < COL_NUM) { // First row
                            ((TVHome) requireActivity()).menuBarPanel.requestFocus();
                            return true; // Consume the event
                        }
                        return keyCode == KeyEvent.KEYCODE_DPAD_LEFT && pos % COL_NUM == 0; // Consume the event
                    }
                    return false;
                });
            } catch (Exception e) {
                GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
            }
        }

    }
}

