package com.goodcontent.advice;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

final class ActionItems {
    static boolean due(boolean issued, long lastGeneration, long generation) {
        return !issued || generation > lastGeneration;
    }

    static List<String> draw(Random random) throws IOException {
        var lines = new ArrayList<>(catalogue());
        Collections.shuffle(lines, random);
        return List.copyOf(lines.subList(0, 7));
    }

    static List<String> catalogue() throws IOException {
        try (var stream = ActionItems.class.getResourceAsStream("/outstanding-action-items.txt")) {
            if (stream == null) throw new IOException("Missing clipboard copy");
            var lines = new String(stream.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
            if (lines.size() != 100 || lines.stream().anyMatch(String::isBlank) || lines.stream().distinct().count() != 100)
                throw new IOException("Expected 100 distinct clipboard entries");
            return lines;
        }
    }
}
