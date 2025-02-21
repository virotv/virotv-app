package com.pixentv.tv.presenters;


import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.leanback.widget.BaseCardView;

import com.pixentv.R;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;

import java.util.Objects;

public class CategoryView extends BaseCardView {
    private ImageView categoryThumbnail;
    String categoryType;

    public CategoryView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        buildCardView();
    }

    public CategoryView(Context context, String categoryType) {
        super(context);
        this.categoryType = categoryType;
        buildCardView();
    }

    protected void buildCardView() {
        try {
            // Make sure this view is clickable and focusable
            setClickable(true);
            setFocusable(true);
            setFocusableInTouchMode(true);

            LayoutInflater inflater = LayoutInflater.from(getContext());
            if (categoryType.equals(GlobalVars.categoryTypeStory)) {
                inflater.inflate(R.layout.shared_category_story, this);

            } else if (categoryType.equals(GlobalVars.categoryTypeParalaxBox)) {
                inflater.inflate(R.layout.shared_category_basic, this);

            }

            categoryThumbnail = findViewById(R.id.categoryThumbnail);
            TextView categoryTitle = findViewById(R.id.categoryTitle);
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }



    public void setCategoryThumbnail(String categoryThumbnail) {
        GlobalFuncs.loadImage(categoryThumbnail, getContext(), this.categoryThumbnail);
    }
}