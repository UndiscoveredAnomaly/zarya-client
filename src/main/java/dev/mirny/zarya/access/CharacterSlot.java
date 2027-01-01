package dev.mirny.zarya.access;

public final class CharacterSlot {
    public static final int NAME_MIN = 2;
    public static final int NAME_MAX = 32;
    public static final int AGE_MIN = 18;
    public static final int AGE_MAX = 99;
    public static final int PRONOUNS_MAX = 24;
    public static final int DESCRIPTION_MAX = 800;
    public static final int MODEL_MAX = 255;

    public String name = "";
    public int age = 30;
    public String pronouns = "";
    public String description = "";
    public String model = "";
    public boolean feminine;
    public final JobPrefs prefs = new JobPrefs();

    public boolean complete() {
        return name.strip().length() >= NAME_MIN;
    }

    public String validate(String name, int age, String pronouns, String description, String model) {
        String n = name.strip();
        if (!n.isEmpty() && (n.length() < NAME_MIN || n.length() > NAME_MAX)) return "A name is " + NAME_MIN + " to " + NAME_MAX + " characters.";
        if (age < AGE_MIN || age > AGE_MAX) return "Age is " + AGE_MIN + " to " + AGE_MAX + ".";
        if (pronouns.length() > PRONOUNS_MAX) return "Pronouns are at most " + PRONOUNS_MAX + " characters.";
        if (description.length() > DESCRIPTION_MAX) return "The description is at most " + DESCRIPTION_MAX + " characters.";
        if (model.length() > MODEL_MAX) return "That model name is too long.";
        return null;
    }

    public String set(String name, int age, String pronouns, String description, String model) {
        String problem = validate(name, age, pronouns, description, model);
        if (problem != null) return problem;
        this.name = name.strip();
        this.age = age;
        this.pronouns = pronouns.strip();
        this.description = description.strip();
        this.model = model.strip();
        return null;
    }
}
