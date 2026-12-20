package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.access.IdJob;

final class JobText {
    private JobText() {
    }

    static String describe(IdJob job) {
        return switch (job) {
            case SITE_DIRECTOR -> "Runs the facility. Holds every access flag, sets the facility codes and may authorise the surface.";
            case EXECUTIVE_OFFICER -> "Corporate second in command. Edits ID cards and acts for the Site Director when there is none.";
            case HEAD_REACTOR_OPERATIONS -> "Heads Reactor Operations. Answers for the control room and the reactor chamber.";
            case CHIEF_ENGINEER -> "Heads Engineering. Answers for maintenance, power and the reactor chamber.";
            case HEAD_SECURITY -> "Heads Security. Holds the armoury and answers for order on site.";
            case RESEARCH_DIRECTOR -> "Heads R&D. Answers for the Cyclotron and the research wing.";
            case CHIEF_MEDICAL_OFFICER -> "Heads Medical.";
            case REQUISITIONS_LEAD -> "Heads Logistics. Answers for supply orders and the stock of fuel cells.";
            case REACTOR_OPERATOR -> "Runs the reactor from the control room: the levers, pumps and vents, and the start-up and shutdown sequences. Reports to the Head of Reactor Operations.";
            case REACTOR_TECHNICIAN -> "Entry role in Reactor Operations. Works the control room and the chamber under an Operator.";
            case ENGINEER -> "Maintains the facility's systems, power and the server room.";
            case TECHNICAL_ASSISTANT -> "Entry role in Engineering.";
            case SCIENTIST -> "Works in R&D and runs the Cyclotron.";
            case INTERN -> "Entry role in R&D.";
            case SECURITY_OFFICER -> "Keeps order on site and carries a sidearm.";
            case SECURITY_CADET -> "Entry role in Security.";
            case MEDICAL_DOCTOR -> "Treats the injured in Medical.";
            case MEDICAL_RESIDENT -> "Entry role in Medical.";
            case REQUISITIONS_TECHNICIAN -> "Handles supply orders and empty fuel cells in Logistics.";
            case FACILITY_TECHNICIAN -> "General upkeep around the facility. Open to everyone.";
            case MESS_TECHNICIAN -> "Runs the canteen.";
            case JANITORIAL -> "Keeps the facility clean.";
        };
    }
}
