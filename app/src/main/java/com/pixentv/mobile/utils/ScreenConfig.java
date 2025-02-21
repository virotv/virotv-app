package com.pixentv.mobile.utils;

import static com.pixentv.shared.utils.GlobalVars.normalScreen;
import static com.pixentv.shared.utils.GlobalVars.smallScreen;
import static com.pixentv.shared.utils.GlobalVars.tabletScreen;
import static com.pixentv.shared.utils.GlobalVars.xlargeScreen;

import android.content.Context;
import android.content.res.Configuration;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;

import com.pixentv.shared.utils.Dimens;
import com.pixentv.shared.utils.GlobalFuncs;

public class ScreenConfig {

    /**
     * Configure Guidelines
     * @param context - Context
     * @param gl - Guideline
     * @param glPercent - Guideline Percent
     */
    public static void configureGuidelines(Context context, Guideline gl, float glPercent, int glPaddingBegin, int glPaddingEnd) {
        int screenSize = GlobalFuncs.getScreenWidth(context);
        int orientation = context.getResources().getConfiguration().orientation;
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            if ( screenSize == smallScreen) {
                if (glPercent > .1) {
                    glPercent -= .2;
                }

                if (glPercent > 10) {
                    glPercent -= 10 ;
                }
            } else if ( screenSize == xlargeScreen) {
                if (glPercent <.8) {
                    glPercent += .2;
                }
                if (glPercent > 20) {
                    glPercent += 20 ;
                }
            } else if ( screenSize == tabletScreen) {
                if (glPercent <.6) {
                    glPercent += .4;
                }
                if (glPercent > 30) {
                    glPercent += 30 ;
                }
            }
        }


        if (glPercent > -1) {
            gl.setGuidelinePercent(glPercent);
        } else if (glPaddingBegin > -1) {
            gl.setGuidelineBegin(glPaddingBegin);
        } else if (glPaddingEnd > -1) {
            gl.setGuidelineEnd(glPaddingEnd);
        }
    }


    /**
     * Configure Carousels
     * @param context - Context
     * @param isLandScape - Boolean
     * @param cardview - View
     * @param thumbnailHolder - RelativeLayout
     * @param timeAndAgeHolder - RelativeLayout
     * @param videoDetailsHolder - LinearLayout
     */
    public static void configureCarousels(Context context, boolean isLandScape, View cardview, RelativeLayout thumbnailHolder, RelativeLayout timeAndAgeHolder, LinearLayout videoDetailsHolder) {
        int screenSize = GlobalFuncs.getScreenWidth(context);
        ConstraintLayout.LayoutParams thumbnailHolderParams = null;
        RelativeLayout.LayoutParams timeAndAgeHolderParams = null;
        RelativeLayout.LayoutParams videoDetailsHolderParams = null;

        if (isLandScape) {
            if (screenSize >= tabletScreen) {
                thumbnailHolderParams = new ConstraintLayout.LayoutParams(400, 250);
            } else if (screenSize >= xlargeScreen) {
                thumbnailHolderParams = new ConstraintLayout.LayoutParams(400, 250);
            } else if (screenSize >= normalScreen) {
                thumbnailHolderParams = new ConstraintLayout.LayoutParams(Dimens.getCustomScreenWidth(35), Dimens.getCustomScreenHeight(13));
//                timeAndAgeHolder.setPaddingRelative(10, 0, 20,10);
            } else if (screenSize >= smallScreen) {
                thumbnailHolderParams = new ConstraintLayout.LayoutParams(400, 250);
            }
        } else {
            if (screenSize >= tabletScreen) {
                thumbnailHolderParams = new ConstraintLayout.LayoutParams(400, 250);
            } else if (screenSize >= xlargeScreen) {
                thumbnailHolderParams = new ConstraintLayout.LayoutParams(400, 250);
            } else if (screenSize >= normalScreen) {
                thumbnailHolderParams = new ConstraintLayout.LayoutParams(Dimens.getCustomScreenWidth(35), Dimens.getCustomScreenHeight(13));
            } else if (screenSize >= smallScreen) {
                thumbnailHolderParams = new ConstraintLayout.LayoutParams(200, 250);
            }
        }
        if (timeAndAgeHolder != null ) {
            int x = 20;
            timeAndAgeHolder.setPaddingRelative(x, x, x,x);
        }
        if (thumbnailHolder != null && thumbnailHolderParams != null) {
            thumbnailHolder.setLayoutParams(thumbnailHolderParams);
        }
    }
}
