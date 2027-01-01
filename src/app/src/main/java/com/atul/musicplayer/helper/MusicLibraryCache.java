package com.atul.musicplayer.helper;

import android.content.Context;
import android.net.Uri;

import com.atul.musicplayer.model.Music;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Small persistent snapshot used to render the library before MediaStore finishes refreshing. */
public final class MusicLibraryCache {
    private static final String CACHE_FILE = "music-library-cache.json";

    private MusicLibraryCache() { }

    public static List<Music> read(Context context) {
        File file = new File(context.getFilesDir(), CACHE_FILE);
        if (!file.isFile()) return null;
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            try (FileInputStream input = new FileInputStream(file)) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            }
            String json = new String(output.toByteArray(), StandardCharsets.UTF_8);
            JSONArray array = new JSONArray(json);
            List<Music> songs = new ArrayList<>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                songs.add(new Music(
                        item.optString("artist", ""), item.optString("title", ""),
                        item.optString("displayName", ""), item.optString("album", ""),
                        item.optString("relativePath", ""), item.optString("absolutePath", ""),
                        item.optInt("year"), item.optInt("track"), item.optInt("startFrom"),
                        item.optLong("dateAdded"), item.optLong("id"), item.optLong("duration"),
                        item.optLong("albumId"), Uri.parse(item.optString("albumArt", ""))));
            }
            return songs;
        } catch (Exception e) {
            // A damaged or obsolete cache must never prevent the live library scan.
            return null;
        }
    }

    public static void write(Context context, List<Music> songs) {
        File target = new File(context.getFilesDir(), CACHE_FILE);
        File temporary = new File(context.getFilesDir(), CACHE_FILE + ".tmp");
        try {
            JSONArray array = new JSONArray();
            for (Music song : songs) {
                JSONObject item = new JSONObject();
                item.put("artist", song.artist);
                item.put("title", song.title);
                item.put("displayName", song.displayName);
                item.put("album", song.album);
                item.put("relativePath", song.relativePath);
                item.put("absolutePath", song.absolutePath);
                item.put("albumArt", song.albumArt);
                item.put("year", song.year);
                item.put("track", song.track);
                item.put("startFrom", song.startFrom);
                item.put("dateAdded", song.dateAdded);
                item.put("id", song.id);
                item.put("duration", song.duration);
                item.put("albumId", song.albumId);
                array.put(item);
            }
            try (FileOutputStream output = new FileOutputStream(temporary)) {
                output.write(array.toString().getBytes(StandardCharsets.UTF_8));
                output.flush();
                output.getFD().sync();
            }
            if (!temporary.renameTo(target)) {
                try (FileInputStream input = new FileInputStream(temporary);
                     FileOutputStream output = new FileOutputStream(target)) {
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                }
                //noinspection ResultOfMethodCallIgnored
                temporary.delete();
            }
        } catch (Exception e) {
            // Cache failures are non-fatal; MediaStore remains the source of truth.
            //noinspection ResultOfMethodCallIgnored
            temporary.delete();
        }
    }

    public static boolean sameLibrary(List<Music> first, List<Music> second) {
        if (first == second) return true;
        if (first == null || second == null || first.size() != second.size()) return false;
        for (int i = 0; i < first.size(); i++) {
            Music a = first.get(i);
            Music b = second.get(i);
            if (a.id != b.id || a.dateAdded != b.dateAdded || a.duration != b.duration
                    || !safe(a.title).equals(safe(b.title))
                    || !safe(a.absolutePath).equals(safe(b.absolutePath))) return false;
        }
        return true;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}