package com.karthik.littleblueshiva;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(32, 40, 32, 40);
        root.setBackgroundColor(0xFF071B35);
        TextView title = new TextView(this);
        title.setText("🔱  LITTLE BLUE SHIVA");
        title.setTextColor(0xFFFFFFFF); title.setTextSize(25); title.setGravity(Gravity.CENTER);
        TextView sub = new TextView(this);
        sub.setText("A glossy Himalayan live wallpaper\n\nTilt • Tap • Shake • Swipe\n\nShake your phone to send the trishul spinning,\nthen watch it return with a blue energy impact.");
        sub.setTextColor(0xFFD9EDFF); sub.setTextSize(16); sub.setGravity(Gravity.CENTER); sub.setPadding(0,28,0,34);
        Button apply = new Button(this); apply.setText("Preview & set live wallpaper");
        apply.setOnClickListener(v -> {
            Intent i = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
            i.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    new ComponentName(this, ShivaWallpaperService.class));
            try { startActivity(i); } catch (Exception e) {
                startActivity(new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER));
            }
        });
        TextView note = new TextView(this);
        note.setText("Tip: enable touch interaction in the wallpaper preview.\nShake gently; the effect is intentionally throttled.");
        note.setTextColor(0xFF9AB9D6); note.setTextSize(12); note.setGravity(Gravity.CENTER); note.setPadding(0,24,0,0);
        root.addView(title); root.addView(sub); root.addView(apply); root.addView(note);
        setContentView(root);
    }
}
