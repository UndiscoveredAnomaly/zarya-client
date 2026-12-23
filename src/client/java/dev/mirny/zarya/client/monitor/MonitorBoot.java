package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.block.MiniMonitorSize;
import dev.mirny.zarya.block.MonitorKind;
import dev.mirny.zarya.common.ReactorConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntToDoubleFunction;

final class MonitorBoot {
    private static final int BLACK = 0xFF010305;
    private static final int TEXT = 0xFF9BE8B6;
    private static final int STAMP = 0xFF3E6B52;
    private static final int OK = 0xFF5CE08A;
    private static final int WARN = 0xFFFFB347;
    private static final int BAD = 0xFFFF5A4D;
    private static final int HEAD = 0xFFE8EEF4;

    private static final float SCALE = 1.25F;
    private static final float LINE = 12.5F;
    private static final float LEFT = 14;
    private static final float RIGHT_EDGE = 12;
    private static final float TOP = 10;
    private static final float STAMP_WIDTH = 58;
    private static final float MINI_SCALE = 1F;
    private static final float SMALL_SCALE = 0.6F;
    private static final float MINI_LINE = 10.5F;
    private static final float MINI_STAMP_WIDTH = 46;
    private static final double HOLD = 0.9;

    record Line(String text, String status, int color, int statusColor) {
    }

    private static final List<Line>[] LOGS = buildLogs(false);
    private static final List<Line>[] EMERGENCY_LOGS = buildLogs(true);
    private static final List<Line> MINI_LOG = miniLog(false);
    private static final List<Line> MINI_EMERGENCY_LOG = miniLog(true);
    private static final List<Line> SMALL_LOG = smallLog(false);
    private static final List<Line> SMALL_EMERGENCY_LOG = smallLog(true);
    private static final List<Line> TINY_LOG = tinyLog(false);
    private static final List<Line> TINY_EMERGENCY_LOG = tinyLog(true);
    private static final List<Line> MAINFRAME_LOG = mainframeLog();

    private MonitorBoot() {
    }

    static void draw(Canvas c, MonitorKind kind, float age, boolean emergency) {
        drawLog(c, (emergency ? EMERGENCY_LOGS : LOGS)[kind.ordinal()], age, MonitorScreens.W, MonitorScreens.H,
                SCALE, LINE, STAMP_WIDTH, true);
    }

    static void drawMini(Canvas c, MiniMonitorSize size, float age, boolean emergency, int w, int h) {
        switch (size) {
            case W3H2 -> drawLog(c, emergency ? MINI_EMERGENCY_LOG : MINI_LOG, age, w, h, MINI_SCALE, MINI_LINE,
                    MINI_STAMP_WIDTH, true);
            case W3H1 -> drawLog(c, emergency ? MINI_EMERGENCY_LOG : MINI_LOG, age, w, h, MINI_SCALE, MINI_LINE,
                    MINI_STAMP_WIDTH, true);
            case W2H1 -> drawLog(c, emergency ? SMALL_EMERGENCY_LOG : SMALL_LOG, age, w, h, MINI_SCALE, MINI_LINE, 0,
                    false);
            case W1H2 -> drawLog(c, emergency ? TINY_EMERGENCY_LOG : TINY_LOG, age, w, h, MINI_SCALE, MINI_LINE, 0,
                    false);
        }
    }

    static void drawMainframe(Canvas c, float age, int w, int h, float scale) {
        drawLog(c, MAINFRAME_LOG, age, w, h, scale, MINI_LINE * scale, scale >= 1 ? MINI_STAMP_WIDTH : 0, h >= 150);
    }

