package dev.lirael;

/** Выбор выражения лица: от самого важного к самому спокойному. */
public class Face {
    static String pick(Lirael l) {
        Live s = l.live;
        if (l.hurtTime > 0) return "pain";
        Action a = l.pose();
        if (a != null) {
            String face = pose(l, a, l.animTime(0));
            if (s.talk > 0 && (face.equals("neutral") || face.equals("friendly")) && (s.talk / 4) % 2 == 0) face = "talk";
            return blinking(s, face);
        }
        if (s.evType >= Live.KILL && s.evAge < Live.length(s.evType)) {
            int t = s.evAge;
            return switch (s.evType) {
                case Live.KILL -> t < 6 ? "growl" : t < 18 ? "smirk" : "wink";
                case Live.LEVEL -> t < 10 ? "surprise" : "joy";
                case Live.SPAWN -> t < 28 ? "friendly" : "wink";
                default -> t < 10 ? "surprise" : t < 30 ? "shy" : "love";
            };
        }
        if (l.isAggressive()) return s.shotAge < 7 ? "growl" : blinking(s, "combat");
        if (s.talk > 0) return (s.talk / 4) % 2 == 0 ? "talk" : "friendly";
        if (s.idle >= 0) return blinking(s, idle(s.idle, l.tickCount - s.idleStart));
        return switch (l.emotion()) {
            case JOY -> blinking(s, (l.tickCount / 30) % 3 == 0 ? "joy" : "friendly");
            case LOVE -> "love";
            case SAD -> blinking(s, "sad");
            case ANGRY -> (l.tickCount / 25) % 3 == 0 ? "growl" : "fangs";
            case SHY -> blinking(s, "shy");
            case SLEEPY -> (l.tickCount % 240) < 24 ? "yawn" : "sleep";
            case SURPRISE -> "surprise";
            default -> blinking(s, s.glance > 0 ? "look_r" : s.glance < 0 ? "look_l" : "neutral");
        };
    }

    private static String blinking(Live s, String face) {
        if (s.blink == 0 || face.equals("sleep") || face.equals("joy") || face.equals("love") || face.equals("yawn"))
            return face;
        return s.blink == 5 || s.blink == 1 ? "half" : "blink";
    }

    private static String pose(Lirael l, Action a, float t) {
        long day = l.level().getDayTime() % 24000;
        return switch (a) {
            case HUG -> t < 10 ? "surprise" : t < 30 ? "friendly" : t < 76 ? "love" : "friendly";
            case LONGHUG -> t < 14 ? "friendly" : t < 60 ? "love" : t < 100 ? "sleep" : t < 150 ? "love"
                    : t < 205 ? "sleep" : "friendly";
            case PAT -> t < 10 ? "surprise" : t < 34 ? "shy" : t < 62 ? "joy" : "love";
            case FOREHEAD -> t < 22 ? "friendly" : t < 72 ? "sleep" : "shy";
            case HIGHFIVE -> t < 13 ? "smirk" : t < 28 ? "joy" : "wink";
            case HANDS -> switch ((int) (t / 35) % 4) { case 0 -> "shy"; case 1 -> "friendly"; case 2 -> "look_r"; default -> "love"; };
            case SIT -> day > 13000 && day < 23000 ? "sleep"
                    : switch ((int) (t / 45) % 4) { case 0 -> "friendly"; case 1 -> "look_l"; case 2 -> "half"; default -> "neutral"; };
            case DANCE -> switch ((int) (t / 20) % 3) { case 0 -> "joy"; case 1 -> "wink"; default -> "friendly"; };
            case WAVE -> t < 18 ? "friendly" : t < 34 ? "wink" : "joy";
            case COMPLIMENT -> t < 14 ? "surprise" : t < 46 ? "shy" : t < 66 ? "love" : "shy";
            case TEASE -> t < 14 ? "surprise" : t < 40 ? "pout" : t < 56 ? "growl" : t < 66 ? "fangs" : "smirk";
            case TREAT -> t < 14 ? "surprise" : t < 28 ? "friendly" : t < 58 ? ((int) (t / 6) % 2 == 0 ? "talk" : "joy") : "joy";
            case PRAISE -> t < 12 ? "surprise" : t < 30 ? "smirk" : t < 50 ? "shy" : "joy";
            case CALM -> t < 16 ? "sad" : t < 56 ? "sleep" : "friendly";
            case EARS -> t < 12 ? "surprise" : t < 72 ? "love" : "shy";
            case CHEEK -> t < 14 ? "surprise" : t < 34 ? "shy" : t < 62 ? "love" : "shy";
            case BRUSH -> switch ((int) (t / 34) % 3) { case 0 -> "friendly"; case 1 -> "sleep"; default -> "love"; };
            case MASSAGE -> t < 20 ? "friendly" : t < 58 ? "sleep" : t < 82 ? "yawn" : "love";
            case LEAN -> t < 20 ? "friendly" : t < 50 ? "half" : t < 132 ? "sleep" : "love";
            case TALK -> (int) (t / 30) % 2 == 0 ? "friendly" : "look_r";
            case JOKE -> t < 12 ? "smirk" : t < 54 ? "joy" : "wink";
            case ABOUT -> t < 30 ? "neutral" : t < 60 ? "look_r" : t < 96 ? "look_l" : t < 112 ? "half" : "friendly";
            case ASK -> t < 44 ? "look_r" : t < 64 ? "surprise" : "smirk";
            case SPECIAL -> t < 18 ? "surprise" : t < 40 ? "shy" : "joy";
            case CAMPFIRE -> switch ((int) (t / 60) % 4) { case 0 -> "friendly"; case 1 -> "look_l"; case 2 -> "love"; default -> "sleep"; };
            default -> "neutral";
        };
    }

    private static String idle(int clip, int t) {
        if (t < 6 || t > 72) return "neutral";
        return switch (clip) {
            case 0 -> "smirk";
            case 1 -> t > 60 ? "friendly" : "sleep";
            case 2 -> t < 38 ? "look_r" : "look_l";
            case 3 -> t > 24 && t < 54 ? "yawn" : "half";
            case 4 -> t < 44 ? "look_l" : "smirk";
            case 5 -> t > 50 ? "smirk" : "half";
            case 6 -> t > 40 && t < 56 ? "wink" : "smirk";
            case 7 -> (t / 24) % 2 == 0 ? "friendly" : "joy";
            case 8 -> t < 30 ? "pout" : t < 56 ? "look_r" : "pout";
            case 9 -> t < 30 ? "surprise" : t < 52 ? "look_r" : "look_l";
            case 10 -> "half";
            case 11 -> (t / 20) % 2 == 0 ? "sad" : "blink";
            case 12 -> t < 28 ? "friendly" : "wink";
            case 13 -> "joy";
            case 14 -> t < 44 ? "blink" : "friendly";
            default -> t < 50 ? "combat" : "smirk";
        };
    }
}
