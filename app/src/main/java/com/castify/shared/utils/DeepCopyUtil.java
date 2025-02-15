package com.castify.shared.utils;


import com.google.gson.Gson;

public class DeepCopyUtil {
    private static final Gson gson = new Gson();

    public static <T> T deepCopy(T object, Class<T> clazz) {
        return gson.fromJson(gson.toJson(object), clazz);
    }
}