package com.pixentv.mobile.adapters;


import android.app.ProgressDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.leanback.widget.OnItemViewSelectedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;
import androidx.recyclerview.widget.RecyclerView;

import com.bosphere.fadingedgelayout.FadingEdgeLayout;
import com.pixentv.R;
import com.pixentv.shared.models.PlayList;
import com.pixentv.shared.models.VideoCard;
import com.pixentv.shared.utils.DataOrganizer;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;

import java.util.List;

public class MobileVideosAdapter extends RecyclerView.Adapter<MobileVideosAdapter.VideoCardLayout>  implements OnItemViewSelectedListener {
    private final Context aContext;
    public final List<VideoCard> videoCards;
    private final onVideoCardClick videoClickLister;
    private final PlayList playList;
    public MobileVideosAdapter(Context aContext, onVideoCardClick videoClickLister, PlayList playList) {
        this.aContext = aContext;
        this.videoCards = DataOrganizer.getPlayListVideos(playList);
        this.playList = playList;
        this.videoClickLister  = videoClickLister;
    }

    @NonNull
    @Override
    public VideoCardLayout onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate item.xml using LayoutInflator
        int videoLayout = R.layout.mobi_video_card_multiple;
        if (playList != null && GlobalFuncs.hasValue(playList.getKeyword()) && playList.getKeyword().equals(GlobalVars.movieCard)) {
            videoLayout = R.layout.mobi_video_card_movie;
        }
        View videoLayoutView = LayoutInflater.from(aContext).inflate(videoLayout, parent, false);

        // return itemView
        return new VideoCardLayout(videoLayoutView);
    }

    // Override onBindViewHolder which deals
    // with the setting of different data
    // and methods related to clicks on
    // particular items of the RecyclerView.
    @Override
    public void onBindViewHolder(@NonNull final VideoCardLayout holder, final int position) {
//        if ( holder.webview != null) {
//            holder.webview.setVisibility(View.INVISIBLE);
//        }
        VideoCard videoCard = videoCards.get(position);
        GlobalFuncs.setCarouselDetails(aContext, null, videoCard, holder.duration, holder.title_text, null, holder.card_image, holder.parentalControl);
    }

    @Override
    public int getItemCount()
    {
        return videoCards.size();
    }

    @Override
    public void onItemSelected(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
    }


    public  class VideoCardLayout extends RecyclerView.ViewHolder implements View.OnClickListener {

        // Text View
        final TextView duration;
        final TextView title_text;
        final ImageView  card_image;
        final ImageView parentalControl;
        final FadingEdgeLayout carouselFadingLayout;
//        final WebView webview;
        final ConstraintLayout constraintLayout;
        final ProgressDialog progressDialog;
        final CardView videoCardView;
        public VideoCardLayout(View view) {
            super(view);
            duration = view.findViewById(R.id.duration);
            card_image = view.findViewById(R.id.thumbnailImage);
            parentalControl = view.findViewById(R.id.parentalControl);
            title_text = view.findViewById(R.id.title_text);
            carouselFadingLayout = view.findViewById(R.id.carouselFadingLayout);
//            webview = view.findViewById(R.id.testWebview);
            progressDialog = new ProgressDialog(aContext);
            videoCardView = view.findViewById(R.id.cardview);
            constraintLayout = view.findViewById(R.id.linearLayout);

             view.setOnClickListener(this);
           if (GlobalFuncs.checkString(playList.getKeyword()).equals(GlobalVars.movieCard)) {
               GlobalFuncs.styleFadingLayout(carouselFadingLayout, 100, 200);
               ((CardView)view).setRadius(GlobalVars.carouselRadius);
           }

        }



        @Override
        public void onClick(View v) {

            videoClickLister.onVideoClick(getAdapterPosition(), v, videoCards, playList);
        }
    }



    public interface onVideoCardClick {
        void onVideoClick(int position, View view, List<VideoCard> relatedVideos, PlayList playList);
    }

    void loadOutBrain(VideoCardLayout holder) {
        holder.constraintLayout.setVisibility(View.GONE);
//        holder.webview.setVisibility(View.VISIBLE);
        String data = "<div class=\"OUTBRAIN\"\n" +
                "data-ob-test=\"true\"\n" +
                "data-ob-bundleUrl=\"https://play.google.com/store/apps/details?id=com.fashiontv.multistream.fashiontvplus\"\n" +
                "data-app-ver=\"5.1.5\"\n" +
                "data-ob-language=\"EN\"\n" +
                "data-ob-user-id=\"[IFA]\"\n" +
                "data-widget-id=\"MB_11\"\n" +
                "data-ob-installation-key=\"MARSM8O59GBHC25GDJHJKJHCK\"></div>\n" +
                "<script type=\"text/javascript\" async=\"async\"\n" +
                "src=\"https://widgets.outbrain.com/outbrain.js\"></script>";

        data = GlobalFuncs.setMacros(data, null, null, null);
        data = GlobalFuncs.setConstantMacros(data);
//        holder.webview.loadData(data, "text/html", "UTF-8");
        RecyclerView.LayoutParams layoutParams = (RecyclerView.LayoutParams)holder.videoCardView.getLayoutParams();
        layoutParams.width = 755;
        layoutParams.height = 600;

        holder.videoCardView.setLayoutParams(layoutParams);
    }
}
