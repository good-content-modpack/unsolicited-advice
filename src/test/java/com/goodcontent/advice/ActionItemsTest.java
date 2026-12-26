package com.goodcontent.advice;

import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.util.HashSet;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class ActionItemsTest {
    @Test void independentDrawsCoverThePoolWithoutRepeatingWithinAPage() throws IOException {
        var random = new Random(185);
        var seen = new HashSet<String>();
        var pages = new HashSet<java.util.List<String>>();
        for (int i = 0; i < 256; i++) {
            var page = ActionItems.draw(random);
            assertEquals(7, page.size());
            assertEquals(7, new HashSet<>(page).size());
            assertTrue(pages.add(page));
            seen.addAll(page);
        }
        assertEquals(100, seen.size());
        assertTrue(seen.contains("Eliminate this paperwork. Retain the clipboard."));
    }

    @Test void evenTheTallestSevenEntriesFitOneEditablePage() throws IOException {
        // Create 6.0.8 ClipboardScreen: wraps plain text at 150 px, 9 px/line + 3 per entry.
        // Conservative upper bound for the ordinary Minecraft ASCII glyphs in this copy.
        int height = ActionItems.catalogue().stream().mapToInt(line -> {
            int lines = 1, width = 0;
            for (String word : line.split(" ")) {
                assertTrue(word.matches("[A-Za-z0-9.,':-]+"), word);
                int pixels = word.chars().map(c -> switch (c) {
                    case 'i', '.', ',', ':', '\'' -> 2;
                    case 'l' -> 3;
                    case 'I', 't' -> 4;
                    case 'f', 'k' -> 5;
                    default -> 6;
                }).sum();
                assertTrue(pixels <= 150, word);
                if (width + pixels > 150) { lines++; width = 0; }
                width += pixels + 4;
            }
            return lines * 9 + 3;
        }).sorted().skip(93).sum();
        assertTrue(height < 185, "Page too tall: " + height);
    }
}
