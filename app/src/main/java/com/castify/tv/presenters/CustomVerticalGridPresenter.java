package com.castify.tv.presenters;

import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;

import androidx.leanback.widget.BaseGridView;
import androidx.leanback.widget.VerticalGridPresenter;
import androidx.leanback.widget.VerticalGridView;

import com.castify.R;
import com.castify.shared.utils.GlobalFuncs;

import java.util.Objects;

public class CustomVerticalGridPresenter extends VerticalGridPresenter {
    VerticalGridView gridView;
    float alignmentOfSet = 0.0f;
    public CustomVerticalGridPresenter(int zoom, boolean val, float...alignmentOfSet){
        super(zoom, val);
        if(alignmentOfSet.length > 0) {
            this.alignmentOfSet = alignmentOfSet[0];
        }
    }

    @Override
    protected void initializeGridViewHolder(ViewHolder vh) {
        super.initializeGridViewHolder(vh);
        try {
            gridView = vh.getGridView();
            int top = 0;//this is the new value for top padding
            int bottom = gridView.getPaddingBottom();
            int right = gridView.getPaddingEnd();
            int left = gridView.getPaddingStart();
            gridView.setPaddingRelative(left, top, right, bottom);
            gridView.setGravity(Gravity.START | Gravity.TOP);

            gridView.setWindowAlignment(BaseGridView.WINDOW_ALIGN_LOW_EDGE); // Align to top
            if (alignmentOfSet > 0) {
                gridView.setWindowAlignmentOffsetPercent(alignmentOfSet);
            }
            gridView.setOverScrollMode(BaseGridView.OVER_SCROLL_NEVER);
            gridView.setPaddingRelative(0,0,0,0);
            gridView.setPadding(0,0,0,0);
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }
}