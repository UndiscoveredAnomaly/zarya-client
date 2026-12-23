package dev.mirny.zarya.common.chat;

import dev.mirny.zarya.access.AccessFlag;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public final class RadioAccess {
    public static final int KEY_SLOTS = 3;

    private RadioAccess() {
    }

    public static Set<RadioChannel> hears(Collection<RadioKeyType> keys) {
        Set<RadioChannel> out = EnumSet.of(RadioChannel.COMMON);
        for (RadioKeyType key : keys) out.addAll(key.hears());
        return out;
    }

    public static List<RadioChannel> listed(Collection<RadioKeyType> keys) {
        List<RadioChannel> out = new ArrayList<>(hears(keys));
        if (out.remove(RadioChannel.COMMAND)) out.add(RadioChannel.COMMAND);
        return out;
    }

    public static String prefix(RadioChannel channel) {
        return channel == RadioChannel.COMMON ? String.valueOf(channel.key()) : ":" + channel.key();
    }

    public static Set<RadioChannel> headsetSpeaks(boolean twoWay, Collection<RadioKeyType> keys) {
        Set<RadioChannel> out = EnumSet.noneOf(RadioChannel.class);
        if (twoWay) out.addAll(hears(keys));
        for (RadioKeyType key : keys) out.addAll(key.speaks());
        return out;
    }

    public static RadioChannel serverOf(RadioChannel channel) {
        if (channel == RadioChannel.SYNDICATE) return RadioChannel.COMMON;
        if (channel == RadioChannel.CENTRAL_COMMAND) return null;
        return channel;
    }

    public static List<RadioChannel> serverChannels() {
        List<RadioChannel> out = new ArrayList<>();
        for (RadioChannel channel : RadioChannel.values()) if (serverOf(channel) == channel) out.add(channel);
        return out;
    }

    public static boolean serverOn(RadioChannel channel, Set<RadioChannel> offline) {
        RadioChannel server = serverOf(channel);
        return server == null || !offline.contains(server);
    }

    public static boolean headsetHears(Collection<RadioKeyType> keys, RadioChannel channel, Set<RadioChannel> offline) {
        return hears(keys).contains(channel) && serverOn(channel, offline);
    }

    public static boolean headsetSpeaks(boolean twoWay, Collection<RadioKeyType> keys, RadioChannel channel, Set<RadioChannel> offline) {
        return headsetSpeaks(twoWay, keys).contains(channel) && serverOn(channel, offline);
    }

    public static RadioChannel channelOfFlag(AccessFlag flag) {
        return switch (flag) {
            case SERVICE -> RadioChannel.SERVICE;
            case ENGINEERING -> RadioChannel.ENGINEERING;
            case REACTOR_CONTROL -> RadioChannel.REACTOR_OPS;
            case RESEARCH -> RadioChannel.SCIENCE;
            case REQUISITIONS -> RadioChannel.REQUISITIONS;
            case MEDICAL -> RadioChannel.MEDICAL;
            case SECURITY -> RadioChannel.SECURITY;
            case COMMAND -> RadioChannel.COMMAND;
            default -> null;
        };
    }

    public static Set<RadioChannel> intercomChannels(Set<AccessFlag> flags) {
        Set<RadioChannel> out = EnumSet.of(RadioChannel.COMMON);
        for (AccessFlag flag : flags) {
            RadioChannel channel = channelOfFlag(flag);
            if (channel != null) out.add(channel);
        }
        return out;
    }

    public record Headset(boolean twoWay, List<RadioKeyType> keys) {
    }

    public enum Transmit {
        INTERCOM,
        HEADSET,
        NO_ACCESS,
        OFFLINE,
        NONE
    }

    public static Transmit transmit(boolean nearIntercom, Set<RadioChannel> intercomChannels, Headset headset,
                                    RadioChannel channel, Set<RadioChannel> offline) {
        if (nearIntercom && intercomChannels.contains(channel)) return Transmit.INTERCOM;
        if (headset != null && headsetSpeaks(headset.twoWay(), headset.keys(), channel, offline)) return Transmit.HEADSET;
        if (headset != null && headsetSpeaks(headset.twoWay(), headset.keys()).contains(channel)) return Transmit.OFFLINE;
        return nearIntercom ? Transmit.NO_ACCESS : Transmit.NONE;
    }

    public static boolean receives(Headset headset, Set<RadioChannel> intercomChannels, RadioChannel channel, Set<RadioChannel> offline) {
        if (intercomChannels.contains(channel)) return true;
        return headset != null && headsetHears(headset.keys(), channel, offline);
    }

    public static boolean inIntercomVolume(int dx, int dy, int dz) {
        return Math.abs(dx) <= 1 && Math.abs(dy) <= 1 && Math.abs(dz) <= 1;
    }
}
