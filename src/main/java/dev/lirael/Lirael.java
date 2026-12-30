package dev.lirael;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class Lirael extends TamableAnimal implements RangedAttackMob {
    private static final EntityDataAccessor<Integer> POSE_ID = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> EMOTION = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LEVEL = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> XP = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BOND = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TRUST = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FOOD = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ENERGY = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SKILLS = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> UPGRADES = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> EVT = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TALK = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> LINE = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.STRING);

    private static final EntityDataAccessor<Integer> TROPHIES = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);

    public static java.util.function.Consumer<Lirael> openMenu = l -> { };
    public static java.util.function.Consumer<Lirael> onLine = l -> { };

    static final int[] AFFINITY = {0, 40, 120, 260, 450};
    static final String[] AFFINITY_NAMES = {"Знакомые", "Близкие", "Друзья", "Неразлучные", "Родные души"};

    final Live live = new Live();
    private final java.util.Set<String> bosses = new java.util.HashSet<>(), worlds = new java.util.HashSet<>();
    private boolean gearReady;
    private int shots;
    final Talk talk = new Talk();
    final SimpleContainer bag = new SimpleContainer(27);
    Action shown;
    private float anim, animOld;
    private int animStart, emotionTicks, poseTicks;
    private int level = 1, xp, bond, trust = 40, satiety = 100, energy = 100, skills, upgrades;
    private int rewardWait, buffWait, touchWait, guardWait, chatWait = 100, ambientWait = 1200, exhausted, greet = -1;
    private int story, giftDay = -1, stare, away, run;
    private boolean holdingHands, staying, wasNight, wasRain, wasThunder, wasCave, wasWater, fireSit;
    private String dimension = "";
    private LivingEntity lastTarget;

    public Lirael(EntityType<? extends TamableAnimal> type, Level world) {
        super(type, world);
        setPersistenceRequired();
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        setDropChance(EquipmentSlot.MAINHAND, 0);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, 40).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 3);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(POSE_ID, -1);
        b.define(EMOTION, 0);
        b.define(LEVEL, 1);
        b.define(XP, 0);
        b.define(BOND, 0);
        b.define(TRUST, 40);
        b.define(FOOD, 100);
        b.define(ENERGY, 100);
        b.define(SKILLS, 0);
        b.define(UPGRADES, 0);
        b.define(EVT, 0);
        b.define(TALK, 0);
        b.define(LINE, "");
        b.define(TROPHIES, 0);
    }

    // ---------- то, что видит клиент ----------
    public Action pose() {
        int i = entityData.get(POSE_ID);
        return i < 0 ? null : Action.values()[i];
    }

    public Emotion emotion() { return Emotion.values()[entityData.get(EMOTION)]; }
    public int liraelLevel() { return entityData.get(LEVEL); }
    public int liraelXp() { return entityData.get(XP); }
    public int bond() { return entityData.get(BOND); }
    int trust() { return entityData.get(TRUST); }
    int satiety() { return entityData.get(FOOD); }
    int energy() { return entityData.get(ENERGY); }
    int eventData() { return entityData.get(EVT); }
    int talkData() { return entityData.get(TALK); }
    String line() { return entityData.get(LINE); }
    boolean has(Skill s) { return (entityData.get(SKILLS) & 1 << s.ordinal()) != 0; }
    int rank(Upgrade u) { return entityData.get(UPGRADES) >> (u.ordinal() * 4) & 15; }

    int points() {
        int spent = 0;
        for (Skill s : Skill.values()) if (has(s)) spent += s.cost();
        for (Upgrade u : Upgrade.values()) spent += rank(u);
        return liraelLevel() + 1 + trophies() * 2 - spent;
    }

    int trophies() { return entityData.get(TROPHIES); }
    int tier() { return Gear.tier(trophies()); }

    /** Урон одного выстрела без бонуса за здоровье цели. */
    double shotDamage() {
        double damage = 8 + liraelLevel() * 0.45 + tier() * 4 + rank(Upgrade.DAMAGE) * 1.5 + Gear.bowBonus(getMainHandItem());
        if (!getItemBySlot(EquipmentSlot.HEAD).isEmpty()) damage += 1.5;
        if (satiety() < 20) damage *= 0.85;
        return damage * (1 + Math.min(bond(), 500) / 2500.0);
    }

    /** Чем толще враг, тем больнее: чтобы боссы из модов не стояли часами. */
    double bonusAgainst(double maxHealth, boolean boss) {
        if (!boss) return Math.min(10, maxHealth * 0.03);
        return Math.min(25 + tier() * 10, maxHealth * 0.015) * (has(Skill.HUNTER) ? 2 : 1);
    }

    static boolean isBoss(LivingEntity e) {
        return e.getType().is(net.neoforged.neoforge.common.Tags.EntityTypes.BOSSES) || e.getMaxHealth() >= 200
                || e.getMaxHealth() >= 100 && e instanceof Enemy;
    }

    /** Новый вид босса: трофей, очки навыков, опыт и, возможно, новая ступень. */
    void trophy(LivingEntity boss) {
        String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(boss.getType()).toString();
        if (!bosses.add(id)) return;
        int before = tier();
        entityData.set(TROPHIES, bosses.size());
        feel(Emotion.JOY, 200);
        addXp((int) boss.getMaxHealth());
        if (tier() > before) {
            Gear.refill(this);
            applyStats();
            event(Live.LEVEL);
            say("tier");
        } else say("trophy");
    }

    void openGear(ServerPlayer p) {
        Gear.refill(this);
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new GearMenu(id, inv, this), Component.literal("Снаряжение")),
                buf -> buf.writeVarInt(getId()));
    }

    int affinity() {
        int a = 0;
        for (int i = 1; i < AFFINITY.length; i++) if (bond() >= AFFINITY[i]) a = i;
        return a;
    }

    void event(int type) {
        entityData.set(EVT, ((entityData.get(EVT) >> 4) + 1) << 4 | type);
    }

    void feel(Emotion e, int ticks) {
        entityData.set(EMOTION, e.ordinal());
        emotionTicks = ticks;
    }

    float animWeight(float partial) {
        float v = net.minecraft.util.Mth.lerp(partial, animOld, anim);
        return v * v * (3 - 2 * v);
    }

    float animTime(float partial) { return tickCount - animStart + partial; }

    private void sync() {
        entityData.set(LEVEL, level);
        entityData.set(XP, xp);
        entityData.set(BOND, bond);
        entityData.set(TRUST, trust);
        entityData.set(FOOD, satiety);
        entityData.set(ENERGY, energy);
        entityData.set(SKILLS, skills);
        entityData.set(UPGRADES, upgrades);
    }

    // ---------- речь ----------
    void speak(String text) {
        if (text == null || level().isClientSide) return;
        entityData.set(LINE, text);
        entityData.set(TALK, entityData.get(TALK) + 1);
        chatWait = 160;
    }

    void say(String key) { speak(talk.pick(key, affinity())); }

    /** Реплика по случаю: только если хозяин рядом и она недавно не говорила. */
    void remark(String key) {
        if (chatWait == 0 && getOwner() != null && distanceTo(getOwner()) < 24) say(key);
    }

    // ---------- поведение ----------
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Creeper.class, 6, 1.1, 1.3));
        goalSelector.addGoal(3, new RangedAttackGoal(this, 1.1, 14, 28));
        goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.15, 5, 2) {
            @Override public boolean canUse() { return !staying && super.canUse(); }
            @Override public boolean canContinueToUse() { return !staying && super.canContinueToUse(); }
        });
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8) {
            @Override public boolean canUse() { return !staying && super.canUse(); }
        });
        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                m -> m instanceof Enemy && !(m instanceof EnderMan) && !(m instanceof ZombifiedPiglin)));
    }

    public boolean isFriend(LivingEntity e) {
        if (getOwnerUUID() == null) return false;
        if (e.getUUID().equals(getOwnerUUID())) return true;
        return e instanceof OwnableEntity o && getOwnerUUID().equals(o.getOwnerUUID());
    }

    @Override public boolean canAttack(LivingEntity target) {
        return exhausted == 0 && !isFriend(target) && super.canAttack(target);
    }

    @Override public void performRangedAttack(LivingEntity target, float power) {
        shoot(target, power, 0);
        if (has(Skill.DOUBLE) && random.nextInt(4) == 0) shoot(target, power, 3);
        if (++shots % 3 == 0 && hasLineOfSight(target)) lunarStrike(target);
        if (has(Skill.EYE)) target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
        playSound(SoundEvents.ARROW_SHOOT, 1, 1.2f);
        event(Live.SHOT);
        if (random.nextInt(9) == 0) remark("shoot");
    }

    private float damageTo(LivingEntity target) {
        return (float) (shotDamage() + bonusAgainst(target.getMaxHealth(), isBoss(target)));
    }

    /** Каждый третий выстрел бьёт напрямую: боссы, которые отбивают стрелы, от него не защищены. */
    private void lunarStrike(LivingEntity target) {
        if (isFriend(target)) return;
        target.invulnerableTime = 0;
        target.hurt(damageSources().mobAttack(this), damageTo(target));
        target.invulnerableTime = 0;
        if (level() instanceof ServerLevel world) {
            Vec3 from = getEyePosition(), step = target.getBoundingBox().getCenter().subtract(from).scale(1 / 16.0);
            for (int i = 1; i <= 16; i++) {
                Vec3 p = from.add(step.scale(i));
                world.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
        }
    }

    private void shoot(LivingEntity target, float power, float spread) {
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, new ItemStack(Items.ARROW), power, getMainHandItem());
        float speed = 2.4f + rank(Upgrade.AIM) * 0.08f;
        arrow.setBaseDamage(damageTo(target) / speed);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        if (has(Skill.FIRE)) arrow.igniteForSeconds(5);
        if (has(Skill.FROST) && arrow instanceof Arrow a)
            a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        double dy = target.getY(0.33) - arrow.getY() + Math.sqrt(dx * dx + dz * dz) * 0.2 / speed;
        arrow.shoot(dx, dy, dz, speed, Math.max(0.2f, 1.2f - rank(Upgrade.AIM) * 0.1f) + spread);
        level().addFreshEntity(arrow);
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && has(Skill.DODGE) && source.getEntity() != null && random.nextInt(5) == 0) {
            particles(ParticleTypes.SMOKE, 12);
            remark("dodge");
            return false;
        }
        boolean hit = super.hurt(source, amount);
        if (hit && !level().isClientSide) remark("hurt");
        return hit;
    }

    @Override public boolean fireImmune() { return has(Skill.FIREPROOF) || super.fireImmune(); }

    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return !has(Skill.FIREPROOF) && getItemBySlot(EquipmentSlot.FEET).isEmpty() && super.causeFallDamage(distance, multiplier, source);
    }

    public void addXp(int amount) {
        if (level >= 100) return;
        xp += amount;
        boolean up = false;
        while (level < 100 && xp >= 20 + level * 15) {
            xp -= 20 + level * 15;
            level++;
            up = true;
        }
        if (up) {
            applyStats();
            heal(getMaxHealth());
            feel(Emotion.JOY, 200);
            event(Live.LEVEL);
            say("levelup");
        }
        sync();
    }

    private void applyStats() {
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(40 + (level - 1) * 2 + rank(Upgrade.HEALTH) * 4 + tier() * 10
                + (getItemBySlot(EquipmentSlot.CHEST).isEmpty() ? 0 : 10));
        getAttribute(Attributes.ARMOR).setBaseValue(6 + level * 0.14 + rank(Upgrade.ARMOR));
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.32 * (1 + rank(Upgrade.SPEED) * 0.03
                + (getItemBySlot(EquipmentSlot.LEGS).isEmpty() ? 0 : 0.05)));
    }

    void learn(Skill s) {
        boolean ready = s.tier() == 0 || has(Skill.values()[s.ordinal() - 1]);
        if (has(s) || !ready || points() < s.cost()) return;
        skills |= 1 << s.ordinal();
        sync();
        feel(Emotion.JOY, 80);
        say("learn");
    }

    void upgrade(Upgrade u) {
        if (rank(u) >= Upgrade.MAX || points() < 1) return;
        upgrades += 1 << (u.ordinal() * 4);
        sync();
        applyStats();
        particles(ParticleTypes.HAPPY_VILLAGER, 10);
        say("upgrade");
    }

    public void exhaust() {
        exhausted = has(Skill.WIND) ? 240 : 600;
        setHealth(1);
        setTarget(null);
        setInvulnerable(true);
        say("exhausted");
    }

    private void particles(SimpleParticleType type, int count) {
        if (level() instanceof ServerLevel s)
            s.sendParticles(type, getX(), getY() + 1.6, getZ(), count, 0.4, 0.3, 0.4, 0.02);
    }

    private void approach(Player p) {
        var look = p.getViewVector(1).multiply(1, 0, 1).normalize();
        teleportTo(p.getX() + look.x * 0.75, p.getY(), p.getZ() + look.z * 0.75);
        face(p);
    }

    private void face(Player p) {
        float yaw = (float) Math.toDegrees(Math.atan2(p.getZ() - getZ(), p.getX() - getX())) - 90;
        setYRot(yaw); setYBodyRot(yaw); setYHeadRot(yaw);
    }

    private void setPoseAction(Action a) { entityData.set(POSE_ID, a == null ? -1 : a.ordinal()); }

    private void stopSitting() {
        setOrderedToSit(false);
        setInSittingPose(false);
        fireSit = false;
        poseTicks = 0;
        holdingHands = false;
    }

    private void startPose(Action a, ServerPlayer p) {
        stopSitting();
        getNavigation().stop();
        if (a.close) approach(p);
        else {
            if (distanceTo(p) > 4) approach(p);
            face(p);
        }
        setPoseAction(a);
        poseTicks = a.ticks;
    }

    private static boolean edible(ItemStack s) { return !s.isEmpty() && s.get(DataComponents.FOOD) != null; }

    private ItemStack findFood(Player p) {
        if (edible(p.getMainHandItem())) return p.getMainHandItem();
        if (edible(p.getOffhandItem())) return p.getOffhandItem();
        for (ItemStack s : p.getInventory().items) if (edible(s)) return s;
        for (int i = 0; i < bag.getContainerSize(); i++) if (edible(bag.getItem(i))) return bag.getItem(i);
        return ItemStack.EMPTY;
    }

    private static boolean precious(ItemStack s) {
        return s.is(Items.DIAMOND) || s.is(Items.EMERALD) || s.is(Items.GOLD_INGOT) || s.is(Items.GOLDEN_APPLE)
                || s.is(Items.ENCHANTED_GOLDEN_APPLE) || s.is(Items.AMETHYST_SHARD) || s.is(Items.NETHERITE_INGOT)
                || s.is(Items.NETHER_STAR) || s.is(Items.ENDER_PEARL) || s.is(Items.HEART_OF_THE_SEA);
    }

    private boolean campfireNear(Player p) {
        for (BlockPos pos : BlockPos.betweenClosed(p.blockPosition().offset(-6, -2, -6), p.blockPosition().offset(6, 2, 6))) {
            var state = level().getBlockState(pos);
            if (state.is(BlockTags.CAMPFIRES) && state.getValue(CampfireBlock.LIT)) return true;
        }
        return false;
    }

    private void reward(Action a, ServerPlayer p) {
        if (a.close && has(Skill.TOUCH) && touchWait == 0) {
            touchWait = 200;
            p.heal(6);
        }
        if (a.bond == 0 || rewardWait > 0) return;
        rewardWait = 300;
        int before = affinity();
        bond += a.bond;
        trust = Math.min(100, trust + 2);
        sync();
        if (affinity() > before) {
            speak("Мы теперь " + AFFINITY_NAMES[affinity()].toLowerCase(java.util.Locale.ROOT) + "... Мне это нравится.");
            particles(ParticleTypes.HEART, 16);
        }
        if (buffWait == 0) {
            buffWait = 1200;
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 0));
        }
    }

    public void act(Action a, ServerPlayer p) {
        if (exhausted > 0) { say("weak"); return; }
        String key = a.key();
        switch (a) {
            case FOLLOW -> { stopSitting(); staying = false; setPoseAction(null); say(key); return; }
            case STAY -> { stopSitting(); staying = true; getNavigation().stop(); setPoseAction(null); say(key); return; }
            case SIT -> {
                stopSitting();
                setOrderedToSit(true);
                setInSittingPose(true);
                setPoseAction(Action.SIT);
                say(key);
                reward(a, p);
                return;
            }
            case HANDS -> {
                boolean on = !holdingHands;
                stopSitting();
                holdingHands = on;
                staying = false;
                setPoseAction(on ? a : null);
                say(on ? "hands" : "hands_off");
                if (on) reward(a, p);
                return;
            }
            case ATTACK -> { attackLooked(p); return; }
            case INVENTORY -> {
                p.openMenu(new SimpleMenuProvider((id, inv, pl) -> ChestMenu.threeRows(id, inv, bag),
                        Component.literal("Сумка Лираэль")));
                say(key);
                return;
            }
            case TREAT -> {
                ItemStack food = findFood(p);
                if (food.isEmpty()) { say("no_food"); return; }
                var info = food.get(DataComponents.FOOD);
                satiety = Math.min(100, satiety + info.nutrition() * 6);
                energy = Math.min(100, energy + 5);
                if (!p.getAbilities().instabuild) food.shrink(1);
                heal(8);
                playSound(SoundEvents.FOX_EAT, 1, 1.2f);
            }
            case CALM -> {
                p.removeEffect(MobEffects.DARKNESS);
                p.removeEffect(MobEffects.CONFUSION);
                setTarget(null);
            }
            case PRAISE -> trust = Math.min(100, trust + 1);
            case SPECIAL -> {
                ItemStack held = p.getMainHandItem();
                int day = (int) (level().getDayTime() / 24000);
                if (precious(held)) {
                    if (!p.getAbilities().instabuild) held.shrink(1);
                    bond += 12;
                    trust = Math.min(100, trust + 6);
                    event(Live.GIFT);
                    particles(ParticleTypes.HEART, 14);
                    key = "gift_get";
                } else if (affinity() >= 2 && day != giftDay) {
                    giftDay = day;
                    ItemStack gift = new ItemStack(random.nextBoolean() ? Items.GOLDEN_APPLE : Items.EXPERIENCE_BOTTLE,
                            1 + random.nextInt(2));
                    if (!p.getInventory().add(gift)) p.drop(gift, false);
                    key = "gift_give";
                } else {
                    say("gift_hint");
                    return;
                }
                sync();
            }
            case CAMPFIRE -> {
                if (!campfireNear(p)) { say("no_fire"); return; }
                startPose(a, p);
                fireSit = true;
                setOrderedToSit(true);
                setInSittingPose(true);
                say(key);
                feel(a.emotion, a.ticks);
                reward(a, p);
                return;
            }
            default -> { }
        }
        startPose(a, p);
        if (a == Action.TALK) speak(talk.pick(context(p), affinity()));
        else if (a == Action.ABOUT) speak(talk.story(story++));
        else if (a == Action.ASK) speak(advice(p));
        else say(key);
        feel(a.emotion, Math.max(100, a.ticks));
        if (a.emotion == Emotion.LOVE) particles(ParticleTypes.HEART, 5);
        reward(a, p);
    }

    private boolean night() {
        long t = level().getDayTime() % 24000;
        return t > 13000 && t < 23000;
    }

    private String context(Player p) {
        if (p.getHealth() < p.getMaxHealth() * 0.5f) return "talk_hurt";
        if (satiety < 40) return "hungry";
        if (level().dimension() == Level.NETHER) return "nether";
        if (level().isRainingAt(blockPosition().above()) && random.nextBoolean()) return "rain";
        if (night() && random.nextBoolean()) return "talk_night";
        return "talk";
    }

    private String advice(Player p) {
        if (p.getHealth() < p.getMaxHealth() * 0.6f) return "Совет? Поешь и подлечись. Мёртвые герои никому не нужны.";
        if (p.getFoodData().getFoodLevel() < 12) return "Ты голодный. Сначала еда, потом подвиги.";
        if (p.getArmorValue() < 8) return "Броня у тебя слабовата. Скуём что-нибудь получше?";
        if (night()) return "Ночь. Или спим, или держим тетиву натянутой.";
        return talk.pick("advice", affinity());
    }

    private void attackLooked(ServerPlayer p) {
        Vec3 from = p.getEyePosition(), to = from.add(p.getViewVector(1).scale(32));
        AABB area = p.getBoundingBox().expandTowards(p.getViewVector(1).scale(32)).inflate(1);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p, from, to, area,
                e -> e instanceof LivingEntity le && le != this && le.isAlive() && !isFriend(le), 32 * 32);
        if (hit != null && hit.getEntity() instanceof LivingEntity target) {
            stopSitting();
            staying = false;
            setPoseAction(null);
            setTarget(target);
            say("attack");
        } else say("no_target");
    }

    private void emotionTick() {
        if (getOwner() instanceof Player p && p.hurtTime > 0 && distanceTo(p) < 16) feel(Emotion.SURPRISE, 40);
        if (emotionTicks > 0) emotionTicks--;
        else {
            Emotion e = exhausted > 0 || getHealth() < getMaxHealth() * 0.35f ? Emotion.SAD
                    : getTarget() != null ? Emotion.ANGRY
                    : isOrderedToSit() && night() ? Emotion.SLEEPY : Emotion.NEUTRAL;
            entityData.set(EMOTION, e.ordinal());
        }
        if (tickCount % 30 == 0) {
            SimpleParticleType particle = switch (emotion()) {
                case LOVE -> ParticleTypes.HEART;
                case ANGRY -> ParticleTypes.ANGRY_VILLAGER;
                case JOY -> ParticleTypes.NOTE;
                default -> null;
            };
            if (particle != null) particles(particle, 1);
        }
    }

    /** Замечает, что происходит вокруг, и говорит об этом. Раз в полсекунды. */
    private void notice(Player p) {
        String dim = level().dimension().location().getPath();
        boolean isNight = night(), rain = level().isRainingAt(blockPosition().above()), thunder = level().isThundering();
        boolean cave = !level().canSeeSky(blockPosition()) && getY() < 45, water = isInWater();
        float distance = distanceTo(p);

        if (distance > 48) away = 1;
        else if (away == 1 && distance < 10) { away = 0; say("welcome"); }
        if (!dim.equals(dimension)) {
            if (!dimension.isEmpty()) say(dim.equals("the_nether") ? "nether" : dim.equals("the_end") ? "end" : "overworld");
            dimension = dim;
        }
        if (worlds.add(dim) && worlds.size() > 1) addXp(150);
        LivingEntity target = getTarget();
        if (target != null && target != lastTarget) {
            remark(target.getMaxHealth() >= 100 || target instanceof Warden ? "see_boss"
                    : target instanceof Creeper ? "see_creeper" : target instanceof Zombie ? "see_zombie"
                    : target instanceof AbstractSkeleton ? "see_skeleton" : target instanceof Spider ? "see_spider"
                    : "see_enemy");
        }
        lastTarget = target;

        if (p.getHealth() < p.getMaxHealth() * 0.3f) remark("owner_low");
        if (isNight != wasNight) remark(isNight ? "night" : "morning");
        if (thunder && !wasThunder) remark("thunder");
        else if (rain && !wasRain) remark("rain");
        if (cave && !wasCave) remark("cave");
        if (water && !wasWater) remark("water");
        wasNight = isNight; wasRain = rain; wasThunder = thunder; wasCave = cave; wasWater = water;

        // долго смотришь на неё
        Vec3 toMe = getEyePosition().subtract(p.getEyePosition()).normalize();
        stare = distance < 5 && pose() == null && p.getViewVector(1).dot(toMe) > 0.985 ? stare + 10 : 0;
        if (stare >= 80) { stare = -600; remark("stare"); }
        if (p.isCrouching() && distance < 4 && random.nextInt(60) == 0) remark("sneak");
        run = p.isSprinting() ? run + 10 : 0;
        if (run == 200) remark("run");
        if (satiety < 25 && random.nextInt(120) == 0) remark("hungry");
        if (energy < 20 && random.nextInt(120) == 0) remark("tired");

        if (ambientWait <= 0) {
            ambientWait = 900 + random.nextInt(1500);
            if (target == null) remark(holdingHands ? "walk" : isOrderedToSit() ? "sitting" : "idle");
        }
    }

    private void needs(Player p) {
        if (tickCount % 600 == 0) satiety = Math.max(0, satiety - 2);
        if (isOrderedToSit()) {
            if (tickCount % 40 == 0) energy = Math.min(100, energy + 2);
        } else if (tickCount % 400 == 0) energy = Math.max(0, energy - 2);
        int every = has(Skill.REGEN) ? 14 : 40;
        if (tickCount % every == 0 && getTarget() == null && satiety > 10) heal(1);
        if (tickCount % 20 != 0) return;
        applyStats();
        boolean full = true;
        for (int i = 0; i < 4; i++) full &= !getItemBySlot(Gear.SLOTS[i]).isEmpty();
        if (full) {
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false));
            addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false));
        }
        if (has(Skill.GUARD) && guardWait == 0 && p.getHealth() < p.getMaxHealth() * 0.35f && distanceTo(p) < 16) {
            guardWait = 1200;
            p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 1));
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1));
            say("protect");
        }
        if (has(Skill.GATHER)) {
            for (ItemEntity item : level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(4),
                    i -> i.isAlive() && i.getAge() > 200 && !i.hasPickUpDelay())) {
                ItemStack rest = bag.addItem(item.getItem().copy());
                if (rest.isEmpty()) item.discard();
                else item.setItem(rest);
            }
        }
        sync();
    }

    @Override public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            live.tick(this);
            Action a = pose();
            if (a != null && (a != shown || anim == 0)) { shown = a; anim = 0; animStart = tickCount; }
            animOld = anim;
            anim = net.minecraft.util.Mth.clamp(anim + (a != null ? 0.07f : -0.07f), 0, 1);
            return;
        }
        if (!gearReady) {
            gearReady = true;
            for (EquipmentSlot slot : Gear.SLOTS) setDropChance(slot, 0);
            Gear.refill(this);
            applyStats();
            if (tickCount < 5) setHealth(getMaxHealth());
        }
        emotionTick();
        setAggressive(getTarget() != null);
        if (rewardWait > 0) rewardWait--;
        if (buffWait > 0) buffWait--;
        if (touchWait > 0) touchWait--;
        if (guardWait > 0) guardWait--;
        if (chatWait > 0) chatWait--;
        ambientWait--;
        if (greet > 0 && --greet == 0) say("spawn");
        if (exhausted > 0 && --exhausted == 0) {
            setInvulnerable(false);
            setHealth(getMaxHealth() / 2);
            say("revived");
        }
        if (poseTicks > 0) {
            getNavigation().stop();
            if (getOwner() instanceof Player p) { face(p); getLookControl().setLookAt(p); }
            if (fireSit) {
                if (tickCount % 120 == 0) say("campfire_chat");
                if (tickCount % 20 == 0) {
                    energy = Math.min(100, energy + 4);
                    heal(2);
                    if (getOwner() instanceof Player p && distanceTo(p) < 8) p.heal(1);
                    particles(ParticleTypes.HEART, 1);
                }
            }
            if (--poseTicks == 0) {
                if (fireSit) stopSitting();
                setPoseAction(null);
            }
        }
        if (!(getOwner() instanceof Player p)) { away = 1; return; }
        if (getTarget() == null && poseTicks == 0 && distanceTo(p) < 7 && (tickCount / 70) % 3 != 0
                && getNavigation().isDone()) getLookControl().setLookAt(p, 25, 25);
        needs(p);
        if (tickCount % 10 == 0) notice(p);
        if (holdingHands && getTarget() == null) {
            if (distanceTo(p) > 6) approach(p);
            else if (distanceTo(p) > 1.3) getNavigation().moveTo(p, 1.3);
        }
        // сама обнимает, когда тебе плохо
        if (tickCount % 100 == 0 && buffWait == 0 && !isOrderedToSit() && getTarget() == null && !staying
                && p.getHealth() < p.getMaxHealth() * 0.4 && distanceTo(p) < 8 && p instanceof ServerPlayer sp) {
            act(Action.HUG, sp);
        }
    }

    void greetSoon() { greet = 20; }

    void scolded() {
        trust = Math.max(0, trust - 5);
        sync();
        feel(Emotion.SAD, 100);
        say("scolded");
    }

    @Override public InteractionResult mobInteract(Player p, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !isOwnedBy(p)) return InteractionResult.PASS;
        ItemStack held = p.getItemInHand(hand);
        if (held.is(net.minecraft.tags.ItemTags.FLOWERS)) {
            if (p instanceof ServerPlayer) {
                if (!p.getAbilities().instabuild) held.shrink(1);
                bond += 2;
                sync();
                event(Live.GIFT);
                feel(Emotion.JOY, 160);
                particles(ParticleTypes.HEART, 8);
                say("flower");
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (p.isShiftKeyDown()) {
            if (level().isClientSide) openMenu.accept(this);
        } else if (!held.isEmpty()) {
            return InteractionResult.PASS;
        } else if (p instanceof ServerPlayer sp) act(Action.HUG, sp);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("LLevel", level); t.putInt("LXp", xp); t.putInt("LBond", bond); t.putInt("LExhausted", exhausted);
        t.putInt("LTrust", trust); t.putInt("LFood", satiety); t.putInt("LEnergy", energy);
        t.putInt("LSkills", skills); t.putInt("LUpgrades", upgrades);
        t.putInt("LStory", story); t.putInt("LGiftDay", giftDay); t.putBoolean("LStay", staying);
        t.put("LBag", bag.createTag(level().registryAccess()));
        t.put("LBosses", strings(bosses));
        t.put("LWorlds", strings(worlds));
    }

    @Override public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        level = Math.max(1, t.getInt("LLevel")); xp = t.getInt("LXp"); bond = t.getInt("LBond");
        exhausted = t.getInt("LExhausted");
        if (t.contains("LTrust")) {
            trust = t.getInt("LTrust"); satiety = t.getInt("LFood"); energy = t.getInt("LEnergy");
            skills = t.getInt("LSkills"); upgrades = t.getInt("LUpgrades");
            story = t.getInt("LStory"); giftDay = t.getInt("LGiftDay"); staying = t.getBoolean("LStay");
            bag.fromTag(t.getList("LBag", 10), level().registryAccess());
        }
        for (var x : t.getList("LBosses", 8)) bosses.add(x.getAsString());
        for (var x : t.getList("LWorlds", 8)) worlds.add(x.getAsString());
        entityData.set(TROPHIES, bosses.size());
        sync();
        applyStats();
        if (t.contains("Health")) setHealth(t.getFloat("Health"));
        if (isOrderedToSit()) setPoseAction(Action.SIT);
    }

    private static net.minecraft.nbt.ListTag strings(java.util.Set<String> set) {
        var list = new net.minecraft.nbt.ListTag();
        for (String s : set) list.add(net.minecraft.nbt.StringTag.valueOf(s));
        return list;
    }

    @Override public boolean isFood(ItemStack s) { return false; }
    @Override public AgeableMob getBreedOffspring(ServerLevel l, AgeableMob o) { return null; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
}
