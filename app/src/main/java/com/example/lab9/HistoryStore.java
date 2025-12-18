package com.example.lab9;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public final class HistoryStore {

    public static void add(Context ctx, String record) {
        SharedPreferences sp = ctx.getSharedPreferences(Prefs.PREF_NAME, Context.MODE_PRIVATE);
        String raw = sp.getString(Prefs.KEY_HISTORY_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            JSONObject obj = new JSONObject();
            obj.put("t", System.currentTimeMillis());
            obj.put("s", record);
            arr.put(obj);
            sp.edit().putString(Prefs.KEY_HISTORY_JSON, arr.toString()).apply();
        } catch (JSONException e) {
            sp.edit().putString(Prefs.KEY_HISTORY_JSON, "[]").apply();
        }
    }

    public static ArrayList<String> list(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(Prefs.PREF_NAME, Context.MODE_PRIVATE);
        String raw = sp.getString(Prefs.KEY_HISTORY_JSON, "[]");
        ArrayList<String> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = arr.length() - 1; i >= 0; i--) { // новые сверху
                JSONObject obj = arr.getJSONObject(i);
                out.add(obj.optString("s", ""));
            }
        } catch (JSONException ignored) {}
        return out;
    }

    public static void clear(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(Prefs.PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(Prefs.KEY_HISTORY_JSON, "[]").apply();
    }
}
