package com.castify.shared.utils;

import android.content.Context;
import android.content.pm.PackageManager;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.core.content.ContextCompat;
import androidx.media3.common.util.UnstableApi;

import com.castify.mobile.activities.MobiPlayVideo;
import com.castify.shared.models.VideoCard;
import com.castify.tv.activities.TVPlayerActivity;
import com.google.ads.interactivemedia.pal.ConsentSettings;
import com.google.ads.interactivemedia.pal.NonceLoader;
import com.google.ads.interactivemedia.pal.NonceManager;
import com.google.ads.interactivemedia.pal.NonceRequest;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import org.apache.commons.lang3.RandomStringUtils;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
@OptIn(markerClass = UnstableApi.class)
public class PALSdk {
    public final NonceLoader nonceLoader;
    public NonceManager nonceManager;
    private final Context context;
    public String nonce;
    public PALSdk(Context context) {
        this.context = context;
        boolean isConsentToStorage = getConsentToStorage();
        ConsentSettings consentSettings = ConsentSettings.builder().allowStorage(isConsentToStorage).build();
        nonceLoader = new NonceLoader(context, consentSettings);
    }

    public void generateAdNonce(VideoCard videoCard) {
        Set<Integer> supportedApiFrameWorksSet = new HashSet<>();
        supportedApiFrameWorksSet.add(2);
        supportedApiFrameWorksSet.add(7);
        supportedApiFrameWorksSet.add(9);
        String ppid = RandomStringUtils.randomAlphanumeric(20).toUpperCase();

        NonceRequest nonceRequest = NonceRequest.builder()
                .omidVersion("1.0.0")
                .omidPartnerVersion("6.2.1")
                .omidPartnerName("Castify")
//                .playerType("Exoplayer")
                .playerVersion("1.0.0")
                .ppid(ppid)
                .sessionId(videoCard.getContentSessionID())
                .supportedApiFrameworks(supportedApiFrameWorksSet)
                .willAdAutoPlay(true)
                .willAdPlayMuted(false)
                .build();
        NonceCallbackImpl callback = new NonceCallbackImpl(videoCard);
        nonceLoader
                .loadNonceManager(nonceRequest)
                .addOnSuccessListener(callback)
                .addOnFailureListener(callback);
    }


    private boolean getConsentToStorage() {
        int permission = ContextCompat.checkSelfPermission(context, "READ_EXTERNAL_STORAGE");
        return permission == PackageManager.PERMISSION_GRANTED;
    }
    private class NonceCallbackImpl implements OnSuccessListener, OnFailureListener {
        final VideoCard videoCard;
        NonceCallbackImpl(VideoCard videoCard){
            this.videoCard = videoCard;
        }
        @OptIn(markerClass = UnstableApi.class) @Override
        public void onFailure(@NonNull Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
//            if (context instanceof MobiHome) {
//                ((MobiHome)context).playerBackend.playVideoX(videoCard, 0);
//            } else
//            GlobalVars.adModel.setSdk_type("default");
            if (context instanceof MobiPlayVideo) {
                ((MobiPlayVideo)context).loadVideo(videoCard, 0, false);
            } else {
                ((TVPlayerActivity)context).playVideo(videoCard);
            }
        }

        @Override
        public void onSuccess(Object o) {
                nonceManager = (NonceManager) o;
                nonce = nonceManager.getNonce();
                videoCard.setNonce(nonce);
//                if (context instanceof MobiHome) {
//                    ((MobiHome)context).playerBackend.playVideoX(videoCard, 0);
//                } else
                if (context instanceof MobiPlayVideo) {
                    ((MobiPlayVideo)context).loadVideo(videoCard, 0, false);
                }else {
                    ((TVPlayerActivity)context).playVideo(videoCard);
                }
        }
    }


    public void sendPlaybackStart() {
        if (nonceManager != null) {
            nonceManager.sendPlaybackStart();
        }
    }

    public void sendPlaybackEnd() {
        if (nonceManager != null) {
            nonceManager.sendPlaybackEnd();
        }
    }
}
