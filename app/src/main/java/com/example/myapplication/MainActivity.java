package com.example.myapplication;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import android.os.Environment;
import java.io.File;



public class MainActivity extends AppCompatActivity {

    // Компоненты UI
    private ImageButton playPauseButton, prevButton, nextButton, loopButton;
    private SeekBar seekBar;
    private TextView currentTimeText, totalTimeText, trackNameText;
    private ImageView trackImage, backgroundImage;

    // Медиа компоненты
    private MediaPlayer mediaPlayer;
    private Handler progressHandler = new Handler();

    // Состояние плеера
    private boolean isPlaying = false;
    private boolean isLooping = false;
    private int currentTrackIndex = 0;

    // Обработчик эффектов изображений
    private AudioPlayerEffects imageProcessor;

    // Данные аудио
    private Track[] TRACKS;

    // Класс для представления аудио
    private static class Track {
        String name, filePath;
        int imageResource;

        Track(String name, String filePath, int imageResource) {
            this.name = name;
            this.filePath = filePath;
            this.imageResource = imageResource;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        requestPermissionsIfNeeded();
        initializeTracks();
        initializeImageProcessor();
        initializeViews();
        setupListeners();
        loadTrack(currentTrackIndex);
    }

    // Метод для запроса разрешений
    private void requestPermissionsIfNeeded() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(new String[]{android.Manifest.permission.READ_MEDIA_AUDIO}, 1);
        } else {
            requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, 1);
        }
    }

    // Метод для инициализации треков
    private void initializeTracks() {
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);

        TRACKS = new Track[]{
                new Track("Kept - Crystal Castles",
                        new File(downloadsDir, "kept.mp3").getAbsolutePath(),
                        R.drawable.cc1),
                new Track("0% Angel - Mr.Kitty",
                        new File(downloadsDir, "angel.mp3").getAbsolutePath(),
                        R.drawable.kitty1),
                new Track("Baptism - Crystal Castles",
                        new File(downloadsDir, "baptism.mp3").getAbsolutePath(),
                        R.drawable.cc2),
                new Track("After Dark - Mr.Kitty",
                        new File(downloadsDir, "afterdark.mp3").getAbsolutePath(),
                        R.drawable.kitty2)
        };
    }

    // Вызов класса с эффектами
    private void initializeImageProcessor() {
        imageProcessor = new AudioPlayerEffects(this, 0.3f, 1800, 200);
    }

    // Инициализация View компонентов
    private void initializeViews() {
        playPauseButton = findViewById(R.id.playPauseButton);
        prevButton = findViewById(R.id.prevButton);
        nextButton = findViewById(R.id.nextButton);
        loopButton = findViewById(R.id.loopButton);
        seekBar = findViewById(R.id.seekBar);
        currentTimeText = findViewById(R.id.currentTime);
        totalTimeText = findViewById(R.id.totalTime);
        trackNameText = findViewById(R.id.trackName);
        trackImage = findViewById(R.id.trackImage);
        backgroundImage = findViewById(R.id.backgroundImage);
    }

    // Обработка при взаимодействии пользователя
    private void setupListeners() {
        // Обработчики кнопок
        playPauseButton.setOnClickListener(v -> togglePlayPause());
        prevButton.setOnClickListener(v -> playPreviousTrack());
        nextButton.setOnClickListener(v -> playNextTrack());
        loopButton.setOnClickListener(v -> toggleLooping());

        // Обработчик перемотки
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) mediaPlayer.seekTo(progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    // Загрузка и подготовка трека по индексу
    private void loadTrack(int trackIndex) {
        releaseMediaPlayer();
        currentTrackIndex = trackIndex;
        Track track = TRACKS[trackIndex];

        trackNameText.setText(track.name);
        applyImageEffects(track.imageResource);
        initializeMediaPlayer(track);
    }

    // Применение эффектов к изображениям через отдельный класс
    private void applyImageEffects(int imageResource) {
        AudioPlayerEffects.ProcessedImages images = imageProcessor.applyEffects(imageResource);
        if (images != null) {
            trackImage.setImageBitmap(images.roundedImage);
            backgroundImage.setImageBitmap(images.blurredBackground);
            backgroundImage.setAlpha(images.backgroundAlpha);
        }
    }

    // Инициализация MediaPlayer для воспроизведения трека
    private void initializeMediaPlayer(Track track) {
        try {
            setupMediaPlayer();

            // ИСПОЛЬЗУЕМ ПРЯМОЙ ПУТЬ
            mediaPlayer.setDataSource(track.filePath);

            setupMediaListeners();
            mediaPlayer.prepareAsync();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Настройка MediaPlayer
    private void setupMediaPlayer() {
        releaseMediaPlayer();
        mediaPlayer = new MediaPlayer();
    }

    // Настройка обработчиков событий MediaPlayer
    private void setupMediaListeners() {
        mediaPlayer.setOnCompletionListener(mp -> handleTrackCompletion());
        mediaPlayer.setOnPreparedListener(mp -> onMediaPrepared());
        mediaPlayer.setOnErrorListener((mp, what, extra) -> true);
    }

    // Обработка завершения воспроизведения трека
    private void handleTrackCompletion() {
        if (isLooping) {
            mediaPlayer.seekTo(0);
            mediaPlayer.start();
        } else {
            playNextTrack();
        }
    }

    // Действия при подготовке медиа
    private void onMediaPrepared() {
        seekBar.setMax(mediaPlayer.getDuration());
        totalTimeText.setText(formatTime(mediaPlayer.getDuration()));
        if (isPlaying) startPlayback();
    }

    // Переключение между воспроизведением и паузой
    private void togglePlayPause() {
        if (isPlaying) {
            pausePlayback();
        } else {
            startPlayback();
        }
    }

    // Начало воспроизведения
    private void startPlayback() {
        if (mediaPlayer != null) {
            mediaPlayer.start();
            isPlaying = true;
            updatePlayPauseButton();
            startProgressUpdates();
        }
    }

    // Приостановка воспроизведения
    private void pausePlayback() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
            isPlaying = false;
            updatePlayPauseButton();
            stopProgressUpdates();
        }
    }

    // Обновление иконки кнопки Play/Pause
    private void updatePlayPauseButton() {
        playPauseButton.setImageResource(isPlaying ?
                android.R.drawable.ic_media_pause :
                android.R.drawable.ic_media_play);
    }

    // Воспроизведение предыдущего трека
    private void playPreviousTrack() {
        int previousIndex = (currentTrackIndex - 1 + TRACKS.length) % TRACKS.length;
        loadTrack(previousIndex);
    }

    // Воспроизведение следующего трека
    private void playNextTrack() {
        int nextIndex = (currentTrackIndex + 1) % TRACKS.length;
        loadTrack(nextIndex);
    }

    // Переключение режима зацикливания
    private void toggleLooping() {
        isLooping = !isLooping;
        loopButton.setImageResource(isLooping ? R.drawable.ic_repeat : R.drawable.ic_repeat_off);
        if (mediaPlayer != null) mediaPlayer.setLooping(isLooping);
    }

    // Запуск обновления прогресса воспроизведения
    private void startProgressUpdates() {
        progressHandler.post(progressUpdater);
    }

    // Остановка обновления прогресса воспроизведения
    private void stopProgressUpdates() {
        progressHandler.removeCallbacks(progressUpdater);
    }

    // Runnable для обновления прогресса воспроизведения
    private final Runnable progressUpdater = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && isPlaying) {
                int position = mediaPlayer.getCurrentPosition();
                seekBar.setProgress(position);
                currentTimeText.setText(formatTime(position));
            }
            progressHandler.postDelayed(this, 100);
        }
    };

    // Форматирование времени в формат мм:сс
    private String formatTime(int milliseconds) {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(milliseconds) -
                TimeUnit.MINUTES.toSeconds(minutes);
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    // Освобождение ресурсов MediaPlayer
    private void releaseMediaPlayer() {
        if (mediaPlayer != null) {
            stopProgressUpdates();
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releaseMediaPlayer();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isPlaying) pausePlayback();
    }
}