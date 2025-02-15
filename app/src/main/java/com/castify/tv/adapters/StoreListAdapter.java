package com.castify.tv.adapters;


import android.content.Context;
import android.graphics.Color;
import android.text.Spannable;
import android.text.Spanned;
import android.text.style.StrikethroughSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.castify.R;
import com.castify.shared.models.PageItem;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.tv.utils.FontStyles;

import java.util.List;
import java.util.Objects;

public class StoreListAdapter extends RecyclerView.Adapter<StoreListAdapter.MyView> {
    private final List<PageItem> pageItems;
    final Context aContext;

    private static final StrikethroughSpan STRIKE_THROUGH_SPAN = new StrikethroughSpan();

    public StoreListAdapter(List<PageItem> pageItems, Context aContext) {
        this.pageItems = pageItems;
        this.aContext = aContext;
    }

    @NonNull
    @Override
    public MyView onCreateViewHolder(ViewGroup parent, int viewType) {

        View itemView
                = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.tv_store_item,
                        parent,
                        false);

        return new MyView(itemView);
    }


    @Override
    public void onBindViewHolder(@NonNull final MyView holder, final int position) {

        try {
            PageItem pageItem = pageItems.get(position);
            GlobalFuncs.loadImage(pageItem.getItem_image(), aContext, holder.itemImage);
            Glide.with(aContext).asBitmap().load(pageItem.getQr_img()).into(holder.qrImage);

            holder.itemDescription.setText(pageItem.getItem_title());
            holder.itemLink.setText(pageItem.getShort_link_url().replace("https://", ""));


            String salePrice = GlobalFuncs.checkString(pageItem.getItem_sale_price() );
            String retailPrice = GlobalFuncs.checkString(pageItem.getItem_retail_price() );
            if (salePrice != null) {
                holder.itemSalePrice.setVisibility(View.VISIBLE);
                holder.itemRetailPrice.setText(salePrice, TextView.BufferType.SPANNABLE);
                Spannable spannable = (Spannable) holder.itemRetailPrice.getText();
                spannable.setSpan(STRIKE_THROUGH_SPAN, 0, pageItem.getItem_retail_price().length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            
            if (retailPrice != null) {
                holder.itemRetailPrice.setVisibility(View.VISIBLE);
                holder.itemRetailPrice.setText(retailPrice);
            }

        } catch (Exception e){
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    @Override
    public int getItemCount()
    {
        return pageItems.size();
    }


    public class MyView extends RecyclerView.ViewHolder {

        final TextView itemDescription;
        final TextView itemSalePrice;
        final TextView itemRetailPrice;
        final TextView quickBuy;
        final TextView itemCurrency;
        final TextView itemLink;

        final ImageView itemImage;
        final ImageView qrImage;

        final LinearLayout innerView;

        public MyView(View view) {
            super(view);
            itemDescription = view.findViewById(R.id.itemDescription);
            itemSalePrice = view.findViewById(R.id.itemSalePrice);
            itemRetailPrice = view.findViewById(R.id.itemRetailPrice);
            quickBuy = view.findViewById(R.id.quickBuy);
            itemLink = view.findViewById(R.id.itemLink);
            itemCurrency = view.findViewById(R.id.itemCurrency);
            innerView = view.findViewById(R.id.innerView);

            itemImage = view.findViewById(R.id.itemImage);
            qrImage = view.findViewById(R.id.qrImage);

            itemImage.setClipToOutline(true);


            FontStyles.setFontArimoBold(-1, aContext, itemDescription, false);
            FontStyles.setFontArimoBold(-1, aContext, itemSalePrice, false);
            FontStyles.setFontArimoBold(-1, aContext, itemRetailPrice, false);
            FontStyles.setFontArimoBold(-1, aContext, quickBuy, false);
            FontStyles.setFontArimoBold(-1, aContext, itemCurrency, false);
            FontStyles.setFontArimoBold(-1, aContext, itemLink, false);

            String currency = "$";
            if (GlobalVars.isLTR) {
                currency = "₪";
            }
            itemCurrency.setText(currency);

            innerView.setOnFocusChangeListener((view1, hasFocus) -> {
                if (hasFocus) {
                    innerView.setBackground(ContextCompat.getDrawable(aContext, R.drawable.store_border));
                    return;
                }
                innerView.setBackgroundColor(Color.WHITE);

            });
        }
    }
}
