package com.pixentv.tv.dialogs;

import static com.pixentv.shared.utils.GlobalFuncs.getUserOption;

import android.content.Context;

public class ErrorDialogs {
    public static void showVideStreamError(Context context, Runnable noBtnFunc,  Runnable yesBtnFun, boolean...isLiveStream) {
        getUserOption(
                context,
                isLiveStream.length > 0 ?  DialogMessage.PAGE_DIALOG_LIVE_STREAM_ERROR : DialogMessage.PAGE_DIALOG_CONTENT_PLAY_ERROR
                , noBtnFunc,
                yesBtnFun);
    }

    public static void noInternetError(Context context, Runnable noBtnFunc, Runnable yesBtnFun) {
        getUserOption(
                context,DialogMessage.NO_INTERNET,
                noBtnFunc,
                yesBtnFun);
    }


    public static void  genError(Context context, Runnable noBtnFunc,  Runnable yesBtnFun) {
        getUserOption(
                context, DialogMessage.PAGE_DIALOG_APP_LAUNCH_ERROR,
                null,
                yesBtnFun);
    }


    public static void noContentError(Context context, Runnable noBtnFunc, Runnable yesBtnFun) {
       getUserOption(
                context,DialogMessage.PAGE_DIALOG_NO_CHANNEL_CONTENT,
                noBtnFunc,
                yesBtnFun);
    }


    public static void invalidFeedError(Context context,  Runnable noBtnFunc, Runnable yesBtnFun) {
        getUserOption(
                context, DialogMessage.PAGE_DIALOG_APP_LAUNCH_ERROR,
                noBtnFunc,
                yesBtnFun);
    }

    public static void feedGenError(Context context,  Runnable noBtnFunc, Runnable yesBtnFun) {
        getUserOption(
                context, DialogMessage.PAGE_DIALOG_APP_LAUNCH_ERROR,
                noBtnFunc,
                yesBtnFun);
    }

}
