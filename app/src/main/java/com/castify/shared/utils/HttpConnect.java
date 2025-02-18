package com.castify.shared.utils;

import android.content.Context;
import android.util.Log;

import com.castify.shared.models.Analytics;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import kotlinx.serialization.json.JsonArray;

public class HttpConnect {
    private static final String TAG = "HttpConnect";
    public static String getReqStr(String fetchURL, Context context) {
        fetchURL = fetchURL.replace(" " ,  "%20");
        try {
            HttpURLConnection con = (HttpURLConnection)new URL(fetchURL).openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("Content-Type", "application/json");

            try(BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                return String.valueOf(response);
            }
        }catch (Exception e) {
            GlobalFuncs.logError(false,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return null;
    }


    public static JsonObject getReq(String fetchURL, Context context) {
        fetchURL = fetchURL.replace(" " ,  "%20");
        try {
            HttpURLConnection con = (HttpURLConnection)new URL(fetchURL).openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("Content-Type", "application/json");

            try(BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                String json = String.valueOf(response);
                return  JsonParser.parseString(json).getAsJsonObject();
            }
        }catch (Exception e) {
            GlobalFuncs.logError(false,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return null;
    }

    public static void postReq(String beaconUrl, String type, JSONObject data)  {
        try {
            java.net.URL url = new java.net.URL(beaconUrl);
            HttpURLConnection con = (HttpURLConnection)url.openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json");
            try(OutputStream os = con.getOutputStream()) {
                byte[] input = String.valueOf(data).getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            try(BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                Log.e(type + "-BeaconEventID", data.getString("EVENT") + " - " + data.getString("EVENT_VALUE"));
            }
        }catch (Exception e) {
            GlobalFuncs.logError(false,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    public static void authenticatedPostReq(String beaconUrl, String type, JSONObject data)  {
        try {
            java.net.URL url = new java.net.URL(beaconUrl);
            HttpURLConnection con = (HttpURLConnection)url.openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("x-api-key", Analytics.apiKey);
            try(OutputStream os = con.getOutputStream()) {
                byte[] input = String.valueOf(data).getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            try(BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }

                String msg = null;
                if( data.has("event_type")) {
                    msg = data.getString("event_type");
                }
                if (  data.has("event_name") ) {
                    msg  += " >> " + data.getString("event_name");
                }
                if (msg != null) {
                    Log.e(type + "-BeaconEventID", data.getString("event_type") + msg);
                }
            }
        }catch (Exception e) {
            GlobalFuncs.logError(false,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

}
