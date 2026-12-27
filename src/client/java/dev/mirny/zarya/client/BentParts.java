package dev.mirny.zarya.client;

import net.minecraft.client.model.geom.ModelPart;

public final class BentParts {
    private final ModelPart[] parts;
    private final float[] before;

    public BentParts(ModelPart... parts) {
        this.parts = parts;
        this.before = new float[parts.length * 3];
        for (int i = 0; i < parts.length; i++) {
            before[i * 3] = parts[i].xRot;
            before[i * 3 + 1] = parts[i].yRot;
            before[i * 3 + 2] = parts[i].zRot;
        }
    }

    public void putBack() {
        for (int i = 0; i < parts.length; i++) parts[i].setRotation(before[i * 3], before[i * 3 + 1], before[i * 3 + 2]);
    }
}
