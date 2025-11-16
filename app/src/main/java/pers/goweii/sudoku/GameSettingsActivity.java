package pers.goweii.sudoku;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

public class GameSettingsActivity extends AppCompatActivity {

    private static final String PREF_NAME = "sudoku_settings";
    private static final String KEY_DIFFICULTY = "difficulty";
    private static final String KEY_MUSIC = "music";
    private static final String KEY_SOUND = "sound";

    private RadioGroup rgDifficulty;
    private RadioButton rbEasy;
    private RadioButton rbMedium;
    private RadioButton rbHard;
    private CheckBox cbMusic;
    private CheckBox cbSound;
    private Button btnSave;
    private Button btnBack;

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_settings);

        initViews();
        initPreferences();
        loadSettings();
        initListeners();
    }

    private void initViews() {
        rgDifficulty = findViewById(R.id.rg_difficulty);
        rbEasy = findViewById(R.id.rb_easy);
        rbMedium = findViewById(R.id.rb_medium);
        rbHard = findViewById(R.id.rb_hard);
        cbMusic = findViewById(R.id.cb_music);
        cbSound = findViewById(R.id.cb_sound);
        btnSave = findViewById(R.id.btn_save);
        btnBack = findViewById(R.id.btn_back);
    }

    private void initPreferences() {
        preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
    }

    private void loadSettings() {
        // 加载难度设置
        int difficulty = preferences.getInt(KEY_DIFFICULTY, 1);
        switch (difficulty) {
            case 1:
                rbEasy.setChecked(true);
                break;
            case 2:
                rbMedium.setChecked(true);
                break;
            case 3:
                rbHard.setChecked(true);
                break;
        }

        // 加载音乐和音效设置
        boolean musicEnabled = preferences.getBoolean(KEY_MUSIC, true);
        boolean soundEnabled = preferences.getBoolean(KEY_SOUND, true);
        cbMusic.setChecked(musicEnabled);
        cbSound.setChecked(soundEnabled);
    }

    private void initListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSettings();
                finish();
            }
        });
    }

    private void saveSettings() {
        SharedPreferences.Editor editor = preferences.edit();

        // 保存难度设置
        int difficulty = 1;
        if (rbEasy.isChecked()) {
            difficulty = 1;
        } else if (rbMedium.isChecked()) {
            difficulty = 2;
        } else if (rbHard.isChecked()) {
            difficulty = 3;
        }
        editor.putInt(KEY_DIFFICULTY, difficulty);

        // 保存音乐和音效设置
        editor.putBoolean(KEY_MUSIC, cbMusic.isChecked());
        editor.putBoolean(KEY_SOUND, cbSound.isChecked());

        editor.apply();
    }
}