    static void drawTimed(Canvas c, List<Line> log, IntToDoubleFunction at, float age, int w, int h) {
        if (w >= MonitorScreens.W) {
            drawLog(c, log, at, age, w, h, SCALE, LINE, STAMP_WIDTH, true);
        } else if (w >= 300) {
            drawLog(c, log, at, age, w, h, MINI_SCALE, MINI_LINE, MINI_STAMP_WIDTH, true);
        } else {
            float scale = w < 230 && h < 150 ? SMALL_SCALE : MINI_SCALE;
            drawLog(c, log, at, age, w, h, scale, MINI_LINE * scale, 0, false);
        }
    }

    static float charsAcross(int w, int h) {
        float scale = w >= MonitorScreens.W ? SCALE : w < 230 && h < 150 ? SMALL_SCALE : MINI_SCALE;
        float stamp = w >= MonitorScreens.W ? STAMP_WIDTH : w >= 300 ? MINI_STAMP_WIDTH : 0;
        return (w - LEFT - RIGHT_EDGE - stamp) / (6 * scale);
    }

    private static List<Line> mainframeLog() {
        List<Line> log = new ArrayList<>();
        head(log, "DATUM MAINFRAME  v7.3.0");
        bad(log, "UNEXPECTED SHUTDOWN. WARM START", "FAULT");
        ok(log, "MEMORY TEST");
        ok(log, "PROCESSOR ARRAY 8/8");
        warn(log, "FILE SYSTEM CHECK", "REPAIRED");
        ok(log, "STORAGE ARRAYS A-D");
        ok(log, "FIELD BUS INTERFACE");
        plain(log, "RESTORING SERVICES");
        ok(log, "RCMS LINK");
        ok(log, "DATUM LINK");
        warn(log, "AEAS LINK", "STANDBY");
        ok(log, "TELECOM NODE LINK");
        ok(log, "SAFETY INTERLOCKS");
        head(log, "MAINFRAME ONLINE");
        return log;
    }

    private static void drawLog(Canvas c, List<Line> log, float age, int w, int h, float scale, float lineHeight,
                                float stampWidth, boolean fastfetch) {
        double span = ReactorConstants.BOOT_LENGTH - HOLD - 0.1;
        drawLog(c, log, i -> arrival(i, log.size(), span), age, w, h, scale, lineHeight, stampWidth, fastfetch);
    }

    private static void drawLog(Canvas c, List<Line> log, IntToDoubleFunction at, float age, int w, int h, float scale,
                                float lineHeight, float stampWidth, boolean fastfetch) {
        c.layer(0);
        c.rect(0, 0, w, h, BLACK);
        float top = TOP;
        if (fastfetch) {
            float header = h < 150
                    ? Fastfetch.drawCompact(c, LEFT, TOP, w - LEFT - RIGHT_EDGE, 0.6F)
                    : Fastfetch.draw(c, LEFT, TOP, w - LEFT - RIGHT_EDGE, 1F);
            top += header + 6;
        }
        int total = log.size();

        int shown = 0;
        for (int i = 0; i < total; i++) {
            if (age >= at.applyAsDouble(i)) shown = i + 1;
        }

        int rows = (int) ((h - top - 8) / lineHeight);
        int first = Math.max(0, shown - rows);
        c.layer(1);
        for (int i = first; i < shown; i++) {
            Line line = log.get(i);
            float y = top + (i - first) * lineHeight;
            double t = at.applyAsDouble(i);
            if (stampWidth > 0) c.text(String.format(Locale.ROOT, "[%5.2f]", t), LEFT, y, scale, STAMP);
            c.text(line.text, LEFT + stampWidth, y, scale, line.color);
            if (line.status != null) c.textRight(line.status, w - RIGHT_EDGE, y, scale, line.statusColor);
        }
        if (((int) (age * 3)) % 2 == 0 && shown > 0) {
            float y = top + (shown - 1 - first) * lineHeight + lineHeight;
            if (shown < total + 1 && y < h - 8) c.rect(LEFT + stampWidth, y + 1, 7 * scale / SCALE, 9 * scale / SCALE, TEXT);
        }
    }

