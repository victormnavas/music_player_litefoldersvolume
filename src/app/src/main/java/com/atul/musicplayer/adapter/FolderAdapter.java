package com.atul.musicplayer.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.atul.musicplayer.R;
import com.atul.musicplayer.model.FolderEntry;

import java.util.List;

public class FolderAdapter extends RecyclerView.Adapter<FolderAdapter.FolderViewHolder> {

    public interface FolderActions {
        void play(FolderEntry folder);
        void addToQueue(FolderEntry folder);
        void viewSongs(FolderEntry folder);
    }

    private final List<FolderEntry> folders;
    private final FolderActions actions;

    public FolderAdapter(List<FolderEntry> folders, FolderActions actions) {
        this.folders = folders;
        this.actions = actions;
    }

    @NonNull
    @Override
    public FolderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_music_folder, parent, false);
        return new FolderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FolderViewHolder holder, int position) {
        FolderEntry folder = folders.get(position);
        holder.name.setText(folder.name);
        holder.path.setText(folder.path);
        holder.count.setText(holder.itemView.getResources()
                .getQuantityString(R.plurals.folder_song_count, folder.songs.size(), folder.songs.size()));

        holder.itemView.setOnClickListener(v -> actions.viewSongs(folder));
        holder.more.setOnClickListener(v -> showMenu(v, folder));
    }

    private void showMenu(View anchor, FolderEntry folder) {
        PopupMenu menu = new PopupMenu(anchor.getContext(), anchor);
        menu.getMenu().add(0, 1, 0, R.string.folder_play);
        menu.getMenu().add(0, 2, 1, R.string.add_to_queue);
        menu.getMenu().add(0, 3, 2, R.string.folder_view_songs);
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) actions.play(folder);
            else if (item.getItemId() == 2) actions.addToQueue(folder);
            else if (item.getItemId() == 3) actions.viewSongs(folder);
            else return false;
            return true;
        });
        menu.show();
    }

    @Override
    public int getItemCount() {
        return folders.size();
    }

    static class FolderViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView path;
        final TextView count;
        final ImageButton more;

        FolderViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.folder_name);
            path = itemView.findViewById(R.id.folder_path);
            count = itemView.findViewById(R.id.folder_count);
            more = itemView.findViewById(R.id.folder_more);
        }
    }
}