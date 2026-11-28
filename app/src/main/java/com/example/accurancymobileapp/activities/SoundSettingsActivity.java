package com.example.accurancymobileapp.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.accurancymobileapp.R;
import com.example.accurancymobileapp.utils.AppSounds;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;

/** Perfil > Sons: turns the app sounds on or off, sets their volume and chooses what plays. */
public class SoundSettingsActivity extends AppCompatActivity {

    private MaterialSwitch switchEnabled, switchRoulette, switchNotifications;
    private Slider slider;
    private TextView tvEnabled, tvVolume;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sound_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.soundsRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        AppSounds.preload(this);

        switchEnabled = findViewById(R.id.switchSoundsEnabled);
        switchRoulette = findViewById(R.id.switchSoundsRoulette);
        switchNotifications = findViewById(R.id.switchSoundsNotifications);
        slider = findViewById(R.id.sliderSoundsVolume);
        tvEnabled = findViewById(R.id.tvSoundsEnabled);
        tvVolume = findViewById(R.id.tvSoundsVolume);

        switchEnabled.setChecked(AppSounds.isEnabled(this));
        switchRoulette.setChecked(AppSounds.isRouletteOn(this));
        switchNotifications.setChecked(AppSounds.isNotificationsOn(this));
        slider.setValue(Math.round(AppSounds.getVolume(this) / 5f) * 5f);
        refresh();

        switchEnabled.setOnCheckedChangeListener((b, on) -> {
            AppSounds.setEnabled(this, on);
            refresh();
        });
        switchRoulette.setOnCheckedChangeListener((b, on) -> AppSounds.setRouletteOn(this, on));
        switchNotifications.setOnCheckedChangeListener((b, on) -> AppSounds.setNotificationsOn(this, on));
        findViewById(R.id.rowSoundsEnabled).setOnClickListener(v -> switchEnabled.toggle());

        slider.addOnChangeListener((s, value, fromUser) -> {
            AppSounds.setVolume(this, Math.round(value));
            refresh();
        });
        slider.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override public void onStartTrackingTouch(@NonNull Slider s) { }

            @Override
            public void onStopTrackingTouch(@NonNull Slider s) {
                // A sample at the new volume.
                AppSounds.playPreview(SoundSettingsActivity.this, AppSounds.Sound.NOTIFICATION);
            }
        });

        findViewById(R.id.btnPreviewWin).setOnClickListener(
                v -> AppSounds.playPreview(this, AppSounds.Sound.ROULETTE_WIN));
        findViewById(R.id.btnPreviewLose).setOnClickListener(
                v -> AppSounds.playPreview(this, AppSounds.Sound.ROULETTE_LOSE));
        findViewById(R.id.btnPreviewNotification).setOnClickListener(
                v -> AppSounds.playPreview(this, AppSounds.Sound.NOTIFICATION));
        findViewById(R.id.btnSoundsBack).setOnClickListener(v -> finish());
    }

    private void refresh() {
        boolean on = switchEnabled.isChecked();
        tvEnabled.setText(on ? "Ligados" : "Desligados");
        int volume = Math.round(slider.getValue());
        tvVolume.setText(volume + "%");
        slider.setEnabled(on);
        switchRoulette.setEnabled(on);
        switchNotifications.setEnabled(on);
        float alpha = on ? 1f : 0.45f;
        findViewById(R.id.rowSoundsRoulette).setAlpha(alpha);
        findViewById(R.id.rowSoundsNotifications).setAlpha(alpha);
        slider.setAlpha(alpha);
    }
}