    private static double arrival(int i, int total, double span) {
        double x = (double) i / Math.max(1, total - 1);
        double warped = x + 0.015 * Math.sin(x * 23) + 0.008 * Math.sin(x * 51 + 1);
        return 0.15 + span * Math.max(0, Math.min(1, warped));
    }

    @SuppressWarnings("unchecked")
    private static List<Line>[] buildLogs(boolean emergency) {
        List<Line>[] logs = new List[MonitorKind.values().length];
        for (MonitorKind kind : MonitorKind.values()) {
            List<Line> log = new ArrayList<>();
            if (emergency) {
                emergencyLog(log, kind);
                logs[kind.ordinal()] = log;
                continue;
            }
            head(log, kind);
            switch (kind) {
                case CENTRAL -> central(log);
                case CBL_1_4 -> cbls(log, 1);
                case CBL_5_8 -> cbls(log, 5);
                case COOLING -> cooling(log);
                case AUXILIARY -> auxiliary(log);
            }
            modules(log, kind);
            tail(log);
            logs[kind.ordinal()] = log;
        }
        return logs;
    }

    private static String name(MonitorKind kind) {
        return switch (kind) {
            case CENTRAL -> "MAIN REACTOR";
            case CBL_1_4 -> "CBL 1-4";
            case CBL_5_8 -> "CBL 5-8";
            case COOLING -> "COOLING SYSTEMS";
            case AUXILIARY -> "AUXILIARY SYSTEMS";
            case SHIFT_STATUS -> "SHIFT STATUS";
            case UPGRADE_SHOP -> "UPGRADE SHOP";
            case FACILITY_STATUS -> "FACILITY STATUS";
        };
    }

    private static void plain(List<Line> log, String text) {
        log.add(new Line(text, null, TEXT, OK));
    }

    private static void head(List<Line> log, String text) {
        log.add(new Line(text, null, HEAD, OK));
    }

    private static void ok(List<Line> log, String text) {
        log.add(new Line(text, "OK", TEXT, OK));
    }

    private static void warn(List<Line> log, String text, String status) {
        log.add(new Line(text, status, TEXT, WARN));
    }

    private static void bad(List<Line> log, String text, String status) {
        log.add(new Line(text, status, TEXT, BAD));
    }

