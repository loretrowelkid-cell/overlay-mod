package com.example.overlay.module;

public enum Category {
    GENERAL("General"),
    VISUAL("Visual");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
