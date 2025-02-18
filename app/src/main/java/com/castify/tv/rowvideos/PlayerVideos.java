

package com.castify.tv.rowvideos;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.OptIn;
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
import androidx.leanback.R;
import androidx.media3.common.util.UnstableApi;

import com.annimon.stream.Stream;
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
import com.castify.tv.activities.TVPlayerActivity;
import com.castify.tv.presenters.CustomRowHeaderPresenter;
import com.castify.tv.presenters.ContentCardDefault;
import com.castify.tv.utils.TVUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
@OptIn(markerClass = UnstableApi.class)
public class PlayerVideos extends RowsSupportFragment {

    private ArrayObjectAdapter mAdapter;
    private Map<PlayList, List<VideoCard>> videos;
    PageModel pageModel;
    View playBtn;
    View pauseBtn;
    PageGraphics pageGraphics;
    View topControls;
    View controlVideoSeparator;
    Runnable func;

    public PlayerVideos() {}

    public static PlayerVideos newInstance() {
        return new PlayerVideos();
    }

    public void initVars(View playBtn, View pauseBtn, Map<PlayList, List<VideoCard>> videos, PageModel pageModel, View topControls, View controlVideoSeparator, Runnable...func) {
        this.playBtn = playBtn;
        this.pauseBtn = pauseBtn;
        this.videos = videos;
        this.topControls = topControls;
        this.controlVideoSeparator = controlVideoSeparator;
        if (pageModel != null) {
            this.pageModel = pageModel;
        }
        pageGraphics = Graphics.getPageGraphics(pageModel);
        if (func.length > 0 ) {
            this.func = func[0];
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupEventListeners();
        setupRowAdapter();
        setAlignment(getResources().getDimensionPixelOffset(R.dimen.lb_browse_padding_top));
    }


    private void setupRowAdapter() {
        mAdapter = new ArrayObjectAdapter(new ListRowPresenter(FocusHighlight.ZOOM_FACTOR_NONE) {
            @Override
            public void onBindViewHolder(Presenter.ViewHolder viewHolder, Object item, List<Object> payloads) {
                super.onBindViewHolder(viewHolder, item, payloads);
                viewHolder.view.setNextFocusUpId(playBtn.getNextFocusUpId());
            }

            @Override
            protected RowPresenter.ViewHolder createRowViewHolder(ViewGroup parent) {
                super.createRowViewHolder(parent);
                ListRowView rowView = new ListRowView(parent.getContext());
                rowView.getGridView().setWindowAlignment(1);
                HorizontalGridView view = rowView.getGridView();
                GlobalFuncs.setUpRowList(parent, view);
                setSelectEffectEnabled(false);
                setHeaderPresenter(new CustomRowHeaderPresenter( 0));
                //Set padding
                VerticalGridView vg = parent.findViewById(R.id.container_list);
                vg.setPaddingRelative(20,0,0,0);
                return new ViewHolder(rowView, rowView.getGridView(), this);
            }
        });
        setAdapter(mAdapter);
        loadRows();
        TVUtils.addToListFunc = this::loadRows;
    }



    private void loadRows() {
       try {
           int index = 0;
           mAdapter.clear();
           boolean myListExist = false;
           for (Map.Entry<PlayList, List<VideoCard>> category  : videos.entrySet()) {
               PlayList playList = DataOrganizer.getAPlaylist(category.getKey().getEntity_id());
               if (playList != null && playList.getItemIds() != null && playList.getItemIds().length > 0) {
                   List<VideoCard> playlistVideos = DataOrganizer.getPlayListVideos(playList);
                   HeaderItem cardPresenterHeader = new HeaderItem(index++, (category.getKey()).getName());
                   ArrayObjectAdapter cardRowAdapter = new ArrayObjectAdapter(new ContentCardDefault( -1, -1, false, false));
                   cardRowAdapter.addAll(0, playlistVideos);
                   mAdapter.add(new ListRow(cardPresenterHeader, cardRowAdapter));
                   if (playList.getFeature_client() != null && playList.getFeature_client().equals("my_list")) {
                       myListExist = true;
                   }
               }
           }

           if (GlobalVars.myListEnabled && !myListExist) {
               List<PlayList> playLists = DataOrganizer.getAllPlaylists();
               PlayList myList =  (Stream.of(playLists).filter(ml -> ml != null && ml.getFeature_client().equals("my_list"))).findFirstOrElse(null);
               if (myList != null && myList.getItemIds().length > 0) {
                   List<VideoCard> playlistVideos = DataOrganizer.getPlayListVideos(myList);
                   HeaderItem cardPresenterHeader = new HeaderItem(mAdapter.size(), myList.getName());
                   ArrayObjectAdapter cardRowAdapter = new ArrayObjectAdapter(new ContentCardDefault( -1, -1, false, true));
                   cardRowAdapter.addAll(0, playlistVideos);
                   mAdapter.add(new ListRow(cardPresenterHeader, cardRowAdapter));
               }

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




    private final class ItemViewClickedListener implements OnItemViewClickedListener {
        @Override
        public void onItemClicked(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
            if (item instanceof VideoCard) {
                new AppAnalytics( GlobalVars.CAROUSEL_CLICK, (VideoCard)item,  pageModel).start();
//                ((TVPlayerActivity) requireContext()).playVideo((VideoCard)item);
//                PlayerUtils.sendVideoEnd( GlobalVars.reasonVideoEnd.SELECT_DIFF_VIDEO, TVPlayerActivity.player.getCurrentPosition(), TVPlayerActivity.player.getDuration(), TVPlayerActivity.videoPlaying, pageModel);
            }
        }
    }

    private  final class ItemViewSelectedListener implements OnItemViewSelectedListener {
        @Override
        public void onItemSelected(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
            requireActivity().runOnUiThread(()-> {
                try {
                    if (!(item instanceof VideoCard)) {
                        return;
                    }
//                    TVPlayerActivity.isScrolling = true;
//                    func.run();
                    itemViewHolder.view.setOnKeyListener((view, keyCode, keyEvent) -> {
                        if (keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
                            if (keyEvent.getKeyCode() == KeyEvent.KEYCODE_DPAD_CENTER) {
                                return false;
                            }
                            if (row.getHeaderItem().getId() == 0 && keyCode == KeyEvent.KEYCODE_DPAD_UP) {
//                                ((Guideline)controlVideoSeparator).setGuidelinePercent(TVPlayerActivity.controlsGLPercentShown);

                                topControls.setVisibility(View.VISIBLE);
                                if (pauseBtn.getVisibility() == View.VISIBLE) {
                                    pauseBtn.requestFocus();
                                }
                                if (playBtn.getVisibility() == View.VISIBLE) {
                                    playBtn.requestFocus();
                                }
                                return true;
                            }
                            return row.getHeaderItem().getId() == mAdapter.size() - 1 && keyCode == KeyEvent.KEYCODE_DPAD_DOWN;
                        }
                        return false;
                    });
                } catch (Exception e) {
                    GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
                }
            });
        }
    }
}
