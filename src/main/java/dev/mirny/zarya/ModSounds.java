package dev.mirny.zarya;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, ZaryaMod.ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> PHASE_1 = sound("music.phase1");
    public static final DeferredHolder<SoundEvent, SoundEvent> PHASE_2 = sound("music.phase2");
    public static final DeferredHolder<SoundEvent, SoundEvent> PHASE_2_FAILED = sound("music.phase2_failed");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUTDOWN_BUILD = sound("music.shutdown_build");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUTDOWN_RELEASE = sound("music.shutdown_release");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUTDOWN_OUTRO = sound("music.shutdown_outro");
    public static final DeferredHolder<SoundEvent, SoundEvent> PHASE_3 = sound("music.phase3");
    public static final DeferredHolder<SoundEvent, SoundEvent> PHASE_4 = sound("music.phase4");
    public static final DeferredHolder<SoundEvent, SoundEvent> REACTOR_PURGE = sound("music.reactor_purge");
    public static final DeferredHolder<SoundEvent, SoundEvent> STARTUP_MUSIC = sound("music.startup");

    public static final DeferredHolder<SoundEvent, SoundEvent> MRSA_INSTABILITY_1 = sound("music.mrsa_instability_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> MRSA_INSTABILITY_2 = sound("music.mrsa_instability_2");

    public static final DeferredHolder<SoundEvent, SoundEvent> RADIO_WALKIE = sound("sfx.radio_walkie");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANNOUNCEMENT = sound("sfx.announcement");
    public static final DeferredHolder<SoundEvent, SoundEvent> READER_CLICK = sound("sfx.reader_click");
    public static final DeferredHolder<SoundEvent, SoundEvent> READER_GRANTED = sound("sfx.reader_granted");
    public static final DeferredHolder<SoundEvent, SoundEvent> READER_DENIED = sound("sfx.reader_denied");

    public static final java.util.Map<dev.mirny.zarya.common.AlertCode, DeferredHolder<SoundEvent, SoundEvent>> ALERTS =
            new java.util.EnumMap<>(dev.mirny.zarya.common.AlertCode.class);

    static {
        for (dev.mirny.zarya.common.AlertCode code : dev.mirny.zarya.common.AlertCode.values()) {
            ALERTS.put(code, sound("sfx.alert_" + code.id()));
        }
    }

    public static DeferredHolder<SoundEvent, SoundEvent> alert(dev.mirny.zarya.common.AlertCode code) {
        return ALERTS.get(code);
    }

    static {
        for (String name : java.util.List.of("drink", "click", "bubbles", "bubbles_warning", "shockwave", "hypospray", "hypo_spray_1", "hypo_spray_2", "hypo_spray_long", "hypo_load", "hypo_unload", "beaker_place", "beaker_pickup", "pill_bottle_open", "pill_bottle_pickup", "pill_bottle_place")) sound("sfx.chem_" + name);
    }

    public static final DeferredHolder<SoundEvent, SoundEvent> EXPLOSION_NEAR = sound("sfx.explosion_near");
    public static final DeferredHolder<SoundEvent, SoundEvent> EXPLOSION_FAR = sound("sfx.explosion_far");
    public static final DeferredHolder<SoundEvent, SoundEvent> EXPLOSION_CREAK = sound("sfx.explosion_creak");
    public static final DeferredHolder<SoundEvent, SoundEvent> EXPLOSION_DISTANT = sound("sfx.explosion_distant");
    public static final DeferredHolder<SoundEvent, SoundEvent> EXPLOSION_HULL_CREAK = sound("sfx.explosion_hull_creak");

    public static final DeferredHolder<SoundEvent, SoundEvent> TARTARUS_SEAL_MOVE = sound("sfx.tartarus_seal_move");
    public static final DeferredHolder<SoundEvent, SoundEvent> TARTARUS_SEAL_ALARM = sound("sfx.tartarus_seal_alarm");

    public static final DeferredHolder<SoundEvent, SoundEvent> NOTICE = sound("sfx.notice");
    public static final DeferredHolder<SoundEvent, SoundEvent> NOTICE_IMPORTANT = sound("sfx.notice_important");
    public static final DeferredHolder<SoundEvent, SoundEvent> CAUTION = sound("sfx.caution");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARNING = sound("sfx.warning");
    public static final DeferredHolder<SoundEvent, SoundEvent> DANGER = sound("sfx.danger");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRITICAL = sound("sfx.critical");
    public static final DeferredHolder<SoundEvent, SoundEvent> CLICK_ERROR = sound("sfx.click_error");
    public static final DeferredHolder<SoundEvent, SoundEvent> STARTUP = sound("sfx.startup");
    public static final DeferredHolder<SoundEvent, SoundEvent> TERMINAL_BOOT = sound("sfx.terminal_boot");
    public static final DeferredHolder<SoundEvent, SoundEvent> POWER_FAILURE = sound("sfx.power_failure");
    public static final DeferredHolder<SoundEvent, SoundEvent> POWER_RESTORED = sound("sfx.power_restored");
    public static final DeferredHolder<SoundEvent, SoundEvent> GAS_CAN_POUR = sound("sfx.gas_can_pour");

    public static final DeferredHolder<SoundEvent, SoundEvent> EAR_RINGING = sound("sfx.ear_ringing");
    public static final DeferredHolder<SoundEvent, SoundEvent> CORE_SHOCKWAVE = sound("sfx.core_shockwave");

    public static final DeferredHolder<SoundEvent, SoundEvent> CBL_SHOCKWAVE = sound("sfx.cbl_shockwave");

    public static final DeferredHolder<SoundEvent, SoundEvent> BREAKER_BUTTON = sound("sfx.breaker_button");
    public static final DeferredHolder<SoundEvent, SoundEvent> BREAKER_COMPLETED = sound("sfx.breaker_completed");

    public static final DeferredHolder<SoundEvent, SoundEvent> REACTOR_LOOP = sound("sfx.reactor_loop");

    public static final DeferredHolder<SoundEvent, SoundEvent> SCAFFOLDING_MOAN = sound("sfx.scaffolding_moan");
    public static final DeferredHolder<SoundEvent, SoundEvent> CREAK = sound("sfx.creak");

    public static final DeferredHolder<SoundEvent, SoundEvent> POWERSURGE_ALARM = sound("sfx.powersurge_alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> MELTDOWN_ALARM = sound("sfx.meltdown_alarm");

    public static final DeferredHolder<SoundEvent, SoundEvent> ALARM_STARTUP = sound("sfx.alarm_startup");

    public static final DeferredHolder<SoundEvent, SoundEvent> ALARM_CONTAINER = sound("sfx.alarm_container");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALARM_REACTOR = sound("sfx.alarm_reactor");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALARM_AMS = sound("sfx.alarm_ams");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALARM_BASS = sound("sfx.alarm_bass");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALARM_MD = sound("sfx.alarm_md");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLARE = sound("sfx.blare");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALARM_ROBLOX = sound("sfx.alarm_roblox");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALARM_DAMAGED = sound("sfx.alarm_damaged");
    public static final DeferredHolder<SoundEvent, SoundEvent> VENT_PUMP_LOOP = sound("sfx.vent_pump_loop");

    public static final DeferredHolder<SoundEvent, SoundEvent> HYDRAULIC_LIFT = sound("sfx.hydraulic_lift");

    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENCE_SERVER_ROOM = sound("sfx.ambience_server_room");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENCE_ENGINEERING = sound("sfx.ambience_engineering");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENCE_NUKE = sound("sfx.ambience_nuke");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENCE_FOUNDATION = sound("sfx.ambience_foundation");

    public static final DeferredHolder<SoundEvent, SoundEvent> CYCLOTRON_MUSIC = sound("music.cyclotron");
    public static final DeferredHolder<SoundEvent, SoundEvent> CYCLOTRON_STARTUP = sound("sfx.cyclotron_startup");
    public static final DeferredHolder<SoundEvent, SoundEvent> CYCLOTRON_LOOP = sound("sfx.cyclotron_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> CYCLOTRON_SHUTDOWN = sound("sfx.cyclotron_shutdown");
    public static final DeferredHolder<SoundEvent, SoundEvent> CYCLOTRON_UNSTABLE = sound("sfx.cyclotron_unstable");
    public static final DeferredHolder<SoundEvent, SoundEvent> CYCLOTRON_ALARM = sound("sfx.cyclotron_alarm");
    public static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> ALARM_FILES = alarmFiles();
    public static final DeferredHolder<SoundEvent, SoundEvent> CYCLOTRON_BLAST_INNER = sound("sfx.cyclotron_blast_inner");
    public static final DeferredHolder<SoundEvent, SoundEvent> CYCLOTRON_BLAST_RD = sound("sfx.cyclotron_blast_rd");
    public static final DeferredHolder<SoundEvent, SoundEvent> CYCLOTRON_BLAST_FAR = sound("sfx.cyclotron_blast_far");
    public static final DeferredHolder<SoundEvent, SoundEvent> SYNTH_DOOR_OPEN = sound("sfx.synth_door_open");
    public static final DeferredHolder<SoundEvent, SoundEvent> SYNTH_DOOR_CLOSE = sound("sfx.synth_door_close");
    public static final DeferredHolder<SoundEvent, SoundEvent> SYNTH_BUZZ = sound("sfx.synth_buzz");
    public static final DeferredHolder<SoundEvent, SoundEvent> SYNTH_QPU_1 = sound("sfx.synth_qpu_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> SYNTH_QPU_2 = sound("sfx.synth_qpu_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> SYNTH_GAS = sound("sfx.synth_gas");
    public static final java.util.List<DeferredHolder<SoundEvent, SoundEvent>> GEIGER_TICKS = new java.util.ArrayList<>();

    static {
        for (int i = 1; i <= 8; i++) GEIGER_TICKS.add(sound("sfx.geiger_tick_" + i));
    }

    public static final DeferredHolder<SoundEvent, SoundEvent> MENU_MUSIC = sound("menu.music");
    public static final DeferredHolder<SoundEvent, SoundEvent> MENU_CLICK = sound("menu.click");

    private ModSounds() {
    }

    private static final java.util.Map<dev.mirny.zarya.common.Grade, DeferredHolder<SoundEvent, SoundEvent>> GRADE = new java.util.EnumMap<>(dev.mirny.zarya.common.Grade.class);

    static {
        for (dev.mirny.zarya.common.Grade g : dev.mirny.zarya.common.Grade.values()) {
            GRADE.put(g, sound("sfx.shift_grade_" + g.key));
        }
    }

    public static DeferredHolder<SoundEvent, SoundEvent> shiftGrade(dev.mirny.zarya.common.Grade grade) {
        return GRADE.get(grade);
    }

    private static java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> alarmFiles() {
        java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> files = new java.util.LinkedHashMap<>();
        files.put("alarm_startup", ALARM_STARTUP);
        files.put("alarm_container", ALARM_CONTAINER);
        files.put("alarm_reactor", ALARM_REACTOR);
        files.put("alarm_ams", ALARM_AMS);
        files.put("alarm_bass", ALARM_BASS);
        files.put("alarm_md", ALARM_MD);
        files.put("alarm_roblox", ALARM_ROBLOX);
        files.put("alarm_damaged", ALARM_DAMAGED);
        files.put("powersurge_alarm", POWERSURGE_ALARM);
        files.put("meltdown_alarm", MELTDOWN_ALARM);
        files.put("cyclotron_alarm", CYCLOTRON_ALARM);
        return java.util.Collections.unmodifiableMap(files);
    }

    public static final DeferredHolder<SoundEvent, SoundEvent> PUNCH = sound("melee.punch");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLUNT_HIT = sound("melee.blunt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLICE = sound("melee.slice");
    public static final DeferredHolder<SoundEvent, SoundEvent> SNIP = sound("melee.snip");
    public static final DeferredHolder<SoundEvent, SoundEvent> SAW = sound("melee.saw");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRILL_HIT = sound("melee.drill");
    public static final DeferredHolder<SoundEvent, SoundEvent> WELDER_HIT = sound("melee.welder");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPLAT = sound("polish.splat");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOP = sound("polish.mop");
    public static final java.util.List<DeferredHolder<SoundEvent, SoundEvent>> WOUND_CUT = wounds("cut");
    public static final java.util.List<DeferredHolder<SoundEvent, SoundEvent>> WOUND_PUNCTURE = wounds("puncture");
    public static final java.util.List<DeferredHolder<SoundEvent, SoundEvent>> WOUND_BONE = wounds("bone");
    public static final java.util.List<DeferredHolder<SoundEvent, SoundEvent>> WOUND_BURN = wounds("burn");
    public static final Voiced COUGH = voiced("cough");
    public static final Voiced SNEEZE = voiced("sneeze");
    public static final Voiced GASP = voiced("gasp");
    public static final Voiced SCREAM = voiced("scream");

    public record Voiced(DeferredHolder<SoundEvent, SoundEvent> male, DeferredHolder<SoundEvent, SoundEvent> female) {
    }

    private static java.util.List<DeferredHolder<SoundEvent, SoundEvent>> wounds(String kind) {
        return java.util.List.of(sound("wound." + kind + "_moderate"), sound("wound." + kind + "_severe"), sound("wound." + kind + "_critical"));
    }

    private static Voiced voiced(String name) {
        return new Voiced(sound("polish." + name + "_male"), sound("polish." + name + "_female"));
    }

    public static final DeferredHolder<SoundEvent, SoundEvent> HALLUCINATION_VENT = sound("hallucination.vent");
    public static final DeferredHolder<SoundEvent, SoundEvent> HALLUCINATION_BEHIND = sound("hallucination.behind");
    public static final DeferredHolder<SoundEvent, SoundEvent> HALLUCINATION_LAUGHTER = sound("hallucination.laughter");
    public static final DeferredHolder<SoundEvent, SoundEvent> HALLUCINATION_SKITTER = sound("hallucination.skitter");
    public static final DeferredHolder<SoundEvent, SoundEvent> HALLUCINATION_REALITY = sound("hallucination.reality");

    public static final DeferredHolder<SoundEvent, SoundEvent> THERMITE_SPLASH = sound("thermite.splash");
    public static final DeferredHolder<SoundEvent, SoundEvent> THERMITE_IGNITE = sound("thermite.ignite");
    public static final java.util.List<DeferredHolder<SoundEvent, SoundEvent>> THERMITE_CRACKLE =
            java.util.List.of(sound("thermite.crackle1"), sound("thermite.crackle2"), sound("thermite.crackle3"));
    public static final int[] THERMITE_CRACKLE_TICKS = {40, 40, 40};
    public static final java.util.List<DeferredHolder<SoundEvent, SoundEvent>> THERMITE_SPARKS =
            java.util.List.of(sound("thermite.sparks1"), sound("thermite.sparks2"), sound("thermite.sparks3"));
    public static final int[] THERMITE_SPARKS_TICKS = {15, 16, 22};
    public static final DeferredHolder<SoundEvent, SoundEvent> THERMITE_HISS = sound("thermite.hiss");

    public static final java.util.Map<dev.mirny.zarya.common.AlarmSound, DeferredHolder<SoundEvent, SoundEvent>> ANNUNCIATORS =
            new java.util.EnumMap<>(dev.mirny.zarya.common.AlarmSound.class);
    public static final DeferredHolder<SoundEvent, SoundEvent> CONTROL_BREAKER = sound("control.breaker");
    public static final DeferredHolder<SoundEvent, SoundEvent> CONTROL_TOGGLE = sound("control.toggle");
    public static final DeferredHolder<SoundEvent, SoundEvent> CONTROL_DIAL = sound("control.dial");
    public static final DeferredHolder<SoundEvent, SoundEvent> CONTROL_BUTTON = sound("control.button");

    static {
        for (dev.mirny.zarya.common.AlarmSound s : dev.mirny.zarya.common.AlarmSound.values()) {
            if (s != dev.mirny.zarya.common.AlarmSound.NONE) ANNUNCIATORS.put(s, sound("annunciator." + s.id.substring(6)));
        }
    }

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, name)));
    }

    public static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> TOOLS = new java.util.HashMap<>();
    public static final DeferredHolder<SoundEvent, SoundEvent> NUKE_COUNTDOWN_MUSIC = sound("music.nuke_countdown");
    public static final DeferredHolder<SoundEvent, SoundEvent> NUKE_RUNNING_OUT_MUSIC = sound("music.nuke_running_out");
    public static final DeferredHolder<SoundEvent, SoundEvent> NUKE_KEY = sound("nuke.key");
    public static final DeferredHolder<SoundEvent, SoundEvent> NUKE_BEEP = sound("nuke.beep");
    public static final DeferredHolder<SoundEvent, SoundEvent> NUKE_REFUSED = sound("nuke.refused");
    public static final DeferredHolder<SoundEvent, SoundEvent> NUKE_CONFIRM = sound("nuke.confirm");
    public static final DeferredHolder<SoundEvent, SoundEvent> NUKE_DISK = sound("nuke.disk");
    public static final DeferredHolder<SoundEvent, SoundEvent> NUKE_TIMER = sound("nuke.timer");
    public static final DeferredHolder<SoundEvent, SoundEvent> NUKE_ALARM = sound("nuke.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> NUKE_ZERO = sound("nuke.zero");
    public static final DeferredHolder<SoundEvent, SoundEvent> NUKE_COUNTDOWN = sound("nuke.countdown");
    public static final DeferredHolder<SoundEvent, SoundEvent> DOOR_PRY_GROAN = sound("sfx.door_pry_groan");
    public static final DeferredHolder<SoundEvent, SoundEvent> DOOR_FORCED = sound("sfx.door_forced");
    public static final DeferredHolder<SoundEvent, SoundEvent> NECK_GRAB = sound("sfx.neck_grab");
    public static final DeferredHolder<SoundEvent, SoundEvent> NECK_THROW = sound("sfx.neck_throw");
    public static final DeferredHolder<SoundEvent, SoundEvent> NECK_TWIST = sound("sfx.neck_twist");
    public static final DeferredHolder<SoundEvent, SoundEvent> NECK_SNAP = sound("sfx.neck_snap");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEFIB_CHARGE = sound("sfx.defib_charge");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEFIB_ZAP = sound("sfx.defib_zap");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEFIB_SUCCESS = sound("sfx.defib_success");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEFIB_FAILED = sound("sfx.defib_failed");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEFIB_BODYFALL = sound("sfx.defib_bodyfall");
    public static final DeferredHolder<SoundEvent, SoundEvent> DOORJACK_SPARK = sound("sfx.doorjack_spark");
    public static final DeferredHolder<SoundEvent, SoundEvent> DOORJACK_ALERT = sound("sfx.doorjack_alert");
    public static final DeferredHolder<SoundEvent, SoundEvent> COOLANT_SPRAY = sound("sfx.coolant_spray");
    public static final DeferredHolder<SoundEvent, SoundEvent> GENERATOR_STARTUP = sound("sfx.generator_startup");
    public static final DeferredHolder<SoundEvent, SoundEvent> GENERATOR_LOOP = sound("sfx.generator_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> GENERATOR_SHUTDOWN = sound("sfx.generator_shutdown");

    static {
        for (String name : new String[]{"screwdriver", "screwdriver_operating", "wirecutter", "wirecutter_cut", "ratchet_slow", "ratchet_fast", "crowbar", "crowbar_prying", "welder", "welder2", "welder_on", "welder_off", "welder_refill", "drill_use", "change_drill", "jaws_cut", "jaws_pry", "change_jaws", "sparks"}) {
            TOOLS.put(name, sound("tool." + name));
        }
    }

    public static SoundEvent tool(String name) {
        return TOOLS.get(name).get();
    }
}
