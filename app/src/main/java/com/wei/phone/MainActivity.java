package com.wei.phone;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.widget.Button;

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

        btnPhone.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_DIAL)));
        btnTexts.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING)));
        btnCamera.setOnClickListener(v -> startActivity(new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)));
        btnMusic.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC)));
        btnGps.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q="))));
        btnGear.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_SETTINGS)));
    }
}
