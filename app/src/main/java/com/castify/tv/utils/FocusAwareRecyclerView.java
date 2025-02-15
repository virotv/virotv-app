package com.castify.tv.utils;

import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

public class FocusAwareRecyclerView extends RecyclerView {
    private View targetFocusView;
    public FocusAwareRecyclerView(Context context) {
        super(context);
    }

    public FocusAwareRecyclerView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public FocusAwareRecyclerView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    // Setter method to define the target view for focus
    public void setTargetFocusView(View view) {
        this.targetFocusView = view;
    }

//    @Override
//    public boolean dispatchKeyEvent(KeyEvent event) {
//        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getKeyCode() == KeyEvent.KEYCODE_DPAD_RIGHT) {
//            // Check if a target focus view is set and request focus on it
//            if (targetFocusView != null) {
//                Log.e("ghjkml,", "ytghujik");
//                targetFocusView.requestFocus();
//                return true;
//            }
//        }
//        return super.dispatchKeyEvent(event);
//    }
}