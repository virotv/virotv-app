package com.castify.mobile.adapters;


import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.leanback.widget.OnItemViewSelectedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;
import androidx.recyclerview.widget.RecyclerView;

import com.castify.R;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.graphics.PageGraphics;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.tv.utils.FontStyles;

import java.util.List;
import java.util.Objects;

public class HubVideoAdapter extends RecyclerView.Adapter<HubVideoAdapter.VideoCardLayout>  implements OnItemViewSelectedListener {
    private final Context aContext;
    public List<PlayList> playLists;
    private final OnVideoClickLister videoClickLister;
    public int selectedVideo = -1;
    PageModel pageModel;
    PageGraphics pageGraphics;
    public HubVideoAdapter(Context aContext, OnVideoClickLister videoClickLister, PageModel pageModel, List<PlayList> playLists) {
        this.aContext = aContext;
        this.videoClickLister  = videoClickLister;
        this.playLists = playLists;
    }

    @NonNull
    @Override
    public VideoCardLayout onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate item.xml using LayoutInflator
        View itemView = LayoutInflater.from(aContext).inflate(R.layout.mobile_hub, parent, false);
        return new VideoCardLayout(itemView, playLists);
    }

    @Override
    public void onBindViewHolder(final VideoCardLayout holder, final int position) {
        PlayList playList = playLists.get(position);
        holder.hubTitle.setText(playList.getName());
        GlobalFuncs.loadImage(playList.getImage(), aContext, holder.hubThumbnail);
    }

    @Override
    public int getItemCount()
    {
        return playLists.size();
    }

    @Override
    public void onItemSelected(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {

    }


    public  class VideoCardLayout extends RecyclerView.ViewHolder implements View.OnClickListener {

        final ImageView hubThumbnail;
        final TextView hubTitle;

        public VideoCardLayout(View view, List<PlayList> videoCards) {
            super(view);
            hubTitle = view.findViewById(R.id.hubTitle);
            hubThumbnail = view.findViewById(R.id.hubThumbnail);
            view.setOnClickListener(this);
            FontStyles.setFontArimoBold(-1, aContext, hubTitle, true);

            String clr = "#ffffff";
            if (pageGraphics != null && GlobalFuncs.hasValue(pageGraphics.getText_color()) && !pageGraphics.getText_color().equals("#000000")) {
                 clr = pageGraphics.getText_color();
            }
            hubTitle.setTextColor(Color.parseColor(clr));
        }




        @Override
        public void onClick(View v) {
            try {
                videoClickLister.OnClickVideoLister(getAdapterPosition(), v, playLists.get(getAdapterPosition()));
                selectedVideo = getAdapterPosition();
                notifyDataSetChanged();
            } catch (Exception e) {
                GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
            }
        }
    }



    public interface OnVideoClickLister {
        void OnClickVideoLister(int position, View view, PlayList videoCard);
    }


    public void setFilter(List<PlayList> FilteredDataList) {
        playLists = FilteredDataList;
        notifyDataSetChanged();
    }
}
