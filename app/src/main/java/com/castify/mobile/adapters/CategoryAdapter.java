package com.castify.mobile.adapters;


import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.castify.R;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.graphics.CategoryGraphics;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.Graphics;
import com.castify.tv.utils.FontStyles;

import org.jetbrains.annotations.NotNull;

import java.util.List;

// Adapter for displaying categories in a RecyclerView.
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.MyView> {
    //List of categories to be displayed.
    private final List<PlayList> categories;
    // Context of the application.
    private final Context aContext;
    // Type of category display (e.g., story, parallax box).
    final String categoryType;
    // Index of thecurrently selected category.
    int selected_category = 0;
    // Listener for category click events.
    private final OnCatListener onCatListener;

    // Constructor for the adapter.
    public CategoryAdapter(Context aContext, List<PlayList> categories, String categoryType, OnCatListener onCatListener) {
        this.categories = categories;
        this.aContext = aContext;
        this.categoryType = categoryType;
        this.onCatListener = onCatListener;
    }

    // Creates a new ViewHolder for a category item.@NotNull
    @Override
    public MyView onCreateViewHolder(@NotNull ViewGroup parent, int viewType) {
        // Determine the layout based on the category type.
        int catLayout = R.layout.mobi_category_story;
        if (categoryType.equals(GlobalVars.categoryTypeParalaxBox)) {
            catLayout = R.layout.tv_mobi_category_palax;
        }
        // Inflate the layout for a category item.
        View itemView = LayoutInflater
                .from(parent.getContext())
                .inflate(catLayout,
                        parent,
                        false);
        // Return a new ViewHolder for the category item.
        return new MyView(itemView);
    }

    // Binds data to a ViewHolder for a category item.
    @Override
    public void onBindViewHolder(@NonNull final MyView holder, final int position) {
        // Check if it's the "more categories" item.
        if (position == 5) {
            // Show the "more categories" indicator and hide other elements.
            holder.moreCategories.setVisibility(View.VISIBLE);
            holder.categoryThumbnail.setVisibility(View.GONE);
            holder.categoryTitle.setVisibility(View.GONE);
        } else {
            // Hide the "more categories" indicator and show other elements.
            holder.moreCategories.setVisibility(View.GONE);
            holder.categoryThumbnail.setVisibility(View.VISIBLE);
            holder.categoryTitle.setVisibility(View.VISIBLE);

            // Get the category for the current position.
            PlayList category = categories.get(position);
            // Load the category image into the thumbnail.
            GlobalFuncs.loadImage(category.getImage(), aContext, holder.categoryThumbnail);

            // Apply styling based on category type.
            if (categoryType.equals(GlobalVars.categoryTypeStory)) {
                // Set font style and text for story type.
                FontStyles.setFontArimoBold(-1, aContext, holder.categoryTitle, selected_category == position);
                holder.categoryTitle.setText(category.getName());

                try {
                    // Get category graphics and apply colors.
                    CategoryGraphics categoryGraphics = Graphics.getCategoryGraphics(category);
                    if (categoryGraphics != null) {
                        if (selected_category == position) {
                            // Set active color if available, otherwise use white.
                            if (GlobalFuncs.hasValue(categoryGraphics.getActive_color())) {
                                holder.categoryTitle.setTextColor(Color.parseColor(categoryGraphics.getActive_color()));
                            } else {
                                holder.categoryTitle.setTextColor(Color.WHITE);
                            }
                        } else {
                            // Set text color if available, otherwise use white.
                            if (GlobalFuncs.hasValue(categoryGraphics.getText_color())) {
                                holder.categoryTitle.setTextColor(Color.parseColor(categoryGraphics.getText_color()));
                            } else {
                                holder.categoryTitle.setTextColor(Color.WHITE);
                            }
                        }
                    } else {
                        // Use white color if no graphics are available.
                        holder.categoryTitle.setTextColor(Color.WHITE);
                    }
                } catch (Exception e) {
                    // Handle exceptions (commented out).
                }
            }
            // Apply styling for parallax box type.
            if (categoryType.equals(GlobalVars.categoryTypeParalaxBox)) {
                if (selected_category == position) {
                    // Set background and textcolor for selected category.
                    holder.categoryTitle.setBackgroundColor(Color.WHITE);
                    holder.categoryTitle.setTextColor(Color.BLACK);
                } else {
                    // Set background and text color for unselected category.
                    holder.categoryTitle.setBackgroundColor(aContext.getResources().getColor(android.R.color.holo_red_dark));
                    holder.categoryTitle.setTextColor(Color.WHITE);
                }
            }
        }
    }

    // Returns the number of categories to be displayed (maximum 6).
    @Override
    public int getItemCount() {
        return categories.size() <= 5 ? categories.size() : 6;
    }

    // Called when the adapter is attached to a RecyclerView.
    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        // Disable key events for the RecyclerView.
        recyclerView.setOnKeyListener((v, keyCode, event) -> false);
    }

    // ViewHolder for a category item.
    public class MyView extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnFocusChangeListener {
        // UI elements for a category item.
        final TextView categoryTitle;
        final ImageView categoryThumbnail, moreCategories;

        // Constructor for the ViewHolder.
        public MyView(View view) {
            super(view);
            // Get references to UI elements.
            moreCategories = view.findViewById(R.id.moreCategories);
            categoryTitle = view.findViewById(R.id.categoryTitle);
            categoryThumbnail = view.findViewById(R.id.categoryThumbnail);
            // Set font style for the category title.
            FontStyles.setFontArimoBold(-1, aContext, categoryTitle, false);
            // Disable focusability for the view.
            view.setFocusable(false);
            // Set click listener for the view.
            view.setOnClickListener(this);
        }

        // Handles click events on the category item.
        @Override
        public void onClick(View view) {
            // Notify the listener about the category click.
            onCatListener.OnCatClickListener(getAdapterPosition(), view, view.isFocused());
            // Update the selected category and refresh the adapter.
            selected_category = getAdapterPosition();
            notifyDataSetChanged();
        }

        // Handles focus change events (not used in this case).
        @Override
        public void onFocusChange(View view, boolean b) {
        }
    }

    // Interface for category click listener.
    public interface OnCatListener {
        // Method to be called when a category is clicked.
        void OnCatClickListener(int pos, View view, boolean isSelected);
    }
}