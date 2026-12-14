package dev.mirny.zarya.common.chat;

public enum RadioChannel {
    COMMON(';', "Common"),
    COMMAND('c', "Command"),
    ENGINEERING('e', "Engineering"),
    REACTOR_OPS('r', "Reactor Ops"),
    REQUISITIONS('u', "Requisitions"),
    MEDICAL('m', "Medical"),
    CENTRAL_COMMAND('y', "Central Command"),
    SYNDICATE('t', "Syndicate"),
    SERVICE('v', "Service"),
    SCIENCE('n', "Science"),
    SECURITY('s', "Security");

    private final char key;
    private final String label;

    RadioChannel(char key, String label) {
        this.key = key;
        this.label = label;
    }

    public char key() {
        return key;
    }

    public String label() {
        return label;
    }

    public static RadioChannel byLetter(char letter) {
        char lower = Character.toLowerCase(letter);
        for (RadioChannel channel : values()) {
            if (channel != COMMON && channel.key == lower) return channel;
        }
        return null;
    }
}
