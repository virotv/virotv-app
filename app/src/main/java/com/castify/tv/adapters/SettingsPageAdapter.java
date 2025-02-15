package com.castify.tv.adapters;


import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.castify.R;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.PageType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SettingsPageAdapter extends RecyclerView.Adapter<SettingsPageAdapter.MyView> {

    Map<PageType, Drawable> settingsPages;
    final Context aContext;
    private final OnPageFocusListener listener;
    private final onKeyDownListener keyDownListener;;
    List<PageType> keys;

    public SettingsPageAdapter(Context aContext, OnPageFocusListener listener, onKeyDownListener keyDownListener, Map<PageType, Drawable> settingsPages) {
        this.aContext = aContext;
        this.settingsPages = settingsPages;
        this.listener = listener;
        this.keyDownListener = keyDownListener;
        keys = new ArrayList<>(settingsPages.keySet());
    }

    @NonNull
    @Override
    public MyView onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView
                = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.tv_searchkey,
                        parent,
                        false);

        return new MyView(aContext, itemView);
    }



    @Override
    public void onBindViewHolder(@NonNull final MyView holder,  int position) {
        try {
            PageType page = keys.get(position);
            holder.pageBtn.setText(  GlobalFuncs.formatStrings(page.name()));
            holder.pageBtn.setCompoundDrawablesWithIntrinsicBounds(settingsPages.get(page), null, null, null);
            Drawable d = holder.pageBtn.getCompoundDrawables()[0];
            holder.pageBtn.setOnFocusChangeListener((view, hasFocus) -> {
                listener.onPageFocus(hasFocus, page, holder.getAbsoluteAdapterPosition(), holder.pageBtn);
                if (hasFocus) {
                    d.setTint( Color.BLACK);
                    holder.pageBtn.setSelected(false);
                    holder.pageBtn.setTextColor(Color.BLACK);
                } else {
                    if (!holder.pageBtn.isSelected()) {
                        holder.pageBtn.setTextColor(Color.WHITE);
                        d.setTint( Color.WHITE);
                    }
                }
            });

            holder.pageBtn.setOnKeyListener((view, i, keyEvent) -> {
                if (keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
                    if (i == KeyEvent.KEYCODE_DPAD_RIGHT) {
                        keyDownListener.onKeyRight(holder.pageBtn,  holder.getAbsoluteAdapterPosition());
                        return true;
                    }

                    if (i == KeyEvent.KEYCODE_DPAD_UP && position == 0) {
                        keyDownListener.onKeyUp(holder.pageBtn);
                    }
                    return i == KeyEvent.KEYCODE_DPAD_LEFT;
                }
                return false;
            });
        } catch (Exception e){
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    @Override
    public int getItemCount()
    {
        return settingsPages.size();
    }


    public static class MyView extends RecyclerView.ViewHolder {
        Button pageBtn;
        public MyView(Context ctx, View view) {
            super(view);
            pageBtn = view.findViewById(R.id.button);
            pageBtn.setBackground(ContextCompat.getDrawable(ctx, R.drawable.menu_item_selector));
            pageBtn.setPadding(16, 0,0,0);
            pageBtn.setCompoundDrawablePadding(16);
            pageBtn.setMaxLines(1);
            pageBtn.setGravity(Gravity.CENTER_VERTICAL);
            pageBtn.setEllipsize(TextUtils.TruncateAt.END);
            pageBtn.setOnFocusChangeListener((view1, hasFocus) -> {
                if (hasFocus) {
                    pageBtn.setTextColor(Color.BLACK);
                } else {
                    pageBtn.setTextColor(Color.WHITE);
                }
            });
        }
    }

    public interface OnPageFocusListener {
        void onPageFocus(boolean hasFocus, PageType pageType, int pos, Button button);
    }

    public interface onKeyDownListener {
        void onKeyRight(Button button, int pos);
        void onKeyUp(Button button);
    }


}
