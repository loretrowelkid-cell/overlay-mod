package com.example.overlay.setting;

/** Ein einfacher An/Aus-Schalter, der im GUI unter dem jeweiligen Modul erscheint. */
public final class BoolSetting {
    private final String name;
    private boolean value;

    public BoolSetting(String name, boolean defaultValue) {
        this.name = name;
        this.value = defaultValue;
    }

    public String getName() {
        return name;
    }

    public boolean get() {
        return value;
    }

    public void set(boolean value) {
        this.value = value;
    }

    public void toggle() {
        this.value = !this.value;
    }
}
