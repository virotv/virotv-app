package com.castify.tv.adapters;


import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.core.content.ContextCompat;
import androidx.leanback.widget.OnItemViewSelectedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;
import androidx.recyclerview.widget.RecyclerView;

import com.castify.R;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.VideoCard;
import com.castify.shared.models.graphics.PageGraphics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.tv.utils.FontStyles;

import java.util.Date;
import java.util.List;
import java.util.Objects;

public class TvEpgList extends RecyclerView.Adapter<TvEpgList.VideoCardLayout>  implements OnItemViewSelectedListener {
    private final Context aContext;
    public List<VideoCard> videoCards;
    private final OnVideoClickLister videoClickLister;
    public int selectedVideo = -1;
    PageGraphics pageGraphics;
    boolean isEpg;
    final Handler handler = new Handler(Looper.getMainLooper());
    VideoCard currentEpg = null, nextEpg = null;
    private final Runnable updateEpgUIAction = this::getActiveVideo;

    public TvEpgList(Context aContext, OnVideoClickLister videoClickLister, PageModel pageModel, List<VideoCard> videoCards, VideoCard selectedVideoCard, boolean...isEpg) {
        this.aContext = aContext;
        this.videoClickLister  = videoClickLister;
        this.videoCards = videoCards;
        if (isEpg.length > 0) {
            this.isEpg = isEpg[0];
        }
        getActiveVideo(selectedVideoCard);
    }



    public TvEpgList(Context aContext, OnVideoClickLister videoClickLister) {
        this.aContext = aContext;
        this.videoClickLister  = videoClickLister;
        videoCards = DataOrganizer.getMyListPlaylist();
    }

    void getActiveVideo(VideoCard...selectedVideoCard) {
        if (this.isEpg) {
            for (VideoCard videoCard : videoCards) {
                Date start= new Date(Long.parseLong(videoCard.getEpgStartTime())  *1000L);
                Date end = new Date(Long.parseLong(videoCard.getEpgEndTime())  *1000L);
                Date current = new Date();
                if ( current.after(start) && current.before(end)) {
                    currentEpg = videoCard;
                    selectedVideo = Integer.parseInt(videoCard.getId()) - 1;
                    break;
                }
            }

            if (currentEpg != null) {
                for (VideoCard vC : videoCards) {
                    if ((Integer.parseInt(currentEpg.getId()) + 1) == Integer.parseInt(vC.getId())) {
                        nextEpg = vC;
                        break;
                    }
                }
            }
            notifyItemChanged(selectedVideo);
        }
        handler.removeCallbacks(updateEpgUIAction);
        if (nextEpg != null) {
            Date end = new Date(Long.parseLong(nextEpg.getEpgEndTime()) * 1000L);
            Date current = new Date();
            long delayMs = end.getTime() - current.getTime();
            handler.postDelayed(updateEpgUIAction, delayMs);
        }
    }

    @NonNull
    @Override
    public VideoCardLayout onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate item.xml using Layout Inflator
        View itemView = LayoutInflater.from(aContext).inflate(R.layout.epg_list, parent, false);
        return new VideoCardLayout(itemView, videoCards, isEpg);
    }

    @Override
    public void onBindViewHolder(final VideoCardLayout holder, final int position) {
        VideoCard videoCard = videoCards.get(position);
        holder.title_text.setText(videoCard.getTitle());
        holder.videoDescription.setText(videoCard.getDescription());
        GlobalFuncs.loadImage(videoCard.getThumbnail(), aContext, holder.card_image2);
        if (selectedVideo == position) {
            holder.playStatus.setVisibility(View.VISIBLE);
            holder.thisCard.setCardBackgroundColor(Color.parseColor("#121212"));
        } else {
            holder.playStatus.setVisibility(View.INVISIBLE);
            holder.thisCard.setCardBackgroundColor(null);
        }
    }

    @Override
    public int getItemCount() {
        Log.d("TvEpgList", "getItemCount: " + videoCards.size());
        return videoCards.size();
    }

    @Override
    public void onItemSelected(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
    }


    public  class VideoCardLayout extends RecyclerView.ViewHolder implements View.OnClickListener {

        // Text View
        final TextView duration;
        final TextView title_text;
        final TextView videoDescription;
        final TextView playStatus;
        final ImageView card_image2;
        final ImageView parentalControl;
        final List<VideoCard> videoCards;
        final CardView thisCard;

        final ConstraintLayout linearLayout0;
        public VideoCardLayout(View view, List<VideoCard> videoCards, boolean isEpg) {
            super(view);
            thisCard = (CardView) view;
            duration = view.findViewById(R.id.duration);
            linearLayout0 = view.findViewById(R.id.linearLayout0);
            card_image2 = view.findViewById(R.id.card_image2);

            parentalControl = view.findViewById(R.id.parentalControl);
            title_text = view.findViewById(R.id.title_text);
            videoDescription = view.findViewById(R.id.videoDescription);
            playStatus = view.findViewById(R.id.playStatus);
            playStatus.setVisibility(View.VISIBLE);
            card_image2.setScaleType(ImageView.ScaleType.FIT_XY);

            this.videoCards = videoCards;
            thisCard.setOnClickListener(this);
//            ScreenConfig.configureCarousels(aContext, false, thisCard, thumbnailHolderSingle, timeAndAgeHolder, videoDetailsHolder);
            String clr = "#ffffff";
            if (pageGraphics != null && GlobalFuncs.hasValue(pageGraphics.getText_color()) && !pageGraphics.getText_color().equals("#000000")) {
                clr = pageGraphics.getText_color();
            }
            title_text.setTextColor(Color.parseColor(clr));
            videoDescription.setTextColor(Color.parseColor(clr));
            thisCard.setOnFocusChangeListener((view1, hasFocus) -> {
                if (hasFocus) {
                    thisCard.setBackground(ContextCompat.getDrawable(aContext, R.drawable.epg_border_focused));
                } else {
//                    if (currentEpg != null && currentEpg.getTitle().contentEquals(title_text.getText())) {
//                        thisCard.setCardBackgroundColor(Color.parseColor("#121212"));
//                    } else {
//                    }
                    thisCard.setBackground(ContextCompat.getDrawable(aContext, R.drawable.card_border_unfocused));

                }
            });
        }




        @Override
        public void onClick(View v) {
            try {
                videoClickLister.OnClickVideoLister(getAdapterPosition(), v, videoCards.get(getAdapterPosition()));
            } catch (Exception e) {
                GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
            }
        }
    }



    public interface OnVideoClickLister {
        void OnClickVideoLister(int position, View view, VideoCard videoCard);
    }


    public void setFilter(List<VideoCard> FilteredDataList) {
        videoCards = FilteredDataList;
        notifyDataSetChanged();
    }
}
 