package com.example.musicapp;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import java.util.List;

public class MusicAdapter extends RecyclerView.Adapter<MusicAdapter.viewHolder> {
    private List<Music> musicList;
    private OnClickListener listener;

    public MusicAdapter(List<Music> musicList, OnClickListener listener) {
        this.musicList = musicList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MusicAdapter.viewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_music, parent, false);
        return new viewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MusicAdapter.viewHolder holder, int position) {
        Music music = musicList.get(position);

        holder.img.setImageResource(music.getImg());
        holder.name.setText(music.getName());
        holder.des.setText(music.getDes());

        holder.itemView.setOnClickListener(view -> {
            listener.onClick(musicList ,position);
        });

    }

    @Override
    public int getItemCount() {
        return musicList.size();
    }


    public class viewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        TextView name, des;

        public viewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.img_music_item);
            name = itemView.findViewById(R.id.txt_name_music);
            des = itemView.findViewById(R.id.txt_des);

        }
    }
}
