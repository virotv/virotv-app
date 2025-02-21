package com.pixentv.tv.adapters;


import android.content.Context;
import android.graphics.Color;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.Guideline;
import androidx.leanback.widget.HorizontalGridView;
import androidx.recyclerview.widget.RecyclerView;

import com.pixentv.R;
import com.pixentv.shared.models.PlayList;
import com.pixentv.shared.models.graphics.CategoryGraphics;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;
import com.pixentv.shared.utils.Graphics;
import com.pixentv.tv.activities.TVHome;
import com.pixentv.tv.utils.FontStyles;

import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;

public class CategoryAdapter extends HorizontalGridView.Adapter<CategoryAdapter.MyView>  {
    private final List<PlayList> categories;
    final Context aContext;
    String categoryType = "";
    final FrameLayout catVideos;
    int selected_category=0;
    final TVHome tvHome;
    final PlayList container;
    final boolean isAContainer;
    private final OnCatListener onCatListener;
    final ImageView catPageRootLayout;
    CategoryGraphics categoryGraphics;
    boolean categoryWasClicked;
    final Guideline categorySeparator;
    RecyclerView recyclerView;
    public CategoryAdapter(Context aContext, List<PlayList> categories, PlayList container, OnCatListener onCatListener, FrameLayout catVideos, TVHome TVHome, boolean isAContainer, ImageView catPageRootLayout, Guideline categorySeparator) {
        this.categories = categories;
        this.aContext = aContext;
        this.onCatListener =  onCatListener;
        this.catVideos = catVideos;
        this.tvHome = TVHome;
        this.container = container;
        this.isAContainer = isAContainer;
        this.catPageRootLayout =  catPageRootLayout;
        this.categorySeparator = categorySeparator;
        categoryGraphics = Graphics.getCategoryGraphics(container);
        if (categoryGraphics == null) {
            categoryGraphics = new CategoryGraphics();
            categoryGraphics.setSelected_color(container.getColor());
            categoryGraphics.setText_color(container.getText_color());
            categoryGraphics.setActive_color(container.getText_color());
        }
    }



    @NotNull
    @Override
    public MyView onCreateViewHolder(@NotNull ViewGroup parent, int viewType) {
        int catLayout = R.layout.shared_category_story;
        try {
            categoryType = container.getKeyword();
            if (isAContainer) {
                catLayout = R.layout.shared_category_multi;

            } else {
                if (container.getKeyword().equals(GlobalVars.categoryTypeParalaxBox)) {
                    catLayout = R.layout.shared_category_basic;
                }

            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );

        }
        View itemView = LayoutInflater
                .from(parent.getContext())
                .inflate(catLayout,
                        parent,
                        false);
        // return itemView
        return new MyView(itemView, onCatListener);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyView holder, final int position) {
        try {
            PlayList category = categories.get(position);
            holder.categoryTitle.setText(category.getName());
            GlobalFuncs.loadImage(category.getImage(), aContext, holder.categoryThumbnail);
            if (categoryType.equals(GlobalVars.categoryTypeStory)) {
                try {
                    if(selected_category == position) {
                        if (categoryWasClicked) {
                            categoryWasClicked = false;
                            catVideos.requestFocus();
                        }
                        if (categoryGraphics != null) {
                            holder.categoryTitle.setTextColor(Color.parseColor(categoryGraphics.getSelected_color()));
                            GlobalFuncs.loadImage(categoryGraphics.getBackground_image(), aContext, catPageRootLayout);
                        }
                    } else {
                        holder.categoryTitle.setTextColor(Color.parseColor(categoryGraphics.getText_color()));
                    }


                } catch (Exception e) {
                    GlobalFuncs.logError(false,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
                }
                holder.categoryTitle.setText(category.getName());
            }else if (categoryType.equals(GlobalVars.categoryTypeParalaxBox)) {
                try {
                    if (selected_category == position) {
                        holder.categoryTitle.setBackgroundColor(Color.parseColor(categoryGraphics.getBackground_color()));
                        holder.categoryTitle.setTextColor(Color.parseColor(categoryGraphics.getSelected_color()));
                    } else {
                        holder.categoryTitle.setBackgroundColor(Color.parseColor(categoryGraphics.getBackground_color()));
                        holder.categoryTitle.setTextColor(Color.parseColor(categoryGraphics.getText_color()));
                    }
                }catch (Exception e) {
                    GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {
            }.getClass().getEnclosingMethod()), e);
        }
    }



    @Override
    public int getItemCount()
    {
        return categories.size();
    }


    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        this.recyclerView  = recyclerView;
    }

