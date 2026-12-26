package com.borsik.client.audio;

import com.borsik.client.BorsikClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class MusicManager {
    private final Path musicDir;
    private final List<Path> playlist = new ArrayList<>();
    private int currentIndex = 0;
    private boolean playing = false;
    private float volume = 0.35f;

    public MusicManager(Path musicDir) {
        this.musicDir = musicDir;
    }

    public void scanTracks() {
        playlist.clear();
        try {
            Files.createDirectories(musicDir);
            Path manifest = musicDir.resolve("playlist.music");
            if (!Files.exists(manifest)) {
                Files.writeString(
                        manifest,
                        "# Borsik Client playlist (.music)\n# Add ogg/wav/mp3 filenames one per line\n",
                        StandardCharsets.UTF_8
                );
            }
            try (var stream = Files.list(musicDir)) {
                stream.filter(Files::isRegularFile)
                        .filter(p -> {
                            String name = p.getFileName().toString().toLowerCase();
                            return name.endsWith(".ogg") || name.endsWith(".wav") || name.endsWith(".mp3");
                        })
                        .sorted()
                        .forEach(playlist::add);
            }
            if (currentIndex >= playlist.size()) {
                currentIndex = 0;
            }
        } catch (IOException e) {
            BorsikClient.LOGGER.error("Failed to scan music directory", e);
        }
    }

    public void togglePlay() {
        if (!playlist.isEmpty()) {
            playing = !playing;
        }
    }

    public void nextTrack() {
        if (!playlist.isEmpty()) {
            currentIndex = (currentIndex + 1) % playlist.size();
        }
    }

    public void tick() {
        if (!playing || playlist.isEmpty()) {
            return;
        }
        // OpenAL / SoundEngine stream hook keyingi bosqichda ulanadi.
    }

    public String getCurrentTrackName() {
        if (playlist.isEmpty()) {
            return "No tracks (.music)";
        }
        return playlist.get(currentIndex).getFileName().toString();
    }

    public boolean isPlaying() {
        return playing;
    }

    public float getVolume() {
        return volume;
    }

    public void setVolume(float volume) {
        this.volume = Math.max(0.0f, Math.min(1.0f, volume));
    }
}
