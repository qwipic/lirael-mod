package dev.lirael;

/** Живое состояние на стороне клиента: моргание, взгляд, сценки, реакции. */
public class Live {
    static final int SHOT = 1, KILL = 2, LEVEL = 3, SPAWN = 4, GIFT = 5;
    static final int IDLE_LENGTH = 80;

    float run, runOld, combat, combatOld, air, airOld, water, waterOld, sneak, sneakOld;
    int talk, evType, evAge = 1000, shotAge = 1000, blink, glance, idle = -1, idleStart;
    private int lastEvent, lastTalk = -1, nextBlink = 40, glanceTime, nextIdle = 100, previous = -1;

    static int length(int type) {
        return switch (type) { case KILL -> 30; case LEVEL -> 44; case SPAWN -> 40; case GIFT -> 50; default -> 0; };
    }

    private static float ease(float value, boolean on, float speed) {
        return Math.max(0, Math.min(1, value + (on ? speed : -speed)));
    }

    void tick(Lirael l) {
        var random = l.getRandom();
        int event = l.eventData();
        if (event != lastEvent) {
            lastEvent = event;
            int type = event & 15;
            if (type == SHOT) shotAge = 0;
            else { evType = type; evAge = 0; }
        }
        evAge++;
        shotAge++;
        if (lastTalk < 0) lastTalk = l.talkData();
        else if (l.talkData() != lastTalk) {
            lastTalk = l.talkData();
            talk = Math.min(90, 14 + l.line().length());
            Lirael.onLine.accept(l);
        } else if (talk > 0) talk--;

        float speed = l.walkAnimation.speed();
        boolean sitting = l.pose() == Action.SIT;
        boolean owned = l.getOwner() != null && l.distanceTo(l.getOwner()) < 8;
        runOld = run; run = ease(run, speed > 0.75f, 0.12f);
        combatOld = combat; combat = ease(combat, l.isAggressive() && !sitting, 0.18f);
        airOld = air; air = ease(air, !l.onGround() && !l.isInWater() && !l.isPassenger()
                && Math.abs(l.getY() - l.yOld) > 0.04, 0.25f);
        waterOld = water; water = ease(water, l.isInWater() && !l.onGround(), 0.12f);
        sneakOld = sneak; sneak = ease(sneak, owned && !sitting && l.getOwner().isCrouching(), 0.15f);

        if (blink > 0) blink--;
        if (--nextBlink <= 0) {
            blink = 5;
            nextBlink = random.nextInt(6) == 0 ? 8 : 40 + random.nextInt(80);
        }
        if (--glanceTime <= 0) {
            int r = random.nextInt(10);
            glance = r < 6 ? 0 : r < 8 ? 1 : -1;
            glanceTime = glance == 0 ? 30 + random.nextInt(60) : 14 + random.nextInt(20);
        }

        boolean calm = speed < 0.05f && !l.isAggressive() && l.pose() == null && evAge > 60
                && l.onGround() && !l.isInWater() && l.hurtTime == 0 && sneak == 0;
        if (!calm) {
            idle = -1;
            nextIdle = Math.max(nextIdle, l.tickCount + 50);
        } else if (idle >= 0) {
            if (l.tickCount - idleStart >= IDLE_LENGTH) {
                idle = -1;
                nextIdle = l.tickCount + 30 + random.nextInt(90);
            }
        } else if (l.tickCount >= nextIdle) {
            long day = l.level().getDayTime() % 24000;
            int next = random.nextInt(16);
            if (l.level().isRainingAt(l.blockPosition().above()) && random.nextBoolean()) next = 11;
            else if (day > 13000 && day < 23000 && random.nextInt(3) == 0) next = 3;
            else if (next == 11 || next == previous) next = (next + 1) % 16;
            idle = previous = next;
            idleStart = l.tickCount;
        }
    }
}
