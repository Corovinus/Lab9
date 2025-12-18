package com.example.lab9;

public final class AngleConverter {
    private AngleConverter() {}

    public static double radToUnit(double rad, AngleUnit unit, int milsPerCircle) {
        switch (unit) {
            case DEGREE: return rad * 180.0 / Math.PI;
            case GRAD:   return rad * 200.0 / Math.PI;
            case MINUTE: return rad * 180.0 / Math.PI * 60.0;
            case SECOND: return rad * 180.0 / Math.PI * 3600.0;
            case MIL:    return rad * milsPerCircle / (2.0 * Math.PI);
            default: throw new IllegalArgumentException("Unknown unit");
        }
    }

    public static double unitToRad(double value, AngleUnit unit, int milsPerCircle) {
        switch (unit) {
            case DEGREE: return value * Math.PI / 180.0;
            case GRAD:   return value * Math.PI / 200.0;
            case MINUTE: return value * Math.PI / (180.0 * 60.0);
            case SECOND: return value * Math.PI / (180.0 * 3600.0);
            case MIL:    return value * (2.0 * Math.PI) / milsPerCircle;
            default: throw new IllegalArgumentException("Unknown unit");
        }
    }
}
