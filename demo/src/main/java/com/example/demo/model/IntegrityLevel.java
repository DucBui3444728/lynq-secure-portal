package com.example.demo.model;

/**
 * Biba Integrity Model levels (ordered from highest to lowest)
 */
public enum IntegrityLevel {
    TOP_SECRET(2),
    SECRET(1),
    UNCLASSIFIED(0);

    private final int level;

    IntegrityLevel(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    /**
     * Check if this level is higher than or equal to another
     */
    public boolean isHigherOrEqualTo(IntegrityLevel other) {
        return this.level >= other.level;
    }

    /**
     * Check if this level is lower than or equal to another
     */
    public boolean isLowerOrEqualTo(IntegrityLevel other) {
        return this.level <= other.level;
    }
}