    private static void emergencyLog(List<Line> log, MonitorKind kind) {
        head(log, "DATUM CONTROL ROOM TERMINAL  v4.2.1");
        head(log, "MIRNY NUCLEAR RESEARCH FACILITY - D.A.T.U.M.-0007 - " + name(kind));
        bad(log, "UNEXPECTED SHUTDOWN. WARM START AFTER FATAL FAULT", "FAULT");
        ok(log, "DISPLAY BACKLIGHT ARRAY");
        ok(log, "FRAME BUFFER ALLOCATION");
        ok(log, "PANEL BUS HANDSHAKE");
        plain(log, "REQUESTING LINK TO DATUM MAINFRAME");
        bad(log, "MAINFRAME LINK, ATTEMPT 1 OF 3", "TIMEOUT");
        bad(log, "MAINFRAME LINK, ATTEMPT 2 OF 3", "TIMEOUT");
        bad(log, "MAINFRAME LINK, ATTEMPT 3 OF 3", "FAILED");
        warn(log, "MAINFRAME UNREACHABLE. FALLING BACK TO LOCAL NODE", "LOCAL");
        warn(log, "AUTHENTICATING CONSOLE ID", "SKIPPED");
        plain(log, "PROBING " + name(kind) + " EQUIPMENT");
        switch (kind) {
            case CENTRAL -> {
                ok(log, "CORE TEMPERATURE PROBES (8)");
                ok(log, "CHAMBER PRESSURE TRANSDUCERS (4)");
                bad(log, "CORONA SENSOR ARRAY", "OFFLINE");
                bad(log, "OVERCLOCK REGULATOR", "OFFLINE");
                bad(log, "NET OUTPUT METER CALIBRATION", "NO SIGNAL");
                bad(log, "MRSA STRESS CHANNEL", "NO SIGNAL");
                bad(log, "MRSA INTEGRITY CHANNEL", "OFFLINE");
                bad(log, "REACTOR DIAGRAM RENDERER", "OFFLINE");
                bad(log, "CBL STATUS LINKS 1-8", "OFFLINE");
            }
            case CBL_1_4, CBL_5_8 -> {
                int first = kind == MonitorKind.CBL_1_4 ? 1 : 5;
                bad(log, "COMBUSTION LASERS", "0 OF 4");
                for (int i = first; i < first + 4; i++) bad(log, "CBL-" + i + " EMITTER CALIBRATION", "OFFLINE");
                for (int i = first; i < first + 4; i++) bad(log, "CBL-" + i + " PRESSURE SENSOR", "NO SIGNAL");
                bad(log, "POWER LEVEL LEVER BUS", "FAULT");
            }
            case COOLING -> {
                bad(log, "COOLANT PUMPS C1 TO C3", "0 OF 3");
                for (int i = 1; i <= 3; i++) bad(log, "PUMP C" + i + " ENCODER", "NO SIGNAL");
                warn(log, "EXHAUST FAN BANK", "3 OF 6");
                ok(log, "FAN 1-3 TACHOMETERS");
                bad(log, "FAN 4-6 TACHOMETERS", "OFFLINE");
                bad(log, "NET COOLANT FLOW METER", "NO SIGNAL");
            }
            case AUXILIARY -> {
                bad(log, "FACILITY GRID INTERFACE", "NO GRID");
                ok(log, "EMERGENCY GENERATOR CONTROLLERS");
                bad(log, "ATMOSPHERIC PURGE VALVE ACTUATORS", "LOCKED");
                bad(log, "M.A.S.S. RAIL INTERLOCKS", "OFFLINE");
                bad(log, "REACTOR OUTPUT METER", "NO SIGNAL");
                ok(log, "FUEL LEVEL SENSOR");
                bad(log, "NET COOLANT FLOW LINK", "OFFLINE");
            }
        }
        String[] modules = {"zarya_core", "datum_link", "panel_bus", "telemetry", "render_2d"};
        String[] results = {"OK", "FAILED", "OK", "CORRUPT", "OK"};
        int address = 0x4000 + kind.ordinal() * 0x0240;
        for (int i = 0; i < modules.length; i++) {
            address += 0x0100 + modules[i].length() * 0x13;
            String text = String.format(Locale.ROOT, "LOADING %s.SYS @ 0x%04X", modules[i].toUpperCase(Locale.ROOT), address);
            log.add(new Line(text, results[i], TEXT, results[i].equals("OK") ? OK : BAD));
        }
        bad(log, "CHECKSUM VERIFICATION", "FAILED");
        int faults = 0;
        for (Line line : log) if (line.statusColor == BAD) faults++;
        log.add(new Line(faults + " FATAL FAULTS DETECTED", null, BAD, OK));
        warn(log, "NORMAL LAYOUT", "UNAVAILABLE");
        ok(log, "LOADING EMERGENCY LAYOUT");
        head(log, "FACILITY STATUS: CRITICAL");
        head(log, "STARTING EMERGENCY MODE");
    }

