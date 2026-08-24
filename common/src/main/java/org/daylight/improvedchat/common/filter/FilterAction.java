package org.daylight.improvedchat.common.filter;


public enum FilterAction {
    HIDE("Hide", true),
    COLOR("Recolor", false),
    PLAY_SOUND("Play Sound", false),
    REPLACE("Replace", false),
    LOG("Log", false);

    private final String label;
    private final boolean blocksPropagation;

    FilterAction(String label, boolean blocks) {
        this.label = label;
        this.blocksPropagation = blocks;
    }

    public boolean isBlocking() {
        return blocksPropagation;
    }

    @Override
    public String toString() {
        return label;
    }
}
