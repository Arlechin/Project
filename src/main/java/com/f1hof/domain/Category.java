package com.f1hof.domain;

public enum Category {
    DRIVERS("Drivers"), TEAMS("Teams"), CIRCUITS("Circuits");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static Category fromLabel(String value) {
        for (Category category : values()) {
            if (category.label.equalsIgnoreCase(value) || category.name().equalsIgnoreCase(value)) return category;
        }
        return DRIVERS;
    }
}
