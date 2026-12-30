package dev.lirael;

import static dev.lirael.Emotion.*;

public enum Action {
    HUG("Обнять", 90, 3, LOVE, true), LONGHUG("Долгие объятия", 240, 6, LOVE, true),
    PAT("Погладить", 80, 2, SHY, true), FOREHEAD("Лбом ко лбу", 90, 3, SHY, true),
    HIGHFIVE("Дать пять", 40, 1, JOY, true), HANDS("Взять за руку", 0, 2, LOVE, false),
    SIT("Посидеть рядом", 0, 1, NEUTRAL, false), FOLLOW("Следовать", 0, 0, NEUTRAL, false),
    DANCE("Потанцевать", 200, 3, JOY, true), WAVE("Помахать", 50, 1, JOY, false),
    COMPLIMENT("Комплимент", 80, 2, SHY, false), TEASE("Подразнить", 80, 0, ANGRY, false),
    TREAT("Дать лакомство", 80, 3, JOY, true), PRAISE("Похвалить", 70, 2, SHY, false),
    CALM("Успокоить", 80, 2, NEUTRAL, true), EARS("Почесать за ушком", 90, 2, SHY, true),
    CHEEK("Коснуться щеки", 80, 3, SHY, true), BRUSH("Расчесать волосы", 130, 3, LOVE, true),
    MASSAGE("Размять плечи", 140, 3, LOVE, true), LEAN("Голову на плечо", 160, 4, LOVE, true),
    TALK("Поговорить", 90, 1, NEUTRAL, false), JOKE("Пошутить", 70, 1, JOY, false),
    ABOUT("Расскажи о себе", 140, 2, NEUTRAL, false), ASK("Спросить совета", 80, 1, NEUTRAL, false),
    SPECIAL("Особый подарок", 70, 0, SURPRISE, true), CAMPFIRE("Отдых у костра", 400, 4, LOVE, true),
    STAY("Стоять на месте", 0, 0, NEUTRAL, false), ATTACK("Атаковать цель", 0, 0, ANGRY, false),
    INVENTORY("Сумка напарницы", 0, 0, NEUTRAL, false);

    final String title;
    final int ticks, bond;
    final Emotion emotion;
    final boolean close;   // подходит вплотную

    Action(String title, int ticks, int bond, Emotion emotion, boolean close) {
        this.title = title; this.ticks = ticks; this.bond = bond; this.emotion = emotion; this.close = close;
    }

    String key() { return name().toLowerCase(java.util.Locale.ROOT); }
}
