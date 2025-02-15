package com.castify.tv.adapters;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.castify.R;
import com.castify.shared.models.VideoCaption;

import java.util.List;

public class PlayerDialogContentAdapter extends RecyclerView.Adapter<PlayerDialogContentAdapter.ViewHolder> {

    private List<String> items;
    private Context context;
    private OnButtonClickListener listener;
    public int selectedPos = 0;
    public PlayerDialogContentAdapter(Context context, OnButtonClickListener listener, List<String> items) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    // ViewHolder class to hold item views
    public static class ViewHolder extends RecyclerView.ViewHolder {
        Button button;

        public ViewHolder(View itemView, Context context) {
            super(itemView);
            button = itemView.findViewById(R.id.button);
            button.setFocusable(true);
            button.setFocusableInTouchMode(true);
            // Set focus change listener
            button.setBackground(ContextCompat.getDrawable(context, R.drawable.search_button_focus));
            button.setGravity(Gravity.START | Gravity.CENTER);

            // Set margins and padding in pixels, if needed
            int marginInDp = 12;
            int paddingInDp = 12;
            int marginInPixels = (int) (marginInDp * context.getResources().getDisplayMetrics().density);
            int paddingInPixels = (int) (paddingInDp * context.getResources().getDisplayMetrics().density);

            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) button.getLayoutParams();
            lp.setMargins(marginInPixels, 0, marginInPixels, 0);
//            button.setLayoutParams(lp);
            button.setPadding(paddingInPixels, 0, paddingInPixels, 0);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item layout
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.tv_searchkey, parent, false);
        return new ViewHolder(view, context);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String item = items.get(position);
        holder.button.setText(item);
        boolean isSelected = position == selectedPos;// || (activeCaption != null && activeCaption.equalsIgnoreCase(item));

        if (isSelected) {
            holder.button.setCompoundDrawablesWithIntrinsicBounds(null, null, ContextCompat.getDrawable(context, R.drawable.icon_check), null);
            Drawable d = holder.button.getCompoundDrawables()[2];
            if (d != null) {
                d.setTint( Color.WHITE);
            }
        } else {
            holder.button.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null);
        }
        holder.button.setOnFocusChangeListener((view, hasFocus) -> {
            int color = Color.BLACK;
            if (hasFocus) {
                holder.button.setTextColor(Color.BLACK);
            } else {
                color = Color.WHITE;
                holder.button.setTextColor(Color.WHITE);
            }
                Drawable d = holder.button.getCompoundDrawables()[2];
                if (d != null) {
                    d.setTint(color);
                }
        });

        holder.button.setOnClickListener(view -> {
            listener.onPlayerDialogOptionClicked(holder.button.getText().toString(), position);
            selectedPos = holder.getAdapterPosition();
            notifyItemRangeChanged(0, getItemCount(), null);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public interface OnButtonClickListener {
        void onPlayerDialogOptionClicked(String option, int position);
    }
}
