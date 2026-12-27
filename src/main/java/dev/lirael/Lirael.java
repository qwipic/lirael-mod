package dev.lirael;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class Lirael extends TamableAnimal implements RangedAttackMob {
    private static final EntityDataAccessor<Integer> POSE_ID = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> EMOTION = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LEVEL = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> XP = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BOND = SynchedEntityData.defineId(Lirael.class, EntityDataSerializers.INT);
    public static java.util.function.Consumer<Lirael> openMenu = l -> { };
    Action shown;
    private float anim, animOld;
    private int animStart;
    private int emotionTicks;
    private int level = 1, xp, bond, poseTicks, cooldown, exhausted;
    private boolean holdingHands;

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
    }

    public Action pose() {
        int i = entityData.get(POSE_ID);
        return i < 0 ? null : Action.values()[i];
    }

    public Emotion emotion() { return Emotion.values()[entityData.get(EMOTION)]; }
    public int liraelLevel() { return entityData.get(LEVEL); }
    public int liraelXp() { return entityData.get(XP); }
    public int bond() { return entityData.get(BOND); }

    void feel(Emotion e, int ticks) {
        entityData.set(EMOTION, e.ordinal());
        emotionTicks = ticks;
    }

    float animWeight(float partial) {
        float v = net.minecraft.util.Mth.lerp(partial, animOld, anim);
        return v * v * (3 - 2 * v);
    }

    float animTime(float partial) {
        return tickCount - animStart + partial;
    }

    private void emotionTick() {
        if (tickCount % 10 == 0) {
            entityData.set(LEVEL, level);
            entityData.set(XP, xp);
            entityData.set(BOND, bond);
        }
        if (getOwner() instanceof Player p && p.hurtTime > 0 && distanceTo(p) < 16) feel(Emotion.SURPRISE, 40);
        if (emotionTicks > 0) emotionTicks--;
        else {
            Emotion e = exhausted > 0 || getHealth() < getMaxHealth() * 0.35f ? Emotion.SAD
                    : getTarget() != null ? Emotion.ANGRY
                    : isOrderedToSit() && level().isNight() ? Emotion.SLEEPY : Emotion.NEUTRAL;
            entityData.set(EMOTION, e.ordinal());
        }
        if (tickCount % 30 == 0 && level() instanceof ServerLevel world) {
            var particle = switch (emotion()) {
                case LOVE -> ParticleTypes.HEART;
                case ANGRY -> ParticleTypes.ANGRY_VILLAGER;
                case SAD -> ParticleTypes.FALLING_WATER;
                case JOY -> ParticleTypes.NOTE;
                default -> null;
            };
            if (particle != null) world.sendParticles(particle, getX(), getY() + 2.1, getZ(), 2, 0.3, 0.1, 0.3, 0);
        }
    }

    private void setPoseAction(Action a) { entityData.set(POSE_ID, a == null ? -1 : a.ordinal()); }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Creeper.class, 6, 1.1, 1.3));
        goalSelector.addGoal(3, new RangedAttackGoal(this, 1.1, 20, 24));
        goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.15, 5, 2));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                m -> !(m instanceof EnderMan) && !(m instanceof ZombifiedPiglin)));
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
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, new ItemStack(Items.ARROW), power, getMainHandItem());
        double damage = 6 + level * 0.35;
        if (target.getMaxHealth() >= 100) damage += Math.min(15, target.getMaxHealth() * 0.01); // бонус против боссов
        damage *= 1 + Math.min(bond, 500) / 2500.0;                                            // до +20% за привязанность
        arrow.setBaseDamage(damage / 2.0);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        double dy = target.getY(0.33) - arrow.getY() + Math.sqrt(dx * dx + dz * dz) * 0.12;
        arrow.shoot(dx, dy, dz, 2.0f, 2.0f);
        playSound(SoundEvents.ARROW_SHOOT, 1, 1.2f);
        level().addFreshEntity(arrow);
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
            applyLevel();
            heal(getMaxHealth());
            feel(Emotion.JOY, 200);
            if (getOwner() instanceof Player p) say(p, "Я стала сильнее! Уровень " + level);
        }
    }

    private void applyLevel() {
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(40 + (level - 1) * 2);
        getAttribute(Attributes.ARMOR).setBaseValue(6 + level * 0.14);
    }

    public void exhaust() {
        exhausted = 600;
        setHealth(1);
        setTarget(null);
        setInvulnerable(true);
        if (getOwner() instanceof Player p) say(p, "Силы кончились... дай мне 30 секунд.");
    }

    private void say(Player p, String text) {
        p.sendSystemMessage(Component.literal("§6Лираэль§r: " + text));
    }

    private void hearts() {
        if (level() instanceof ServerLevel s)
            s.sendParticles(ParticleTypes.HEART, getX(), getY() + 2, getZ(), 6, 0.4, 0.2, 0.4, 0);
    }

    private void approach(Player p) {
        var look = p.getViewVector(1).multiply(1, 0, 1).normalize();
        teleportTo(p.getX() + look.x * 0.7, p.getY(), p.getZ() + look.z * 0.7);
        face(p);
    }

    private void face(Player p) {
        float yaw = (float) Math.toDegrees(Math.atan2(p.getZ() - getZ(), p.getX() - getX())) - 90;
        setYRot(yaw); setYBodyRot(yaw); setYHeadRot(yaw);
    }

    public void act(Action a, ServerPlayer p) {
        if (a == Action.STATS) {
            say(p, "Уровень " + level + " | опыт " + xp + "/" + (20 + level * 15) + " | привязанность " + bond
                    + " | здоровье " + (int) getHealth() + "/" + (int) getMaxHealth());
            return;
        }
        if (a == Action.SIT || a == Action.FOLLOW) {
            boolean sit = a == Action.SIT;
            setOrderedToSit(sit);
            setInSittingPose(sit);
            setPoseAction(sit ? Action.SIT : null);
            poseTicks = 0;
            holdingHands = false;
        } else if (a == Action.HANDS) {
            holdingHands = !holdingHands;
            setOrderedToSit(false);
            setInSittingPose(false);
            setPoseAction(holdingHands ? a : null);
            if (!holdingHands) { say(p, "*отпускает руку*"); return; }
        } else {
            holdingHands = false;
            getNavigation().stop();
            approach(p);
            setPoseAction(a);
            poseTicks = a.ticks;
        }
        say(p, a.line);
        feel(a.emotion, Math.max(100, a.ticks));
        if (a.emotion == Emotion.LOVE) hearts();
        if (cooldown == 0 && a.bond > 0) {   // награда не чаще раза в минуту
            cooldown = 1200;
            bond += a.bond;
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 0));
        }
    }

    @Override public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            Action a = pose();
            if (a != null && (a != shown || anim == 0)) { shown = a; anim = 0; animStart = tickCount; }
            animOld = anim;
            anim = net.minecraft.util.Mth.clamp(anim + (a != null ? 0.09f : -0.09f), 0, 1);
            return;
        }
        emotionTick();
        setAggressive(getTarget() != null);
        if (cooldown > 0) cooldown--;
        if (exhausted > 0 && --exhausted == 0) { setInvulnerable(false); setHealth(getMaxHealth() / 2); }
        if (tickCount % 40 == 0 && getTarget() == null) heal(1);
        if (poseTicks > 0) {
            getNavigation().stop();
            if (getOwner() instanceof Player p) { face(p); getLookControl().setLookAt(p); }
            
            if (--poseTicks == 0) setPoseAction(null);
        }
        if (!(getOwner() instanceof Player p)) return;
        if (holdingHands && getTarget() == null) {
            if (distanceTo(p) > 6) approach(p);
            else if (distanceTo(p) > 1.3) getNavigation().moveTo(p, 1.3);
        }
        // сама обнимает, когда тебе плохо
        if (tickCount % 100 == 0 && cooldown == 0 && !isOrderedToSit() && getTarget() == null
                && p.getHealth() < p.getMaxHealth() * 0.4 && distanceTo(p) < 8 && p instanceof ServerPlayer sp) {
            act(Action.HUG, sp);
        }
    }

    @Override public InteractionResult mobInteract(Player p, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !isOwnedBy(p)) return InteractionResult.PASS;
        ItemStack held = p.getItemInHand(hand);
        if (held.is(net.minecraft.tags.ItemTags.FLOWERS)) {
            if (p instanceof ServerPlayer) {
                if (!p.getAbilities().instabuild) held.shrink(1);
                bond += 2;
                feel(Emotion.JOY, 160);
                hearts();
                say(p, "Это мне? *прячет цветок в волосы* Спасибо!");
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!held.isEmpty()) return InteractionResult.PASS;
        if (p.isShiftKeyDown()) {
            if (level().isClientSide) openMenu.accept(this);
        } else if (p instanceof ServerPlayer sp) act(Action.HUG, sp);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("LLevel", level); t.putInt("LXp", xp); t.putInt("LBond", bond); t.putInt("LExhausted", exhausted);
    }

    @Override public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        level = Math.max(1, t.getInt("LLevel")); xp = t.getInt("LXp"); bond = t.getInt("LBond"); exhausted = t.getInt("LExhausted");
        applyLevel();
        if (t.contains("Health")) setHealth(t.getFloat("Health"));
        if (isOrderedToSit()) setPoseAction(Action.SIT);
    }

    @Override public boolean isFood(ItemStack s) { return false; }
    @Override public AgeableMob getBreedOffspring(ServerLevel l, AgeableMob o) { return null; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
}
