package dev.mirny.zarya.client.model;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.DetailLevel;
import dev.mirny.zarya.common.FiguraMixinPlugin;
import dev.mirny.zarya.common.ModelKind;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class ModelClientCommands {
    private static ModelKind lastKind = ModelKind.NONE;

    private ModelClientCommands() {
    }

    @SubscribeEvent
    public static void onRegister(RegisterClientCommandsEvent event) {
        register(event.getDispatcher());
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("model")
                .then(Commands.literal("list").executes(ctx -> list()))
                .then(Commands.literal("use").then(Commands.argument("name", StringArgumentType.greedyString())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(suggestions(), builder))
                        .executes(ctx -> use(StringArgumentType.getString(ctx, "name")))))
                .then(Commands.literal("reload").executes(ctx -> reload()))
                .then(Commands.literal("folder")
                        .executes(ctx -> folder(null))
                        .then(Commands.argument("kind", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(List.of("figura", "cpm"), builder))
                                .executes(ctx -> folder(StringArgumentType.getString(ctx, "kind")))))
                .then(Commands.literal("detail")
                        .executes(ctx -> detailStatus())
                        .then(Commands.argument("level", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(DetailLevel.values()).map(DetailLevel::label), builder))
                                .executes(ctx -> detail(StringArgumentType.getString(ctx, "level"))))));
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

    private static int list() {
        List<String> figura = figuraNames();
        List<String> cpm = CpmBridge.names();
        if (figura.isEmpty() && cpm.isEmpty()) {
            ModelClient.say("No models yet. /model folder figura and /model folder cpm open the folders to put them in.");
            return 0;
        }
        if (!figura.isEmpty()) ModelClient.say("Figura avatars: " + String.join(", ", figura));
        if (!cpm.isEmpty()) ModelClient.say("CPM models: " + String.join(", ", cpm));
        return figura.size() + cpm.size();
    }

    private static int use(String text) {
        String name = text.trim();
        ModelKind kind = ModelKind.NONE;
        if (name.regionMatches(true, 0, "figura:", 0, 7)) {
            kind = ModelKind.FIGURA;
            name = name.substring(7).trim();
        } else if (name.regionMatches(true, 0, "cpm:", 0, 4)) {
            kind = ModelKind.CPM;
            name = name.substring(4).trim();
        }
        boolean inFigura = figuraNames().contains(name);
        boolean inCpm = CpmBridge.names().contains(name);
        if (kind == ModelKind.NONE) {
            if (inFigura && inCpm) {
                ModelClient.say("'" + name + "' is both a Figura avatar and a CPM model. Say /model use figura:" + name + " or /model use cpm:" + name + ".");
                return 0;
            }
            kind = inFigura ? ModelKind.FIGURA : ModelKind.CPM;
        }
        lastKind = kind;
        if (kind == ModelKind.FIGURA) {
            if (figuraProblem()) return 0;
            FiguraBridge.use(name);
        } else {
            CpmBridge.use(name);
        }
        return 1;
    }

    private static int reload() {
        if (lastKind == ModelKind.NONE) {
            ModelClient.say("Nothing to reload yet. Use /model use <name> first.");
            return 0;
        }
        if (lastKind == ModelKind.FIGURA) {
            if (figuraProblem() || FiguraBridge.lastName() == null) return 0;
            FiguraBridge.use(FiguraBridge.lastName());
        } else {
            if (CpmBridge.lastName() == null) return 0;
            CpmBridge.use(CpmBridge.lastName());
        }
        return 1;
    }

    private static int folder(String kind) {
        boolean figuraOk = FiguraSupport.present();
        if (kind == null) kind = figuraOk ? "" : "cpm";
        switch (kind.toLowerCase()) {
            case "figura" -> {
                if (figuraProblem()) return 0;
                Util.getPlatform().openPath(FiguraBridge.avatarDirectory());
            }
            case "cpm" -> {
                java.nio.file.Path dir = CpmBridge.directory();
                try {
                    java.nio.file.Files.createDirectories(dir);
                } catch (java.io.IOException e) {
                    ModelClient.say("The CPM folder could not be opened.");
                    return 0;
                }
                Util.getPlatform().openPath(dir);
            }
            default -> {
                ModelClient.say("Which folder? /model folder figura or /model folder cpm.");
                return 0;
            }
        }
        return 1;
    }

    private static int detailStatus() {
        ModelClient.say("Detail of other players' models: " + DetailSettings.describe() + ". Change it with /model detail <off|low|medium|full>.");
        return 1;
    }

    private static int detail(String text) {
        DetailLevel level = DetailLevel.parse(text);
        if (level == null) {
            ModelClient.say("Detail is one of off, low, medium, full.");
            return 0;
        }
        if (!DetailSettings.set(level)) {
            ModelClient.say("The detail setting could not be changed.");
            return 0;
        }
        ModelClient.say("Detail of other players' models is now " + level.label() + ".");
        return 1;
    }
}
