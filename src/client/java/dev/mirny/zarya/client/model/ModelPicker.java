package dev.mirny.zarya.client.model;

import dev.mirny.zarya.common.ModelKind;
import dev.mirny.zarya.common.ModelLimits;

final class ModelPicker {
    static final long COOLDOWN_MS = ModelLimits.UPLOAD_COOLDOWN_MS + 250;
    static final long ANSWER_MS = 120000;

    enum Answer { NONE, ACCEPTED, REFUSED }

    private enum Step { IDLE, LOADING, SENT }

    record Upload(String choice, ModelKind kind, String name, String hash, byte[] data) {
    }

    interface Actions {
        String worn();

        void load(String choice);

        void abandon();

        void keep(Upload upload, boolean asked);

        void send(Upload upload);

        void clear();

        void noAnswer();
    }

    private final Actions actions;
    private Step step = Step.IDLE;
    private String next;
    private String current;
    private String currentHash;
    private String settled;
    private String settledHash;
    private String failed;
    private String refused;
    private String last;
    private boolean reloading;
    private long sentAt;
    private long readyAt;

    ModelPicker(Actions actions) {
        this.actions = actions;
    }

    void want(String choice, boolean clicked) {
        if (choice.equals(next)) return;
        if (step != Step.IDLE && choice.equals(current)) {
            next = null;
            return;
        }
        if (step == Step.IDLE && worn(choice)) {
            next = null;
            return;
        }
        if (!clicked && choice.equals(failed)) {
            next = null;
            return;
        }
        reloading = false;
        next = choice;
    }

    String wearing() {
        String hash = actions.worn();
        if (hash.isEmpty()) return "";
        return settled != null && hash.equals(settledHash) ? settled : null;
    }

    private boolean worn(String choice) {
        if (choice.isEmpty()) return actions.worn().isEmpty();
        return choice.equals(settled) && settledHash.equals(actions.worn());
    }

    boolean reload() {
        if (last == null) return false;
        if (step != Step.IDLE || next != null) return true;
        reloading = true;
        next = last;
        return true;
    }

    boolean busy() {
        return step != Step.IDLE || next != null;
    }

    String takeRefused() {
        String out = refused;
        refused = null;
        return out;
    }

    void tick(long now) {
        if (step == Step.SENT && now - sentAt > ANSWER_MS) {
            giveUp();
            actions.abandon();
            actions.noAnswer();
            return;
        }
        if (step != Step.IDLE || next == null) return;
        if (!next.isEmpty() && now < readyAt) return;
        current = next;
        next = null;
        refused = null;
        failed = null;
        if (!current.isEmpty()) {
            last = current;
            step = Step.LOADING;
            actions.load(current);
        } else if (!actions.worn().isEmpty()) {
            sent("", now);
            actions.clear();
        }
    }

    private void sent(String hash, long now) {
        step = Step.SENT;
        currentHash = hash;
        sentAt = now;
    }

    private void giveUp() {
        step = Step.IDLE;
        refused = current;
        reloading = false;
    }

    void loaded(Upload upload, long now) {
        if (step != Step.LOADING) return;
        boolean asked = reloading;
        reloading = false;
        if (next != null) {
            step = Step.IDLE;
            actions.abandon();
        } else if (upload.hash().equals(actions.worn())) {
            step = Step.IDLE;
            settle(upload.hash());
            actions.keep(upload, asked);
        } else {
            sent(upload.hash(), now);
            actions.send(upload);
        }
    }

    void loadFailed() {
        if (step != Step.LOADING) return;
        giveUp();
        failed = current;
        actions.abandon();
    }

    boolean offer(Upload upload, long now) {
        if (busy() || now < readyAt) return false;
        current = upload.choice();
        last = current;
        step = Step.LOADING;
        loaded(upload, now);
        return true;
    }

    Answer answered(String hash, long now) {
        if (step != Step.SENT) return Answer.NONE;
        if (!currentHash.isEmpty()) readyAt = now + COOLDOWN_MS;
        if (hash.equals(currentHash)) {
            step = Step.IDLE;
            settle(hash);
            return Answer.ACCEPTED;
        }
        giveUp();
        return Answer.REFUSED;
    }

    private void settle(String hash) {
        settled = current;
        settledHash = hash;
    }

    void reset() {
        step = Step.IDLE;
        next = null;
        settled = null;
        failed = null;
        refused = null;
        reloading = false;
        readyAt = 0;
    }
}
