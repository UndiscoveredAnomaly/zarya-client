package dev.mirny.zarya.access;

public interface Linkable {
    int linkId();

    void setLinkId(int id);

    boolean linkStartsOn();

    String linkLabel();

    void unlinked();
}
