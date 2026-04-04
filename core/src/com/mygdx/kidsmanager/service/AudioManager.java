package com.mygdx.kidsmanager.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Manages background music and random giggle sound effects.
 * Tracks are shuffled and played in sequence. Giggles fire at random intervals (30–90s),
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

    private static final String[] TRACK_FILES = {
        "music/bella.mp3",
        "music/tea_samovar.mp3",
        "music/paper_boats.mp3",
        "music/jasmine_after_rain.mp3",
        "music/summer_yard.mp3",
        "music/hidden_laughter_1.mp3",
        "music/tea_before_the_bazaar.mp3",
        "music/all_alone.mp3",
        "music/sunlight.mp3",
        "music/keepsake.mp3",
        "music/barefoot_fields.mp3",
        "music/hidden_laughter_2.mp3",
        "music/brown_skin.mp3",
        "music/crooked_angels.mp3",
        "music/bright_distance.mp3",
        "music/anima.mp3",
        "music/drifting_balloons.mp3",
        "music/nothing_at_all.mp3",
        "music/my_mind.mp3"
    };

    private final Sound[] giggles;
    private final Random random = new Random();

    private final List<Integer> playlist = new ArrayList<>();
    private int playlistIndex = 0;
    private Music currentTrack;

    private float giggleTimer;
    private float nextGiggleIn;
    private float duckTimer          = 0f;
    private float currentDuckDuration = 0f;

    public AudioManager() {
        // Build shuffled playlist
        for (int i = 0; i < TRACK_FILES.length; i++) playlist.add(i);
        Collections.shuffle(playlist, random);

        giggles = new Sound[] {
            Gdx.audio.newSound(Gdx.files.internal("giggle_7_secs.mp3")),
            Gdx.audio.newSound(Gdx.files.internal("giggle_10_secs.mp3")),
            Gdx.audio.newSound(Gdx.files.internal("insightful_giggle_10secs.mp3")),
            Gdx.audio.newSound(Gdx.files.internal("giggle_17_secs.mp3"))
        };

        giggleTimer  = 0f;
        nextGiggleIn = randomInterval();

        playTrack(0);
    }

    private void playTrack(int index) {
        if (currentTrack != null) {
            currentTrack.stop();
            currentTrack.dispose();
        }
        playlistIndex = index;
        String file = TRACK_FILES[playlist.get(playlistIndex)];
        currentTrack = Gdx.audio.newMusic(Gdx.files.internal(file));
        currentTrack.setVolume(duckTimer > 0 ? MUSIC_DUCK_VOLUME : MUSIC_VOLUME);
        currentTrack.setLooping(false);
        int nextIndex = playlistIndex + 1;
        if (nextIndex >= playlist.size()) {
            Collections.shuffle(playlist, random);
            nextIndex = 0;
        }
        final int next = nextIndex;
        currentTrack.setOnCompletionListener(m -> playTrack(next));
        currentTrack.play();
    }

    /** Call every frame with real delta (not scaled). */
    public void update(float delta) {
        giggleTimer += delta;

        if (duckTimer > 0) {
            duckTimer -= delta;
            if (duckTimer <= 0) {
                duckTimer = 0f;
                currentTrack.setVolume(MUSIC_VOLUME);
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
        currentTrack.setVolume(MUSIC_DUCK_VOLUME);
    }

    private float randomInterval() {
        return GIGGLE_MIN_INTERVAL + random.nextFloat() * (GIGGLE_MAX_INTERVAL - GIGGLE_MIN_INTERVAL);
    }

    public void dispose() {
        if (currentTrack != null) {
            currentTrack.stop();
            currentTrack.dispose();
        }
        for (Sound s : giggles) s.dispose();
    }
}
