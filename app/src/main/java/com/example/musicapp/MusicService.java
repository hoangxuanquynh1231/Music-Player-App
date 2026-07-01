package com.example.musicapp;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import android.widget.RemoteViews;


import androidx.core.app.NotificationCompat;


import java.util.List;

public class MusicService extends Service {
    private MediaPlayer mediaPlayer;
    private List<Music> musicList;
    private int currentIndex;
    private Handler handler;
    private Runnable updateNotificationRunnable;
    private final IBinder binder = new LocalBinder();

    private static final String CHANNEL_ID = "MUSIC_CHANNEL_ID";
    private static final int NOTIFICATION_ID = 666;

    private OnTrackAutoNext onTrackChange;

    public class LocalBinder extends Binder {
        public MusicService getService() {
            return MusicService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onCreate() {
        super.onCreate();
//        // Khởi tạo MediaPlayer
//        mediaPlayer = new MediaPlayer();
//
//        mediaPlayer.setOnCompletionListener(mp -> {
//            autoNextMusic();
//        });

        handler = new Handler();

    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        createNotificationChannel();
        return START_STICKY;
    }

    // khởi tạo thông báo
    @SuppressLint("ObsoleteSdkInt")
    private void createNotificationChannel() {
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "MUSIC_CHANNEL_ID",
                    "Music Playback",
                    NotificationManager.IMPORTANCE_LOW
            );
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {
        Log.d("MusicService", "onDestroy");
        release();
        super.onDestroy();
    }

    private void shownNotifyMusic() {
        //NotificationManager manager = getSystemService(NotificationManager.class);

        // Create an explicit intent for an Activity in your app.
        Intent intent = new Intent(this, MainActivity.class);
        //intent.putExtra("goToMusicPlay", true);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        // Tạo bố cục cho thông báo
        @SuppressLint("RemoteViewLayout") RemoteViews notificationLayout = new RemoteViews(getPackageName(), R.layout.notification);


        notificationLayout.setTextViewText(R.id.time_noti, fomatTime(mediaPlayer.getCurrentPosition()));

        notificationLayout.setImageViewResource(R.id.img_noti, R.drawable.img_music);

        // Tạo và hiển thị thông báo tùy chỉnh
        Notification customNotification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.baseline_music_note_24)
                .setStyle(new NotificationCompat.DecoratedCustomViewStyle())
                .setCustomContentView(notificationLayout)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(pendingIntent)
                .build();

        // Hiển thị thông báo
        //startForeground(NOTIFICATION_ID, customNotification);
        //manager.notify(NOTIFICATION_ID, customNotification);
        startUpdatingNotification(notificationLayout, customNotification);
    }

    private void startUpdatingNotification(RemoteViews notificationLayout, Notification customNotification) {
        updateNotificationRunnable = new Runnable() {
            @Override
            public void run() {
                NotificationManager manager = getSystemService(NotificationManager.class);
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    // Cập nhật thời gian vào notification
                    notificationLayout.setTextViewText(R.id.time_noti, fomatTime(mediaPlayer.getCurrentPosition()));

                    // Cập nhật lại thông báo

                    manager.notify(NOTIFICATION_ID, customNotification);
                }
                // Lặp lại sau 1 giây
                handler.postDelayed(this, 1050);
            }
        };
        handler.post(updateNotificationRunnable); // Bắt đầu chạy Runnable
    }

    // Hàm dừng thông báo
    private void stopNotification() {
        Log.d("MusicService", "Stop notification");
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.cancel(NOTIFICATION_ID); // Hủy thông báo với ID đã chỉ định
        }
//        stopForeground(true);

    }

    public void setCurrentIndex(int currentIndex) {
        this.currentIndex = currentIndex;
    }

    public void setOnTrackChange(OnTrackAutoNext onTrackChange) {
        this.onTrackChange = onTrackChange;
    }

    private void autoNextMusic(){
        int index = (currentIndex + 1) % musicList.size();
        Music newTrack = musicList.get(index);

        // Phát bài mới
        playTrack(index);

        // Gửi thông báo đến Fragment qua listener
        if (onTrackChange != null) {
            onTrackChange.onNextMusic(newTrack);
        }
    }

    public void playTrack(int index) {
        // Kiểm tra nếu danh sách nhạc không rỗng và index hợp lệ
        if (musicList == null || musicList.isEmpty() || index < 0 || index >= musicList.size()) {
            return;
        }

        // Nếu có một MediaPlayer đang chạy, dừng và giải phóng nó
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            mediaPlayer.release(); //giải phóng bộ nhớ
        }

        // Thiết lập index hiện tại
        currentIndex = index;
        Music currentMusic = musicList.get(currentIndex);

        // Tạo MediaPlayer mới cho bài hát và bắt đầu phát
        mediaPlayer = MediaPlayer.create(this, currentMusic.getMusic());

        mediaPlayer.setOnCompletionListener(mp -> {
            autoNextMusic();
        });

        mediaPlayer.start(); // Phát bài hát mới
        shownNotifyMusic(); // hiển thị thông báo

    }

    public void pauseTrack() {
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            stopNotification(); // Hủy thông báo
        }
    }

    public void resumeTrack() {
        if (!mediaPlayer.isPlaying()) {
            mediaPlayer.start();
            shownNotifyMusic();
        }
    }

    public void nextTrack() {
        currentIndex = (currentIndex + 1) % musicList.size();
        playTrack(currentIndex);
    }

    public void prevTrack() {
        currentIndex = (currentIndex - 1 + musicList.size()) % musicList.size();
        playTrack(currentIndex);
    }

    public int getCurrentPosition() {
        return mediaPlayer.getCurrentPosition();
    }

    public int getDuration() {
        return mediaPlayer.getDuration();
    }

    public void seekTo(int position) {
        mediaPlayer.seekTo(position);
    }

    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }

    public void setMusicSource(List<Music> musicList) {
        this.musicList = musicList;
    }

    @SuppressLint("DefaultLocale")
    public String fomatTime(int milisecond) {
        int minutes = (milisecond / 1000) / 60;
        int seconds = (milisecond / 1000) % 60;
        return String.format("%02d : %02d", minutes, seconds);
    }

    public void release() {
        stopNotification();
        // Giải phóng MediaPlayer khi dịch vụ bị hủy
        if (mediaPlayer != null) {
            Log.d("MusicService", "Stop music");
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;  // Đặt mediaPlayer thành null để tránh tham chiếu không cần thiết
        }
    }
}