    private static List<Line> miniLog(boolean emergency) {
        List<Line> log = new ArrayList<>();
        head(log, "DATUM CONTROL ROOM TERMINAL  v4.2.1");
        head(log, "D.A.T.U.M.-0007 - REACTOR STATISTICS");
        if (emergency) {
            bad(log, "UNEXPECTED SHUTDOWN. WARM START", "FAULT");
        } else {
            plain(log, "COLD START. POWER-ON SELF TEST");
        }
        ok(log, "DISPLAY BACKLIGHT ARRAY");
        ok(log, "FRAME BUFFER ALLOCATION");
        ok(log, "PANEL BUS HANDSHAKE");
        plain(log, "REQUESTING LINK TO DATUM MAINFRAME");
        if (emergency) {
            bad(log, "MAINFRAME LINK, ATTEMPT 1 OF 3", "TIMEOUT");
            bad(log, "MAINFRAME LINK, ATTEMPT 2 OF 3", "TIMEOUT");
            bad(log, "MAINFRAME LINK, ATTEMPT 3 OF 3", "FAILED");
            warn(log, "MAINFRAME UNREACHABLE. LOCAL NODE", "LOCAL");
            warn(log, "AUTHENTICATING CONSOLE ID", "SKIPPED");
        } else {
            warn(log, "MAINFRAME LINK, ATTEMPT 1 OF 3", "TIMEOUT");
            warn(log, "MAINFRAME LINK, ATTEMPT 2 OF 3", "RETRY");
            ok(log, "MAINFRAME LINK, ATTEMPT 3 OF 3");
            ok(log, "AUTHENTICATING CONSOLE ID");
        }
        plain(log, "PROBING REACTOR STATISTICS FEED");
        ok(log, "CORE TEMPERATURE PROBES (8)");
        ok(log, "CHAMBER PRESSURE TRANSDUCERS (4)");
        if (emergency) {
            bad(log, "MRSA STRESS CHANNEL", "NO SIGNAL");
            bad(log, "MRSA INTEGRITY CHANNEL", "OFFLINE");
            ok(log, "FUEL LEVEL SENSOR");
            bad(log, "CBL PRESSURE LINKS 1-8", "OFFLINE");
        } else {
            ok(log, "MRSA STRESS CHANNEL");
            ok(log, "MRSA INTEGRITY CHANNEL");
            ok(log, "FUEL LEVEL SENSOR");
            ok(log, "CBL PRESSURE LINKS 1-8");
            plain(log, "SUBSCRIBING TO REACTOR STATE FEED");
        }
        String[] modules = {"zarya_core", "datum_link", "panel_bus", "telemetry", "render_2d"};
        String[] results = {"OK", emergency ? "FAILED" : "OK", "OK", emergency ? "CORRUPT" : "OK", "OK"};
        int address = 0x4000 + MonitorKind.values().length * 0x0240;
        for (int i = 0; i < modules.length; i++) {
            address += 0x0100 + modules[i].length() * 0x13;
            String text = String.format(Locale.ROOT, "LOADING %s.SYS @ 0x%04X", modules[i].toUpperCase(Locale.ROOT), address);
            log.add(new Line(text, results[i], TEXT, results[i].equals("OK") ? OK : BAD));
        }
        if (emergency) {
            bad(log, "CHECKSUM VERIFICATION", "FAILED");
            int faults = 0;
            for (Line line : log) if (line.statusColor == BAD) faults++;
            log.add(new Line(faults + " FATAL FAULTS DETECTED", null, BAD, OK));
            warn(log, "NORMAL LAYOUT", "UNAVAILABLE");
            ok(log, "LOADING EMERGENCY LAYOUT");
            head(log, "FACILITY STATUS: CRITICAL");
            head(log, "STARTING EMERGENCY MODE");
        } else {
            tail(log);
        }
        return log;
    }