    public class MyView extends RecyclerView.ViewHolder implements  View.OnClickListener , View.OnFocusChangeListener{

        // Text View
        final TextView categoryTitle;
        final ImageView categoryThumbnail;
        final OnCatListener onCatListener;
        final CardView containerHolder;
        boolean focusOnMenu;

        public MyView(View view, OnCatListener onCatListener) {
            super(view);
            categoryTitle = view.findViewById(R.id.categoryTitle);
            categoryThumbnail = view.findViewById(R.id.categoryThumbnail);
            containerHolder = view.findViewById(R.id.containerHolder);

            FontStyles.setFontArimoBold(18, aContext, categoryTitle, false);
            view.setOnClickListener(this);
            this.onCatListener = onCatListener;
            categoryTitle.setTextColor(Color.parseColor(GlobalVars.graphics.getTextColor()));
            view.setOnFocusChangeListener((view1, hasFocus) -> {
                if (isAContainer) {// disable the zooming effects on the container
                    if (hasFocus) {
                        containerHolder.setCardBackgroundColor(Color.WHITE);
                    } else {
                        containerHolder.setCardBackgroundColor(Color.BLACK);
                    }
                } else {
                    if (categoryType.equals(GlobalVars.categoryTypeStory)) {
                        int[] dimen = getCatFocusedItemDimension(hasFocus);
                        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dimen[0], dimen[1]);
                        categoryThumbnail.setLayoutParams(layoutParams);
                        View selectedView = recyclerView.getChildAt(selected_category);
                        if (hasFocus ) {
                            FontStyles.setFontArimoBold(19, aContext, categoryTitle, true);
                            if (selectedView == view) {
                                // set the selected category to selected color
                                categoryTitle.setTextColor(Color.parseColor(categoryGraphics.getSelected_color()));
                            } else {
                                categoryTitle.setTextColor(Color.parseColor(categoryGraphics.getActive_color()));
                            }
                        } else {
                            FontStyles.setFontArimoBold(18, aContext, categoryTitle, false);
                            if (selectedView != view) {
                                // set the selected category to hover color except for the selected category
                                categoryTitle.setTextColor(Color.parseColor(categoryGraphics.getText_color()));
                            }
                        }
                    }
                }
            });

            view.setOnKeyListener((view1, i, keyEvent) -> {
                if (i == KeyEvent.KEYCODE_DPAD_LEFT && getAbsoluteAdapterPosition() == 0) {
                    if (focusOnMenu) {
                        focusOnMenu = false;
//                        focusOnMenu = true;
                    }
                } else
                    if (i == KeyEvent.KEYCODE_DPAD_DOWN ) {
                        catVideos.requestFocus();
                     return true;
                }
                return false;
            });
        }


        @Override
        public void onClick(View view) {
            onCatListener.OnCatClickListener(getAdapterPosition(), view, view.isFocused());
            selected_category=getAdapterPosition();
            categoryWasClicked = true;
            notifyDataSetChanged();
        }

        @Override
        public void onFocusChange(View view, boolean b) {
        }


    }

    public interface OnCatListener {
        void OnCatClickListener(int pos, View view, boolean isSelected);
    }

    protected int[] getCatFocusedItemDimension(boolean hasFocus) {
        switch (categoryType) {
            case "story":
                return  hasFocus ?
                        new int[]{aContext.getResources().getDimensionPixelOffset(R.dimen.cat_story_selected_width),
                        aContext.getResources().getDimensionPixelOffset(R.dimen.cat_story_selected_height)} :
                        new int[]{aContext.getResources().getDimensionPixelOffset(R.dimen.cat_story_unselected_width),
                                aContext.getResources().getDimensionPixelOffset(R.dimen.cat_story_unselected_height)};
            case "paralaxBox":
                return  hasFocus ?
                        new int[]{aContext.getResources().getDimensionPixelOffset(R.dimen.cat_paralaxbox_selected_width),
                                aContext.getResources().getDimensionPixelOffset(R.dimen.cat_paralaxbox_selected_height)} :
                        new int[]{aContext.getResources().getDimensionPixelOffset(R.dimen.cat_paralaxbox_unselected_width),
                                aContext.getResources().getDimensionPixelOffset(R.dimen.cat_paralaxbox_unselected_height)};

        }
        return new int[]{0,0};
    }
}
