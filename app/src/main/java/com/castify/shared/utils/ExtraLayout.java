package com.castify.shared.utils;

import android.content.Context;
import android.graphics.PointF;
import android.util.DisplayMetrics;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.RecyclerView;

public class ExtraLayout extends LinearLayoutManager {
    // Constant representing the interval in milliseconds for scrolling per pixel
    private static final float MILLISECONDS_SCROLL_INTERVAL = 50f;

    // Default extra layout space for offscreen items
    private static final int EXTRA_SPACE_INIT = 10000;

    // Variable to hold custom extra layout space value
    private int extraLayoutSpace = -1;

    /**
     * Constructor for ExtraLayout
     *
     * @param context the context used to obtain system services
     */
    public ExtraLayout(Context context) {
        super(context);
    }

    /**
     * Sets a custom extra layout space.
     *
     * @param extraLayoutSpace the extra layout space in pixels
     */
    public void setExtraLayoutSpace(int extraLayoutSpace) {
        this.extraLayoutSpace = extraLayoutSpace;
    }

    /**
     * Disables predictive item animations for this layout manager.
     *
     * @return false, as predictive animations are not supported
     */
    @Override
    public boolean supportsPredictiveItemAnimations() {
        return false;
    }

    /**
     * Determines the extra layout space for offscreen items.
     *
     * @param state the current RecyclerView.State
     * @return the extra layout space in pixels
     */
    @Override
    protected int getExtraLayoutSpace(RecyclerView.State state) {
        // Return the custom extra layout space if set, otherwise return the default value
        if (extraLayoutSpace > 0) {
            return extraLayoutSpace;
        }
        return EXTRA_SPACE_INIT;
    }

    /**
     * Smoothly scrolls the RecyclerView to a specified position.
     *
     * @param recyclerView the RecyclerView instance
     * @param state the current RecyclerView.State
     * @param position the target position to scroll to
     */
    @Override
    public void smoothScrollToPosition(RecyclerView recyclerView, RecyclerView.State state, int position) {

        // Create a LinearSmoothScroller with custom speed per pixel
        final LinearSmoothScroller lsm = new LinearSmoothScroller(recyclerView.getContext()) {

            /**
             * Computes the scroll vector for the target position.
             *
             * @param targetPosition the target position to scroll to
             * @return the scroll vector as a PointF
             */
            @Override
            public PointF computeScrollVectorForPosition(int targetPosition) {
                return ExtraLayout.this.computeScrollVectorForPosition(targetPosition);
            }

            /**
             * Calculates the scrolling speed per pixel based on the display metrics.
             *
             * @param displayMetrics the display metrics of the device
             * @return the speed per pixel in milliseconds
             */
            @Override
            protected float calculateSpeedPerPixel(DisplayMetrics displayMetrics) {
                return MILLISECONDS_SCROLL_INTERVAL / displayMetrics.densityDpi;
            }
        };

        // Set the target position for the smooth scroller
        lsm.setTargetPosition(position);

        // Start the smooth scroll to the target position
        startSmoothScroll(lsm);
    }
}





















//import android.content.Context;
//import android.util.Log;
//import android.view.View;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//public class ExtraLayout extends LinearLayoutManager {
//
//    private static final int DEFAULT_EXTRA_LAYOUT_SPACE = 600;
//    private int extraLayoutSpace = -1;
//    private Context context;
//
//    public ExtraLayout(Context context) {
//        super(context);
//        this.context = context;
//    }
//
//    public ExtraLayout(Context context, int extraLayoutSpace) {
//        super(context);
//        this.context = context;
//        this.extraLayoutSpace = extraLayoutSpace;
//    }
//
//    public ExtraLayout(Context context, int orientation, boolean reverseLayout) {
//        super(context, orientation, reverseLayout);
//        this.context = context;
//    }
//
//    public void setExtraLayoutSpace(int extraLayoutSpace) {
//        this.extraLayoutSpace = extraLayoutSpace;
//    }
//
//    @Override
//    protected int getExtraLayoutSpace(RecyclerView.State state) {
//        if (extraLayoutSpace > 0) {
//            return extraLayoutSpace;
//        }
//        return DEFAULT_EXTRA_LAYOUT_SPACE;
//    }
//
////
////    @Override
////    public View onFocusSearchFailed(View focused, int direction, RecyclerView.Recycler recycler, RecyclerView.State state) {
////
////        try {
////
////            if (this.getOrientation() == HORIZONTAL) {
////                if (direction == View.FOCUS_RIGHT) {
////                    View view = getChildAt(getChildCount() - 1);
////                    if (view == focused)
////                        return focused;
////                }
////
////                if (direction == View.FOCUS_UP) {
////                    View view = getChildAt(0);
////                    if (view == focused)
////                        return focused;
////                }
////            }
////            else if(getOrientation() == VERTICAL){
////                if (direction == View.FOCUS_DOWN) {
////                    View view = getChildAt(getChildCount() - 1);
////                    if (view == focused)
////                        return focused;
////                }
////
////                if (direction == View.FOCUS_UP) {
////                    View view = getChildAt(0);
////                    if (view == focused)
////                        return focused;
////                }
////            }
////
////
////        }catch (Exception e) {

