package com.atul.musicplayer.model;

import java.util.List;

public class FolderEntry {
    public final String path;
    public final String name;
    public final List<Music> songs;

    public FolderEntry(String path, String name, List<Music> songs) {
        this.path = path;
        this.name = name;
        this.songs = songs;
    }
}