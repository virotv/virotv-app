package com.pixentv.mobile.utils;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;


public class AppOpenManager implements LifecycleEventObserver {
    Context context;
    public  AppOpenManager(Context context) {
        ProcessLifecycleOwner.get().getLifecycle().addObserver(AppOpenManager.this);
        this.context = context;
    }



    @Override
    public void onStateChanged(@NonNull LifecycleOwner lifecycleOwner, @NonNull Lifecycle.Event event) {
       switch (event) {
           case ON_START:
           case ON_RESUME:
               ApplovinSDK.applovinAppOpen(context);
               break;
           case ON_STOP:
               break;
       }
    }
}
