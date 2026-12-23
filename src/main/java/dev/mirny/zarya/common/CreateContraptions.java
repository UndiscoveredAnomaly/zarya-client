package dev.mirny.zarya.common;

import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.core.BlockPos;

public final class CreateContraptions {
    public static final String CONDUCTOR_BEHAVIOUR = "com.simibubi.create.api.behaviour.interaction.ConductorBlockInteractionBehavior";
    public static final String CONTROLS_BEHAVIOUR = "com.simibubi.create.content.contraptions.actors.trainControls.ControlsInteractionBehaviour";

    private CreateContraptions() {
    }

    public static boolean isBlock(Object contraptionEntity, BlockPos localPos, String behaviourClass) throws ReflectiveOperationException {
        Object contraption = contraptionEntity.getClass().getMethod("getContraption").invoke(contraptionEntity);
        Field interactors = field(contraption.getClass(), "interactors");
        interactors.setAccessible(true);
        Object behaviour = ((Map<?, ?>) interactors.get(contraption)).get(localPos);
        return behaviour != null && isInstanceNamed(behaviour, behaviourClass);
    }

    public static boolean isInstanceNamed(Object value, String className) {
        for (Class<?> c = value.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getName().equals(className)) return true;
        }
        return false;
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
    }
}
