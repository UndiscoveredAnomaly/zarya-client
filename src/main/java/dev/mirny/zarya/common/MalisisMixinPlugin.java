package dev.mirny.zarya.common;

import java.util.List;
import java.util.Set;
import com.mojang.logging.LogUtils;
import net.neoforged.fml.loading.LoadingModList;
import org.slf4j.Logger;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class MalisisMixinPlugin implements IMixinConfigPlugin {
    public static final String SUPPORTED_VERSION = "1.0.20";

    private static final Logger LOGGER = LogUtils.getLogger();

    private boolean apply;

    @Override
    public void onLoad(String mixinPackage) {
        apply = false;
        LoadingModList list = LoadingModList.get();
        if (list == null) return;
        for (var mod : list.getMods()) {
            if (!mod.getModId().equals("malisisdoorsreborn")) continue;
            apply = mod.getVersion().toString().equals(SUPPORTED_VERSION);
            if (!apply) {
                LOGGER.warn("Malisis Doors Reborn {} is not {}, the door fixes are off", mod.getVersion(), SUPPORTED_VERSION);
            }
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return apply;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, org.objectweb.asm.tree.ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
