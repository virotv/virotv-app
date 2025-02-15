

package com.castify.tv.rowvideos;

import static com.castify.shared.utils.GlobalVars.allVideos;

import android.os.Bundle;
import android.os.Handler;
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

import com.annimon.stream.Stream;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.PlayerUtils;
import com.castify.tv.activities.TVHome;
import com.castify.tv.presenters.ContentCardDefault;
import com.castify.tv.presenters.CustomVerticalGridPresenter;
import com.castify.tv.utils.TVUtils;

import java.util.List;
import java.util.Objects;

public class WatchHistory extends VerticalGridSupportFragment {
    final int COL_NUM = 2;
    private ArrayObjectAdapter mAdapter;
    OnKeyDownListener onKeyDownListener;
    OnClickListener onClickListener;
    OnLoadListener onLoadListener;
    private int clickedPosition = -1;
    VerticalGridView gridView;
    public WatchHistory(OnKeyDownListener onKeyDownListener, OnClickListener onClickListener, OnLoadListener onLoadListener, int selectedWatchHistoryPosition) {
        this.onKeyDownListener = onKeyDownListener;
        this.onClickListener = onClickListener;
//        this.clickedPosition = selectedWatchHistoryPosition;
        this.onLoadListener = onLoadListener;
    }

    public WatchHistory(){}
    public static WatchHistory newInstance() {
        return new WatchHistory();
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
            CustomVerticalGridPresenter gridPresenter = new CustomVerticalGridPresenter(FocusHighlight.ZOOM_FACTOR_NONE, false, 60f);
            gridPresenter.setShadowEnabled(false);
            gridPresenter.setNumberOfColumns(COL_NUM);
            setGridPresenter(gridPresenter);
            mAdapter = new ArrayObjectAdapter(new ContentCardDefault(216, 150, false, true, true));
            mAdapter.setHasStableIds(false);
            setAdapter(mAdapter);
            loadRows();
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    private void loadRows() {
       try {
           List<VideoCard> watchHistory = DataOrganizer.getVideosByPrefIds(GlobalVars.watchHistoryPref);
           for (VideoCard videoCard : watchHistory) {
               if (!PlayerUtils.containsKeyInPref(GlobalVars.watchHistoryPref, videoCard.getId())){
                   videoCard.setCwPos(-1);
               }
               mAdapter.add(videoCard);
           }

           if (clickedPosition > -1) {
               onLoadListener.onLoadWatchHistory(clickedPosition);
               new Handler().postDelayed(() -> setSelectedPosition(clickedPosition), 100);
           }
       }  catch (Exception e) {
           GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
       }
    }


    private void setupEventListeners() {
        //When an Item is clicked
        setOnItemViewClickedListener(new ItemViewClickedListener());

        //When an Item is selected
        setOnItemViewSelectedListener(new ItemViewSelectedListener());
    }

    public final class ItemViewClickedListener implements OnItemViewClickedListener {
        @Override
        public void onItemClicked(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
           try {
               if (item instanceof VideoCard) {
                   VideoCard videoCard = (VideoCard) item;
                   TVUtils.goToDetailsPage(getParentFragmentManager(), videoCard, null);
                   Analytics.click(Analytics.ClickEvents.CLICK_CAROUSEL, Analytics.NavEvents.PAGE_WATCH_HISTORY);
                   new AppAnalytics( GlobalVars.CAROUSEL_CLICK, (VideoCard) item, null).start();
                   onClickListener.onWatchHistoryItemClicked(mAdapter.indexOf(item));
               }

           } catch (Exception e) {
               GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
           }
        }
    }


    private  final class ItemViewSelectedListener implements OnItemViewSelectedListener {
        private Presenter.ViewHolder previousItemViewHolder;
        @Override
        public void onItemSelected(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
            if (!(item instanceof VideoCard)) return;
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
                        if( keyCode == KeyEvent.KEYCODE_DPAD_LEFT && pos % COL_NUM == 0){
                            onKeyDownListener.onKeyLeft(pos);
                            return true;
                        }
                    }
                    return false;
                });
            } catch (Exception e) {
                GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
            }


//            try {
//                int pos = mAdapter.indexOf(item);
//                itemViewHolder.view.setOnKeyListener((view, i, keyEvent) -> {
//                    if (keyEvent.getAction() == KeyEvent.ACTION_DOWN ) {
//                        if (pos % 2 == 0 && keyEvent.getKeyCode() == KeyEvent.KEYCODE_DPAD_LEFT) {
//                            onKeyDownListener.onKeyLeft(pos);
//                            return  true;
//                        }
//
//                        if (keyEvent.getKeyCode() == KeyEvent.KEYCODE_DPAD_UP && pos <= 1) {
//                            ((TVHome)requireActivity()).menuItemsRV.requestFocus();
//                            return  true;
//                        }
//                    }
//                    return  false;
//                });
//            } catch (Exception e) {
//                GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
//            }
        }
    }

    public interface OnKeyDownListener {
        void onKeyLeft(int pos);
    }

    public interface OnClickListener {
        void onWatchHistoryItemClicked(int pos);

    }

    public interface OnLoadListener {
        void onLoadWatchHistory(int pos);

    }
}
