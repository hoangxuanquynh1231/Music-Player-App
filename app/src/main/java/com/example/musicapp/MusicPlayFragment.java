package com.example.musicapp;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.musicapp.databinding.MusicPlayBinding;

import java.io.Serializable;
import java.util.List;

public class MusicPlayFragment extends Fragment implements OnTrackAutoNext{
    private MusicService musicService;
    private MusicPlayBinding binding;
    private boolean isBound = false;
    private int currentIndex = -1;
    private List<Music> musicList;
    private Handler handler;

    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicService.LocalBinder binder = (MusicService.LocalBinder) service;
            musicService = binder.getService();
            isBound = true;


            //set list music
            musicService.setMusicSource(musicList);
            // Bắt đầu phát nhạc với bài đã chọn
            musicService.setOnTrackChange(MusicPlayFragment.this); //dang ki khi next bai
            musicService.setCurrentIndex(currentIndex);
            playMusic(currentIndex);
            updateSeekBar();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
        }
    };

    public static MusicPlayFragment sendMusic(List<Music> list, int position) {
        MusicPlayFragment musicPlayFragment = new MusicPlayFragment();

        Bundle bundle = new Bundle();
        bundle.putInt("position", position);
        bundle.putSerializable("musicList", (Serializable) list);

        musicPlayFragment.setArguments(bundle);

        return musicPlayFragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            currentIndex = getArguments().getInt("position", -1);
            Serializable serializable = getArguments().getSerializable("musicList");
            if (serializable instanceof List<?>) {
                if (musicList == null || musicList.isEmpty()) {
                    musicList = (List<Music>) serializable;
                }
            }
        }

        handler = new Handler();

        // Khởi tạo và liên kết với MusicService
        Intent intent = new Intent(getActivity(), MusicService.class);
        intent.putExtra("listMusic", (Serializable) musicList);
        getActivity().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = MusicPlayBinding.inflate(inflater, container, false);

        updateUI(currentIndex);

        setupControls();

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);  // Dừng mọi tác vụ
    }

    @Override
    public void onDestroy() {
        if (isBound) {
            getActivity().unbindService(serviceConnection);
            isBound = false;
        }
        super.onDestroy();
    }

    private void updateUI(int currentIndex) {
        if (musicList != null && !musicList.isEmpty() && currentIndex < musicList.size()) {
            binding.imgPlay.setImageResource(musicList.get(currentIndex).getImg());
            binding.txtNamePlay.setText(musicList.get(currentIndex).getName());
        } else {
            // Xử lý khi musicList rỗng hoặc currentIndex không hợp lệ
            binding.imgPlay.setImageResource(R.drawable.ic_launcher_background); // Hình mặc định
            binding.txtNamePlay.setText("No Music Playing"); // Thông báo không có nhạc
        }
    }

    private void setupControls() {
        binding.btnPlay.setOnClickListener(v -> resumeMusic());
        binding.btnPause.setOnClickListener(v -> pauseMusic());
        binding.btnNext.setOnClickListener(v -> nextMusic());
        binding.btnPrev.setOnClickListener(v -> prevMusic());

        binding.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            // Gọi onSeekBarChanged trong sự kiện onSeekBarChangeListener
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && isBound) {
                    onSeekBarChanged(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                handler.removeCallbacksAndMessages(null);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {// Khi dừng kéo, cập nhật vị trí phát của bài hát
                int progress = seekBar.getProgress();
                if (isBound && musicService != null) {
                    musicService.seekTo(progress);  // Tua đến vị trí mới

                    // Khởi động lại việc cập nhật thời gian
                    updateSeekBar();  // Gọi lại hàm để bắt đầu cập nhật lại thời gian hiện tại
                }
            }
        });
    }

    @Override
    public void onNextMusic(Music currentMusic) {
        binding.imgPlay.setImageResource(currentMusic.getImg());
        binding.txtNamePlay.setText(currentMusic.getName());
        updateSeekBar();
    }

    public void playMusic(int index) {
        if (isBound) {
            musicService.playTrack(index);
            updateSeekBar();
        }
    }

    public void resumeMusic() {
        if (isBound) {
            musicService.resumeTrack();
            updateSeekBar();
        }
    }

    private void pauseMusic() {
        if (isBound) {
            musicService.pauseTrack();
        }
    }

    private void nextMusic() {
        if (isBound) {
            musicService.nextTrack();
            currentIndex = (currentIndex + 1) % musicList.size();
            updateUI(currentIndex);
            updateSeekBar();
        }
    }

    private void prevMusic() {
        if (isBound) {
            musicService.prevTrack();
            currentIndex = (currentIndex - 1 + musicList.size()) % musicList.size();
            updateUI(currentIndex);
            updateSeekBar();
        }
    }

    private void updateSeekBar() {
        SeekBar seekBar = binding.seekBar;
        if (isBound) {
            seekBar.setMax(musicService.getDuration());
            binding.txtEnd.setText(formatTime(musicService.getDuration()));

            Runnable runnable = new Runnable() {
                @Override
                public void run() {
                    if (isBound && musicService != null && musicService.isPlaying()) {
                        seekBar.setProgress(musicService.getCurrentPosition());
                        binding.txtStart.setText(formatTime(musicService.getCurrentPosition()));
                        handler.postDelayed(this, 1000);
                    }
                }
            };
            handler.post(runnable);
        }
    }

    // Thêm một phương thức để xử lý khi người dùng tua bài
    private void onSeekBarChanged(int progress) {
        if (isBound && musicService != null) {
            musicService.seekTo(progress);
        }
    }


    @SuppressLint("DefaultLocale")
    private String formatTime(int milliseconds) {
        int minutes = (milliseconds / 1000) / 60;
        int seconds = (milliseconds / 1000) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

}
