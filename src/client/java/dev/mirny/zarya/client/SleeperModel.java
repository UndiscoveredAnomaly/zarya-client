package dev.mirny.zarya.client;

import dev.mirny.zarya.entity.SleeperEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;

final class SleeperModel extends PlayerModel<SleeperEntity> {
    static final float HEAD_DOWN = 66;
    private static final float ARMS = 0.05F;
    private static final double BREATH = 1.7;

    SleeperModel(ModelPart root) {
        super(root, false);
    }

    static float breath(SleeperEntity body, float partialTick) {
        return (float) (Math.sin((body.tickCount + partialTick + body.getId() * 7) / 20 * 1.6) * BREATH);
    }

    @Override
    public void setupAnim(SleeperEntity body, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        boolean slumped = body.slumped() && !body.inPod();
        crouching = slumped;
        super.setupAnim(body, limbSwing, limbSwingAmount, age, headYaw, headPitch);
        if (!slumped) return;
        rightArm.xRot = ARMS + breath(body, 0) * (float) Math.PI / 180;
        leftArm.xRot = rightArm.xRot;
        rightSleeve.copyFrom(rightArm);
        leftSleeve.copyFrom(leftArm);
    }
}
