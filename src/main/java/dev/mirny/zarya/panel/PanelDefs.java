package dev.mirny.zarya.panel;

import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.panel.Control.Bind;
import dev.mirny.zarya.panel.Control.Kind;
import dev.mirny.zarya.common.Snapshot;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PanelDefs {
    private static final Pattern SEAL_LOCK = Pattern.compile("lock_(\\d)_lever");

    public static final List<PanelDef> ALL = new ArrayList<>();

    public static final PanelDef CENTRAL = station("central", "Central");
    public static final PanelDef STARTUP = station("startup", "Startup");
    public static final PanelDef REACTOR = station("reactor", "Reactor");
    public static final PanelDef CHAMBER = station("chamber", "Chamber");
    public static final PanelDef COMPRESSORS = station("compressors", "Compressors");
    public static final PanelDef MAIN_PUMPS = station("main_pumps", "Main Pumps");
    public static final PanelDef SURFACE_PUMPS = station("surface_pumps", "Surface Pumps");
    public static final PanelDef EMERGENCY = station("emergency", "Emergency Systems");
    public static final PanelDef ELECTRICAL = station("electrical", "Grid Control");
    public static final PanelDef RAILS = station("rails", "Rails");
    public static final PanelDef SYNC = station("sync", "Sync");
    public static final PanelDef MAINFRAME_PROCESSING = add("mainframe_processing", "Mainframe Processing");
    public static final PanelDef MAINFRAME_STORAGE = add("mainframe_storage", "Mainframe Storage");
    public static final PanelDef MAINFRAME_RCMS = add("mainframe_rcms", "Mainframe RCMS");
    public static final PanelDef MAINFRAME_FIELDBUS = add("mainframe_fieldbus", "Mainframe Field Bus");
    public static final PanelDef MAINFRAME_NETWORK = add("mainframe_network", "Mainframe Network");
    public static final PanelDef MAINFRAME_DIAGNOSTICS = add("mainframe_diagnostics", "Mainframe Diagnostics");
    public static final PanelDef CYCLOTRON = add("cyclotron", "Cyclotron Control");
    public static final PanelDef SHOP = add("shop", "Upgrade Requisition");
    public static final PanelDef SYNTH_FIELD = add("synth_field", "Synthesizer Field Control");
    public static final PanelDef SYNTH_LATTICE = add("synth_lattice", "Synthesizer Lattice Control");
    public static final PanelDef SEAL = add("tartarus_seal", "Tartarus Seal Control");

    private PanelDefs() {
    }

    private static PanelDef station(String id, String title) {
        Station station = Station.load(id);
        PanelDef def = new PanelDef(id, title, Deck.BLOCKS, List.of(), List.of(), List.of(), (station.height() + 15) / 16, Deck.Y0, 16F, station);
        ALL.add(def);
        return def;
    }

    private static PanelDef add(String id, String title) {
        return add(id, title, Deck.BLOCKS, 1, Deck.Y0, 16F);
    }

    private static PanelDef add(String id, String title, int width, int height, float deckY, float towerZ) {
        PanelDef def = load(id, title, width, height, deckY, towerZ);
        ALL.add(def);
        return def;
    }

    private static PanelDef load(String id, String title) {
        return load(id, title, Deck.BLOCKS, 1, Deck.Y0, 16F);
    }

    private static PanelDef load(String id, String title, int width, int height, float deckY, float towerZ) {
        String path = "/assets/zarya/panels/" + id + ".controls";
        try (InputStream in = PanelDefs.class.getResourceAsStream(path)) {
            if (in == null) throw new IllegalStateException("Missing panel description " + path);
            List<Control> controls = new ArrayList<>();
            List<Dial> dials = new ArrayList<>();
            List<Lamp> lamps = new ArrayList<>();
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] f = line.split("\t");
                switch (f[1]) {
                    case "dial" -> dials.add(new Dial(f[0], new float[]{Float.parseFloat(f[10]), Float.parseFloat(f[11]),
                            Float.parseFloat(f[12])}, Float.parseFloat(f[13]), Float.parseFloat(f[15])));
                    case "lamp" -> lamps.add(new Lamp(f[0], Float.parseFloat(f[10]), Float.parseFloat(f[11])));
                    default -> controls.add(control(f));
                }
            }
            return new PanelDef(id, title, width, List.copyOf(controls), List.copyOf(dials), List.copyOf(lamps), height, deckY, towerZ, null);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }

    private static final java.util.Map<String, List<Lamp>> MODEL_LAMPS = new java.util.HashMap<>();

    public static synchronized List<Lamp> lampsOf(String id) {
        return MODEL_LAMPS.computeIfAbsent(id, i -> load(i, i).lamps());
    }

    private static Control control(String[] f) {
        Kind kind = f[1].equals("slider") ? Kind.SLIDER : Kind.BUTTON;
        int[] arg = {0};
        Bind bind = bindFor(f[0], arg);
        return new Control(f[0], kind, Float.parseFloat(f[2]), Float.parseFloat(f[3]), Float.parseFloat(f[4]),
                Float.parseFloat(f[5]), Integer.parseInt(f[6]), Integer.parseInt(f[7]), Float.parseFloat(f[8]),
                Float.parseFloat(f[9]), bind, arg[0]);
    }

    static Bind bindFor(String id, int[] arg) {
        Matcher m;
        if (id.equals("rcms_link_lever")) return Bind.RCMS_LINK;
        if (id.equals("cyclotron_lock_button")) return Bind.CYCLOTRON_LOCK;
        if (id.equals("cyclotron_release_button")) return Bind.CYCLOTRON_RELEASE;
        if (id.equals("cyclotron_start_button")) return Bind.CYCLOTRON_START;
        if (id.equals("cyclotron_abort_button")) return Bind.CYCLOTRON_ABORT;
        if (id.equals("cyclotron_ack_button")) return Bind.CYCLOTRON_ACK;
        if (id.equals("cyclotron_beam_lever")) return Bind.CYCLOTRON_BEAM;
        if (id.equals("cyclotron_coolant_lever")) return Bind.CYCLOTRON_COOLANT;
        if (id.equals("cyclotron_stable_key")) return grade(arg, 0);
        if (id.equals("cyclotron_normal_key")) return grade(arg, 1);
        if (id.equals("cyclotron_reactive_key")) return grade(arg, 2);
        if (id.equals("cyclotron_fusion_key")) return Bind.CYCLOTRON_MIX;
        if (id.equals("synth_power_lever")) return Bind.SYNTH_POWER;
        if (id.equals("synth_start_button")) return Bind.SYNTH_START;
        if (id.equals("synth_door_button")) return Bind.SYNTH_DOOR;
        if (id.equals("synth_enter_key")) return Bind.SYNTH_ENTER;
        if (id.equals("synth_quench_a_button")) return quench(arg, 0);
        if (id.equals("synth_quench_b_button")) return quench(arg, 1);
        if (id.equals("synth_up_key")) return move(arg, 0);
        if (id.equals("synth_right_key")) return move(arg, 1);
        if (id.equals("synth_down_key")) return move(arg, 2);
        if (id.equals("synth_left_key")) return move(arg, 3);
        if (id.equals("arm_lever")) return Bind.SEAL_ARM;
        if (id.equals("arm_confirm_button")) return Bind.SEAL_CONFIRM;
        if (id.equals("open_lever")) return Bind.SEAL_OPEN;
        if ((m = SEAL_LOCK.matcher(id)).matches()) return numbered(arg, m, Bind.SEAL_LOCK);
        if (id.equals("shop_up_key")) return Bind.SHOP_UP;
        if (id.equals("shop_down_key")) return Bind.SHOP_DOWN;
        if (id.equals("shop_buy_key")) return Bind.SHOP_BUY;
        return Bind.NONE;
    }

    private static Bind quench(int[] arg, int side) {
        arg[0] = side;
        return Bind.SYNTH_QUENCH;
    }

    private static Bind move(int[] arg, int direction) {
        arg[0] = direction;
        return Bind.SYNTH_MOVE;
    }

    private static Bind grade(int[] arg, int grade) {
        arg[0] = grade;
        return Bind.CYCLOTRON_GRADE;
    }

    private static Bind lettered(int[] arg, Matcher m, Bind bind) {
        arg[0] = m.group(1).charAt(0) - 'a';
        return bind;
    }

    private static Bind numbered(int[] arg, Matcher m, Bind bind) {
        arg[0] = Integer.parseInt(m.group(1)) - 1;
        return bind;
    }

    public static int notch(Control c, Snapshot s) {
        return switch (c.bind()) {
            case RCMS_LINK -> s.rcmsLinked() ? c.notches() - 1 : 0;
            default -> -1;
        };
    }

    public static int level(double value, int notches) {
        return (int) Math.max(0, Math.min(notches - 1, Math.round(value / 100.0 * (notches - 1))));
    }
}
