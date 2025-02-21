package com.pixentv.mobile.adapters;


import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.leanback.widget.OnItemViewSelectedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;
import androidx.recyclerview.widget.RecyclerView;

import com.pixentv.R;
import com.pixentv.shared.models.PageItem;
import com.pixentv.shared.models.PageModel;
import com.pixentv.shared.models.graphics.PageGraphics;
import com.pixentv.shared.utils.GlobalFuncs;
import com.google.gson.Gson;

import java.util.List;

public class ContactsAdapter extends RecyclerView.Adapter<ContactsAdapter.VideoCardLayout>  implements OnItemViewSelectedListener {
    private final Context aContext;
    public final List<PageItem> pageItems;
    private final OnContactClickLister videoClickLister;
    private final PageModel pageModel;
    public ContactsAdapter(Context aContext, OnContactClickLister videoClickLister, List<PageItem> pageItems, PageModel pageModel) {
        this.aContext = aContext;
        this.videoClickLister  = videoClickLister;
        this.pageItems = pageItems;
        this.pageModel = pageModel;
    }

    @NonNull
    @Override
    public VideoCardLayout onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate item.xml using LayoutInflator
        View itemView = LayoutInflater.from(aContext).inflate(R.layout.mobile_menu_social_media_contact, parent, false);

        // return itemView
        return new VideoCardLayout(itemView);
    }

    // Override onBindViewHolder which deals
    // with the setting of different data
    // and methods related to clicks on
    // particular items of the RecyclerView.
    @Override
    public void onBindViewHolder(final VideoCardLayout holder, final int position) {
        PageItem pageItem = pageItems.get(position);
        GlobalFuncs.loadImage(pageItem.getItem_image(), aContext, holder.socialMediaLogo);
        holder.socialMediaName.setText(pageItem.getItem_sub_type_id_name());
    }

    @Override
    public int getItemCount()
    {
        return pageItems.size();
    }

    @Override
    public void onItemSelected(Presenter.ViewHolder itemViewHolder, Object item, RowPresenter.ViewHolder rowViewHolder, Row row) {
    }

    // ViewHolder for a contact item in the RecyclerView.
    public  class VideoCardLayout extends RecyclerView.ViewHolder implements View.OnClickListener {
        // Text View
        final TextView socialMediaName;
        final ImageView socialMediaLogo;
        public VideoCardLayout(View view) {
            super(view);
            LinearLayout thisCard = (LinearLayout)view;
            socialMediaName = view.findViewById(R.id.socialMediaName);
            socialMediaLogo = view.findViewById(R.id.socialMediaLogo);
            thisCard.setPaddingRelative(20, 0, 0, 50);
            thisCard.setOnClickListener(this);
            PageGraphics pageGraphics = new Gson().fromJson(String.valueOf(pageModel.getGraphic()), PageGraphics.class);

            if (pageGraphics != null) {
                if (GlobalFuncs.hasValue(pageGraphics.getText_color())) {
                    socialMediaName.setTextColor(Color.parseColor(pageGraphics.getText_color()));
                }
            }
        }
        @Override
        public void onClick(View v) {
            videoClickLister.OnClickContactListener(getAbsoluteAdapterPosition(), v, pageItems.get(getAbsoluteAdapterPosition()));
        }
    }
    public interface OnContactClickLister {
        void OnClickContactListener(int position, View view, PageItem videoCard);
    }
}
