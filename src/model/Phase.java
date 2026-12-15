package model;

public enum Phase {
    DAWN("Dawn"), DAY("Day"), DUSK("Dusk"), NIGHT("Night");

    private final String label;

    Phase(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Phase of(int clockStep, int stepsPerPhase) {
        return values()[(clockStep / stepsPerPhase) % values().length];
    }
}
