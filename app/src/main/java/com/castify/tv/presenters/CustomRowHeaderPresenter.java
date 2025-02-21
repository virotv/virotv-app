package com.castify.tv.presenters;

import android.graphics.Color;
import android.text.TextUtils;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.leanback.widget.HeaderItem;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowHeaderPresenter;

import com.castify.R;
import com.castify.shared.models.graphics.PageGraphics;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.tv.utils.FontStyles;

import java.util.Objects;


public class CustomRowHeaderPresenter extends RowHeaderPresenter {
    final int paddingStart;
    public CustomRowHeaderPresenter( int paddingStart) {
        this.paddingStart = paddingStart;
    }
    @Override
    public Presenter.ViewHolder onCreateViewHolder(ViewGroup parent) {
        return super.onCreateViewHolder(parent);

    }

    @Override
    public void onBindViewHolder(Presenter.ViewHolder viewHolder, Object item) {
        try {
            HeaderItem headerItem = item == null ? null : ((Row) item).getHeaderItem();
            RowHeaderPresenter.ViewHolder vh = (RowHeaderPresenter.ViewHolder) viewHolder;
            vh.view.setAlpha((float) 1.0);
            TextView title = vh.view.findViewById(R.id.row_header);
            title.setPaddingRelative(paddingStart, 0, 0, 0);
            title.setTextSize(18);
            assert headerItem != null;
            if (!TextUtils.isEmpty(headerItem.getName())) {
                title.setText(headerItem.getName().trim());
                title.setAlpha((float) 1.0);
            }
            FontStyles.setFontArimoBold(15, title.getContext(), title, true);
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }
}
