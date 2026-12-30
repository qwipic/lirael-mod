package dev.lirael;

public enum Upgrade {
    DAMAGE("Сила выстрела", "+1 урон за ранг"), HEALTH("Живучесть", "+4 здоровья за ранг"),
    ARMOR("Защита", "+1 брони за ранг"), SPEED("Проворство", "+3% скорости за ранг"),
    AIM("Меткость", "Стрелы летят точнее и быстрее");

    static final int MAX = 10;
    final String title, about;

    Upgrade(String title, String about) { this.title = title; this.about = about; }
}
