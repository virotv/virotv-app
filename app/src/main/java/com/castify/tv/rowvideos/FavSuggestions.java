

package com.castify.tv.rowvideos;

import android.os.Bundle;
import android.os.Handler;
import android.view.ViewGroup;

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
import androidx.lifecycle.ViewModelProvider;

import com.castify.shared.models.Analytics;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.tv.activities.TVHome;
import com.castify.tv.pages.FavouritesPage;
import com.castify.tv.presenters.CustomRowHeaderPresenter;
import com.castify.tv.presenters.ContentCardDefault;
import com.castify.tv.utils.FragmentViewModel;
import com.castify.tv.utils.TVUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FavSuggestions extends RowsSupportFragment {
    private ArrayObjectAdapter mAdapter;
    int selectedPos;
    private FragmentViewModel viewModel;
    FavouritesPage fp;
    public List<VideoCard> allVideos =  new ArrayList<>();
    OnClickListener onClickListener;
    public FavSuggestions() {}
    public void initVars(FavouritesPage favouritesPage) {
        this.fp = favouritesPage;
//        this.onClickListener = onClickListener;
    }
    public static FavSuggestions newInstance() {
        return new FavSuggestions();
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(FragmentViewModel.class);
        setupRowAdapter();
        setupEventListeners();
        setAlignment(getResources().getDimensionPixelOffset(R.dimen.lb_browse_padding_top));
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
           List<VideoCard> videoCards = GlobalFuncs.getAllVideos();
           PlayList playList = new PlayList();
           playList.setName("Suggestions");
           HeaderItem cardPresenterHeader = new HeaderItem(1, playList.getName());
           ArrayObjectAdapter cardRowAdapter = new ArrayObjectAdapter(new ContentCardDefault( -1, -1, true, false));

           if (videoCards.size() >= 30) {
               videoCards = videoCards.subList(0, 30);
           }
           if (!videoCards.isEmpty()) {
               for (VideoCard videoCard : videoCards) {
                   cardRowAdapter.add(videoCard);
               }
               ListRow lR = new ListRow(cardPresenterHeader, cardRowAdapter);
               mAdapter.add(lR);
           }

           new Handler().postDelayed(() -> {
               if ( fp.horizontalViewWithFocus != null && fp.selectedItem > -1) {
                   fp.horizontalViewWithFocus.setSelectedPosition(fp.selectedItem);
               }
           }, 50);

       } catch (Exception e) {
           GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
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
                selectedPos = getSelectedPosition();
                viewModel.setSelectedPosition(selectedPos);  // Save position to ViewModel
                fp.horizontalViewWithFocus = ((ListRowPresenter.ViewHolder) rowViewHolder).getGridView();
                fp.selectedItem = fp.horizontalViewWithFocus.getSelectedPosition();
                int selectedItemPosition = fp.horizontalViewWithFocus.getSelectedPosition();
                viewModel.setSelectedRowItemPosition(selectedItemPosition);  // Save position to ViewModel
                viewModel.setSelectedRowViewHolder(fp.horizontalViewWithFocus);  // Save position to ViewModel
                if (item instanceof VideoCard) {
                    VideoCard videoCard = (VideoCard) item;
                    Analytics.click(Analytics.ClickEvents.CLICK_CAROUSEL, Analytics.NavEvents.PAGE_FAVOURITES);
                    TVUtils.goToDetailsPage(getParentFragmentManager(), videoCard, null);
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

    private final class ItemViewSelectedListener implements OnItemViewSelectedListener {

        @Override
        public void onItemSelected(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
            fp.horizontalViewWithFocus = ((ListRowPresenter.ViewHolder) rowViewHolder).getGridView();

//            requireActivity().runOnUiThread(()-> {
//                if (item instanceof VideoCard) {
//                    VideoCard videoCard = (VideoCard)item;
//                    if (videoCard.isDetailedCarousel()) {
//                        if (GlobalVars.graphics.getFully_detailed() != null && Boolean.parseBoolean(GlobalVars.graphics.getFully_detailed())) {
//                            tvHome.mBackgroundURI = Uri.parse((videoCard.getThumbnail()));
//                            GlobalFuncs.setBackground(getContext(), ((TVHome)requireActivity()).homeRootLayout, null, videoCard.getThumbnail());
//                        } else {
//                            ((TVHome)requireActivity()).homeRootLayout.setBackgroundColor(Color.parseColor("#000000"));
//                        }
//                    } else {
//                        if (GlobalFuncs.hasValue(GlobalVars.graphics.getBackgroundImg())) {
//                            GlobalFuncs.setBackground(getContext(), ((TVHome)requireActivity()).homeRootLayout, null, GlobalVars.graphics.getBackgroundImg());
//                        }
//                    }
//                }
//            });
        }
    }

    public interface OnClickListener {
        void onSuggestionItemClicked(HorizontalGridView horizontalViewWithFocus);
    }
}
