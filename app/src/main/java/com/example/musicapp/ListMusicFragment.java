package com.example.musicapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.musicapp.databinding.RecyclerContainerMusicBinding;

import java.util.ArrayList;
import java.util.List;

public class ListMusicFragment extends Fragment implements OnClickListener {
    private RecyclerContainerMusicBinding binding;
    private List<Music> musicList = new ArrayList<>();
    private MusicAdapter adapter;

    public List<Music> getMusicList() {
        return musicList;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        musicList.add(new Music(R.drawable.img_music, R.raw.alone_music, "alon music", "bai hat rat hay"));
        musicList.add(new Music(R.drawable.img_music, R.raw.headlight, "headlight music music", "bai hat hay qua qua"));
        musicList.add(new Music(R.drawable.img_music, R.raw.faded_music, "faded music music", "bai hat hay qua qua"));

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = RecyclerContainerMusicBinding.inflate(inflater, container, false);

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this.getContext()));

        adapter = new MusicAdapter(musicList, this);

        binding.recyclerView.setAdapter(adapter);

        return binding.getRoot();
    }

    @Override
    public void onClick(List<Music> music, int position) {
        MusicPlayFragment musicPlayFragment = MusicPlayFragment.sendMusic(music,position);
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.frame_layout, musicPlayFragment)
                .addToBackStack(null)
                .commit();


        musicPlayFragment.playMusic(position); // Thêm dòng này để phát nhạc bài mới

    }

}
