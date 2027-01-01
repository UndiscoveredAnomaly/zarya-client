package dev.mirny.zarya.tablet;

import dev.mirny.zarya.access.AccessFlag;

public enum TabletKind {
    DIRECTOR("SITE DIRECTOR TABLET", "SITE DIRECTOR", AccessFlag.DIRECTOR, 0xFF2F6FD8, new String[]{"ANNOUNCE", "EVACUATION", "CREW", "ALERTS"}),
    REACTOR("REACTOR OPERATIONS TABLET", "CHIEF ENGINEER", AccessFlag.ENGINEERING_HEAD, 0xFFF2BC1A, new String[]{"REACTOR", "LASERS", "COOLANT", "PROTECTION", "POWER"}),
    CREW("CREW MONITOR", "", null, 0xFF5B97BC, new String[]{"CREW", "PINPOINTER"});

    private final String title;
    private final String holder;
    private final AccessFlag flag;
    private final int accent;
    private final String[] tabs;

    TabletKind(String title, String holder, AccessFlag flag, int accent, String[] tabs) {
        this.title = title;
        this.holder = holder;
        this.flag = flag;
        this.accent = accent;
        this.tabs = tabs;
    }

    public String title() {
        return title;
    }

    public String holder() {
        return holder;
    }

    public AccessFlag flag() {
        return flag;
    }

    public int accent() {
        return accent;
    }

    public String[] tabs() {
        return tabs;
    }
}
