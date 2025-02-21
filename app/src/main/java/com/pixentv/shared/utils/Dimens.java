package com.pixentv.shared.utils;

import android.content.res.Resources;

public class Dimens {
    static final int screenHeight = Resources.getSystem().getDisplayMetrics().heightPixels;
    static final int screenWidth = Resources.getSystem().getDisplayMetrics().widthPixels;
    static final public int THREE_QUARTER_SCREEN_WIDTH = (int)(screenWidth * 0.75);
    static final public int THREE_QUARTER_SCREEN_HEIGHT = (int)(screenHeight * 0.75);

    static final public int HALF_SCREEN_SCREEN_WIDTH = (int)(screenWidth * 0.5);
    static final public int HALF_SCREEN_HEIGHT = (int)(screenHeight * 0.5);

    static final public int QUARTER_SCREEN_SCREEN_WIDTH = (int)(screenWidth * 0.25);
    static final public int QUARTER_SCREEN_SCREEN_HEIGHT = (int)(screenHeight * 0.25);

    public static int getCustomScreenWidth(double percentage) {
        return  (int) (screenWidth * (percentage/100));
    }

        public static int getCustomScreenHeight(double percentage) {
        return  (int) (screenHeight * (percentage/100));
    }


}
