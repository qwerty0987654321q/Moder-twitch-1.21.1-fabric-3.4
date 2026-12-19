package com.example.twitchmod;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** verdict: 1 = пропустить, 2 = удалить, 3 = таймаут, 4 = бан. Фразы лежат в twitchmod_phrases.tsv */
public record Messages(String text, int verdict, String reason) {
    public static final List<Messages> ALL = load();

    private static List<Messages> load() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                Messages.class.getResourceAsStream("/twitchmod_phrases.tsv"), StandardCharsets.UTF_8))) {
            return in.lines().filter(line -> !line.isBlank()).map(line -> line.split("\t", 3))
                    .map(p -> new Messages(p[2], Integer.parseInt(p[0]), p[1])).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
