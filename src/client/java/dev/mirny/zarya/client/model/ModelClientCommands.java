package dev.mirny.zarya.client.model;

import dev.mirny.zarya.common.FiguraMixinPlugin;
import dev.mirny.zarya.common.ModelKind;
import java.util.ArrayList;
import java.util.List;

public final class ModelClientCommands {
    private ModelClientCommands() {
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
        return suggestions();
    }

    public static void apply(String name) {
        use(name);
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
        if (kind == ModelKind.FIGURA) {
            if (figuraProblem()) return 0;
            FiguraBridge.use(name);
        } else {
            CpmBridge.use(name);
        }
        return 1;
    }
}
