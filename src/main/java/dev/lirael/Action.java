package dev.lirael;

import static dev.lirael.Emotion.*;

public enum Action {
    HUG("Обнять", 90, 3, LOVE, "*крепко обнимает тебя* Я рядом."),
    LONGHUG("Долгие объятия", 240, 6, LOVE, "*прижимается и не отпускает* Ещё немножко..."),
    PAT("Погладить по голове", 80, 2, SHY, "*прикрывает глаза* Мм... не останавливайся."),
    FOREHEAD("Лбом ко лбу", 90, 3, SHY, "*касается лбом твоего лба* Дыши. Мы справимся."),
    HIGHFIVE("Дать пять", 40, 1, JOY, "Отличная охота!"),
    HANDS("Держаться за руки", 0, 2, LOVE, "*берёт тебя за руку*"),
    SIT("Посидеть рядом", 0, 1, NEUTRAL, "*садится и ждёт* Побудь со мной."),
    FOLLOW("Идти за мной", 0, 0, NEUTRAL, "Иду за тобой."),
    STATS("Характеристики", 0, 0, NEUTRAL, ""),
    DANCE("Потанцевать", 200, 3, JOY, "Только не наступи мне на ногу!"),
    WAVE("Помахать", 50, 1, JOY, "Я тебя вижу!"),
    COMPLIMENT("Комплимент", 80, 2, SHY, "*закрывает щёки ладонями* Ты это серьёзно?.."),
    TEASE("Подразнить", 80, 0, ANGRY, "Хмф! Вот сейчас обижусь.");

    final String title, line;
    final int ticks, bond;
    final Emotion emotion;

    Action(String title, int ticks, int bond, Emotion emotion, String line) {
        this.title = title; this.ticks = ticks; this.bond = bond; this.emotion = emotion; this.line = line;
    }
}