    private static List<Line> smallLog(boolean emergency) {
        List<Line> log = new ArrayList<>();
        head(log, "DATUM TERMINAL  v4.2.1");
        head(log, "D.A.T.U.M.-0007 - STATS");
        if (emergency) bad(log, "UNEXPECTED SHUTDOWN", "FAULT");
        else plain(log, "COLD START. SELF TEST");
        ok(log, "BACKLIGHT ARRAY");
        ok(log, "FRAME BUFFER");
        ok(log, "PANEL BUS");
        plain(log, "LINKING TO MAINFRAME");
        if (emergency) {
            bad(log, "MAINFRAME LINK 1/3", "TIMEOUT");
            bad(log, "MAINFRAME LINK 2/3", "TIMEOUT");
            bad(log, "MAINFRAME LINK 3/3", "FAILED");
            warn(log, "USING LOCAL NODE", "LOCAL");
        } else {
            warn(log, "MAINFRAME LINK 1/3", "TIMEOUT");
            warn(log, "MAINFRAME LINK 2/3", "RETRY");
            ok(log, "MAINFRAME LINK 3/3");
            ok(log, "CONSOLE ID");
        }
        ok(log, "CORE TEMP PROBES");
        ok(log, "PRESSURE SENSORS");
        if (emergency) bad(log, "MRSA CHANNELS", "NO SIG");
        else ok(log, "MRSA CHANNELS");
        ok(log, "DATUM_CORE.SYS");
        if (emergency) {
            bad(log, "DATUM_LINK.SYS", "FAILED");
            bad(log, "TELEMETRY.SYS", "CORRUPT");
            bad(log, "CHECKSUM", "FAILED");
            head(log, "FACILITY STATUS: CRITICAL");
            head(log, "STARTING EMERGENCY MODE");
        } else {
            ok(log, "TELEMETRY.SYS");
            ok(log, "CHECKSUM");
            head(log, "ALL SYSTEMS NOMINAL");
            head(log, "STARTING MONITOR");
        }
        return log;
    }

    private static List<Line> tinyLog(boolean emergency) {
        List<Line> log = new ArrayList<>();
        head(log, "DATUM v4.2.1");
        head(log, "STATS NODE 07");
        if (emergency) bad(log, "WARM BOOT", "FAIL");
        else plain(log, "SELF TEST");
        ok(log, "BACKLIGHT");
        ok(log, "FRAMEBUF");
        ok(log, "PANEL BUS");
        plain(log, "LINK TO DATUM");
        if (emergency) {
            bad(log, "LINK 1/3", "TOUT");
            bad(log, "LINK 2/3", "TOUT");
            bad(log, "LINK 3/3", "FAIL");
            warn(log, "LOCAL", "OK");
        } else {
            warn(log, "LINK 1/3", "TOUT");
            warn(log, "LINK 2/3", "RTRY");
            ok(log, "LINK 3/3");
            ok(log, "CONSOLE");
        }
        ok(log, "TEMP");
        ok(log, "PRESSURE");
        if (emergency) bad(log, "MRSA", "LOST");
        else ok(log, "MRSA");
        ok(log, "FUEL");
        if (emergency) {
            bad(log, "CBL 1-8", "OFF");
            bad(log, "CHECKSUM", "FAIL");
            head(log, "STATE: CRITICAL");
            head(log, "EMERGENCY MODE");
        } else {
            ok(log, "CBL 1-8");
            ok(log, "CHECKSUM");
            head(log, "ALL NOMINAL");
            head(log, "STARTING");
        }
        return log;
    }

    private static void head(List<Line> log, MonitorKind kind) {
        head(log, "DATUM CONTROL ROOM TERMINAL  v4.2.1");
        head(log, "MIRNY NUCLEAR RESEARCH FACILITY - D.A.T.U.M.-0007 - " + name(kind));
        plain(log, "COLD START DETECTED. RUNNING POWER-ON SELF TEST");
        ok(log, "DISPLAY BACKLIGHT ARRAY");
        ok(log, "FRAME BUFFER ALLOCATION");
        ok(log, "PANEL BUS HANDSHAKE");
        plain(log, "REQUESTING LINK TO DATUM MAINFRAME");
        warn(log, "MAINFRAME LINK, ATTEMPT 1 OF 3", "TIMEOUT");
        warn(log, "MAINFRAME LINK, ATTEMPT 2 OF 3", "RETRY");
        ok(log, "MAINFRAME LINK, ATTEMPT 3 OF 3");
        ok(log, "AUTHENTICATING CONSOLE ID");
        plain(log, "LOADING " + name(kind) + " PROFILE");
    }

