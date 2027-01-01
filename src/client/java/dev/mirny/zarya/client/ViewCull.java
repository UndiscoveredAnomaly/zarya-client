package dev.mirny.zarya.client;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.AABB;

final class ViewCull {
    private static Frustum frustum;

    private ViewCull() {
    }

    static void frame(Frustum current) {
        frustum = current;
    }

    static Frustum current() {
        return frustum;
    }

    static boolean hidden(AABB box) {
        return frustum != null && !ShaderPacks.shadowPass() && !frustum.isVisible(box);
    }
}
