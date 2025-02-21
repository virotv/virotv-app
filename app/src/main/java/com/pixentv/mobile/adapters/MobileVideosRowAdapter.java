package com.pixentv.mobile.adapters;


import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pixentv.R;
import com.pixentv.shared.models.PlayList;
import com.pixentv.shared.models.VideoCard;
import com.pixentv.shared.models.graphics.PlaylistGraphics;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.Graphics;
import com.pixentv.shared.utils.WrapContentLinearLayoutManager;
import com.pixentv.tv.utils.FontStyles;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class MobileVideosRowAdapter extends RecyclerView.Adapter<MobileVideosRowAdapter.MyView>  implements MobileVideosAdapter.onVideoCardClick {
    private final Context aContext;
    public final onVideoCardClick videoCardClickKKK;
    final Map<PlayList, List<VideoCard>> videos;

    public MobileVideosRowAdapter(Context aContext, Map<PlayList, List<VideoCard>> videos, onVideoCardClick videoCardClickKKK) {
        this.aContext = aContext;
        this.videos = videos;
        this.videoCardClickKKK  = videoCardClickKKK;

    }

    @NonNull
    @Override
    public MyView onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate item.xml using LayoutInflator
        View itemView = LayoutInflater.from(aContext).inflate(R.layout.mobi_rows, parent, false);

        // return itemView
        return new MyView(itemView);
    }

    // Override onBindViewHolder which deals
    // with the setting of different data
    // and methods related to clicks on
    // particular items of the RecyclerView.
    @Override
    public void onBindViewHolder(@NonNull final MyView holder, final int position) {
        PlayList playList = (PlayList)Objects.requireNonNull(videos.keySet().toArray())[position];
        if (position ==1) {
            playList.setAd(true);
        }
        
        holder.rowTitle.setText(playList.getName());
        // default text color
        if(GlobalFuncs.hasValue(playList.getText_color())) {
            holder.rowTitle.setTextColor(Color.parseColor(playList.getText_color()));
        }


        PlaylistGraphics playlistGraphics = Graphics.getPlaylistGraphic(playList);
        if (playlistGraphics != null) {
            holder.rowTitle.setTextColor(Color.parseColor(playlistGraphics.getText_color()));
        }
//        holder.rowItemsCount.setText(String.valueOf(videoCards.size()));
        RecyclerView rowItemsRecyclerView  = holder.rowItems;
        LinearLayoutManager linearLayoutManager = new WrapContentLinearLayoutManager(aContext, LinearLayoutManager.HORIZONTAL, false);
        MobileVideosAdapter videosAdapter = new MobileVideosAdapter(aContext, this, playList);
        rowItemsRecyclerView.setAdapter(videosAdapter);
        rowItemsRecyclerView.setLayoutManager(linearLayoutManager);
    }

    // Override getItemCount which Returns
    // the length of the RecyclerView.
    @Override
    public int getItemCount() {
        return videos.size();
    }


    @Override
    public void onVideoClick(int position, View view, List<VideoCard> relatedVideos, PlayList playList) {
        videoCardClickKKK.onVideoSelected(position, view, relatedVideos, relatedVideos.get(position), playList);
    }

    public interface onVideoCardClick {
        void onVideoSelected(int position, View view, List<VideoCard> relatedVideos, VideoCard videoCard, PlayList playList);
    }

    public class MyView extends RecyclerView.ViewHolder {

        // Text View
        final TextView rowTitle;
        TextView rowItemsCount;
        final RecyclerView rowItems;

        public MyView(View view) {
            super(view);
            rowTitle = view.findViewById(R.id.rowTitle);
//            rowItemsCount = view.findViewById(R.id.rowItemsCount);
            rowItems = view.findViewById(R.id.rowItems);
            FontStyles.setFontArimoBold(-1, aContext, rowTitle, false);

        }

    }
}
