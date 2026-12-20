package dev.mirny.zarya.common.chat;

public enum ChatCategory {
    SAY,
    WHISPER,
    LOOC,
    OOC,
    RADIO,
    DATUM,
    SYSTEM,
    STAFF,
    EMOTE;

    public boolean publicRecord() {
        return this == SAY || this == OOC;
    }

    public boolean speakable() {
        return ordinal() <= RADIO.ordinal() || this == STAFF || this == EMOTE;
    }
}
