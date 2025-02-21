package com.pixentv.mobile.utils;

import android.annotation.SuppressLint;
import android.view.GestureDetector;
import android.view.GestureDetector.SimpleOnGestureListener;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;

import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;

import com.pixentv.mobile.activities.MobiPlayVideo;
@OptIn(markerClass = UnstableApi.class)
public class OnSwipeTouchListener implements OnTouchListener {

    private final GestureDetector gestureDetector;

    final MobiPlayVideo mobiPlayVideo;
    final boolean isFastForward;
    public OnSwipeTouchListener (MobiPlayVideo ctx, boolean isFastForward){
        gestureDetector = new GestureDetector(ctx, new GestureListener());
        mobiPlayVideo = ctx;
        this.isFastForward = isFastForward;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        return gestureDetector.onTouchEvent(event);
    }

    /**
     * Gesture Listener
     */
    private final class GestureListener extends SimpleOnGestureListener {

        private static final int SWIPE_THRESHOLD = 100;
        private static final int SWIPE_VELOCITY_THRESHOLD = 100;

        @Override
        public boolean onDoubleTap(MotionEvent e) {
//            mobiPlayVideo.fastForwardRewind(isFastForward);
            return super.onDoubleTap(e);
        }


        /**
         * On Single Tap Confirmed
         * @param e - MotionEvent
         * @return boolean
         */
        @Override
        public boolean onSingleTapConfirmed(MotionEvent e) {
//            mobiPlayVideo.toggleControllerVisibility();
            return super.onSingleTapConfirmed(e);
        }

        /**
         * On Down
         * @param e - MotionEvent
         * @return boolean
         */
        @Override
        public boolean onDown(MotionEvent e) {
            return true;
        }


        /**
         * On Fling
         * @param e1 - MotionEvent
         * @param e2 - MotionEvent
         * @param velocityX - float
         */
        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            boolean result = false;
            try {
                float diffY = e2.getY() - e1.getY();
                float diffX = e2.getX() - e1.getX();
                if (Math.abs(diffX) > Math.abs(diffY)) {
                    if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                        if (diffX > 0) {
                            onSwipeRight();
                        } else {
                            onSwipeLeft();
                        }
                        result = true;
                    }
                }
                else if (Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffY > 0) {
                        onSwipeBottom();
                    } else {
                        onSwipeTop();
                    }
                    result = true;
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            return result;
        }
    }

    /**
     * On Swipe Right
     */
    public void onSwipeRight() {
    }

    /**
     * On Swipe Left
     */
    public void onSwipeLeft() {
    }

    /**
     * On Swipe Top
     */
    public void onSwipeTop() {
    }

    /**
     * On Swipe Bottom
     */
    public void onSwipeBottom() {
    }
}