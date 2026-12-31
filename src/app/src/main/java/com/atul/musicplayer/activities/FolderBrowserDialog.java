package com.atul.musicplayer.activities;

import android.content.Context;
import android.os.Environment;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.atul.musicplayer.R;
import com.atul.musicplayer.model.Music;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class FolderBrowserDialog {
    private FolderBrowserDialog() { }

    public interface FolderPlaybackListener {
        void play(List<Music> songs);
    }

    public static void show(Context context, List<Music> library, FolderPlaybackListener listener) {
        Set<String> directories = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Music music : library) {
            if (music.absolutePath == null || music.absolutePath.isEmpty()) continue;
            File parent = new File(music.absolutePath).getParentFile();
            if (parent != null && parent.isDirectory()) directories.add(parent.getAbsolutePath());
        }

        if (directories.isEmpty()) {
            new MaterialAlertDialogBuilder(context)
                    .setTitle(R.string.folder_browser_title)
                    .setMessage(R.string.folder_browser_empty)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }

        List<String> paths = new ArrayList<>(directories);
        String[] labels = new String[paths.size()];
        String storage = Environment.getExternalStorageDirectory().getAbsolutePath();
        for (int i = 0; i < paths.size(); i++) {
            String path = paths.get(i);
            String label = path.startsWith(storage) ? path.substring(storage.length()) : path;
            labels[i] = label.isEmpty() ? "/" : label;
        }

        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.folder_browser_title)
                .setItems(labels, (dialog, which) -> showFolder(context, paths.get(which), library, listener))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showFolder(Context context, String path, List<Music> library,
                                   FolderPlaybackListener listener) {
        String prefix = path.endsWith(File.separator) ? path : path + File.separator;
        List<Music> songs = new ArrayList<>();
        for (Music music : library) {
            if (music.absolutePath == null) continue;
            String parent = new File(music.absolutePath).getParent();
            if (parent != null && (parent.equals(path) || parent.startsWith(prefix))) songs.add(music);
        }
        Collections.sort(songs, Comparator.comparing(m -> m.title, String.CASE_INSENSITIVE_ORDER));

        if (songs.isEmpty()) return;
        StringBuilder listing = new StringBuilder();
        for (Music song : songs) {
            if (listing.length() > 0) listing.append('\n');
            listing.append(song.title);
            if (!song.artist.isEmpty()) listing.append("  •  ").append(song.artist);
        }

        TextView text = new TextView(context);
        text.setText(listing.toString());
        text.setTextSize(14);
        int padding = (int) (20 * context.getResources().getDisplayMetrics().density);
        text.setPadding(padding, padding / 2, padding, padding);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(text);

        new MaterialAlertDialogBuilder(context)
                .setTitle(new File(path).getName())
                .setMessage(context.getString(R.string.folder_browser_song_count, songs.size()))
                .setView(scroll)
                .setPositiveButton(R.string.folder_browser_play, (dialog, which) -> listener.play(songs))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}