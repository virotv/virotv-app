package com.castify.mobile.utils;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.OnLifecycleEvent;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.amazon.whisperplay.LifecycleListener;
import com.amazon.whisperplay.LifecycleManager;
import com.applovin.mediation.MaxAd;
import com.applovin.mediation.MaxAdListener;
import com.applovin.mediation.MaxError;
import com.applovin.mediation.ads.MaxAppOpenAd;
import com.applovin.sdk.AppLovinSdk;
import com.castify.shared.utils.GlobalVars;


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
