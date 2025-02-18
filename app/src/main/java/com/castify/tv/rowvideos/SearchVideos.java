

package com.castify.tv.rowvideos;

import static com.castify.shared.utils.GlobalVars.allVideos;
import static com.castify.shared.utils.GlobalVars.mySearchesPref;
import static com.castify.shared.utils.GlobalVars.previousSearchList;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.widget.GridLayout;

import androidx.leanback.app.VerticalGridSupportFragment;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.FocusHighlight;
import androidx.leanback.widget.OnItemViewClickedListener;
import androidx.leanback.widget.OnItemViewSelectedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;

import com.annimon.stream.Collectors;
import com.annimon.stream.Stream;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.Category;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.castify.shared.models.graphics.PageGraphics;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.Graphics;
import com.castify.shared.utils.PlayerUtils;
import com.castify.tv.adapters.SuggestionAdapter;
import com.castify.tv.pages.TVSearchPage;
import com.castify.tv.presenters.ContentCardDefault;
import com.castify.tv.presenters.CustomVerticalGridPresenter;
import com.castify.tv.utils.TVUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class SearchVideos extends VerticalGridSupportFragment  implements SuggestionAdapter.OnButtonClickListener, SuggestionAdapter.onKeyDownListener {
    final int COL_NUM = 3;
    private final String TAG = SearchVideos.class.getSimpleName();
    private ArrayObjectAdapter mAdapter;
    PageGraphics pageGraphics;
    GridLayout focusView;
    List<String> suggestions = new ArrayList<>();
    TVSearchPage tvSearchPage;
    int clickedItemPos;
    int suggestionSize = 4;
    public SearchVideos() {}
    public List<VideoCard> allVideos =  new ArrayList<>();
    public static SearchVideos newInstance() {
        return new SearchVideos();
    }

    public void intVars(GridLayout focusView,  PageModel pageModel, TVSearchPage tvSearchPage) {
        this.focusView = focusView;
        pageGraphics = Graphics.getPageGraphics(pageModel);
        this.tvSearchPage = tvSearchPage;
        allVideos = GlobalFuncs.getAllVideos();
    }

//    @Override
//    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
//        super.onViewCreated(view, savedInstanceState);
//        view.setOnFocusChangeListener(new View.OnFocusChangeListener() {
//            @Override
//            public void onFocusChange(View v, boolean hasFocus) {
//                if (hasFocus) {
//                    Log.d("Focus", "SearchVideos fragment has focus.");
//                } else {
//                    Log.d("Focus", "SearchVideos fragment lost focus.");
//                }
//            }
//        });
//    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupRowAdapter();
        setupEventListeners();
        loadSuggestions();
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
            mAdapter = new ArrayObjectAdapter(new ContentCardDefault(258, 168, true, true));
            setAdapter(mAdapter);
            if ( tvSearchPage.searchInput.getText() != null) {
                search(tvSearchPage.searchInput.getText().toString());
            } else {
                fillAdapter(getPreviousSearches());
            }
            final Handler handlerUI = new Handler(Looper.getMainLooper());
            Runnable r = () -> tvSearchPage.searchInput.addTextChangedListener(new TextWatcher() {
                @Override
                public void afterTextChanged(Editable s) {
                }

                @Override
                public void beforeTextChanged(CharSequence s, int start,
                                              int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    search(String.valueOf(s));
                }
            });
            handlerUI.post(r);
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }

    }

    public void search(String keyword) {
        try {
            if (keyword == null || keyword.isEmpty()) {
                fillAdapter(getPreviousSearches());
                return;
            }

            List<VideoCard> filteredArticleList = (Stream.of(allVideos).filter(videoCard -> videoCard.getTitle().toLowerCase().contains(keyword.toLowerCase())
                || (videoCard.getPlaylistName() != null && videoCard.getPlaylistName().toLowerCase().contains(keyword.toLowerCase()))
            )).collect(Collectors.toList());
            if (filteredArticleList == null) {
                return;
            }
            if (!filteredArticleList.isEmpty()) {
                suggestions = filteredArticleList.stream().map(VideoCard::getTitle)  // Extract the title of each videoCard
                        .collect(java.util.stream.Collectors.toList());
                if (suggestions.size() >= suggestionSize) {
                    suggestions = suggestions.subList(0, suggestionSize);
                }
            } else {
                suggestions.clear();
                if (!tvSearchPage.searchInput.getText().toString().isEmpty()) {
                    suggestions.add(GlobalVars.noVideoFound);
                }
            }
            mAdapter.clear();
            int resultsCounts = filteredArticleList.size();
            if (resultsCounts > 0) {
                fillAdapter(filteredArticleList);
            }
            if(keyword.length() > 3 && mAdapter.size() <= 0) {
                GlobalFuncs.runOnNewThread(() -> new AppAnalytics( GlobalVars.CONTENT_SEARCH, null, null, keyword).start());
            }
            loadSuggestions();
            mAdapter.notifyItemRangeChanged(0, mAdapter.size());
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    public List<VideoCard> getPreviousSearches() {
        List<VideoCard> previousSearches = DataOrganizer.getVideosByPrefIds(GlobalVars.previousSearchList);
        if (previousSearches.isEmpty()) {
            previousSearches = allVideos.subList(0, 9);
        } else {
          if (previousSearches.size() <=9) {
              previousSearches.addAll(allVideos.subList(0, 9 - previousSearches.size()));
          }
        }
        return previousSearches;
    }

    public int getSearchResultCount() {
        if (mAdapter != null) {
            return mAdapter.size();
        } else {
            return 0;
        }
    }

    void loadSuggestions() {
       try {
           boolean isSearchHistory = false;
           if (suggestions.isEmpty()) {
               List<String> searchHistory = PlayerUtils.getContentsFromPrefSortedByTime(mySearchesPref);
               isSearchHistory = !searchHistory.isEmpty();
               suggestions = new ArrayList<>(searchHistory);
           }

           if ( suggestions.isEmpty() || suggestions.size() < suggestionSize) {
               if (mAdapter.size() > 0) {
                   int count = suggestionSize - suggestions.size();
                   if (count > 0) {
                       List<String> randomTitles = getRandomVideoTitles(allVideos, count);
                       suggestions.addAll( randomTitles);
                   }
               }
           }

           if ( suggestions.size() >= suggestionSize) {
               suggestions = suggestions.subList(0, suggestionSize);
           }
           SuggestionAdapter suggestionAdapter =  new SuggestionAdapter(tvSearchPage.getContext(), suggestions, this, this, isSearchHistory);
           tvSearchPage.suggestions.setAdapter(suggestionAdapter);
       } catch (Exception e) {
           GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
       }
    }


    public static List<String> getRandomVideoTitles(List<VideoCard> videoCards, int count) {
        // Create a copy of the original list
        List<VideoCard> copy = new ArrayList<>(videoCards);

        // Shuffle the copied list
        Collections.shuffle(copy);

        // Extract the titles from the first 'count' elements of the shuffled list
        List<String> randomTitles = new ArrayList<>();
        for (int i = 0; i < Math.min(count, copy.size()); i++) {
            randomTitles.add(copy.get(i).getTitle());
        }
        return randomTitles;
    }

    void fillAdapter(List<VideoCard> videos) {
        mAdapter.clear();
        int x = 0;
        for(VideoCard videoCard : videos) {
            if ( videoCard != null && mAdapter.indexOf(videoCard) == -1) {
                mAdapter.add(x++, videoCard);
            }
        }
        if (mAdapter.size() > 0) {
            setSelectedPosition(clickedItemPos);
        }
    }
    private void setupEventListeners() {
        //When an Item is clicked
        setOnItemViewClickedListener(new ItemViewClickedListener());

        //When an Item is selected
        setOnItemViewSelectedListener(new ItemViewSelectedListener());
    }

    @Override
    public void onButtonClick(String suggestion) {
        tvSearchPage.searchInput.setText(suggestion);
        search(suggestion);
//        if ( mAdapter.size() > 0) {
            tvSearchPage.animateGuideline(0.62f, tvSearchPage.searchAreaGlMinimize, false, () -> tvSearchPage.searchArea.requestFocus());
//        }
        Analytics.click(Analytics.ClickEvents.CLICK_SUGGESTION, Analytics.NavEvents.PAGE_SEARCH);
    }

    @Override
    public void onKeyDown(boolean isLastSuggestion) {
        if (isLastSuggestion) {
            tvSearchPage.animateGuideline(0.62f, tvSearchPage.searchAreaGlMinimize, false, () -> tvSearchPage.searchArea.requestFocus());
        }
    }

    public final class ItemViewClickedListener implements OnItemViewClickedListener {
        @Override
        public void onItemClicked(Presenter.ViewHolder itemViewHolder, Object item,
                                  RowPresenter.ViewHolder rowViewHolder, Row row) {
           try {
               if (item instanceof VideoCard) {
                   VideoCard videoCard = (VideoCard)item;
                   clickedItemPos = mAdapter.indexOf(item);
                   Analytics.click(Analytics.ClickEvents.CLICK_CAROUSEL, Analytics.NavEvents.PAGE_SEARCH);
                   PlayerUtils.addContentToPrefWithTimeKeys(previousSearchList, videoCard.getId());
                   Analytics.event(Analytics.Events.CONTENT_SEARCH, videoCard);
                   TVUtils.goToDetailsPage(getParentFragmentManager(), videoCard, null);
               }
           } catch (Exception e) {
               GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
           }
        }
    }


    private  final class ItemViewSelectedListener implements OnItemViewSelectedListener {
        @Override
        public void onItemSelected(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
            if (!(item instanceof VideoCard)) return;
            VideoCard videoCard = (VideoCard)item;
            itemViewHolder.view.setOnKeyListener((view, i, keyEvent) -> {
                if (keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
                    int position = mAdapter.indexOf(videoCard);
                    if ((position < 3 && keyEvent.getKeyCode() == KeyEvent.KEYCODE_DPAD_UP) ||  keyEvent.getKeyCode() == KeyEvent.KEYCODE_BACK ) {
                        tvSearchPage.animateGuideline(tvSearchPage.searchAreaGlMinimize, 0.62f, true, () -> tvSearchPage.spaceBtn.requestFocus());
                        return true;
                    }
                }
                return false;
            });

        }
    }
}
