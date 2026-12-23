package dev.mirny.zarya.zone;

import java.util.Locale;

public enum ZoneKind {
    ADMINISTRATION("administration", "Administration", 0x4FA3FF),
    SERVER_ROOM("server_room", "Server Room", 0xC78CFF),
    PUMPING_STATION("pumping_station", "Pumping Station", 0x2EC4B6),
    ENGINEERING("engineering", "Engineering", 0xFFA62B),
    REACTOR_CONTROL("reactor_control", "Reactor Control", 0xFF4D4D),
    REACTOR_CONTROL_ROOM("reactor_control_room", "Reactor Control Room", 0xFF8A5C),
    REACTOR_CHAMBER("reactor_chamber", "Reactor Chamber", 0xFF2E93),
    SURFACE("surface", "Surface", 0x8BD450),
    RESIDENTIAL("residential", "Residential", 0xFFD23F),
    RESEARCH("r_and_d", "R&D", 0x3EE6A8),
    SUPPLY("supply", "Supply", 0xB5835A),
    CARGO_YARD("cargo_yard", "Cargo Yard", 0xD9A441),
    STATION("station", "Mirny Station", 0x7FB7BE),
    TUNNELS("tunnels", "Tunnels", 0x8D99AE),
    MAINTENANCE("maintenance", "Maintenance", 0xE76F51),
    GENERATOR_HALL("generator_hall", "Generator Hall", 0xF4D35E),
    MEDICAL("medical", "Medical", 0xF2F2F2),
    STORAGE("storage", "Storage", 0xA68A64),
    SECURITY("security", "Security", 0x3A5BA0),
    CANTEEN("canteen", "Canteen", 0xF28482),
    DECONTAMINATION("decontamination", "Decontamination", 0xC6E23A),
    VENTILATION("ventilation", "Ventilation", 0x6CB4EE),
    CYCLOTRON("cyclotron", "Cyclotron", 0x7B61FF),
    CYCLOTRON_INNER("cyclotron_inner", "Cyclotron Inner", 0xFF3D81),
    QPU_SYNTHESIZER("qpu_synthesizer", "QPU Synthesizer", 0x39E07A),
    TARTARUS_SEAL("tartarus_seal", "Tartarus Seal", 0xD1495B),
    DEPARTURES("departures", "Departures", 0x4FD1C5),
    EVACUATED("evacuated", "Evacuated", 0x9AE66E),
    NUKE("nuke", "Nuke", 0xF4C20D),
    FOUNDATION("foundation", "Foundation", 0x7A6248),
    PRE_NUKE("pre_nuke", "Pre-Nuke", 0xB89A3C);

    public final String id;
    public final String display;
    public final int rgb;

    ZoneKind(String id, String display, int rgb) {
        this.id = id;
        this.display = display;
        this.rgb = rgb;
    }

    public static ZoneKind byId(String id) {
        String wanted = id.toLowerCase(Locale.ROOT);
        for (ZoneKind kind : values()) {
            if (kind.id.equals(wanted)) return kind;
        }
        return null;
    }
}
