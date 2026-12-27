package dev.mirny.zarya.client.model;

import com.mojang.brigadier.CommandDispatcher;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.FiguraMixinPlugin;
import dev.mirny.zarya.common.ModelKind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class ModelClientCommands {
    private static final long CHOICES_MS = 2000;

    private static List<String> choices = List.of();
    private static long choicesAt;

    private ModelClientCommands() {
    }

    @SubscribeEvent
    public static void onRegister(RegisterClientCommandsEvent event) {
        register(event.getDispatcher());
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("model")
                .then(Commands.literal("reload").executes(ctx -> reload())));
    }

    private static int reload() {
        if (ModelClient.reload()) return 1;
        ModelClient.say("Nothing to reload yet. Pick a model on the Character screen first.");
        return 0;
    }

    private static List<String> figuraNames() {
        return FiguraSupport.present() ? FiguraBridge.names() : List.of();
    }

    private static List<String> suggestions() {
        List<String> figura = figuraNames();
        List<String> cpm = CpmBridge.names();
        List<String> out = new ArrayList<>();
        for (String name : figura) out.add(cpm.contains(name) ? "figura:" + name : name);
        for (String name : cpm) out.add(figura.contains(name) ? "cpm:" + name : name);
        return out;
    }

    public static List<String> choices() {
        long now = System.currentTimeMillis();
        if (now - choicesAt >= CHOICES_MS) {
            choices = suggestions();
            choicesAt = now;
        }
        return choices;
    }

    public static void refreshChoices() {
        choicesAt = 0;
    }

    private static boolean figuraProblem() {
        if (!FiguraSupport.installed()) {
            ModelClient.say("Figura is not installed.");
            return true;
        }
        if (!FiguraSupport.present()) {
            ModelClient.say("This version of Figura is not supported. Use " + FiguraMixinPlugin.SUPPORTED_VERSION + ".");
            return true;
        }
        return false;
    }

    static boolean load(String choice) {
        String name = choice.trim();
        ModelKind kind = ModelKind.NONE;
        if (name.regionMatches(true, 0, "figura:", 0, 7)) {
            kind = ModelKind.FIGURA;
            name = name.substring(7).trim();
        } else if (name.regionMatches(true, 0, "cpm:", 0, 4)) {
            kind = ModelKind.CPM;
            name = name.substring(4).trim();
        }
        if (kind == ModelKind.NONE) {
            boolean inFigura = figuraNames().contains(name);
            if (inFigura && CpmBridge.names().contains(name)) {
                ModelClient.say("'" + name + "' is both a Figura avatar and a CPM model.");
                return false;
            }
            kind = inFigura ? ModelKind.FIGURA : ModelKind.CPM;
        }
        if (kind == ModelKind.FIGURA) return !figuraProblem() && FiguraBridge.use(choice, name);
        return CpmBridge.use(choice, name);
    }
}