    private static void central(List<Line> log) {
        ok(log, "CORE TEMPERATURE PROBES (8)");
        ok(log, "CHAMBER PRESSURE TRANSDUCERS (4)");
        ok(log, "CORONA SENSOR ARRAY");
        ok(log, "OVERCLOCK REGULATOR");
        ok(log, "NET OUTPUT METER CALIBRATION");
        ok(log, "MRSA STRESS CHANNEL");
        ok(log, "MRSA INTEGRITY CHANNEL");
        ok(log, "REACTOR DIAGRAM RENDERER");
        ok(log, "CBL STATUS LINKS 1-8");
        plain(log, "SUBSCRIBING TO REACTOR STATE FEED");
    }

    private static void cbls(List<Line> log, int first) {
        plain(log, "ENUMERATING COMBUSTION LASERS");
        log.add(new Line("CBL-" + first + " TO CBL-" + (first + 3) + " DETECTED", "4 OF 4", TEXT, OK));
        for (int i = first; i < first + 4; i++) ok(log, "CBL-" + i + " EMITTER CALIBRATION");
        for (int i = first; i < first + 4; i++) ok(log, "CBL-" + i + " PRESSURE SENSOR");
        for (int i = first; i < first + 4; i++) ok(log, "CBL-" + i + " FUSE STATE POLLING");
        ok(log, "POWER LEVEL LEVER BUS");
        plain(log, "SUBSCRIBING TO LASER STATE FEED");
    }

    private static void cooling(List<Line> log) {
        plain(log, "ENUMERATING COOLANT PUMPS");
        log.add(new Line("PUMPS C1 TO C3 DETECTED", "3 OF 3", TEXT, OK));
        for (int i = 1; i <= 3; i++) ok(log, "PUMP C" + i + " ENCODER");
        for (int i = 1; i <= 3; i++) ok(log, "PUMP C" + i + " RESERVOIR LEVEL SENSOR");
        plain(log, "ENUMERATING EXHAUST FAN BANK");
        log.add(new Line("FANS 1 TO 6 DETECTED", "6 OF 6", TEXT, OK));
        ok(log, "FAN 1-3 TACHOMETERS");
        ok(log, "FAN 4-6 TACHOMETERS");
        ok(log, "NET COOLANT FLOW METER");
        plain(log, "SUBSCRIBING TO THERMAL STATE FEED");
    }

    private static void auxiliary(List<Line> log) {
        ok(log, "FACILITY GRID INTERFACE");
        ok(log, "EMERGENCY GENERATOR CONTROLLERS");
        ok(log, "ATMOSPHERIC PURGE VALVE ACTUATORS");
        ok(log, "M.A.S.S. RAIL INTERLOCKS");
        ok(log, "REACTOR OUTPUT METER");
        ok(log, "FUEL LEVEL SENSOR");
        ok(log, "M.A.S.S. RAIL STRESS SENSORS");
        plain(log, "SUBSCRIBING TO FACILITY STATE FEED");
    }

    private static void modules(List<Line> log, MonitorKind kind) {
        String[] names = {"zarya_core", "datum_link", "panel_bus", "telemetry", "render_2d", "font_cache", "input_hub",
                "clock_sync", "audit_log"};
        int address = 0x4000 + kind.ordinal() * 0x0240;
        for (String module : names) {
            address += 0x0100 + module.length() * 0x13;
            log.add(new Line(String.format(Locale.ROOT, "LOADING %s.SYS @ 0x%04X", module.toUpperCase(Locale.ROOT), address),
                    "OK", TEXT, OK));
        }
    }

    private static void tail(List<Line> log) {
        ok(log, "CHECKSUM VERIFICATION");
        ok(log, "SYNCHRONISING CLOCKS WITH MAINFRAME");
        ok(log, "LOADING DISPLAY LAYOUT");
        head(log, "ALL SYSTEMS NOMINAL");
        head(log, "STARTING MONITOR");
    }
}
