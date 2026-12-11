package dev.mirny.zarya.common;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import java.util.Map;
import org.slf4j.Logger;

public final class CommandRoots {
    private static final Logger LOGGER = LogUtils.getLogger();

    private CommandRoots() {
    }

    public static <S> void remove(CommandDispatcher<S> dispatcher, String... names) {
        try {
            CommandNode<S> root = dispatcher.getRoot();
            for (String field : new String[] {"children", "literals"}) {
                Field map = CommandNode.class.getDeclaredField(field);
                map.setAccessible(true);
                Map<?, ?> entries = (Map<?, ?>) map.get(root);
                for (String name : names) entries.remove(name);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.error("Could not remove the commands {}", String.join(", ", names), e);
        }
    }
}
