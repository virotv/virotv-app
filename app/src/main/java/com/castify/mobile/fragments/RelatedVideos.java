package com.castify.mobile.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.OptIn;
import androidx.fragment.app.Fragment;
import androidx.media3.common.util.UnstableApi;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.castify.R;
import com.castify.mobile.activities.MobiPlayVideo;
import com.castify.mobile.adapters.PlayerVideosAdapter;
import com.castify.mobile.adapters.SearchableVideosAdapter;
import com.castify.mobile.utils.MobiDynamicViews;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.WrapContentLinearLayoutManager;
import com.castify.tv.adapters.TvEpgList;
import com.castify.tv.pages.TVInitialHomePage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RelatedVideos extends Fragment implements PlayerVideosAdapter.OnVideoClickLister, TvEpgList.OnVideoClickLister {
    // Initialize variable
    RecyclerView playerVideosRV;
    boolean isEpg;
    SearchableVideosAdapter videoListOnPortrait;


    /**
     * Required empty public constructor
     */
    public RelatedVideos() {}

    /**
     * Use this factory method to create a new instance of
     * @param bdl Bundle.
     * @return A new instance of fragment RelatedVideos.
     */
    public static RelatedVideos newInstance(Bundle bdl) {
        RelatedVideos relatedVideos = new RelatedVideos();
        relatedVideos.setArguments(bdl);
        return relatedVideos;
    }

    /**
     * @param inflater LayoutInflater.
     * @param container ViewGroup.
     * @param savedInstanceState Bundle.
     * @return View.
     */
    @OptIn(markerClass = UnstableApi.class) @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Initialize view
        View view =inflater.inflate(R.layout.mobile_epg, container, false);

        // Assign variable
        playerVideosRV = view.findViewById(R.id.playerVideosRV);

        // Get Title
        assert getArguments() != null;
        PageModel pageModel=getArguments().getParcelable("pageModel");
        List<VideoCard> videoCards=getArguments().getParcelableArrayList("videoCards");
        VideoCard videoPlaying=getArguments().getParcelable("videoPlaying");
        PlayList playList = (PlayList) getArguments().getSerializable("playList");
        if (playList == null) {
            playList = DataOrganizer.getVideoPlaylist(videoPlaying);
        }

        isEpg = getArguments().getBoolean("isEpg");
        if (!isEpg) {
            videoCards = DataOrganizer.getPlayListVideos(playList);
        }
        LinearLayoutManager linearLayoutManager = new WrapContentLinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
        playerVideosRV.setLayoutManager(linearLayoutManager);
        if (isEpg) {
            TvEpgList adapter =  new TvEpgList(getContext(), this, pageModel, videoCards, null, true);
            playerVideosRV.setAdapter(adapter);
        } else {
            videoListOnPortrait = new SearchableVideosAdapter(getContext(), this::OnClickVideoLister, pageModel, videoCards, videoPlaying, isEpg);
            ((MobiPlayVideo)requireContext()).videoListOnPortrait = videoListOnPortrait;
            playerVideosRV.setAdapter(videoListOnPortrait);
        }
        return view;
    }

    /**
     * OnClickVideoLister
     * @param position - int.
     * @param view  - View.
     * @param videoCard - VideoCard.
     */
    @OptIn(markerClass = UnstableApi.class) @Override
    public void OnClickVideoLister(int position, View view, VideoCard videoCard) {
        try {
            if(isEpg) {
                return;
            }
            ArrayList<Runnable> funcs = new ArrayList<>();
            funcs.add(()-> ((MobiPlayVideo)requireContext()).selectVideo(videoCard));
            funcs.add(()-> {
                VideoCard currentVidPlaying = ((MobiPlayVideo)requireContext()).videoPlaying;
                if (currentVidPlaying != null && currentVidPlaying.getId().equals(videoCard.getId())) {
                    ((MobiPlayVideo)requireContext()).setPlayingVideoDetails();
                }
            });
            MobiDynamicViews.videoInfoDialog(requireContext(), requireActivity().getWindow().getDecorView(), null, videoCard,  null, null, funcs);
        }  catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }
}