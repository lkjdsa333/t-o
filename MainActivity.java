package com.example.zmianatla;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.ColorUtils;

public class MainActivity extends AppCompatActivity {

    int[] images = {  R.drawable.tlo1, R.drawable.tlo2 , R.drawable.tlo3 };
    int[] colors = {R.color.text_color , R.color.text_opt2,  R.color.text_opt3 };
    int[] styles = { Typeface.NORMAL , Typeface.BOLD, Typeface.ITALIC,  Typeface.BOLD_ITALIC  };
    String[] texts;

    int imageIndex = 0;
    int textIndex = 0;
    int colorIndex = 0;
    int textAlphaPercent = 100;

    TextView tvText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ImageView bgImage = findViewById(R.id.bgImage);
        LinearLayout panel = findViewById(R.id.panel);
        tvText = findViewById(R.id.tvText);
        SwitchCompat switchNight = findViewById(R.id.switchNight);
        TextView tvAlphaLabel = findViewById(R.id.tvAlphaLabel);
        SeekBar seekAlpha = findViewById(R.id.seekAlpha);
        TextView tvAlphaLayout = findViewById(R.id.tvAlphaLayout);
        SeekBar seekAlphaL = findViewById(R.id.seekAlphaL);

        texts = getResources().getStringArray(R.array.texts);

        SharedPreferences prefs = getSharedPreferences("dane", MODE_PRIVATE);
        colorIndex = prefs.getInt("colorIndex", 0);

        bgImage.setImageResource(images[imageIndex]);
        tvText.setText(texts[textIndex]);
        tvText.setTypeface(null, Typeface.NORMAL);
        applyTextColor();

        int nightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switchNight.setChecked(nightMode == Configuration.UI_MODE_NIGHT_YES);

        findViewById(R.id.btnChangeText).setOnClickListener(v -> {
            textIndex = (textIndex + 1) % texts.length;
            tvText.setText(texts[textIndex]);
            tvText.setTypeface(null, styles[textIndex % styles.length]);
        });

        findViewById(R.id.btnChangeColor).setOnClickListener(v -> {
            colorIndex = (colorIndex + 1) % colors.length;
            prefs.edit().putInt("colorIndex", colorIndex).apply();
            applyTextColor();
        });

        findViewById(R.id.btnChangeBg).setOnClickListener(v -> {
            imageIndex = (imageIndex + 1) % images.length;
            bgImage.setImageResource(images[imageIndex]);
        });

        switchNight.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        seekAlpha.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textAlphaPercent = progress;
                tvAlphaLabel.setText("Przezroczystość tekstu: " + progress + "%");
                applyTextColor();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekAlphaL.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int kolor = getColor(R.color.card_bg);
                int alpha = Color.alpha(kolor) * progress / 100;
                panel.setBackgroundColor(ColorUtils.setAlphaComponent(kolor, alpha));
                tvAlphaLayout.setText("Przezroczystość tła panelu: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    void applyTextColor() {
        int kolor = getColor(colors[colorIndex]);
        int alpha = textAlphaPercent * 255 / 100;
        tvText.setTextColor(ColorUtils.setAlphaComponent(kolor, alpha));
    }
}