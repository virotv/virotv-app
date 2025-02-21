package com.pixentv.tv.presenters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.OptIn;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.leanback.widget.Presenter;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.ui.PlayerView;

import com.pixentv.R;
import com.pixentv.shared.models.Category;
import com.pixentv.shared.utils.GlobalFuncs;

public class ContentCardCategory extends Presenter {
    Context context;
    public ContentCardCategory() {
    }

    @OptIn(markerClass = UnstableApi.class) @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        context = parent.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.tv_category, parent, false);
        view.setFocusable(true);
        view.setFocusableInTouchMode(true);
        view.setElevation(0);
        view.setBackgroundColor(Color.TRANSPARENT);
        view.setAlpha(1.0f);
        CustomViewHolder viewHolder = new CustomViewHolder(view);
        initViews(view, viewHolder);
        viewHolder.view.setOnFocusChangeListener((view1, hasFocus) -> {
            if (hasFocus) {
                viewHolder.view.setForeground(ContextCompat.getDrawable(context, R.drawable.card_border_focused));
            } else {
                viewHolder.view.setForeground(ContextCompat.getDrawable(context, R.drawable.card_border_unfocused));
            }
        });
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, Object item) {
        contentCard(viewHolder, (Category) item);
    }

    @Override
    public void onUnbindViewHolder(ViewHolder vH) {
    }


    private void contentCard(ViewHolder vH, Category category) {
        CustomViewHolder viewHolder = (CustomViewHolder) vH;
        viewHolder.category = category;
        viewHolder.title.setText(viewHolder.category.getName());
        GlobalFuncs.loadImage(category.getThumbnail(), context, viewHolder.thumbnailImage);
    }


    private void initViews( View view, CustomViewHolder viewHolder) {
        viewHolder.cardView = view.findViewById(R.id.cardview);
        viewHolder.defaultCardViews = view.findViewById(R.id.defaultCardViews);
        viewHolder.bannerDetails = view.findViewById(R.id.bannerDetails);
        viewHolder.imageCardHolder = view.findViewById(R.id.imageCardHolder);
        viewHolder.thumbnailImage = view.findViewById(R.id.thumbnailImage);
        viewHolder.title = view.findViewById(R.id.categoryTitle);
        viewHolder.playerView = view.findViewById(R.id.playerView);
    }


    // CustomViewHolder class to hold references to the views to avoid redundant findViewById calls
    static class CustomViewHolder extends ViewHolder {
        ConstraintLayout defaultCardViews, bannerDetails;
        PlayerView playerView;
        CardView imageCardHolder;
        ImageView thumbnailImage;
        TextView title;;
        CardView cardView;
        Category category;
        CustomViewHolder(View view) {
            super(view);
        }
    }}