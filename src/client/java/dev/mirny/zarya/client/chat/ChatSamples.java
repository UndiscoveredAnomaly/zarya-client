package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.common.chat.ChatCategory;
import dev.mirny.zarya.common.chat.RadioChannel;
import java.util.List;

public final class ChatSamples {
    private ChatSamples() {
    }

    public static List<ChatEntry> lines(String time, long now) {
        return List.of(
                ChatEntry.datum("DATUM | NOTICE", "Fuel for about 10 minutes at the current burn. Plan a refuel shutdown.", false, time, now),
                ChatEntry.radio(RadioChannel.REACTOR_OPS, "Ilse Brandt", "Vents holding at 5,900 kPa. Pumps at 70.", false, time, now),
                ChatEntry.radio(RadioChannel.ENGINEERING, "Tomas Reyes", "Sending a tech to P-202, it's reading low again.", false, time, now),
                ChatEntry.speech(ChatCategory.SAY, "Mara Voss", "Anyone have a spare seal? Requisitions is out.", time, now),
                ChatEntry.radio(RadioChannel.REQUISITIONS, "Jun Ito", "Two seals on the next run, ETA six minutes.", false, time, now),
                ChatEntry.speech(ChatCategory.WHISPER, "Dana Okoye", "Don't tell Command the quota is at 61 percent.", time, now),
                ChatEntry.radio(RadioChannel.COMMAND, "Site Director Hale", "Hold the overclock until Engineering clears P-202.", false, time, now),
                ChatEntry.speech(ChatCategory.SAY, "Mara Voss", "Copy that. I'll be in the coolant hall.", time, now),
                ChatEntry.speech(ChatCategory.EMOTE, "Mara Voss", "nods and heads for the coolant hall.", time, now),
                ChatEntry.speech(ChatCategory.LOOC, "Elias", "is the shift timer visible somewhere?", time, now),
                ChatEntry.speech(ChatCategory.OOC, "Elias", "brb two minutes", time, now),
                ChatEntry.speech(ChatCategory.STAFF, "Admin", "Elias is idle at the cargo door, leave him.", time, now),
                ChatEntry.radio(RadioChannel.SECURITY, "Kofi Adair", "Cargo yard door is jammed, requesting a tech.", false, time, now),
                ChatEntry.radio(RadioChannel.SYNDICATE, "Elias Marsh", "Shipment is on schedule. Keep that cargo yard door stuck.", false, time, now),
                ChatEntry.datum("DATUM | CAUTION", "Reactor temperature rising. Check coolant flow.", false, time, now),
                ChatEntry.radio(RadioChannel.REACTOR_OPS, "Ilse Brandt", "Seeing it. Dropping laser two a notch.", false, time, now),
                ChatEntry.speech(ChatCategory.SAY, "Tomas Reyes", "P-202 seal replaced, bringing it back online.", time, now),
                ChatEntry.radio(RadioChannel.COMMAND, "Site Director Hale", "All hands, hold your stations until the coolant is stable.", true, time, now));
    }
}
