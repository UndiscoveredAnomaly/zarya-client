package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.ReactorConstants;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class TerminalLog {
    private static final String PATH = "/assets/zarya/text/datum_terminal.txt";
    private static final int HEADER_FIRST = 2;
    private static final int HEADER_LAST = 13;

    private static final double LOG_START = 455880.000;
    private static final double GEN_FAIL = 455921.346;
    private static final double COLLAPSE = 455952.501;
    private static final double GEN_FAIL_AT = dev.mirny.zarya.common.ReactorConstants.P4_GENERATORS_FAIL_AT;
    private static final double COLLAPSE_AT = dev.mirny.zarya.common.ReactorConstants.P4_COLLAPSE_AT;

    private static final Pattern STAMP = Pattern.compile("^\\[(\\d{6}\\.\\d{3})]");

    private static String[] raw;
    private static Entry[] session;

    private TerminalLog() {
    }

    record Entry(String text, double at) {
    }

    static synchronized String[] raw() {
        if (raw == null) raw = load();
        return raw;
    }

    static String[] header() {
        String[] all = raw();
        if (all.length < HEADER_LAST) return new String[]{"datum@DATUM-0007"};
        String[] out = new String[HEADER_LAST - HEADER_FIRST];
        System.arraycopy(all, HEADER_FIRST, out, 0, out.length);
        return out;
    }

    static synchronized Entry[] session() {
        if (session == null) session = buildSession();
        return session;
    }

    static double lastTime() {
        Entry[] all = session();
        return all.length == 0 ? 0 : all[all.length - 1].at();
    }

    private static Entry[] buildSession() {
        String[] all = raw();
        List<Entry> out = new ArrayList<>();
        double at = 0;
        for (int i = 0; i < all.length; i++) {
            int lineNumber = i + 1;
            if (i >= HEADER_FIRST && i < HEADER_LAST) continue;
            String line = all[i];
            double explicit = lineTime(line, lineNumber);
            if (explicit >= 0) at = explicit;
            out.add(new Entry(line, at));
        }
        return out.toArray(Entry[]::new);
    }

    private static double lineTime(String line, int lineNumber) {
        if (lineNumber <= 100) {
            double manual = headTime(lineNumber);
            return manual < 0 ? -1 : manual;
        }
        Matcher matcher = STAMP.matcher(line);
        if (!matcher.find()) return -1;
        return calibrate(Double.parseDouble(matcher.group(1)));
    }

    private static double calibrate(double stamp) {
        if (stamp <= GEN_FAIL) {
            return (stamp - LOG_START) * GEN_FAIL_AT / (GEN_FAIL - LOG_START);
        }
        if (stamp <= COLLAPSE) {
            return GEN_FAIL_AT + (stamp - GEN_FAIL) * (COLLAPSE_AT - GEN_FAIL_AT) / (COLLAPSE - GEN_FAIL);
        }
        return COLLAPSE_AT + (stamp - COLLAPSE);
    }

    private static double headTime(int line) {
        return switch (line) {
            case 1 -> 0.0;
            case 15 -> 1.0;
            case 16 -> 1.2;
            case 17 -> 1.6;
            case 18 -> 1.8;
            case 19 -> 2.2;
            case 20 -> 2.4;
            case 22 -> 3.0;
            case 23 -> 3.2;
            case 25 -> 4.0;
            case 26 -> 4.6;
            case 28 -> 5.5;
            case 29 -> 6.0;
            case 30 -> 6.6;
            case 31 -> 7.2;
            case 32 -> 7.8;
            case 33 -> 8.4;
            case 34 -> 9.6;
            case 35 -> 10.8;
            case 36 -> 12.0;
            case 37 -> 12.6;
            case 38 -> 13.2;
            case 39 -> 13.8;
            case 40 -> 14.4;
            case 41 -> 15.0;
            case 42 -> 15.6;
            case 43 -> 16.2;
            case 44 -> 17.0;
            case 46 -> 18.0;
            case 47 -> 18.5;
            case 49 -> 20.0;
            case 50 -> 20.5;
            case 52 -> 21.5;
            case 53 -> 22.0;
            case 55 -> 23.0;
            case 56 -> 23.4;
            case 58 -> 24.5;
            case 59 -> 24.9;
            case 60 -> 25.3;
            case 61 -> 25.7;
            case 62 -> 26.1;
            case 63 -> 26.5;
            case 65 -> 27.8;
            case 66 -> 28.2;
            case 68 -> 28.8;
            case 69 -> 29.2;
            case 70 -> 29.6;
            case 71 -> 30.0;
            case 72 -> 30.4;
            case 73 -> 30.8;
            case 74 -> 31.2;
            case 75 -> 31.6;
            case 76 -> 32.0;
            case 77 -> 32.4;
            case 78 -> 32.8;
            case 79 -> 33.2;
            case 80 -> 33.6;
            case 82 -> 34.4;
            case 83 -> 34.8;
            case 85 -> 35.4;
            case 86 -> 35.8;
            case 88 -> 36.4;
            case 89 -> 36.8;
            case 90 -> 37.2;
            case 92 -> 37.8;
            case 93 -> 38.2;
            case 94 -> 38.6;
            case 95 -> 39.0;
            case 97 -> 39.3;
            case 98 -> 39.5;
            case 99 -> 39.7;
            case 100 -> 39.9;
            default -> -1;
        };
    }

    private static String[] load() {
        try (InputStream in = TerminalLog.class.getResourceAsStream(PATH)) {
            if (in == null) return new String[]{"graphics driver failure; booting into shell"};
            String[] lines = new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R", -1);
            int end = lines.length;
            while (end > 0 && lines[end - 1].isEmpty()) end--;
            return end == lines.length ? lines : java.util.Arrays.copyOf(lines, end);
        } catch (IOException e) {
            return new String[]{"graphics driver failure; booting into shell"};
        }
    }
}
