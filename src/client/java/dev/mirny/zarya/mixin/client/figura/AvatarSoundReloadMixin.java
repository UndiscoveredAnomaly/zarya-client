package dev.mirny.zarya.mixin.client.figura;

import com.mojang.blaze3d.audio.SoundBuffer;
import com.mojang.logging.LogUtils;
import dev.mirny.zarya.client.model.ReloadableSounds;
import dev.mirny.zarya.mixin.client.SoundBufferAccessor;
import java.util.HashMap;
import java.util.Map;
import org.figuramc.figura.avatar.Avatar;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Avatar.class, remap = false)
public abstract class AvatarSoundReloadMixin implements ReloadableSounds {
    @Shadow
    @Final
    public Map<String, SoundBuffer> customSounds;

    @Unique
    private final Map<String, byte[]> zarya$files = new HashMap<>();

    @Shadow
    public abstract void loadSound(String name, byte[] data) throws Exception;

    @Inject(method = "loadSound", at = @At("TAIL"), remap = false, require = 1)
    private void zarya$remember(String name, byte[] data, CallbackInfo ci) {
        if (customSounds.containsKey(name)) zarya$files.put(name, data);
    }

    @Override
    public void zarya$reloadSounds() {
        for (Map.Entry<String, byte[]> file : Map.copyOf(zarya$files).entrySet()) {
            SoundBuffer old = customSounds.get(file.getKey());
            if (old == null) continue;
            ((SoundBufferAccessor) old).zarya$setHasAlBuffer(false);
            ((SoundBufferAccessor) old).zarya$setData(null);
            try {
                loadSound(file.getKey(), file.getValue());
                SoundBuffer fresh = customSounds.get(file.getKey());
                if (fresh != old) ((SoundBufferAccessor) old).zarya$setData(((SoundBufferAccessor) fresh).zarya$data());
            } catch (Exception e) {
                LogUtils.getLogger().warn("Could not reload the avatar sound {}", file.getKey(), e);
            }
            customSounds.put(file.getKey(), old);
        }
    }
}
