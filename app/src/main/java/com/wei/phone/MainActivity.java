package com.wei.phone;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends Activity {
    private AudioEngine audioEngine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        audioEngine = new AudioEngine(this);

        Button btnPhone = findViewById(R.id.btnPhone);
        Button btnTexts = findViewById(R.id.btnTexts);
        Button btnCamera = findViewById(R.id.btnCamera);
        Button btnMusic = findViewById(R.id.btnMusic);
        Button btnGps = findViewById(R.id.btnGps);
        Button btnGear = findViewById(R.id.btnGear);

        btnPhone.setOnClickListener(v -> {
            audioEngine.playLaunch();
            safeStart(new Intent(Intent.ACTION_DIAL));
        });
        btnTexts.setOnClickListener(v -> {
            audioEngine.playClick();
            safeStart(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING));
        });
        btnCamera.setOnClickListener(v -> {
            audioEngine.playLaunch();
            safeStart(new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA));
        });
        btnMusic.setOnClickListener(v -> {
            audioEngine.playLaunch();
            safeStart(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC));
        });
        btnGps.setOnClickListener(v -> {
            audioEngine.playClick();
            safeStart(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=")));
        });
        btnGear.setOnClickListener(v -> {
            audioEngine.playClick();
            safeStart(new Intent(Settings.ACTION_SETTINGS));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (audioEngine != null) {
            audioEngine.setMuted(false);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (audioEngine != null) {
            audioEngine.setMuted(true);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (audioEngine != null) {
            audioEngine.release();
            audioEngine = null;
        }
    }

    private void safeStart(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No app found for this action", Toast.LENGTH_SHORT).show();
        }
    }
}
