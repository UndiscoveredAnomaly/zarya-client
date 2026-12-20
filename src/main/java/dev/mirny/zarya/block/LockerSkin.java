package dev.mirny.zarya.block;

public enum LockerSkin {
    BASE("locker", "Locker", false),
    SECURE("locker_secure", "Secure Locker", true),
    SITE_DIRECTOR("locker_site_director", "Site Director Locker", true),
    EXECUTIVE_OFFICER("locker_executive_officer", "Executive Officer Locker", true),
    HEAD_REACTOR_OPERATIONS("locker_head_reactor_operations", "Head of Reactor Operations Locker", true),
    CHIEF_ENGINEER("locker_chief_engineer", "Chief Engineer Locker", true),
    HEAD_SECURITY("locker_head_security", "Head of Security Locker", true),
    RESEARCH_DIRECTOR("locker_research_director", "Research Director Locker", true),
    CHIEF_MEDICAL_OFFICER("locker_chief_medical_officer", "Chief Medical Officer Locker", true),
    REQUISITIONS_LEAD("locker_requisitions_lead", "Requisitions Lead Locker", true),
    TOOL("locker_tool", "Tool Closet", false),
    RADIATION("locker_radiation", "Radiation Suit Closet", false),
    EMERGENCY("locker_emergency", "Emergency Closet", false),
    FIRE("locker_fire", "Fire-Safety Closet", false),
    BOMB("locker_bomb", "EOD Closet", false),
    WARDROBE_BLUE("locker_wardrobe_blue", "Blue Wardrobe", false),
    WARDROBE_PINK("locker_wardrobe_pink", "Pink Wardrobe", false),
    WARDROBE_BLACK("locker_wardrobe_black", "Black Wardrobe", false),
    WARDROBE_GREEN("locker_wardrobe_green", "Green Wardrobe", false),
    WARDROBE_ORANGE("locker_wardrobe_orange", "Prison Wardrobe", false),
    WARDROBE_YELLOW("locker_wardrobe_yellow", "Yellow Wardrobe", false),
    WARDROBE_WHITE("locker_wardrobe_white", "White Wardrobe", false),
    WARDROBE_GREY("locker_wardrobe_grey", "Grey Wardrobe", false),
    WARDROBE_RED("locker_wardrobe_red", "Red Wardrobe", false),
    WARDROBE_MIXED("locker_wardrobe_mixed", "Mixed Wardrobe", false),
    FORMAL("locker_formal", "Formal Closet", false),
    CHEF("locker_chef", "Chef's Closet", false),
    CUSTODIAL("locker_custodial", "Custodial Closet", false),
    LEGAL("locker_legal", "Legal Closet", false),
    CHAPEL("locker_chapel", "Chapel Wardrobe", false),
    SECURITY_WARDROBE("locker_security_wardrobe", "Security Wardrobe", false),
    CARGO_WARDROBE("locker_cargo_wardrobe", "Cargo Wardrobe", false),
    ATMOS_WARDROBE("locker_atmos_wardrobe", "Atmospherics Wardrobe", false),
    ENGINEERING_WARDROBE("locker_engineering_wardrobe", "Engineering Wardrobe", false),
    MEDICAL_WARDROBE("locker_medical_wardrobe", "Medical Wardrobe", false),
    ROBOTICS_WARDROBE("locker_robotics_wardrobe", "Robotics Wardrobe", false),
    CHEMISTRY_WARDROBE("locker_chemistry_wardrobe", "Chemistry Wardrobe", false),
    GENETICS_WARDROBE("locker_genetics_wardrobe", "Genetics Wardrobe", false),
    VIROLOGY_WARDROBE("locker_virology_wardrobe", "Virology Wardrobe", false),
    SCIENCE_WARDROBE("locker_science_wardrobe", "Science Wardrobe", false),
    BOTANY_WARDROBE("locker_botany_wardrobe", "Botanist Wardrobe", false),
    CURATOR_WARDROBE("locker_curator_wardrobe", "Treasure Hunting Wardrobe", false),
    MINING_WARDROBE("locker_mining_wardrobe", "Mining Wardrobe", false),
    BIOHAZARD("locker_biohazard", "Biohazard Gear Closet", false),
    BIOHAZARD_SCIENCE("locker_biohazard_science", "Science Biohazard Closet", false),
    BIOHAZARD_VIROLOGY("locker_biohazard_virology", "Virology Biohazard Closet", false),
    BIOHAZARD_SECURITY("locker_biohazard_security", "Security Biohazard Closet", false),
    BIOHAZARD_JANITOR("locker_biohazard_janitor", "Janitor Biohazard Closet", false),
    SYNDICATE("locker_syndicate", "Armory Closet", false),
    SYNDICATE_CHEMICAL("locker_syndicate_chemical", "Chemical Supplies Closet", false),
    STRANGE("locker_strange", "Strange Closet", false),
    ELECTRICAL("locker_electrical", "Electrical Supplies Locker", true),
    WELDING("locker_welding", "Welding Supplies Locker", true),
    ENGINEER("locker_engineer", "Engineer's Locker", true),
    ATMOSPHERICS("locker_atmospherics", "Atmospheric Technician's Locker", true),
    BOTANIST("locker_botanist", "Botanist's Locker", true),
    MEDICINE("locker_medicine", "Medicine Closet", true),
    DOCTOR("locker_doctor", "Medical Doctor's Locker", true),
    ANIMAL("locker_animal", "Animal Control Locker", true),
    CHEMICAL("locker_chemical", "Chemical Closet", true),
    PARAMEDIC("locker_paramedic", "Paramedic Locker", true),
    SCIENCE_LOCKER("locker_science_locker", "Science Locker", true),
    SECURITY_OFFICER("locker_security_officer", "Security Officer's Locker", true),
    WARDEN("locker_warden", "Warden's Locker", true),
    ARMORY_TACTICAL("locker_armory_tactical", "Armory Tactical Locker", true),
    ARMORY_BALLISTIC("locker_armory_ballistic", "Armory Ballistics Locker", true),
    ARMORY_ENERGY("locker_armory_energy", "Armory Energy Locker", true),
    MINER("locker_miner", "Miner's Locker", true),
    ERT_COMMANDER("locker_ert_commander", "ERT Commander Locker", true),
    ERT_SECURITY("locker_ert_security", "ERT Security Locker", true),
    ERT_MEDICAL("locker_ert_medical", "ERT Medical Locker", true),
    ERT_ENGINEER("locker_ert_engineer", "ERT Engineer Locker", true),
    BLUESHIELD("locker_blueshield", "Blueshield's Locker", true),
    SERVICE_GUARD("locker_service_guard", "Service Guard's Locker", true),
    CONSULTANT("locker_consultant", "NT Consultant's Locker", true);

    private final String id;
    private final String displayName;
    private final boolean secure;

    LockerSkin(String id, String displayName, boolean secure) {
        this.id = id;
        this.displayName = displayName;
        this.secure = secure;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public boolean secure() {
        return secure;
    }
}
