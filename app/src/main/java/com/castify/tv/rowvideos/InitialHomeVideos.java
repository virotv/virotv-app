

package com.castify.tv.rowvideos;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.leanback.R;

import androidx.leanback.app.RowsSupportFragment;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.FocusHighlight;
import androidx.leanback.widget.HeaderItem;
import androidx.leanback.widget.HorizontalGridView;
import androidx.leanback.widget.ListRow;
import androidx.leanback.widget.ListRowPresenter;
import androidx.leanback.widget.ListRowView;
import androidx.leanback.widget.OnItemViewClickedListener;
import androidx.leanback.widget.OnItemViewSelectedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;
import androidx.leanback.widget.VerticalGridView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.castify.shared.models.Analytics;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.castify.shared.models.graphics.PageGraphics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.Graphics;
import com.castify.shared.utils.PlayerUtils;
import com.castify.tv.activities.TVHome;
import com.castify.tv.pages.TVHomePage;
import com.castify.tv.presenters.ContentCardBanner;
import com.castify.tv.presenters.ContentCardDefault;
import com.castify.tv.presenters.CustomRowHeaderPresenter;
import com.castify.tv.utils.FragmentViewModel;
import com.castify.tv.utils.TVUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class InitialHomeVideos extends RowsSupportFragment {
    private ArrayObjectAdapter mAdapter;
    PageModel pageModel;
    TVHomePage tvInitialHomePage;
    TVHome tvHome;
    PageGraphics pageGraphics;
    public static VideoCard selectedVideo;
    public static int selectedRowPos = 0;
    public static int selectedItemPos = 0;
    public static int clickedItemPos;
    public static int selectedItemPagination = 0;
    public static int bannerVideosCount = 5; // default size
    boolean[] isHub;
    private FragmentViewModel viewModel;
    HorizontalGridView horizontalViewWithFocus;
    VerticalGridView recyclerView;
    public InitialHomeVideos() {}

    public static InitialHomeVideos newInstance() {
        return new InitialHomeVideos();
    }

    public void initVars(TVHomePage tvInitialHomePage, PageModel pageModel, boolean...isHub) {
        this.isHub = isHub;
        this.tvInitialHomePage = tvInitialHomePage;
        if (pageModel != null) {
            this.pageModel = pageModel;
            pageGraphics = Graphics.getPageGraphics(pageModel);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recyclerView = getVerticalGridView(); // Works for RowsSupportFragment
        if (recyclerView != null) {
            RecyclerView.RecycledViewPool viewPool = new RecyclerView.RecycledViewPool();
            recyclerView.setRecycledViewPool(viewPool);
            recyclerView.setHasFixedSize(true); // Prevents layout recalculations
            recyclerView.setDrawingCacheEnabled(true); // Enable drawing cache
            recyclerView.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH); // Higher quality
            Objects.requireNonNull(recyclerView.getLayoutManager()).setItemPrefetchEnabled(true);
            recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                int lastScrollY = 0;
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);

                    if (dy > 0) {
                        tvHome.menuBarPanel.setVisibility(View.GONE);
                        // Scrolling Down
//                    onScrollDown();
                    } else if (dy < 0) {
                        if (selectedRowPos == 0){
                            tvHome.menuBarPanel.setVisibility(View.VISIBLE);
                        }
                        // Scrolling Up
//                    onScrollUp();
                    }
                }
            });
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(FragmentViewModel.class);
        setupRowAdapter();
        setupEventListeners();
        setAlignment(getResources().getDimensionPixelOffset(R.dimen.lb_browse_padding_top));
        tvHome = (TVHome)requireActivity();
    }



    private void setupRowAdapter() {
        mAdapter = new ArrayObjectAdapter(new ListRowPresenter(FocusHighlight.ZOOM_FACTOR_NONE) {
            @Override
            protected RowPresenter.ViewHolder createRowViewHolder(ViewGroup parent) {
                super.createRowViewHolder(parent);
                ListRowView rowView = new ListRowView(parent.getContext());
                rowView.getGridView().setWindowAlignment(1);
                HorizontalGridView view = rowView.getGridView();
                setSelectEffectEnabled(false);
                setHeaderPresenter(new CustomRowHeaderPresenter( 0));
                GlobalFuncs.setUpRowList(parent, view);
                view.requestFocus();
                return new ViewHolder(rowView, rowView.getGridView(), this);
            }
        });

        setAdapter(mAdapter);
        loadRows();
        TVUtils.addToListFunc = this::loadRows;
        TVHome.refreshHome = this::loadRows;
    }



    private void loadRows() {
       try {
           mAdapter.clear();
           int index = 0;
           for (Map.Entry<PlayList, List<VideoCard>> category  : GlobalVars.videos.entrySet()) {
               PlayList playList = category.getKey();
               List<VideoCard> videoCards = category.getValue();
               if (Objects.equals(playList.getEntity_id(), GlobalVars.cwPlayListId)) {
                   String[] cwIds = PlayerUtils.getCwVideoIdsSortedByTime().toArray(new String[0]);
                   playList.setItemIds(cwIds);
                   videoCards = DataOrganizer.getPlayListVideos(playList);
               }

               if (playList.getItemIds() != null && playList.getItemIds().length > 0) {
                   HeaderItem cardPresenterHeader = new HeaderItem(index, (category.getKey()).getName());
                   ArrayObjectAdapter cardRowAdapter;
                   if ( index == 0) {
                       cardPresenterHeader = new HeaderItem(0, "");
                       cardRowAdapter = new ArrayObjectAdapter(new ContentCardBanner(true, this::autoNextCarousel));
                   } else if (index == 1 && Objects.equals(playList.getEntity_id(), GlobalVars.cwPlayListId)) {
                       cardPresenterHeader = new HeaderItem(index, (category.getKey()).getName());
                       cardRowAdapter = new ArrayObjectAdapter(new ContentCardDefault(-1, -1, true, false, true));
                   } else {
                       cardRowAdapter  = new ArrayObjectAdapter(new ContentCardDefault(-1, -1, true, false));
                   }
                   cardPresenterHeader.setDescription(playList.getEntity_id());
                   if (!videoCards.isEmpty()) {
                       for (VideoCard videoCard : videoCards) {
                           PlayerUtils.cwVideoConfig(videoCard);
                           videoCard.setPlaylistId(playList.getEntity_id());
                           videoCard.setDetailedCarousel(category.getKey().isDetailedCarousel());
                           videoCard.setCategory(category.getKey().getName());
                           cardRowAdapter.add(videoCard);
                       }
                       ListRow lR = new ListRow(cardPresenterHeader, cardRowAdapter);
                       mAdapter.add(lR);
                   }
               }
               index++;
           }

       } catch (Exception e) {
           GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
       }
         if (selectedRowPos > -1) {
             setSelectedPosition(selectedRowPos, true);
             new Handler().postDelayed(() -> {
                 if (  horizontalViewWithFocus!= null && clickedItemPos > -1) {
                     horizontalViewWithFocus.setSelectedPosition(clickedItemPos);
                 }
             }, 50);

       }
    }

    public int getSelectedRowPos() {
        return selectedRowPos;
    }

    public void setSelectedRowPos(int...pos)  {
        if (pos.length > 0) {
            setSelectedPosition(pos[0], true);
        }
    }


    public void notifyAdapterChanged()  {
        mAdapter.notifyItemRangeChanged(0, mAdapter.size());
    }



    public void autoNextCarousel(int...pos) {
        if (horizontalViewWithFocus != null) {
            // Get the currently focused position
            int currentPosition = horizontalViewWithFocus.getSelectedPosition();
            int nextPosition = currentPosition + 1;

            // Ensure within bounds
            if (nextPosition < Objects.requireNonNull(horizontalViewWithFocus.getAdapter()).getItemCount()) {
                horizontalViewWithFocus.setSelectedPositionSmooth(nextPosition);
            } else {
                // wrap around or stop
                horizontalViewWithFocus.setSelectedPositionSmooth(0); // Wrap to the first item
            }
        }

    }

    private void setupEventListeners() {
        //When an Item is clicked
        setOnItemViewClickedListener(new ItemViewClickedListener());

        //When an Item is selected
        setOnItemViewSelectedListener(new ItemViewSelectedListener());
    }



    private final class ItemViewClickedListener implements OnItemViewClickedListener {
        @Override
        public void onItemClicked(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
            try {
                selectedRowPos = getSelectedPosition();
                viewModel.setSelectedPosition(selectedRowPos);  // Save position to ViewModel
                HorizontalGridView v = ((ListRowPresenter.ViewHolder) rowViewHolder).getGridView();
                clickedItemPos = v.getSelectedPosition(); // Item index in the row
                viewModel.setSelectedRowItemPosition(selectedItemPos);  // Save position to ViewModel
                viewModel.setSelectedRowViewHolder(v);  // Save position to ViewModel
                if (item instanceof VideoCard) {
                    VideoCard videoCard = (VideoCard) item;
                    Analytics.click(Analytics.ClickEvents.CLICK_CAROUSEL, Analytics.NavEvents.PAGE_HOME);
                    boolean isCW = row.getHeaderItem() != null && row.getHeaderItem().getName().equals(GlobalVars.cwHeaderTitle);
                    String playlistId = null;
                    HeaderItem headerItem = row.getHeaderItem();
                    if (headerItem != null) {
                        playlistId = (String) headerItem.getDescription();
                    }
                    TVUtils.goToDetailsPage(getParentFragmentManager(), videoCard, playlistId, isCW);
                }
            } catch (Exception e) {
                GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
//        if (viewModel.getSelectedPosition().getValue() != null) {
//            setSelectedPosition(viewModel.getSelectedPosition().getValue());
//        }
//
//        if (viewModel.getSelectedRowViewHolder().getValue() != null && viewModel.getSelectedRowItemPosition().getValue() != null) {
//            viewModel.getSelectedRowViewHolder().getValue().setSelectedPosition(viewModel.getSelectedRowItemPosition().getValue());
//        }

    }

    private class ItemViewSelectedListener implements OnItemViewSelectedListener {
        @Override
        public void onItemSelected(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
            if (item instanceof VideoCard) {
                selectedRowPos = getSelectedPosition();
                horizontalViewWithFocus = ((ListRowPresenter.ViewHolder) rowViewHolder).getGridView();
                selectedVideo = (VideoCard) item;
                selectedItemPos = horizontalViewWithFocus.getSelectedPosition(); // Item index in the row
                selectedItemPagination = selectedItemPos; // Item index in the row
                itemViewHolder.view.requestFocus();
                itemViewHolder.view.setOnKeyListener((view, i, keyEvent) -> {
                    if (keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
                        if (selectedItemPos == 0 && keyEvent.getKeyCode() == KeyEvent.KEYCODE_DPAD_LEFT) {
                            return true;
                        }

                        if (selectedRowPos == 1 && keyEvent.getKeyCode() == KeyEvent.KEYCODE_DPAD_UP) {
                            setSelectedPosition(0, true);
                            return true;
                        }
                    }
                    return false;
                });
            }
        }
    }
}
