package dev.mirny.zarya.common;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;

public record ChemGuide(List<Entry> entries) {
    public static final List<String> CLASSES = List.of("BASE", "INTERMEDIATE", "MEDICINE", "POISON", "ILLICIT");

    public record Part(String id, int amount) {
    }

    public record Recipe(int kelvin, boolean heated, List<Part> parts, List<Part> catalysts) {
    }

    public record Line(String what, String value, String perUnit, String when, int tone) {
    }

    public record Section(String title, List<Line> lines) {
    }

    public record Entry(String id, String name, int type, int color, String description, String key, double metabolism, int hazardK, String hazard, String source,
                        List<Recipe> recipes,
                        List<Section> sections) {
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeCollection(entries, (b, e) -> {
            b.writeUtf(e.id);
            b.writeUtf(e.name);
            b.writeVarInt(e.type);
            b.writeInt(e.color);
            b.writeUtf(e.description);
            b.writeUtf(e.key);
            b.writeDouble(e.metabolism);
            b.writeVarInt(e.hazardK);
            b.writeUtf(e.hazard);
            b.writeUtf(e.source);
            b.writeCollection(e.recipes, (r, recipe) -> {
                r.writeVarInt(recipe.kelvin);
                r.writeBoolean(recipe.heated);
                r.writeCollection(recipe.parts, (p, part) -> {
                    p.writeUtf(part.id);
                    p.writeVarInt(part.amount);
                });
                r.writeCollection(recipe.catalysts, (p, part) -> {
                    p.writeUtf(part.id);
                    p.writeVarInt(part.amount);
                });
            });
            b.writeCollection(e.sections, (s, section) -> {
                s.writeUtf(section.title);
                s.writeCollection(section.lines, (l, line) -> {
                    l.writeUtf(line.what);
                    l.writeUtf(line.value);
                    l.writeUtf(line.perUnit);
                    l.writeUtf(line.when);
                    l.writeByte(line.tone);
                });
            });
        });
    }

    public static ChemGuide read(FriendlyByteBuf buf) {
        return new ChemGuide(buf.readCollection(ArrayList::new, b -> new Entry(b.readUtf(), b.readUtf(), b.readVarInt(), b.readInt(), b.readUtf(), b.readUtf(), b.readDouble(),
                b.readVarInt(), b.readUtf(), b.readUtf(),
                b.readCollection(ArrayList::new, r -> new Recipe(r.readVarInt(), r.readBoolean(), r.readCollection(ArrayList::new, p -> new Part(p.readUtf(), p.readVarInt())),
                        r.readCollection(ArrayList::new, p -> new Part(p.readUtf(), p.readVarInt())))),
                b.readCollection(ArrayList::new, s -> new Section(s.readUtf(), s.readCollection(ArrayList::new,
                        l -> new Line(l.readUtf(), l.readUtf(), l.readUtf(), l.readUtf(), l.readByte())))))));
    }
}
