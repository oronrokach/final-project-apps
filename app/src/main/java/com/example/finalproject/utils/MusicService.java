package com.example.finalproject.utils;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;

import androidx.annotation.Nullable;

import com.example.finalproject.R;

public class MusicService extends Service {
    // The object that handles playing the audio file
    MediaPlayer mediaPlayer;

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        // We don't need to bind this service to an activity, so we return null
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // 1. Create the player with your music file (from the 'raw' folder)
        mediaPlayer = MediaPlayer.create(this, R.raw.oferlevi);

        // 2. Start playing the music
        mediaPlayer.start();

        // Tells the system to keep the service running until we stop it
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public boolean stopService(Intent name) {
        return super.stopService(name);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // This runs when the service is stopped (e.g., from the Settings switch)
        if (mediaPlayer != null) {
            mediaPlayer.stop();    // Stop the music
            mediaPlayer.release(); // Free up memory
            mediaPlayer = null;    // Clear the object
        }
    }
}

