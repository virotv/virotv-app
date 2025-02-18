

package com.castify.tv.rowvideos;

import static com.castify.shared.utils.GlobalVars.feed_error;
import static com.castify.shared.utils.GlobalVars.homePlaylists;

import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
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
import com.castify.shared.models.Category;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.HttpConnect;
import com.castify.tv.activities.TVHome;
import com.castify.tv.pages.CategoryVideosPage;
import com.castify.tv.pages.TVSearchPage;
import com.castify.tv.presenters.ContentCardCategory;
import com.castify.tv.presenters.CustomVerticalGridPresenter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Objects;

public class Categories extends VerticalGridSupportFragment {
    final int COL_NUM = 4;
    private final String TAG = Categories.class.getSimpleName();
    private ArrayObjectAdapter mAdapter;
    TVSearchPage tvSearchPage;
    public static int clickedItemPos;
    VerticalGridView gridView;

    public Categories() {}

    public void initVars(List<PlayList> categories) {

    }

    public static Categories newInstance() {
        return new Categories();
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
            CustomVerticalGridPresenter gridPresenter = new CustomVerticalGridPresenter(FocusHighlight.ZOOM_FACTOR_NONE, false);
            gridPresenter.setShadowEnabled(false);
            gridPresenter.setNumberOfColumns(COL_NUM);
            setGridPresenter(gridPresenter);
            mAdapter = new ArrayObjectAdapter(new ContentCardCategory());
            mAdapter.setHasStableIds(true);
            setAdapter(mAdapter);
            loadRows();
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }

    }

    private void loadRows() {
       try {
           int index = 0;
           for (Category category  : GlobalVars.categories) {
               if(category.isHasVideos()) {
                   mAdapter.add(index++, category);
               }
           }
           setSelectedPosition(clickedItemPos);
       }  catch (Exception e) {
           GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
       }
    }


    private void setupEventListeners() {
        //When an Item is clicked
        setOnItemViewClickedListener(new ItemViewClickedListener());
        setOnItemViewSelectedListener(new ItemViewSelectedListener());
    }

    public final class ItemViewClickedListener implements OnItemViewClickedListener {
        @Override
        public void onItemClicked(Presenter.ViewHolder itemViewHolder, Object item,
                                  RowPresenter.ViewHolder rowViewHolder, Row row) {
           try {
               if (item instanceof Category) {
                   clickedItemPos = mAdapter.indexOf(item);
                   CategoryVideos.clickedItemPos = 0;
                   getCategoryVideos((Category) item);
                      Analytics.click(Analytics.ClickEvents.CLICK_CAROUSEL, Analytics.NavEvents.PAGE_CATEGORIES);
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

    private  void  getCategoryVideos(Category category) {
        try {
            FragmentManager fm = getParentFragmentManager();
            CategoryVideosPage cv = CategoryVideosPage.newInstance();
            Bundle bundle = new Bundle();
            bundle.putString("title", "CategoryVideosPage".toLowerCase());
            cv.setArguments(bundle);
            cv.initVars(category);
            fm.beginTransaction()
                    .replace(com.castify.R.id.main_layout, cv)
                    .addToBackStack(null)
                    .commit();
        } catch (Exception e) {
            GlobalFuncs.logError(false,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }
}
