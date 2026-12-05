package dev.mirny.zarya.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ReactorConstants;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class CoreCommands {
    private CoreCommands() {
    }

    @SubscribeEvent
    public static void onClientCommands(RegisterClientCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("zcore")
                .executes(ctx -> status(ctx.getSource()))
                .then(Commands.literal("radius").then(Commands.argument("blocks", FloatArgumentType.floatArg(1F, 16F)).executes(ctx -> {
                    CoreSettings.setRadius(FloatArgumentType.getFloat(ctx, "blocks"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("rim").then(Commands.argument("power", FloatArgumentType.floatArg(0.5F, 8F)).executes(ctx -> {
                    CoreSettings.setRim(FloatArgumentType.getFloat(ctx, "power"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("bloom").then(Commands.argument("value", FloatArgumentType.floatArg(0F, 5F)).executes(ctx -> {
                    CoreSettings.setBloom(FloatArgumentType.getFloat(ctx, "value"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("field")
                        .then(Commands.argument("on", BoolArgumentType.bool()).executes(ctx -> {
                            CoreSettings.setFieldOn(BoolArgumentType.getBool(ctx, "on"));
                            return status(ctx.getSource());
                        }))
                        .then(Commands.argument("radius", FloatArgumentType.floatArg(0F, 60F))
                                .then(Commands.argument("width", FloatArgumentType.floatArg(0.5F, 12F)).executes(ctx -> {
                                    CoreSettings.setField(FloatArgumentType.getFloat(ctx, "radius"), FloatArgumentType.getFloat(ctx, "width"));
                                    return status(ctx.getSource());
                                }))))
                .then(Commands.literal("motes")
                        .then(Commands.argument("count", IntegerArgumentType.integer(0, 1000)).executes(ctx -> {
                            CoreSettings.setMotes(IntegerArgumentType.getInteger(ctx, "count"), CoreSettings.moteRadius());
                            return status(ctx.getSource());
                        }).then(Commands.argument("radius", FloatArgumentType.floatArg(8F, 100F)).executes(ctx -> {
                            CoreSettings.setMotes(IntegerArgumentType.getInteger(ctx, "count"), FloatArgumentType.getFloat(ctx, "radius"));
                            return status(ctx.getSource());
                        }))))
                .then(Commands.literal("flare").then(Commands.argument("strength", FloatArgumentType.floatArg(0F, 3F)).executes(ctx -> {
                    CoreSettings.setFlare(FloatArgumentType.getFloat(ctx, "strength"), CoreSettings.flareSize());
                    return status(ctx.getSource());
                }).then(Commands.argument("size", FloatArgumentType.floatArg(0.2F, 3F)).executes(ctx -> {
                    CoreSettings.setFlare(FloatArgumentType.getFloat(ctx, "strength"), FloatArgumentType.getFloat(ctx, "size"));
                    return status(ctx.getSource());
                }))))
                .then(Commands.literal("ejecta").then(Commands.argument("scale", FloatArgumentType.floatArg(0F, 5F)).executes(ctx -> {
                    CoreSettings.setEjecta(FloatArgumentType.getFloat(ctx, "scale"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("lens").then(Commands.argument("strength", FloatArgumentType.floatArg(0F, 2F)).executes(ctx -> {
                    CoreSettings.setLens(FloatArgumentType.getFloat(ctx, "strength"), CoreSettings.lensSteps(), CoreSettings.lensScale());
                    return status(ctx.getSource());
                }).then(Commands.argument("steps", FloatArgumentType.floatArg(40F, 400F)).executes(ctx -> {
                    CoreSettings.setLens(FloatArgumentType.getFloat(ctx, "strength"), FloatArgumentType.getFloat(ctx, "steps"), CoreSettings.lensScale());
                    return status(ctx.getSource());
                }).then(Commands.argument("scale", FloatArgumentType.floatArg(0.2F, 1F)).executes(ctx -> {
                    CoreSettings.setLens(FloatArgumentType.getFloat(ctx, "strength"), FloatArgumentType.getFloat(ctx, "steps"), FloatArgumentType.getFloat(ctx, "scale"));
                    return status(ctx.getSource());
                })))))
                .then(Commands.literal("spin").then(Commands.argument("value", FloatArgumentType.floatArg(0F, 0.99F)).executes(ctx -> {
                    CoreSettings.setSpin(FloatArgumentType.getFloat(ctx, "value"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("horizon").then(Commands.argument("blocks", FloatArgumentType.floatArg(0.2F, 6F)).executes(ctx -> {
                    CoreSettings.setHorizon(FloatArgumentType.getFloat(ctx, "blocks"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("disk").then(Commands.argument("gain", FloatArgumentType.floatArg(0F, 5F)).executes(ctx -> {
                    CoreSettings.setDisk(FloatArgumentType.getFloat(ctx, "gain"));
                    return status(ctx.getSource());
                }).then(Commands.argument("speed", FloatArgumentType.floatArg(0F, 20F)).executes(ctx -> {
                    CoreSettings.setDisk(FloatArgumentType.getFloat(ctx, "gain"));
                    CoreSettings.setDiskSpeed(FloatArgumentType.getFloat(ctx, "speed"));
                    return status(ctx.getSource());
                }))))
                .then(Commands.literal("rings")
                        .then(Commands.literal("auto").executes(ctx -> ringsMode(ctx.getSource(), CoreSettings.RINGS_AUTO)))
                        .then(Commands.literal("on").executes(ctx -> ringsMode(ctx.getSource(), CoreSettings.RINGS_ON)))
                        .then(Commands.literal("off").executes(ctx -> ringsMode(ctx.getSource(), CoreSettings.RINGS_OFF)))
                        .then(Commands.argument("rate", FloatArgumentType.floatArg(1F, 30F)).executes(ctx -> {
                            CoreSettings.setRings(FloatArgumentType.getFloat(ctx, "rate"), CoreSettings.ringSpeed());
                            return status(ctx.getSource());
                        }).then(Commands.argument("speed", FloatArgumentType.floatArg(1F, 40F)).executes(ctx -> {
                            CoreSettings.setRings(FloatArgumentType.getFloat(ctx, "rate"), FloatArgumentType.getFloat(ctx, "speed"));
                            return status(ctx.getSource());
                        }))))
                .then(Commands.literal("light")
                        .then(Commands.literal("on").then(Commands.argument("on", BoolArgumentType.bool()).executes(ctx -> {
                            CoreLightSettings.setEnabled(BoolArgumentType.getBool(ctx, "on"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("gain").then(Commands.argument("value", FloatArgumentType.floatArg(0F, 20F)).executes(ctx -> {
                            CoreLightSettings.setGain(FloatArgumentType.getFloat(ctx, "value"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("range").then(Commands.argument("blocks", FloatArgumentType.floatArg(4F, 75F)).executes(ctx -> {
                            CoreLightSettings.setRange(FloatArgumentType.getFloat(ctx, "blocks"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("floor").then(Commands.argument("value", FloatArgumentType.floatArg(0F, 1F)).executes(ctx -> {
                            CoreLightSettings.setFloor(FloatArgumentType.getFloat(ctx, "value"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("peak").then(Commands.argument("value", FloatArgumentType.floatArg(0.5F, 6F)).executes(ctx -> {
                            CoreLightSettings.setPeak(FloatArgumentType.getFloat(ctx, "value"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("debug").then(Commands.argument("mode", IntegerArgumentType.integer(0, 4)).executes(ctx -> {
                            CoreLightSettings.setDebug(IntegerArgumentType.getInteger(ctx, "mode"));
                            return status(ctx.getSource());
                        }))))
                .then(Commands.literal("volume")
                        .then(Commands.literal("auto").executes(ctx -> volumeMode(ctx.getSource(), CoreLightSettings.Volume.AUTO)))
                        .then(Commands.literal("on").executes(ctx -> volumeMode(ctx.getSource(), CoreLightSettings.Volume.ON)))
                        .then(Commands.literal("off").executes(ctx -> volumeMode(ctx.getSource(), CoreLightSettings.Volume.OFF)))
                        .then(Commands.literal("gain").then(Commands.argument("value", FloatArgumentType.floatArg(0F, 4F)).executes(ctx -> {
                            CoreLightSettings.setVolumeGain(FloatArgumentType.getFloat(ctx, "value"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("haze").then(Commands.argument("value", FloatArgumentType.floatArg(0F, 1F)).executes(ctx -> {
                            CoreLightSettings.setHaze(FloatArgumentType.getFloat(ctx, "value"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("steps").then(Commands.argument("count", IntegerArgumentType.integer(8, 64)).executes(ctx -> {
                            CoreLightSettings.setSteps(IntegerArgumentType.getInteger(ctx, "count"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("falloff").then(Commands.argument("exponent", FloatArgumentType.floatArg(0.5F, 2.5F)).executes(ctx -> {
                            CoreLightSettings.setFalloff(FloatArgumentType.getFloat(ctx, "exponent"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("peak").then(Commands.argument("value", FloatArgumentType.floatArg(0.1F, 8F)).executes(ctx -> {
                            CoreLightSettings.setVolumePeak(FloatArgumentType.getFloat(ctx, "value"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("disk").then(Commands.argument("gain", FloatArgumentType.floatArg(0F, 2F)).executes(ctx -> {
                            CoreLightSettings.setDiskGain(FloatArgumentType.getFloat(ctx, "gain"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("air").then(Commands.argument("share", FloatArgumentType.floatArg(0F, 1F)).executes(ctx -> {
                            CoreLightSettings.setAirShare(FloatArgumentType.getFloat(ctx, "share"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("rays").then(Commands.argument("count", IntegerArgumentType.integer(8, 128)).executes(ctx -> {
                            CoreLightSettings.setRays(IntegerArgumentType.getInteger(ctx, "count"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("softness").then(Commands.argument("blocks", FloatArgumentType.floatArg(0F, 8F)).executes(ctx -> {
                            CoreLightSettings.setSoftness(FloatArgumentType.getFloat(ctx, "blocks"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("clear").then(Commands.argument("blocks", FloatArgumentType.floatArg(0.5F, 40F)).executes(ctx -> {
                            CoreLightSettings.setClear(FloatArgumentType.getFloat(ctx, "blocks"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("reach").then(Commands.argument("share", FloatArgumentType.floatArg(0.3F, 1F)).executes(ctx -> {
                            CoreLightSettings.setReach(FloatArgumentType.getFloat(ctx, "share"));
                            return status(ctx.getSource());
                        })))
                        .then(Commands.literal("upsample")
                                .then(Commands.literal("on").executes(ctx -> {
                                    CoreLightSettings.setUpsample(true);
                                    return status(ctx.getSource());
                                }))
                                .then(Commands.literal("off").executes(ctx -> {
                                    CoreLightSettings.setUpsample(false);
                                    return status(ctx.getSource());
                                }))))
                .then(Commands.literal("test").then(Commands.argument("unrest", FloatArgumentType.floatArg(0F, CoreLook.MAX_UNREST)).executes(ctx -> {
                    CoreSettings.setTest(FloatArgumentType.getFloat(ctx, "unrest"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("clock")
                        .then(Commands.argument("seconds", FloatArgumentType.floatArg(0F, (float) dev.mirny.zarya.common.ReactorConstants.P4_LENGTH)).executes(ctx -> {
                            CoreSettings.setClock(FloatArgumentType.getFloat(ctx, "seconds"));
                            return status(ctx.getSource());
                        }))
                        .then(Commands.literal("off").executes(ctx -> {
                            CoreSettings.clearClock();
                            return status(ctx.getSource());
                        })))
                .then(Commands.literal("auto").executes(ctx -> {
                    CoreSettings.clearTest();
                    CoreSettings.clearClock();
                    return status(ctx.getSource());
                }))
                .then(Commands.literal("reset").executes(ctx -> {
                    CoreSettings.reset();
                    CoreLightSettings.reset();
                    return status(ctx.getSource());
                })));
    }

    private static int ringsMode(CommandSourceStack source, int mode) {
        CoreSettings.setRingsMode(mode);
        return status(source);
    }

    private static int volumeMode(CommandSourceStack source, CoreLightSettings.Volume mode) {
        CoreLightSettings.setVolume(mode);
        return status(source);
    }

    private static int status(CommandSourceStack source) {
        float test = CoreSettings.test();
        String testText = test < 0 ? "off (the core follows the reactor)"
                : String.format(Locale.ROOT, "lit at unrest %.2f (0 calm, 1 to 3 = P1 to P3)", test);
        int ringsMode = CoreSettings.rings();
        String ringsText = ringsMode == CoreSettings.RINGS_ON ? "always on" : ringsMode == CoreSettings.RINGS_OFF ? "off" : "on in the MRSA overload";
        float fieldRadius = CoreSettings.fieldRadius();
        String text = String.format(Locale.ROOT, "Reactor core: radius %.1f, rim power %.1f, bloom %.2f, field %s (radius %s, width %.1f), motes %d within %.0f, lens flare x%.2f at size x%.2f, ejecta x%.2f, singularity: spin %.2f, horizon radius %.2f blocks, lens x%.2f (%.0f steps at %.2f of the screen's size), disk x%.2f turning x%.1f, rings %s (%.0f a second from each end at %.0f blocks a second), test %s",
                CoreSettings.radius(), CoreSettings.rim(), CoreSettings.bloom(), CoreSettings.field() ? "on" : "off",
                fieldRadius <= 0 ? "from the MRSA arrays" : String.format(Locale.ROOT, "%.1f", fieldRadius), CoreSettings.fieldWidth(),
                CoreSettings.motes(), CoreSettings.moteRadius(), CoreSettings.flare(), CoreSettings.flareSize(), CoreSettings.ejecta(), CoreSettings.spin(), CoreSettings.horizon(), CoreSettings.lens(), CoreSettings.lensSteps(), CoreSettings.lensScale(), CoreSettings.disk(), CoreSettings.diskSpeed(), ringsText, CoreSettings.ringRate(),
                CoreSettings.ringSpeed(), testText);
        source.sendSuccess(() -> Component.literal(text), false);
        source.sendSuccess(() -> Component.literal(CoreLights.status()), false);
        source.sendSuccess(() -> Component.literal(CoreVolume.status()), false);
        return 1;
    }
}
