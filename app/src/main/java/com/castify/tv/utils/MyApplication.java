package com.castify.tv.utils;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

import com.castify.shared.models.Analytics;
import com.castify.shared.utils.GlobalFuncs;

import java.util.Objects;

public class MyApplication extends Application {

    public static final String TAG = MyApplication.class.getSimpleName();
    private static MyApplication mInstance;

    private int activityReferences = 0;
    private boolean isActivityChangingConfigurations = false;

    //Layouts
    @Override
    public void onCreate() {
        super.onCreate();
        mInstance = this;
        registerActivityLifecycleCallbacks();
//        CastReceiverContext.initInstance(this);
    }

    public static synchronized MyApplication getInstance() {
        return mInstance;
    }

    public static class AppLifecycleObserver implements DefaultLifecycleObserver {
        @Override
        public void onResume(@NonNull LifecycleOwner owner) {
            Log.d(TAG, "onResume");
//            CastReceiverContext.getInstance().start();
        }

        @Override
        public void onPause(@NonNull LifecycleOwner owner) {
            Log.d(TAG, "onPause");
//            CastReceiverContext.getInstance().stop();
        }
    }

    void  registerActivityLifecycleCallbacks() {
        try {
            registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

                @Override
                public void onActivityStarted(Activity activity) {
                    if (activityReferences == 0 && !isActivityChangingConfigurations) {
                        // App enters foreground
//                        onAppForegrounded();
                    }
                    activityReferences++;
                }

                @Override
                public void onActivityStopped(Activity activity) {
                    activityReferences--;
                    isActivityChangingConfigurations = activity.isChangingConfigurations();
                    Log.e("onAppBackgrounded00 ", "APPEXTI");

                    if (activityReferences == 0 && !isActivityChangingConfigurations) {
                        // App enters background
                        onAppBackgrounded();
                    }
                }

                @Override
                public void onActivityResumed(Activity activity) {}

                @Override
                public void onActivityPaused(Activity activity) {}

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

                @Override
                public void onActivityDestroyed(Activity activity) {

                }
            });
        }catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e ); // Log any errors
        }
    }

    private void onAppBackgrounded() {
        // Use a delay to detect if the user has exited completely
        new Handler().postDelayed(() -> {
            Log.e("onAppBackgrounded------ ", "APPEXTI");
            if (activityReferences == 0) {
                Analytics.event(Analytics.Events.APP_EXIT, null);
            }
        }, 500); // Adjust delay as needed
    }
}

