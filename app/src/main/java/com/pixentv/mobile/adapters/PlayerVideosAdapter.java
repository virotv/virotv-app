package com.pixentv.mobile.adapters;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.cardview.widget.CardView;
import androidx.leanback.widget.OnItemViewSelectedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;
import androidx.media3.common.util.UnstableApi;
import androidx.recyclerview.widget.RecyclerView;

import com.pixentv.R;
import com.pixentv.mobile.activities.MobiPlayVideo;
import com.pixentv.shared.models.VideoCard;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.tv.utils.FontStyles;

import java.util.List;

public class PlayerVideosAdapter extends RecyclerView.Adapter<PlayerVideosAdapter.VideoCardLayout>  implements OnItemViewSelectedListener {
    private final Context aContext;
    public final List<VideoCard> videoCards;
    private final OnVideoClickLister videoClickLister;
    public final boolean isOnFullScreen;
    public final int videoCardLayout;
    public int selectedVideo = -1;
    public PlayerVideosAdapter(Context aContext, OnVideoClickLister videoClickLister, List<VideoCard> videoCards, boolean isOnFullScreen, int videoCardLayout, VideoCard selectedVideoCard) {
        this.aContext = aContext;
        this.videoClickLister  = videoClickLister;
        this.videoCards = videoCards;
        this.isOnFullScreen = isOnFullScreen;
        this.videoCardLayout = videoCardLayout;
        if (selectedVideoCard != null) {
            for (VideoCard videoCard : videoCards) {
                selectedVideo+=1;
                if (videoCard.getId().equals(selectedVideoCard.getId())) {
                    break;
                }
            }
        }
    }

    @NonNull
    @Override
    public VideoCardLayout onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate item.xml using LayoutInflator
        View itemView = LayoutInflater.from(aContext).inflate(videoCardLayout, parent, false);

        // return itemView
        return new VideoCardLayout(itemView, videoCards, videoClickLister);
    }

    // Override onBindViewHolder which deals
    // with the setting of different data
    // and methods related to clicks on
    // particular items of the RecyclerView.
    @Override
    public void onBindViewHolder(@NonNull final VideoCardLayout holder, final int position) {
        VideoCard videoCard = videoCards.get(position);
        GlobalFuncs.setCarouselDetails(aContext, null, videoCard, holder.duration, holder.title_text, holder.videoDescription, holder.card_image, holder.parentalControl);
        FontStyles.setFontArimoBold(-1, aContext, holder.title_text, true);
        if (selectedVideo == position && aContext instanceof MobiPlayVideo) {
            holder.playStatus.setVisibility(View.VISIBLE);
        } else {
            holder.playStatus.setVisibility(View.INVISIBLE);
        }
    }

    @Override
    public int getItemCount()
    {
        return videoCards.size() ;
    }

    @Override
    public void onItemSelected(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
    }


    public  class VideoCardLayout extends RecyclerView.ViewHolder implements View.OnClickListener {

        // Text View
        final TextView duration;
        final TextView title_text;
        final TextView videoDescription;
        final ImageView card_image;
        final ImageView parentalControl;
        final List<VideoCard> videoCards;
        final OnVideoClickLister videoClickLister;

        final TextView playStatus;
        final CardView thisCard;

        public VideoCardLayout(View view, List<VideoCard> videoCards, OnVideoClickLister videoClickLister) {
            super(view);
            thisCard = (CardView)view;
            duration = view.findViewById(R.id.duration);
            card_image = view.findViewById(R.id.thumbnailImage);
            parentalControl = view.findViewById(R.id.parentalControl);
            playStatus = view.findViewById(R.id.playStatus);

            title_text = view.findViewById(R.id.title_text);
            videoDescription = view.findViewById(R.id.videoDescription);

            this.videoCards = videoCards;
            this.videoClickLister = videoClickLister;
            if (videoCardLayout == R.layout.mobi_video_card_multiple) {
                thisCard.setContentPadding(0, 0, 10, 0);
            }
            thisCard.setOnClickListener(this);
//            ScreenConfig.configureCarousels(aContext, false, thisCard, thumbnailHolderSingle, timeAndAgeHolder, videoDetailsHolder);

        }

        @OptIn(markerClass = UnstableApi.class) @Override
        public void onClick(View v) {
            videoClickLister.OnClickVideoLister(getAbsoluteAdapterPosition(), v, videoCards.get(getAbsoluteAdapterPosition()));
//            if(MobiPlayVideo.isAdPlaying){
//                return;
//            }
            selectedVideo = getAdapterPosition();
            notifyDataSetChanged();
        }
    }



    public interface OnVideoClickLister {
        void OnClickVideoLister(int position, View view, VideoCard videoCard);
    }

}
