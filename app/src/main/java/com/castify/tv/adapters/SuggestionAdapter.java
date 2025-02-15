package com.castify.tv.adapters;


import static com.castify.shared.utils.GlobalVars.mySearchesPref;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.text.style.StrikethroughSpan;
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
import com.castify.shared.models.PlayList;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.PlayerUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class SuggestionAdapter extends RecyclerView.Adapter<SuggestionAdapter.MyView> {
    List<String> suggestions;
    final Context aContext;
    private final OnButtonClickListener listener;
    private final onKeyDownListener keyDownListener;
    List<String> searchHistory = new ArrayList<>();
    private static final StrikethroughSpan STRIKE_THROUGH_SPAN = new StrikethroughSpan();

    public SuggestionAdapter( Context aContext, List<String> suggestions, OnButtonClickListener listener, onKeyDownListener keyDownListener, boolean isSearchHistory) {
        this.aContext = aContext;
        this.suggestions = suggestions;
        this.listener = listener;
        this.keyDownListener = keyDownListener;
        searchHistory = PlayerUtils.getContentsFromPrefSortedByTime(mySearchesPref);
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
    public void onBindViewHolder(@NonNull final MyView holder, final int position) {
        try {
            String suggestion = suggestions.get(position);
            if (searchHistory.contains(suggestion)) {
                holder.searchKey.setCompoundDrawablesWithIntrinsicBounds(ContextCompat.getDrawable(aContext, R.drawable.icon_history), null, null, null);
            } else {
                holder.searchKey.setCompoundDrawablesWithIntrinsicBounds(ContextCompat.getDrawable(aContext, R.drawable.ic_search), null, null, null);
            }
            holder.searchKey.setText(suggestion);
            holder.searchKey.setOnClickListener(v -> {
                if (!suggestion.equals(GlobalVars.noVideoFound)) {
                    listener.onButtonClick(suggestion);
                }
            });
            if (suggestion.equals(GlobalVars.noVideoFound)) {
                holder.searchKey.setFocusable(false);
                holder.searchKey.setFocusableInTouchMode(false);
                holder.searchKey.setCompoundDrawables(null, null, null, null);
            }
            holder.searchKey.setOnKeyListener((v, keyCode, event) -> { // Set key listener
                if (event.getAction() == KeyEvent.ACTION_DOWN) { // Check for key down events
                    if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                        keyDownListener.onKeyDown(position == suggestions.size() -1);
                    }
                }
                return false; // Do not consume the event
            });
        } catch (Exception e){
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    @Override
    public int getItemCount()
    {
        return suggestions.size();
    }


    public static class MyView extends RecyclerView.ViewHolder {
        Button searchKey;
        public MyView(Context ctx, View view) {
            super(view);
            searchKey = view.findViewById(R.id.button);
            searchKey.setBackground(ContextCompat.getDrawable(ctx, R.drawable.menu_item_selector));
            searchKey.setPadding(16, 0,0,0);
            searchKey.setCompoundDrawablePadding(16);
            searchKey.setMaxLines(1);
            searchKey.setGravity(Gravity.CENTER_VERTICAL);
            searchKey.setEllipsize(TextUtils.TruncateAt.END);
            searchKey.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View view, boolean hasFocus) {
                    if (hasFocus) {
                        searchKey.setTextColor(Color.BLACK);
                    } else {
                        searchKey.setTextColor(Color.WHITE);
                    }
                }
            });



            //            innerView.setOnFocusChangeListener((view1, hasFocus) -> {
//                if (hasFocus) {
//                    innerView.setBackground(ContextCompat.getDrawable(aContext, R.drawable.store_border));
//                    return;
//                }
//                innerView.setBackgroundColor(Color.WHITE);
//
//            });
        }
    }

    public interface OnButtonClickListener {
        void onButtonClick(String suggestion);
    }

    public interface onKeyDownListener {
        void onKeyDown(boolean isLastSuggestion);
    }
}
