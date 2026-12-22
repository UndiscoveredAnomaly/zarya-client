package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.block.CommsConsoleBE;
import dev.mirny.zarya.block.CommsConsoleBlock;
import dev.mirny.zarya.client.comms.CommsPages;
import dev.mirny.zarya.comms.CommsScreenState;
import dev.mirny.zarya.common.AlertCode;
import dev.mirny.zarya.net.CommsActionPayload;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class CommsInteraction {
    private static final float UNIT = 25.6F / CommsPages.W;
    private static final float SIN = 0.5F;
    private static final float COS = 0.8660254F;
    private static final double TL_X = 28.8;
    private static final double TL_Y = 28.082;
    private static final double TL_Z = 12.880;
    private static final double REACH = 5.5;
    private static final double REFRESH_RANGE = 12;

    private CommsInteraction() {
    }

    private static float partial() {
        return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
    }

    public static float[] aim(CommsConsoleBE be) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return null;
        float pt = partial();
        Vec3 eye = player.getEyePosition(pt);
        Vec3 look = player.getViewVector(pt);
        BlockState state = be.getBlockState();
        double[] a = CommsConsoleBlock.modelPoint(state, be.getBlockPos(), eye);
        double[] b = CommsConsoleBlock.modelPoint(state, be.getBlockPos(), eye.add(look));
        double dx = b[0] - a[0];
        double dy = b[1] - a[1];
        double dz = b[2] - a[2];
        double nDotD = SIN * dy - COS * dz;
        if (Math.abs(nDotD) < 1e-9) return null;
        double t = (SIN * (TL_Y - a[1]) - COS * (TL_Z - a[2])) / nDotD;
        if (t <= 0 || t > REACH) return null;
        double rx = a[0] + t * dx - TL_X;
        double ry = a[1] + t * dy - TL_Y;
        double rz = a[2] + t * dz - TL_Z;
        float cx = (float) (-rx / UNIT);
        float cy = (float) ((-COS * ry - SIN * rz) / UNIT);
        if (cx < 0 || cx >= CommsPages.W || cy < 0 || cy >= CommsPages.H) return null;
        return new float[]{cx, cy};
    }

    public static boolean aimedAt(CommsConsoleBE be) {
        HitResult hit = Minecraft.getInstance().hitResult;
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK) return false;
        BlockState state = be.getLevel().getBlockState(block.getBlockPos());
        return state.getBlock() instanceof CommsConsoleBlock && CommsConsoleBlock.originOf(state, block.getBlockPos()).equals(be.getBlockPos());
    }

    private static void send(BlockPos pos, CommsActionPayload.Action action, int arg, String text) {
        PacketDistributor.sendToServer(new CommsActionPayload(pos, action, arg, text));
    }

    public static void click(CommsConsoleBE be) {
        Minecraft mc = Minecraft.getInstance();
        if (be.getLevel() == null || be.screen(be.getLevel().getGameTime()) != CommsScreenState.ONLINE) return;
        float[] at = aim(be);
        if (at == null) return;
        CommsClientState.Slot slot = CommsClientState.slot(be.getBlockPos());
        String id = slot.ui.at(at[0], at[1]);
        if (id == null) return;
        CommsPages.Model model = slot.model;
        BlockPos pos = be.getBlockPos();
        if (id.startsWith("code:")) {
            model.confirm = AlertCode.values()[Integer.parseInt(id.substring(5))];
            model.modal = CommsPages.Modal.CONFIRM;
        } else if (id.startsWith("lock:")) {
            send(pos, CommsActionPayload.Action.LOCK, Integer.parseInt(id.substring(5)), "");
        } else if (id.startsWith("unlock:")) {
            send(pos, CommsActionPayload.Action.UNLOCK, Integer.parseInt(id.substring(7)), "");
        } else if (id.startsWith("tab:")) {
            model.tab = Integer.parseInt(id.substring(4));
        } else if (id.startsWith("reg:")) {
            model.region = Integer.parseInt(id.substring(4));
        } else if (id.startsWith("flag:")) {
            send(pos, CommsActionPayload.Action.ID_FLAG, Integer.parseInt(id.substring(5)), "");
        } else if (id.startsWith("tpl:")) {
            send(pos, CommsActionPayload.Action.ID_TEMPLATE, Integer.parseInt(id.substring(4)), "");
            model.dropdown = false;
        } else if (id.startsWith("rq:add:")) {
            send(pos, CommsActionPayload.Action.REQ_ADD, Integer.parseInt(id.substring(7)), "");
        } else if (id.startsWith("rq:rm:")) {
            send(pos, CommsActionPayload.Action.REQ_CANCEL, Integer.parseInt(id.substring(6)), "");
        } else if (id.startsWith("trim:")) {
            model.selTrim = Integer.parseInt(id.substring(5));
            model.scroll = 0;
        } else {
            switch (id) {
                case "confirm" -> {
                    send(pos, CommsActionPayload.Action.SET_ALERT, model.confirm.ordinal(), "");
                    model.modal = CommsPages.Modal.NONE;
                }
                case "cancel" -> model.modal = CommsPages.Modal.NONE;
                case "rq:cu" -> model.reqScrollCat--;
                case "rq:cd" -> model.reqScrollCat++;
                case "rq:ou" -> model.reqScrollOrd--;
                case "rq:od" -> model.reqScrollOrd++;
                case "rq:call" -> send(pos, CommsActionPayload.Action.REQ_CALL, 0, "");
                case "rq:send" -> send(pos, CommsActionPayload.Action.REQ_SEND, 0, "");
                case "announce" -> type(pos, model, CommsPages.Modal.ANNOUNCE);
                case "centcom" -> type(pos, model, CommsPages.Modal.CENTCOM);
                case "evac" -> {
                    if (model.view.evacState() == dev.mirny.zarya.comms.CommsView.EVAC_CALLED) send(pos, CommsActionPayload.Action.RECALL_EVAC, 0, "");
                    else if (model.view.evacState() == dev.mirny.zarya.comms.CommsView.EVAC_AVAILABLE) type(pos, model, CommsPages.Modal.EVAC);
                }
                case "lockdown" -> model.page = CommsPages.Page.LOCKDOWN;
                case "list" -> {
                    model.page = CommsPages.Page.LIST;
                    model.scroll = 0;
                }
                case "back" -> model.page = CommsPages.Page.MAIN;
                case "tpl" -> model.dropdown = true;
                case "tplclose" -> model.dropdown = false;
                case "apply" -> {
                    if (model.selTrim >= 0) send(pos, CommsActionPayload.Action.TRIM_SET, model.selTrim, "");
                }
                case "name" -> field(pos, model, CommsPages.Modal.NAME, model.target == null ? null : model.target.name());
                case "title" -> field(pos, model, CommsPages.Modal.TITLE, model.target == null ? null : model.target.jobTitle());
                case "age" -> field(pos, model, CommsPages.Modal.AGE, model.target == null ? null : String.valueOf(model.target.age()));
                case "up" -> model.scroll = Math.max(0, model.scroll - 2);
                case "down" -> model.scroll += 2;
                case "liftall" -> send(pos, CommsActionPayload.Action.LIFT_ALL, 0, "");
                default -> {
                }
            }
        }
    }

    private static void field(BlockPos pos, CommsPages.Model model, CommsPages.Modal modal, String initial) {
        if (initial == null) return;
        model.modal = modal;
        model.text = initial;
        Minecraft.getInstance().setScreen(new CommsTypingScreen(pos));
    }

    private static void type(BlockPos pos, CommsPages.Model model, CommsPages.Modal modal) {
        model.modal = modal;
        model.text = "";
        Minecraft.getInstance().setScreen(new CommsTypingScreen(pos));
    }

    static void submit(BlockPos pos, CommsPages.Model model) {
        switch (model.modal) {
            case NAME -> send(pos, CommsActionPayload.Action.ID_NAME, 0, model.text);
            case TITLE -> send(pos, CommsActionPayload.Action.ID_TITLE, 0, model.text);
            case AGE -> {
                try {
                    send(pos, CommsActionPayload.Action.ID_AGE, Integer.parseInt(model.text.strip()), "");
                } catch (NumberFormatException ignored) {
                }
            }
            case ANNOUNCE -> send(pos, CommsActionPayload.Action.ANNOUNCE, 0, model.text);
            case CENTCOM -> send(pos, CommsActionPayload.Action.CENTCOM, 0, model.text);
            case EVAC -> send(pos, CommsActionPayload.Action.EVACUATE, 0, model.text);
            default -> {
            }
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        long now = System.currentTimeMillis();
        for (Map.Entry<BlockPos, CommsClientState.Slot> e : CommsClientState.slots().entrySet()) {
            CommsClientState.Slot slot = e.getValue();
            BlockPos pos = e.getKey();
            if (now - slot.lastSeen > 1000 || now - slot.lastRefresh < 500) continue;
            if (mc.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > REFRESH_RANGE * REFRESH_RANGE) continue;
            slot.lastRefresh = now;
            send(pos, CommsActionPayload.Action.REFRESH, 0, "");
        }
    }

    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.level == null || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockState state = mc.level.getBlockState(hit.getBlockPos());
        if (!(state.getBlock() instanceof CommsConsoleBlock)) return;
        BlockPos origin = CommsConsoleBlock.originOf(state, hit.getBlockPos());
        if (!(mc.level.getBlockEntity(origin) instanceof CommsConsoleBE be)) return;
        CommsClientState.Slot slot = CommsClientState.slots().get(origin);
        if (slot == null || slot.model.page != CommsPages.Page.LIST || slot.model.modal != CommsPages.Modal.NONE || aim(be) == null) return;
        slot.model.scroll = Math.max(0, slot.model.scroll - (int) Math.signum(event.getScrollDeltaY()) * 2);
        event.setCanceled(true);
    }
}
