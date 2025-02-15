package com.castify.shared.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;

public class InternetListener {

    private final ConnectivityManager connectivityManager;
    private final ConnectivityManager.NetworkCallback networkCallback;
    private final Runnable onConnected;
    private final Runnable onDisconnected;

    public InternetListener(Context context, Runnable onConnected, Runnable onDisconnected) {
        this.onConnected = onConnected;
        this.onDisconnected = onDisconnected;

        connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                // Trigger callback when internet is back
                onConnected.run();
            }

            @Override
            public void onLost(Network network) {
                // Handle network loss if needed (e.g., show a "No Internet" message)
                if (onDisconnected != null) {
                    onDisconnected.run();
                }
            }
        };
    }

    public void startListening() {
        connectivityManager.registerDefaultNetworkCallback(networkCallback);
    }

    public void stopListening() {
        connectivityManager.unregisterNetworkCallback(networkCallback);
    }
}
