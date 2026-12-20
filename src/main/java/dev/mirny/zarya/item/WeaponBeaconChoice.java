package dev.mirny.zarya.item;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public enum WeaponBeaconChoice {
    GOLDEN_DEAGLE("Golden Desert Eagle", "deagle_golden", "357mag", 48, 2, "2 stacks of .357 Magnum"),
    RAGING_HUNTER("Raging Hunter", "taurus500", "500mag", 42, 1, "1 stack of .500 Magnum");

    private static final ResourceLocation GUN_ITEM = ResourceLocation.fromNamespaceAndPath("tacz", "modern_kinetic_gun");
    private static final ResourceLocation AMMO_ITEM = ResourceLocation.fromNamespaceAndPath("tacz", "ammo");

    private final String label;
    private final ResourceLocation gunId;
    private final ResourceLocation ammoId;
    private final int stackSize;
    private final int stacks;
    private final String ammoLine;

    WeaponBeaconChoice(String label, String gun, String ammo, int stackSize, int stacks, String ammoLine) {
        this.label = label;
        this.gunId = ResourceLocation.fromNamespaceAndPath("tacz", gun);
        this.ammoId = ResourceLocation.fromNamespaceAndPath("tacz", ammo);
        this.stackSize = stackSize;
        this.stacks = stacks;
        this.ammoLine = ammoLine;
    }

    public String label() {
        return label;
    }

    public String ammoLine() {
        return ammoLine;
    }

    public static boolean available() {
        return BuiltInRegistries.ITEM.containsKey(GUN_ITEM) && BuiltInRegistries.ITEM.containsKey(AMMO_ITEM);
    }

    public List<ItemStack> build() {
        List<ItemStack> out = new ArrayList<>();
        ItemStack gun = new ItemStack(BuiltInRegistries.ITEM.get(GUN_ITEM));
        CompoundTag gunTag = new CompoundTag();
        gunTag.putString("GunId", gunId.toString());
        gunTag.putString("GunFireMode", "SEMI");
        gunTag.putInt("GunCurrentAmmoCount", 0);
        gun.set(DataComponents.CUSTOM_DATA, CustomData.of(gunTag));
        out.add(gun);
        for (int i = 0; i < stacks; i++) {
            ItemStack ammo = new ItemStack(BuiltInRegistries.ITEM.get(AMMO_ITEM), stackSize);
            CompoundTag ammoTag = new CompoundTag();
            ammoTag.putString("AmmoId", ammoId.toString());
            ammo.set(DataComponents.CUSTOM_DATA, CustomData.of(ammoTag));
            ammo.set(DataComponents.MAX_STACK_SIZE, stackSize);
            out.add(ammo);
        }
        return out;
    }
}
