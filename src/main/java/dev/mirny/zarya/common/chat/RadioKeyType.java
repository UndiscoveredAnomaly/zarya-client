package dev.mirny.zarya.common.chat;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

public enum RadioKeyType {
    COMMAND("Command", EnumSet.of(RadioChannel.COMMAND), EnumSet.noneOf(RadioChannel.class)),
    ENGINEERING("Engineering", EnumSet.of(RadioChannel.ENGINEERING), EnumSet.noneOf(RadioChannel.class)),
    REACTOR_OPS("Reactor Ops", EnumSet.of(RadioChannel.REACTOR_OPS), EnumSet.noneOf(RadioChannel.class)),
    REQUISITIONS("Requisitions", EnumSet.of(RadioChannel.REQUISITIONS), EnumSet.noneOf(RadioChannel.class)),
    MEDICAL("Medical", EnumSet.of(RadioChannel.MEDICAL), EnumSet.noneOf(RadioChannel.class)),
    SERVICE("Service", EnumSet.of(RadioChannel.SERVICE), EnumSet.noneOf(RadioChannel.class)),
    SCIENCE("Science", EnumSet.of(RadioChannel.SCIENCE), EnumSet.noneOf(RadioChannel.class)),
    SECURITY("Security", EnumSet.of(RadioChannel.SECURITY), EnumSet.noneOf(RadioChannel.class)),
    CHIEF_ENGINEER("Chief Engineer", EnumSet.of(RadioChannel.ENGINEERING, RadioChannel.COMMAND), EnumSet.noneOf(RadioChannel.class)),
    HEAD_REACTOR_OPS("Head of Reactor Ops", EnumSet.of(RadioChannel.REACTOR_OPS, RadioChannel.COMMAND), EnumSet.noneOf(RadioChannel.class)),
    HEAD_SECURITY("Head of Security", EnumSet.of(RadioChannel.SECURITY, RadioChannel.COMMAND), EnumSet.noneOf(RadioChannel.class)),
    RESEARCH_DIRECTOR("Research Director", EnumSet.of(RadioChannel.SCIENCE, RadioChannel.COMMAND), EnumSet.noneOf(RadioChannel.class)),
    CHIEF_MEDICAL("Chief Medical Officer", EnumSet.of(RadioChannel.MEDICAL, RadioChannel.COMMAND), EnumSet.noneOf(RadioChannel.class)),
    REQUISITIONS_LEAD("Requisitions Lead", EnumSet.of(RadioChannel.REQUISITIONS, RadioChannel.COMMAND), EnumSet.noneOf(RadioChannel.class)),
    EXECUTIVE_OFFICER("Executive Officer", EnumSet.of(RadioChannel.SERVICE, RadioChannel.COMMAND), EnumSet.noneOf(RadioChannel.class)),
    CAPTAIN("Captain", EnumSet.of(RadioChannel.COMMAND, RadioChannel.ENGINEERING, RadioChannel.REACTOR_OPS,
            RadioChannel.REQUISITIONS, RadioChannel.MEDICAL, RadioChannel.SERVICE, RadioChannel.SCIENCE, RadioChannel.SECURITY),
            EnumSet.noneOf(RadioChannel.class)),
    SYNDICATE("Syndicate", EnumSet.complementOf(EnumSet.of(RadioChannel.CENTRAL_COMMAND)), EnumSet.of(RadioChannel.SYNDICATE)),
    CENTRAL_COMMAND("Central Command", EnumSet.of(RadioChannel.CENTRAL_COMMAND), EnumSet.noneOf(RadioChannel.class));

    private final String label;
    private final Set<RadioChannel> hears;
    private final Set<RadioChannel> speaks;

    RadioKeyType(String label, Set<RadioChannel> hears, Set<RadioChannel> speaks) {
        this.label = label;
        this.hears = hears;
        this.speaks = speaks;
    }

    public String label() {
        return label;
    }

    public Set<RadioChannel> hears() {
        return EnumSet.copyOf(hears);
    }

    public Set<RadioChannel> speaks() {
        return speaks.isEmpty() ? EnumSet.noneOf(RadioChannel.class) : EnumSet.copyOf(speaks);
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static RadioKeyType byId(String id) {
        for (RadioKeyType type : values()) if (type.id().equals(id)) return type;
        return null;
    }
}
