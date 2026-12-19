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
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnPhone = findViewById(R.id.btnPhone);
        Button btnTexts = findViewById(R.id.btnTexts);
        Button btnCamera = findViewById(R.id.btnCamera);
        Button btnMusic = findViewById(R.id.btnMusic);
        Button btnGps = findViewById(R.id.btnGps);
        Button btnGear = findViewById(R.id.btnGear);

        btnPhone.setOnClickListener(v -> safeStart(new Intent(Intent.ACTION_DIAL)));
        btnTexts.setOnClickListener(v -> safeStart(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING)));
        btnCamera.setOnClickListener(v -> safeStart(new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)));
        btnMusic.setOnClickListener(v -> safeStart(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC)));
        btnGps.setOnClickListener(v -> safeStart(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q="))));
        btnGear.setOnClickListener(v -> safeStart(new Intent(Settings.ACTION_SETTINGS)));
    }

    private void safeStart(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No app found for this action", Toast.LENGTH_SHORT).show();
        }
    }
}
