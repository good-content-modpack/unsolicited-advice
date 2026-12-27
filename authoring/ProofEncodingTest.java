package com.goodcontent.advice;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class ProofEncodingTest {
    @Test void htmlIsUtf8EvenWhenTheRedirectedStreamUsesAscii() {
        var bytes = new ByteArrayOutputStream();
        var redirected = new PrintStream(bytes, false, StandardCharsets.US_ASCII);
        Proof.write(new String[0], redirected);
        String html = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(html.contains("<meta charset=utf-8>"));
        assertTrue(html.contains("Unsolicited Advice — Printer's proof"));
        assertTrue(html.contains("proof · 100 cases"));
        assertFalse(html.contains("\uFFFD"));
    }

    @Test void referralsRetainTheSameTabSeparatedShape() {
        var bytes = new ByteArrayOutputStream();
        Proof.write(new String[]{"--referrals"}, bytes);
        var rows = bytes.toString(StandardCharsets.UTF_8).lines().toList();
        assertEquals(60, rows.size());
        assertTrue(rows.stream().allMatch(row -> row.split("\t").length == 5));
    }
}
