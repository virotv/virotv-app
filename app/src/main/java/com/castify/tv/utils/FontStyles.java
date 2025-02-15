package com.castify.tv.utils;

import android.content.Context;
import android.graphics.Typeface;
import android.widget.TextView;

import androidx.core.content.res.ResourcesCompat;

import com.castify.R;
import com.castify.shared.utils.GlobalFuncs;

import java.util.Objects;

public class FontStyles {

    public static void setFontArimoBold (int textSize, Context context, TextView textView, boolean isBold) {
        try {
//            Typeface typeface = ResourcesCompat.getFont(context, R.font.arimo_regular);
//            if (isBold) {
//                typeface = ResourcesCompat.getFont(context, R.font.arimo_bold);
//            }
//            textView.setTypeface(typeface);
            if (textSize > -1) {
                textView.setTextSize(textSize);
            } else {
                textView.setTextSize(13);
            }
        }  catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }
}
