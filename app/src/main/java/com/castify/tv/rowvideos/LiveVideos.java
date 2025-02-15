

package com.castify.tv.rowvideos;

import android.os.Bundle;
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

import com.castify.shared.models.Analytics;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.tv.activities.TVHome;
import com.castify.tv.pages.CategoryVideosPage;
import com.castify.tv.presenters.CustomVerticalGridPresenter;
import com.castify.tv.presenters.ContentCardDefault;
import com.castify.tv.utils.TVUtils;

import java.util.Objects;

public class LiveVideos extends VerticalGridSupportFragment {
    final int COL_NUM = 5;
    private ArrayObjectAdapter mAdapter;
    PlayList category;
    CategoryVideosPage categoryVideosPage;
    VerticalGridView gridView;

    public LiveVideos() {}

    public void initVars(CategoryVideosPage categoryVideosPage, PlayList category) {
        this.categoryVideosPage = categoryVideosPage;
        this.category = category;
    }

    public static LiveVideos newInstance() {
        return new LiveVideos();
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
            CustomVerticalGridPresenter gridPresenter = new CustomVerticalGridPresenter(FocusHighlight.ZOOM_FACTOR_NONE, false, 20f);
            gridPresenter.setShadowEnabled(false);
            gridPresenter.setNumberOfColumns(COL_NUM);
            setGridPresenter(gridPresenter);
            mAdapter = new ArrayObjectAdapter(new ContentCardDefault(153, 153, true, true));
            mAdapter.setHasStableIds(false);
            setAdapter(mAdapter);
            loadRows();
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }

    }

    private void loadRows() {
       try {
           int index = 0;
           for (VideoCard videoCard : GlobalVars.allVideos) {
               if (videoCard.isIs_live_streaming()) {
                   mAdapter.add(index++, videoCard);
               }
           }
       }  catch (Exception e) {
           GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
       }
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
                   TVUtils.goToDetailsPage(getParentFragmentManager(), videoCard, null);
                   Analytics.click(Analytics.ClickEvents.CLICK_CAROUSEL, Analytics.NavEvents.PAGE_CATEGORY_VIDEOS);
                   new AppAnalytics( GlobalVars.CAROUSEL_CLICK, (VideoCard) item, null).start();
               }

           } catch (Exception e) {
               GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
           }
        }
    }

    public final class ItemViewSelectedListener implements OnItemViewSelectedListener {
        private Presenter.ViewHolder previousItemViewHolder;
        @Override
        public void onItemSelected(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
            try {
                // Clear the listener for the previous item
                if (previousItemViewHolder != null && previousItemViewHolder != itemViewHolder) {
                    GlobalFuncs.clearKeyListenerForItem(previousItemViewHolder);
                }
                previousItemViewHolder = itemViewHolder;

                // Get the selected position
                int pos = gridView.getSelectedPosition();
                int numColumns = 3; // Set your grid column count

                // Get the view for the currently selected item
//                View childView = Objects.requireNonNull(gridView.findViewHolderForAdapterPosition(pos)).itemView;

                // Set OnKeyListener for the selected view
                itemViewHolder.view.setOnKeyListener((v, keyCode, event) -> {
                    if (event.getAction() == KeyEvent.ACTION_DOWN) {
                        // Handle DPAD_UP for the first row
                        if (keyCode == KeyEvent.KEYCODE_DPAD_UP && pos < numColumns) { // First row
                            ((TVHome) requireActivity()).menuBarPanel.requestFocus();
                            return true; // Consume the event
                        }
                        return keyCode == KeyEvent.KEYCODE_DPAD_LEFT && pos % numColumns == 0; // Consume the event
                    }
                    return false;
                });
            } catch (Exception e) {
                GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
            }
        }

    }

}
