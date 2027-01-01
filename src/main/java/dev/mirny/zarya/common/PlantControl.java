package dev.mirny.zarya.common;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public enum PlantControl {
    MODE_SWITCH(Kind.MODE, "MODE SWITCH"),
    TRIP_COVER(Kind.COVER, "TRIP COVER"),
    UPPER_INJECTOR(Kind.TOGGLE, "UPPER INJECTOR"),
    LOWER_INJECTOR(Kind.TOGGLE, "LOWER INJECTOR"),
    UPPER_FEED(Kind.RATE, "UPPER FEED"),
    LOWER_FEED(Kind.RATE, "LOWER FEED"),
    CORE_AUTO(Kind.AUTO, "CORE AUTO"),
    CONSTRICTION(Kind.RATE, "CONSTRICTION"),
    LASERS(Kind.TOGGLE, "LASERS"),
    LASER_POWER(Kind.RATE, "LASER POWER"),
    LASER_AUTO(Kind.AUTO, "LASER AUTO"),
    GST_MAKEUP(Kind.TOGGLE, "GST MAKEUP"),
    GST_VENT(Kind.TOGGLE, "GST VENT"),
    LOOP_MAKEUP(Kind.TOGGLE, "LOOP MAKEUP"),
    LOOP_DRAIN(Kind.TOGGLE, "LOOP DRAIN"),
    MASS_VALVE(Kind.TOGGLE, "MASS VALVE"),
    MASS_INTAKE(Kind.RATE, "MASS INTAKE"),
    VENT_1(Kind.TOGGLE, "VENT 1"),
    VENT_2(Kind.TOGGLE, "VENT 2"),
    VENT_3(Kind.TOGGLE, "VENT 3"),
    VENT_4(Kind.TOGGLE, "VENT 4"),
    VENT_5(Kind.TOGGLE, "VENT 5"),
    VENT_6(Kind.TOGGLE, "VENT 6"),
    PURGE_A(Kind.SHOT, "PURGE A"),
    PURGE_B(Kind.SHOT, "PURGE B"),
    CHAMBER_AUTO(Kind.AUTO, "CHAMBER AUTO"),
    LP_A_STARTER(Kind.BREAKER, "LP A STARTER"),
    LP_B_STARTER(Kind.BREAKER, "LP B STARTER"),
    HP_A_STARTER(Kind.BREAKER, "HP A STARTER"),
    HP_B_STARTER(Kind.BREAKER, "HP B STARTER"),
    LP_A_INLET(Kind.TOGGLE, "LP A INLET"),
    LP_B_INLET(Kind.TOGGLE, "LP B INLET"),
    HP_A_INLET(Kind.TOGGLE, "HP A INLET"),
    HP_B_INLET(Kind.TOGGLE, "HP B INLET"),
    LP_A_OUTLET(Kind.TOGGLE, "LP A OUTLET"),
    LP_B_OUTLET(Kind.TOGGLE, "LP B OUTLET"),
    HP_A_OUTLET(Kind.TOGGLE, "HP A OUTLET"),
    HP_B_OUTLET(Kind.TOGGLE, "HP B OUTLET"),
    LP_A_SPEED(Kind.RATE, "LP A SPEED"),
    LP_B_SPEED(Kind.RATE, "LP B SPEED"),
    HP_A_SPEED(Kind.RATE, "HP A SPEED"),
    HP_B_SPEED(Kind.RATE, "HP B SPEED"),
    COMP_AUTO(Kind.AUTO, "COMP. AUTO"),
    P_101_STARTER(Kind.BREAKER, "P-101 STARTER"),
    P_102_STARTER(Kind.BREAKER, "P-102 STARTER"),
    P_103_STARTER(Kind.BREAKER, "P-103 STARTER"),
    P_201_STARTER(Kind.BREAKER, "P-201 STARTER"),
    P_202_STARTER(Kind.BREAKER, "P-202 STARTER"),
    P_203_STARTER(Kind.BREAKER, "P-203 STARTER"),
    P_101_INLET(Kind.TOGGLE, "P-101 INLET"),
    P_102_INLET(Kind.TOGGLE, "P-102 INLET"),
    P_103_INLET(Kind.TOGGLE, "P-103 INLET"),
    P_201_INLET(Kind.TOGGLE, "P-201 INLET"),
    P_202_INLET(Kind.TOGGLE, "P-202 INLET"),
    P_203_INLET(Kind.TOGGLE, "P-203 INLET"),
    P_101_OUTLET(Kind.TOGGLE, "P-101 OUTLET"),
    P_102_OUTLET(Kind.TOGGLE, "P-102 OUTLET"),
    P_103_OUTLET(Kind.TOGGLE, "P-103 OUTLET"),
    P_201_OUTLET(Kind.TOGGLE, "P-201 OUTLET"),
    P_202_OUTLET(Kind.TOGGLE, "P-202 OUTLET"),
    P_203_OUTLET(Kind.TOGGLE, "P-203 OUTLET"),
    P_101_SPEED(Kind.RATE, "P-101 SPEED"),
    P_102_SPEED(Kind.RATE, "P-102 SPEED"),
    P_103_SPEED(Kind.RATE, "P-103 SPEED"),
    P_201_SPEED(Kind.RATE, "P-201 SPEED"),
    P_202_SPEED(Kind.RATE, "P-202 SPEED"),
    P_203_SPEED(Kind.RATE, "P-203 SPEED"),
    MAIN_AUTO(Kind.AUTO, "MAIN AUTO"),
    SURFACE_AUTO(Kind.AUTO, "SURFACE AUTO"),
    COOLER_FANS(Kind.TOGGLE, "COOLER FANS"),
    FAN_SPEED(Kind.RATE, "FAN SPEED"),
    TURBINE_START(Kind.BREAKER, "TURBINE START"),
    TURBINE_INLET(Kind.RATE3, "TURBINE INLET"),
    TURBINE_SPEED(Kind.RATE, "TURBINE SPEED"),
    VENT_CHAMBER(Kind.TOGGLE, "VENT CHAMBER"),
    FLOOD_A_STARTER(Kind.BREAKER, "FLOOD A STARTER"),
    FLOOD_B_STARTER(Kind.BREAKER, "FLOOD B STARTER"),
    FLOOD_A_INLET(Kind.TOGGLE, "FLOOD A INLET"),
    FLOOD_B_INLET(Kind.TOGGLE, "FLOOD B INLET"),
    FLOOD_A_OUTLET(Kind.TOGGLE, "FLOOD A OUTLET"),
    FLOOD_B_OUTLET(Kind.TOGGLE, "FLOOD B OUTLET"),
    BREAKER_52A1(Kind.BREAKER, "BREAKER 52A1"),
    BREAKER_52A2(Kind.BREAKER, "BREAKER 52A2"),
    BREAKER_52B1(Kind.BREAKER, "BREAKER 52B1"),
    BREAKER_52S1(Kind.BREAKER, "BREAKER 52S1"),
    BREAKER_52G1(Kind.BREAKER, "BREAKER 52G1"),
    BREAKER_52F1(Kind.BREAKER, "BREAKER 52F1"),
    BREAKER_52E1(Kind.BREAKER, "BREAKER 52E1"),
    BREAKER_52E2(Kind.BREAKER, "BREAKER 52E2"),
    BREAKER_52F2(Kind.BREAKER, "BREAKER 52F2"),
    BREAKER_52F3(Kind.BREAKER, "BREAKER 52F3"),
    BREAKER_52F4(Kind.BREAKER, "BREAKER 52F4"),
    BREAKER_52F5(Kind.BREAKER, "BREAKER 52F5"),
    BREAKER_52F6(Kind.BREAKER, "BREAKER 52F6"),
    BREAKER_52F7(Kind.BREAKER, "BREAKER 52F7"),
    BREAKER_52F8(Kind.BREAKER, "BREAKER 52F8"),
    START_CIRCUIT(Kind.BREAKER, "START CIRCUIT"),
    MASS_WARMING(Kind.RATE, "MASS WARMING"),
    MASS_MAGNETS(Kind.TOGGLE, "MASS MAGNETS"),
    MASS_COOLING(Kind.RATE, "MASS COOLING"),
    MASS_CURRENT(Kind.RATE, "MASS CURRENT"),
    MASS_AUTO(Kind.AUTO, "MASS AUTO"),
    FREQUENCY(Kind.RATE, "FREQUENCY"),
    VOLTAGE(Kind.RATE, "VOLTAGE"),
    BREAKER_52M1(Kind.BREAKER, "BREAKER 52M1"),
    MASS_READY(Kind.TOGGLE, "MASS READY"),
    APRM_SETPOINT(Kind.RATE3, "MANUAL SETPOINT"),
    ADS_INHIBIT(Kind.TOGGLE, "ADS INHIBIT");

    public enum Kind { MODE, TOGGLE, AUTO, SHOT, BREAKER, RATE, RATE3, COVER }

    public static final int AUTO_COOLING = 2;
    public static final PlantControl[] AUTOS = {CORE_AUTO, LASER_AUTO, CHAMBER_AUTO, COMP_AUTO, MAIN_AUTO, SURFACE_AUTO, MASS_AUTO};

    private static final Map<String, PlantControl> BY_ID = new HashMap<>();

    static {
        for (PlantControl c : values()) BY_ID.put(c.id, c);
    }

    public final Kind kind;
    public final String label;
    public final String id;

    PlantControl(Kind kind, String label) {
        this.kind = kind;
        this.label = label;
        this.id = idOf(label);
    }

    public static String idOf(String label) {
        return label.toLowerCase(Locale.ROOT).replace(' ', '_').replace('-', '_').replace('|', '_').replace(".", "");
    }

    public static PlantControl byId(String id) {
        return BY_ID.get(id);
    }

    public PlantControl plus(int n) {
        return values()[ordinal() + n];
    }

    public boolean isSwitch() {
        return kind == Kind.TOGGLE || kind == Kind.AUTO || kind == Kind.BREAKER || kind == Kind.SHOT;
    }

    public boolean isRate() {
        return kind == Kind.RATE || kind == Kind.RATE3;
    }
}
