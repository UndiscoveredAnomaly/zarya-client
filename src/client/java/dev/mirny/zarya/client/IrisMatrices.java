package dev.mirny.zarya.client;

import java.lang.reflect.Method;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

final class IrisMatrices {
    private static final float FOV_TOLERANCE = 0.35F;

    private static boolean resolved;
    private static Object state;
    private static Method projection;
    private static boolean used;

    private IrisMatrices() {
    }

    static Matrix4f projection(Matrix4f fallback) {
        used = false;
        if (!ShaderPacks.inUse()) return fallback;
        if (!resolved) {
            resolved = true;
            try {
                Class<?> type = Class.forName("net.irisshaders.iris.uniforms.CapturedRenderingState");
                state = type.getField("INSTANCE").get(null);
                projection = type.getMethod("getGbufferProjection");
            } catch (ReflectiveOperationException | LinkageError e) {
                state = null;
                projection = null;
            }
        }
        if (projection == null) return fallback;
        try {
            Object value = projection.invoke(state);
            if (!(value instanceof Matrix4fc captured)) return fallback;
            Matrix4f copy = new Matrix4f(captured);
            if (!finite(copy) || Math.abs(copy.m11() - fallback.m11()) > FOV_TOLERANCE * fallback.m11()
                    || Math.abs(copy.m00() - fallback.m00()) > FOV_TOLERANCE * fallback.m00()) return fallback;
            used = true;
            return copy;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return fallback;
        }
    }

    static boolean used() {
        return used;
    }

    private static boolean finite(Matrix4f m) {
        return Float.isFinite(m.m00()) && Float.isFinite(m.m11()) && Float.isFinite(m.m20()) && Float.isFinite(m.m21())
                && Float.isFinite(m.m22()) && Float.isFinite(m.m32());
    }
}
