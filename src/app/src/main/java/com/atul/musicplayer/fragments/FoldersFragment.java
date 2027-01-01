package com.atul.musicplayer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.atul.musicplayer.R;
import com.atul.musicplayer.adapter.FolderAdapter;
import com.atul.musicplayer.listener.MusicSelectListener;
import com.atul.musicplayer.model.FolderEntry;
import com.atul.musicplayer.model.Music;
import com.atul.musicplayer.viewmodel.MainViewModel;
import com.atul.musicplayer.views.FastScroller;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FoldersFragment extends Fragment {

    private MusicSelectListener listener;
    private FolderAdapter adapter;
    private TextView emptyView;
    private final List<FolderEntry> folders = new ArrayList<>();

    public static FoldersFragment newInstance() {
        return new FoldersFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        listener = (MusicSelectListener) requireActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_folders, container, false);
        RecyclerView list = view.findViewById(R.id.folders_layout);
        emptyView = view.findViewById(R.id.folders_empty);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new FolderAdapter(folders, new FolderAdapter.FolderActions() {
            @Override
            public void play(FolderEntry folder) {
                listener.playQueue(folder.songs, false);
            }

            @Override
            public void addToQueue(FolderEntry folder) {
                listener.addToQueue(folder.songs);
            }

            @Override
            public void viewSongs(FolderEntry folder) {
                showSongs(folder);
            }
        });
        list.setAdapter(adapter);
        FastScroller.attachTo(list);

        MainViewModel model = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        model.getSongsList().observe(getViewLifecycleOwner(), this::buildFolders);
        return view;
    }

    private void buildFolders(List<Music> songs) {
        Map<String, List<Music>> recursiveFolders = new LinkedHashMap<>();

        // Index every folder that directly contains music.
        for (Music music : songs) {
            if (music.absolutePath == null || music.absolutePath.isEmpty()) continue;
            File parent = new File(music.absolutePath).getParentFile();
            if (parent == null) continue;
            String path = parent.getAbsolutePath();
            if (!recursiveFolders.containsKey(path)) recursiveFolders.put(path, new ArrayList<>());
        }

        // Add each song to its own folder and any indexed ancestor. This avoids
        // rescanning the complete library once for every folder (O(folders * songs)).
        for (Music music : songs) {
            if (music.absolutePath == null || music.absolutePath.isEmpty()) continue;
            File directory = new File(music.absolutePath).getParentFile();
            while (directory != null) {
                List<Music> folderSongs = recursiveFolders.get(directory.getAbsolutePath());
                if (folderSongs != null) folderSongs.add(music);
                directory = directory.getParentFile();
            }
        }

        List<String> paths = new ArrayList<>(recursiveFolders.keySet());
        Collections.sort(paths, String.CASE_INSENSITIVE_ORDER);
        folders.clear();

        for (String path : paths) {
            List<Music> recursiveSongs = recursiveFolders.get(path);
            Collections.sort(recursiveSongs, Comparator.comparing(
                    music -> music.title == null ? "" : music.title,
                    String.CASE_INSENSITIVE_ORDER));
            File directory = new File(path);
            folders.add(new FolderEntry(path, directory.getName().isEmpty() ? path : directory.getName(),
                    recursiveSongs));
        }

        if (adapter != null) adapter.notifyDataSetChanged();
        if (emptyView != null) emptyView.setVisibility(folders.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showSongs(FolderEntry folder) {
        String[] titles = new String[folder.songs.size()];
        for (int i = 0; i < folder.songs.size(); i++) {
            Music music = folder.songs.get(i);
            titles[i] = music.title + (music.artist == null || music.artist.isEmpty()
                    ? "" : "  •  " + music.artist);
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(folder.name)
                .setItems(titles, (dialog, which) ->
                        listener.playQueue(Collections.singletonList(folder.songs.get(which)), false))
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(R.string.folder_play, (dialog, which) ->
                        listener.playQueue(folder.songs, false))
                .show();
    }
}