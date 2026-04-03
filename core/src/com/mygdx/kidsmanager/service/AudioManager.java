package com.mygdx.kidsmanager.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

import java.util.Random;

/**
 * Manages background music and random giggle sound effects.
 * Iran Jazz plays continuously. Giggles fire at random intervals (30–90s),
 * ducking the music volume while they play, then restoring it.
 */
public class AudioManager {

    private static final float MUSIC_VOLUME      = 0.6f;
    private static final float MUSIC_DUCK_VOLUME = 0.15f;

    // Giggle interval range in real-world seconds
    private static final float GIGGLE_MIN_INTERVAL = 30f;
    private static final float GIGGLE_MAX_INTERVAL = 90f;

    // How long each giggle file plays (rough estimate — we just duck for this long)
    private static final float[] GIGGLE_DURATIONS = { 7f, 10f, 10f, 17f };

    private final Music music;
    private final Sound[] giggles;
    private final Random random = new Random();

    private float giggleTimer;
    private float nextGiggleIn;
    private float duckTimer   = 0f;   // >0 means we are ducking
    private float currentDuckDuration = 0f;

    public AudioManager() {
        music = Gdx.audio.newMusic(Gdx.files.internal("Iran_jazz.mp3"));
        music.setLooping(true);
        music.setVolume(MUSIC_VOLUME);
        music.play();

        giggles = new Sound[] {
            Gdx.audio.newSound(Gdx.files.internal("giggle_7_secs.mp3")),
            Gdx.audio.newSound(Gdx.files.internal("giggle_10_secs.mp3")),
            Gdx.audio.newSound(Gdx.files.internal("insightful_giggle_10secs.mp3")),
            Gdx.audio.newSound(Gdx.files.internal("giggle_17_secs.mp3"))
        };

        giggleTimer  = 0f;
        nextGiggleIn = randomInterval();
    }

    /** Call every frame with real delta (not scaled). */
    public void update(float delta) {
        giggleTimer += delta;

        if (duckTimer > 0) {
            duckTimer -= delta;
            if (duckTimer <= 0) {
                // Duck finished — restore music
                music.setVolume(MUSIC_VOLUME);
                duckTimer = 0f;
            }
        }

        if (giggleTimer >= nextGiggleIn && duckTimer <= 0) {
            playGiggle();
            giggleTimer  = 0f;
            nextGiggleIn = randomInterval();
        }
    }

    private void playGiggle() {
        int idx = random.nextInt(giggles.length);
        giggles[idx].play(1f);
        currentDuckDuration = GIGGLE_DURATIONS[idx];
        duckTimer           = currentDuckDuration;
        music.setVolume(MUSIC_DUCK_VOLUME);
    }

    private float randomInterval() {
        return GIGGLE_MIN_INTERVAL + random.nextFloat() * (GIGGLE_MAX_INTERVAL - GIGGLE_MIN_INTERVAL);
    }

    public void dispose() {
        music.stop();
        music.dispose();
        for (Sound s : giggles) s.dispose();
    }
}