//                            GlobalFuncs.logError(false,  Objects.requireNonNull(new Object() {
//                                    }.getClass().getEnclosingMethod()).getName(), e); ////        }
////
////        return super.onFocusSearchFailed(focused, direction, recycler, state);
////    }
////
////
////    @Nullable
////    @Override
////    public View onInterceptFocusSearch(@NonNull View focused, int direction) {
//////        try {
//////
//////            if (this.getOrientation() == HORIZONTAL) {
//////                if (direction == View.FOCUS_RIGHT) {
//////                    View view = getChildAt(getChildCount() - 1);
//////                    if (view == focused)
//////                        return focused;
//////                }
//////
//////                if (direction == View.FOCUS_UP) {
//////                    View view = getChildAt(0);
//////                    if (view == focused)
//////                        return focused;
//////                }
//////            }
//////            else if(getOrientation() == VERTICAL){
//////                if (direction == View.FOCUS_DOWN) {
//////                    View view = getChildAt(getChildCount() - 1);
//////                    if (view == focused)
//////                        return focused;
//////                }
//////
//////                if (direction == View.FOCUS_UP) {
//////                    View view = getChildAt(0);
//////                    if (view == focused)
//////                        return focused;
//////                }
//////            }
//////
//////
//////        }catch (Exception e) {

//                            GlobalFuncs.logError(false,  Objects.requireNonNull(new Object() {
//                                    }.getClass().getEnclosingMethod()).getName(), e); //////        }
////        return super.onInterceptFocusSearch(focused, direction);
////    }
//
//    /**
//     * @Rigan
//     * Gets next Video Position
//     * @param fromPos
//     * @param direction
//     * @return
//     */
//    private int getNextViewPos(int fromPos, int direction) {
//        int offset = calcOffsetToNextView(direction);
//
//        if (hitBorder(fromPos, offset)) {
//            return fromPos;
//        }
//
//        return fromPos + offset;
//    }
//
//    /**
//     * @Rigan
//     * Calculates position offset
//     */
//    protected int calcOffsetToNextView(int direction) {
//        int spanCount = getChildCount();
//        int orientation = getOrientation();
//
//        if (orientation == VERTICAL) {
//            switch (direction) {
//                case View.FOCUS_DOWN:
//                    return spanCount;
//                case View.FOCUS_UP:
//                    return -spanCount;
//                case View.FOCUS_RIGHT:
//                    return 1;
//                case View.FOCUS_LEFT:
//                    return -1;
//            }
//        } else if (orientation == HORIZONTAL) {
//            switch (direction) {
//                case View.FOCUS_DOWN:
//                    return 1;
//                case View.FOCUS_UP:
//                    return -1;
//                case View.FOCUS_RIGHT:
//                    return spanCount;
//                case View.FOCUS_LEFT:
//                    return -spanCount;
//            }
//        }
//
//        return 0;
//    }
//
//
//    /**
//     * Checks if we hit borders.
//     *
//     * @param from from what position.
//     * @param offset offset to new position.
//     * @return {@code true} if we hit border.
//     */
//    private boolean hitBorder(int from, int offset) {
//        int spanCount = getChildCount();
//
//        if (Math.abs(offset) == 1) {
//            int spanIndex = from % spanCount;
//            int newSpanIndex = spanIndex + offset;
//            return newSpanIndex < 0 || newSpanIndex >= spanCount;
//        } else {
//            int newPos = from + offset;
//            return newPos < 0 && newPos >= spanCount;
//        }
//    }
//
//}