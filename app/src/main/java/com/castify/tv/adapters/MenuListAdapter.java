package com.castify.tv.adapters;


import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.castify.R;

import java.util.List;

public class MenuListAdapter extends RecyclerView.Adapter<MenuListAdapter.MenuViewHolder> {
    private final List<String> buttonTexts;
    private int selectedPosition = 1; // Tracks the currently selected position
    OnButtonClickListener listener;
    OnFocusListener onFocusListener;
    Context ctx;
    public MenuListAdapter(Context ctx, List<String> buttonTexts, OnButtonClickListener listener, OnFocusListener onFocusListener) {
        this.buttonTexts = buttonTexts;
        this.onFocusListener = onFocusListener;
        this.listener = listener;
        this.ctx = ctx;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.menu_item, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        // Get the title for the current position
        String title = buttonTexts.get(position);

        // Update visibility for search-specific UI
        if (title.equalsIgnoreCase("search")) {
            holder.imageBtn.setVisibility(View.VISIBLE);
            holder.button.setVisibility(View.GONE);

            // Update the selected state
            holder.imageBtn.setSelected(position == selectedPosition);
            holder.imageBtn.setOnFocusChangeListener((view, b) -> onFocusListener.onMenuFocused(b));

            // Handle image button click
            holder.imageBtn.setOnClickListener(v -> {
                int previousSelectedPosition = selectedPosition;
                selectedPosition = position;

                // Notify listener
                listener.menuSelected( holder.imageBtn, title);

                // Update states of previously selected and current items
                notifyItemChanged(previousSelectedPosition);
                notifyItemChanged(selectedPosition);
            });
        } else {
            holder.imageBtn.setVisibility(View.GONE);
            holder.button.setVisibility(View.VISIBLE);

            // Set the button text and selected state
            holder.button.setText(title);
            holder.button.setSelected(position == selectedPosition);

            holder.button.setOnFocusChangeListener((view, b) -> onFocusListener.onMenuFocused(b));
            // Handle button click
            holder.button.setOnClickListener(v -> {
                int previousSelectedPosition = selectedPosition;
                selectedPosition = position;

                // Notify listener
                listener.menuSelected(holder.button, title);

                // Update states of previously selected and current items
                notifyItemChanged(previousSelectedPosition);
                notifyItemChanged(selectedPosition);
            });
        }
    }    @Override
    public int getItemCount() {
        return buttonTexts.size();
    }

    private void updateButtonState(Button button, boolean isSelected) {
        // Programmatically track the colors instead of casting the drawable
        int startBgColor = isSelected ? Color.BLUE : Color.GRAY;
        int endBgColor = isSelected ? Color.GRAY : Color.BLUE;

        ValueAnimator bgAnimator = ValueAnimator.ofObject(new ArgbEvaluator(), startBgColor, endBgColor);
        bgAnimator.setDuration(300); // Duration in milliseconds
        bgAnimator.addUpdateListener(animation -> button.setBackgroundColor((int) animation.getAnimatedValue()));
        bgAnimator.start();

        // Animate text color
        int startTextColor = isSelected ? Color.BLACK : Color.WHITE;
        int endTextColor = isSelected ? Color.WHITE : Color.BLACK;

        ValueAnimator textAnimator = ValueAnimator.ofObject(new ArgbEvaluator(), startTextColor, endTextColor);
        textAnimator.setDuration(300);
        textAnimator.addUpdateListener(animation -> button.setTextColor((int) animation.getAnimatedValue()));
        textAnimator.start();
    }
    public static class MenuViewHolder extends RecyclerView.ViewHolder {
        Button button;
        ImageButton imageBtn;
        public MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            button = itemView.findViewById(R.id.menuButton);
            imageBtn = itemView.findViewById(R.id.imageBtn);

        }
    }

    // Method to set the selected position
    public void setSelectedPosition(int position) {
        int previousPosition = selectedPosition;
        selectedPosition = position;

        // Notify changes for both old and new selected positions
        notifyItemChanged(previousPosition);
        notifyItemChanged(selectedPosition);
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    public interface OnButtonClickListener {
        void menuSelected(View button, String title);
    }

    public interface OnFocusListener {
        void onMenuFocused(boolean focused);
    }
}
