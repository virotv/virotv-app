package com.pixentv.mobile.adapters;


import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.leanback.widget.OnItemViewSelectedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;
import androidx.media3.common.util.UnstableApi;
import androidx.recyclerview.widget.RecyclerView;

import com.pixentv.R;
import com.pixentv.mobile.activities.MobiPlayVideo;
import com.pixentv.shared.models.PageModel;
import com.pixentv.shared.models.VideoCard;
import com.pixentv.shared.models.graphics.PageGraphics;
import com.pixentv.shared.utils.DataOrganizer;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.tv.utils.FontStyles;

import java.util.Date;
import java.util.List;
import java.util.Objects;

public class SearchableVideosAdapter extends RecyclerView.Adapter<SearchableVideosAdapter.VideoCardLayout>  implements OnItemViewSelectedListener {
    private final Context aContext;
    public List<VideoCard> videoCards;
    private final OnVideoClickLister videoClickLister;
    public int selectedVideo = -1;
    PageGraphics pageGraphics;
    boolean[] isEpg;

    public SearchableVideosAdapter(Context aContext, OnVideoClickLister videoClickLister, PageModel pageModel, List<VideoCard> videoCards, VideoCard selectedVideoCard, boolean...isEpg) {
        this.aContext = aContext;
        this.videoClickLister  = videoClickLister;
        this.videoCards = videoCards;
        this.isEpg = isEpg;

        if (isEpg.length > 0 && isEpg[0]) {
            for (VideoCard videoCard : videoCards) {
                Date vStartTime = new Date(Long.parseLong(videoCard.getEpgStartTime()) );
                Date vEndTime = new Date(Long.parseLong(videoCard.getEpgEndTime()) );
                long currentTimestamp = System.currentTimeMillis();
                Date currentTime = new Date(currentTimestamp);
                if (currentTime.after(vStartTime)  && currentTime.before(vEndTime)) {
                    selectedVideo = Integer.parseInt(videoCard.getId());
                    break;
                }
            }
        } else  {
            if (selectedVideoCard != null && videoCards != null && videoCards.size() > 0) {
                for (VideoCard videoCard : videoCards) {
                    selectedVideo += 1;
                    if (videoCard.getId().equals(selectedVideoCard.getId())) {
                        break;
                    }
                }
            }
        }
    }

    public SearchableVideosAdapter(Context aContext, OnVideoClickLister videoClickLister) {
        this.aContext = aContext;
        this.videoClickLister  = videoClickLister;
        videoCards = DataOrganizer.getMyListPlaylist();
    }

    @NonNull
    @Override
    public VideoCardLayout onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate item.xml using Layout Inflator
        View itemView = LayoutInflater.from(aContext).inflate(R.layout.mobile_video_card_single, parent, false);
        return new VideoCardLayout(itemView, videoCards, isEpg != null && isEpg.length > 0 && isEpg[0]);
    }

    @OptIn(markerClass = UnstableApi.class) @Override
    public void onBindViewHolder(final VideoCardLayout holder, final int position) {
        VideoCard videoCard = videoCards.get(position);
        GlobalFuncs.setCarouselDetails(aContext, null, videoCard, holder.duration, holder.title_text, holder.videoDescription, (isEpg != null && isEpg.length > 0 && isEpg[0]) ? holder.card_image2 : holder.card_image, holder.parentalControl, isEpg);
        FontStyles.setFontArimoBold(-1, aContext, holder.title_text, true);
        if (selectedVideo == position && aContext instanceof MobiPlayVideo) {
            holder.playStatus.setVisibility(View.VISIBLE);
            holder.thisCard.setCardBackgroundColor(Color.parseColor("#0f0f0f"));
        } else {
            holder.playStatus.setVisibility(View.INVISIBLE);
            holder.thisCard.setCardBackgroundColor(null);
        }
    }

    @Override
    public int getItemCount() {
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
        final ImageView card_image, card_image2;
        final ImageView parentalControl;
        final List<VideoCard> videoCards;
        final Guideline thumbnailGl;
        final CardView thisCard;

        final ConstraintLayout linearLayout0;
        public VideoCardLayout(View view, List<VideoCard> videoCards, boolean isEpg) {
            super(view);
            thisCard = (CardView) view;
            duration = view.findViewById(R.id.duration);
            linearLayout0 = view.findViewById(R.id.linearLayout0);
            card_image = view.findViewById(R.id.thumbnailImage);
            card_image2 = view.findViewById(R.id.card_image2);

            parentalControl = view.findViewById(R.id.parentalControl);
            title_text = view.findViewById(R.id.title_text);
            videoDescription = view.findViewById(R.id.videoDescription);
            thumbnailGl = view.findViewById(R.id.thumbnailGl);
            playStatus = view.findViewById(R.id.playStatus);
            playStatus.setVisibility(View.VISIBLE);
            if (isEpg) {
                card_image2.setVisibility(View.VISIBLE);
                card_image.setVisibility(View.GONE);
                title_text.setMaxLines(3);
                ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 250);
                lp.bottomMargin = 50;
                thisCard.setLayoutParams(lp);
                thumbnailGl.setGuidelinePercent(.3f);
                card_image2.setScaleType(ImageView.ScaleType.CENTER_CROP);
            } else  {
                card_image2.setVisibility(View.GONE);
                card_image.setVisibility(View.VISIBLE);
            }

            this.videoCards = videoCards;
            thisCard.setOnClickListener(this);
//            ScreenConfig.configureCarousels(aContext, false, thisCard, thumbnailHolderSingle, timeAndAgeHolder, videoDetailsHolder);
            String clr = "#ffffff";
            if (pageGraphics != null && GlobalFuncs.hasValue(pageGraphics.getText_color()) && !pageGraphics.getText_color().equals("#000000")) {
                 clr = pageGraphics.getText_color();
            }
            title_text.setTextColor(Color.parseColor(clr));
            videoDescription.setTextColor(Color.parseColor(clr));
        }


        @Override
        public void onClick(View v) {
            try {
                int index = getBindingAdapterPosition();
                videoClickLister.OnClickVideoLister(index, v, videoCards.get(index));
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
