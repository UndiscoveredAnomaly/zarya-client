package dev.mirny.zarya.client.model;

import dev.mirny.zarya.client.BodyVitalsClient;
import dev.mirny.zarya.common.BodyVitals;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.entries.FiguraAPI;
import org.figuramc.figura.entries.annotations.FiguraAPIPlugin;
import org.figuramc.figura.lua.LuaWhitelist;

@FiguraAPIPlugin
@LuaWhitelist
public class ZaryaFiguraApi implements FiguraAPI {
    private final UUID owner;

    public ZaryaFiguraApi() {
        this(null);
    }

    ZaryaFiguraApi(UUID owner) {
        this.owner = owner;
    }

    @Override
    public FiguraAPI build(Avatar avatar) {
        return new ZaryaFiguraApi(avatar.owner);
    }

    @Override
    public String getName() {
        return "zarya";
    }

    @Override
    public Collection<Class<?>> getWhitelistedClasses() {
        return List.of(ZaryaFiguraApi.class);
    }

    @Override
    public Collection<Class<?>> getDocsClasses() {
        return List.of();
    }

    private BodyVitals vitals() {
        BodyVitals known = owner == null ? null : BodyVitalsClient.of(owner);
        return known == null ? BodyVitals.healthy(owner) : known;
    }

    @LuaWhitelist
    public boolean isKnown() {
        return owner != null && BodyVitalsClient.of(owner) != null;
    }

    @LuaWhitelist
    public double getHealth() {
        return vitals().health();
    }

    @LuaWhitelist
    public double getMaxHealth() {
        return BodyVitals.MAX_HEALTH;
    }

    @LuaWhitelist
    public String getState() {
        return vitals().state();
    }

    @LuaWhitelist
    public boolean isDead() {
        return vitals().state().equals(BodyVitals.DEAD);
    }

    @LuaWhitelist
    public boolean isUnconscious() {
        return vitals().unconscious();
    }

    @LuaWhitelist
    public boolean isLying() {
        return vitals().lying();
    }

    @LuaWhitelist
    public boolean isHeartStopped() {
        return vitals().heartStopped();
    }

    @LuaWhitelist
    public boolean isIrradiated() {
        return vitals().irradiated();
    }

    @LuaWhitelist
    public double getDose() {
        return vitals().dose();
    }

    @LuaWhitelist
    public double getBlood() {
        return vitals().blood();
    }

    @LuaWhitelist
    public double getBleeding() {
        return vitals().bleeding();
    }

    @LuaWhitelist
    public double getDamage(String kind) {
        return VitalsReader.damage(vitals(), kind);
    }

    @LuaWhitelist
    public double getPartDamage(String part, String kind) {
        return VitalsReader.part(vitals(), part, kind);
    }

    @LuaWhitelist
    public double getOrganDamage(String organ) {
        return VitalsReader.organ(vitals(), organ);
    }

    @LuaWhitelist
    public List<Map<String, Object>> getWounds(String part) {
        return VitalsReader.wounds(vitals(), part);
    }

    @Override
    public String toString() {
        return "ZaryaAPI";
    }
}
