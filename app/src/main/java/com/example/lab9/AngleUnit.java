package com.example.lab9;

public enum AngleUnit {
    DEGREE("Градус (°)"),
    GRAD("Град (gon)"),
    MINUTE("Минута (′)"),
    SECOND("Секунда (″)"),
    MIL("Тысячная (mil)");

    public final String title;
    AngleUnit(String t) { this.title = t; }

    @Override public String toString() { return title; }
}
