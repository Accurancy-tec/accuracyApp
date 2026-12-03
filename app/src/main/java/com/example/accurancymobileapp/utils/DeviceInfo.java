package com.example.accurancymobileapp.utils;

import android.os.Build;

import java.util.Locale;

public final class DeviceInfo {

    private DeviceInfo() {}

    public static String name() {
        String brand = Build.MANUFACTURER == null ? "" : Build.MANUFACTURER.trim();
        String model = Build.MODEL == null ? "" : Build.MODEL.trim();

        String name;
        if (brand.isEmpty() || model.toLowerCase(Locale.ROOT).startsWith(brand.toLowerCase(Locale.ROOT))) {
            name = model;
        } else {
            name = brand.substring(0, 1).toUpperCase(Locale.ROOT) + brand.substring(1) + " " + model;
        }
        name = name.trim();
        if (name.isEmpty()) name = "Celular Android";
        return name + " · Android " + Build.VERSION.RELEASE;
    }
}
