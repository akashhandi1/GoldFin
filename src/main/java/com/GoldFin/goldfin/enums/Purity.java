package com.GoldFin.goldfin.enums;

/**
 * Gold purity / karat options.
 */
public enum Purity {
    K24("24K"),
    K22("22K"),
    K18("18K"),
    K14("14K"),
    SILVER("Silver"),
    OTHER("Other");

    private final String label;

    Purity(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
