package com.castify.shared.utils;

import android.content.Context;
import android.graphics.Point;
import android.view.Display;
import android.view.WindowManager;

public class DeviceUtils {

    /**
     * Retrieves the screen height in pixels.
     *
     * @param context the context from which to obtain the WindowManager service
     * @return the screen height in pixels
     */
    public static int getScreenHeight(Context context) {
        // Obtain the WindowManager service from the context
        WindowManager windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);

        // Ensure the WindowManager is not null
        assert windowManager != null;

        // Get the default display
        Display display = windowManager.getDefaultDisplay();

        // Create a Point object to store the display size
        Point size = new Point();

        // Get the size of the display and store it in the Point object
        display.getSize(size);

        // Return the y-coordinate (height) of the display size
        return size.y;
    }

    /**
     * Retrieves the screen width in pixels.
     *
     * @param context the context from which to obtain the WindowManager service
     * @return the screen width in pixels
     */
    public static int getScreenWidth(Context context) {
        // Obtain the WindowManager service from the context
        WindowManager windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);

        // Ensure the WindowManager is not null
        assert windowManager != null;

        // Get the default display
        Display display = windowManager.getDefaultDisplay();

        // Create a Point object to store the display size
        Point size = new Point();

        // Get the size of the display and store it in the Point object
        display.getSize(size);

        // Return the x-coordinate (width) of the display size
        return size.x;
    }

}