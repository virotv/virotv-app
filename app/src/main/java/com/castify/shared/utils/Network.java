package com.castify.shared.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Network {

    public boolean isNetwork(Context context) {
        return  isNetworkAvailable(context) ;
    }


    private boolean isNetworkAvailable(Context context) {
        ConnectivityManager connectivityManager = ((ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE));
        return connectivityManager.getActiveNetworkInfo() != null && connectivityManager.getActiveNetworkInfo().isConnected();
    }

    public void checkInternet(Runnable internnet, Runnable noInternet) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            boolean hasInternet = isInternetAvailable();
            handler.post(() -> {
                if (hasInternet) {
                    if (internnet != null) {
                    internnet.run();
                    }
                } else {
                    if (noInternet != null) {
                        noInternet.run();
                    }
                }
            });
        });
    }

    private boolean isInternetAvailable() {
        try {
            HttpURLConnection urlConnection = (HttpURLConnection)
            new URL("https://www.google.com").openConnection();
            urlConnection.setRequestProperty("User-Agent", "Android");
            urlConnection.setRequestProperty("Connection", "close");
            urlConnection.setConnectTimeout(60000); // 10 sec
            urlConnection.connect();
            return urlConnection.getResponseCode() == 200;
        } catch (IOException e) {
            Log.e("Error", "IOException", e);
            return false;
        }
    }
}
