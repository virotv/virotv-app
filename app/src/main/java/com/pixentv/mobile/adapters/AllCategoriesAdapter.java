package com.pixentv.mobile.adapters;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pixentv.R;
import com.pixentv.shared.models.PlayList;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.tv.utils.FontStyles;

import org.jetbrains.annotations.NotNull;

import java.util.List;

// This adapter is responsible for displaying a list of categories in a RecyclerView.
public class AllCategoriesAdapter extends RecyclerView.Adapter<AllCategoriesAdapter.MyView> {
    // List of categories to be displayed.
    private final List<PlayList> categories;
    // Context of the application.
    private final Context aContext;
    // Index of the currently selected category.
    int selected_category = 0;// Listener for category click events.
    private final OnCatListener onCatListener;

    // Constructor for the adapter.
    public AllCategoriesAdapter(Context aContext, List<PlayList> categories, OnCatListener onCatListener) {
        this.categories = categories;
        this.aContext = aContext;
        this.onCatListener = onCatListener;
    }


    // Creates a new ViewHolder for a category item.
    @NotNull
    @Override
    public MyView onCreateViewHolder(@NotNull ViewGroup parent, int viewType) {
        // Inflate the layout fora category item.
        int catLayout = R.layout.mobi_all_category_item;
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
        // Get the category for the current position.
        PlayList category = categories.get(position);
        // Load the category image into the thumbnail.
        GlobalFuncs.loadImage(category.getImage(), aContext, holder.categoryThumbnail);
        // Set the category title and apply bold styling if it's the selected category.
        FontStyles.setFontArimoBold(-1, aContext, holder.categoryTitle, selected_category == position);
        // Set the category title text.
        holder.categoryTitle.setText(category.getName());
    }

    // Returns the total number of categories.
    @Override
    public int getItemCount(){
        return categories.size();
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
        ImageButton arrow;

        // Constructor for the ViewHolder.
        public MyView(View view) {
            super(view);
            // Get references to UI elements.
            moreCategories = view.findViewById(R.id.moreCategories);
            arrow = view.findViewById(R.id.arrow);
            categoryTitle = view.findViewById(R.id.categoryTitle);
            categoryThumbnail = view.findViewById(R.id.categoryThumbnail);
            // Set the font style for the category title.
            FontStyles.setFontArimoBold(-1, aContext, categoryTitle, false);
            // Disable focusability for the view.
            view.setFocusable(false);
            // Set click listeners for the view, arrow, and thumbnail.
            view.setOnClickListener(this);
            arrow.setOnClickListener(this);
            categoryThumbnail.setOnClickListener(this);
        }


        // Handles click events on the category item.
        @Override
        public void onClick(View view) {
            // Notify the listener about the category click.
            onCatListener.OnCatClickListener(getAdapterPosition(), view, categories.get(getAdapterPosition()));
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
        void OnCatClickListener(int pos, View view, PlayList category);
    }}