package dev.mirny.zarya.mixin.client;

import com.mojang.blaze3d.audio.SoundBuffer;
import java.nio.ByteBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SoundBuffer.class)
public interface SoundBufferAccessor {
    @Accessor("data")
    ByteBuffer zarya$data();

    @Accessor("data")
    void zarya$setData(ByteBuffer data);

    @Accessor("hasAlBuffer")
    void zarya$setHasAlBuffer(boolean has);
}
