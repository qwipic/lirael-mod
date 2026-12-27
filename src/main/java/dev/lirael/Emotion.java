package dev.lirael;

public enum Emotion {
    NEUTRAL("спокойна"), JOY("радуется"), LOVE("нежится"), SAD("грустит"), ANGRY("злится"),
    SHY("смущается"), SLEEPY("хочет спать"), SURPRISE("встревожена");

    final String title;
    Emotion(String title) { this.title = title; }
}
