package dev.lirael;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(LiraelMod.ID)
public class LiraelMod {
    public static final String ID = "lirael";
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    public static final DeferredHolder<EntityType<?>, EntityType<Lirael>> LIRAEL = ENTITIES.register("lirael",
            () -> EntityType.Builder.of(Lirael::new, MobCategory.CREATURE).sized(0.6f, 1.8f).clientTrackingRange(10).build("lirael"));
    public static final DeferredItem<Item> AMULET = ITEMS.register("moon_amulet",
            () -> new AmuletItem(new Item.Properties().stacksTo(1).fireResistant()));

    static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    public static final DeferredHolder<net.minecraft.world.inventory.MenuType<?>, net.minecraft.world.inventory.MenuType<GearMenu>> GEAR_MENU =
            MENUS.register("gear", () -> net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(GearMenu::new));

    public LiraelMod(IEventBus bus) {
        MENUS.register(bus);
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(LIRAEL.get(), Lirael.attributes().build()));
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(AMULET.get());
        });
        NeoForge.EVENT_BUS.addListener(this::commands);
        events();
        NeoForge.EVENT_BUS.addListener(this::damage);
        NeoForge.EVENT_BUS.addListener(this::death);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) {
                Lirael l = AmuletItem.find(p);
                if (l != null && !l.isOrderedToSit()) AmuletItem.bring(l, p);
            }
        });
    }

    private void commands(RegisterCommandsEvent e) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("lirael");
        for (Action a : Action.values()) {
            root.then(Commands.literal(a.name().toLowerCase(java.util.Locale.ROOT)).executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                Lirael l = AmuletItem.find(p);
                if (l == null || l.level() != p.level() || l.distanceTo(p) > 10) {
                    p.displayClientMessage(net.minecraft.network.chat.Component.literal("Лираэль слишком далеко"), true);
                    return 0;
                }
                l.act(a, p);
                return 1;
            }));
        }
        root.then(Commands.literal("skill").then(Commands.argument("n", IntegerArgumentType.integer(0, Skill.values().length - 1))
                .executes(c -> tune(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "n"), true))));
        root.then(Commands.literal("upgrade").then(Commands.argument("n", IntegerArgumentType.integer(0, Upgrade.values().length - 1))
                .executes(c -> tune(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "n"), false))));
        root.then(Commands.literal("gear").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            Lirael l = AmuletItem.find(p);
            if (l == null || l.level() != p.level() || l.distanceTo(p) > 10) return 0;
            l.openGear(p);
            return 1;
        }));
        e.getDispatcher().register(root);
    }

    private static int tune(ServerPlayer p, int n, boolean skill) {
        Lirael l = AmuletItem.find(p);
        if (l == null) return 0;
        if (skill) l.learn(Skill.values()[n]);
        else l.upgrade(Upgrade.values()[n]);
        return 1;
    }

    /** Комментарий Лираэль о том, что делает хозяин. */
    private static void tell(net.minecraft.world.entity.player.Player player, String key) {
        if (player instanceof ServerPlayer p) {
            Lirael l = AmuletItem.find(p);
            if (l != null && l.level() == p.level()) l.remark(key);
        }
    }

    private void events() {
        NeoForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> {
            var state = e.getState();
            if (state.is(BlockTags.DIAMOND_ORES)) tell(e.getPlayer(), "diamond");
            else if (state.is(Blocks.ANCIENT_DEBRIS)) tell(e.getPlayer(), "debris");
            else if (state.is(BlockTags.GOLD_ORES) || state.is(BlockTags.IRON_ORES) || state.is(BlockTags.EMERALD_ORES))
                tell(e.getPlayer(), "ore");
            else if (state.is(BlockTags.LOGS) && e.getPlayer().getRandom().nextInt(12) == 0) tell(e.getPlayer(), "wood");
        });
        NeoForge.EVENT_BUS.addListener((AdvancementEvent.AdvancementEarnEvent e) -> {
            if (e.getAdvancement().value().display().isEmpty() || !(e.getEntity() instanceof ServerPlayer p)) return;
            tell(p, "advancement");
            Lirael l = AmuletItem.find(p);
            if (l != null) l.addXp(15);
        });
        NeoForge.EVENT_BUS.addListener((PlayerXpEvent.LevelChange e) -> {
            if (e.getLevels() > 0 && (e.getEntity().experienceLevel + e.getLevels()) % 5 == 0) tell(e.getEntity(), "xp_level");
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.ItemCraftedEvent e) -> {
            if (e.getEntity().getRandom().nextInt(6) == 0) tell(e.getEntity(), "craft");
        });
        NeoForge.EVENT_BUS.addListener((PlayerWakeUpEvent e) -> tell(e.getEntity(), "wake"));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> tell(e.getEntity(), "respawn"));
        NeoForge.EVENT_BUS.addListener((LivingEntityUseItemEvent.Finish e) -> {
            if (e.getEntity() instanceof ServerPlayer p && e.getItem().get(DataComponents.FOOD) != null
                    && p.getRandom().nextInt(3) == 0) tell(p, "owner_eat");
        });
    }

    // никакого дружественного огня
    private void damage(LivingIncomingDamageEvent e) {
        Entity attacker = e.getSource().getEntity();
        LivingEntity victim = e.getEntity();
        if (attacker instanceof Lirael l && l.isFriend(victim)) e.setCanceled(true);
        if (victim instanceof Lirael l && attacker != null && attacker.getUUID().equals(l.getOwnerUUID())) {
            e.setCanceled(true);
            l.scolded();
        }
        if (victim instanceof ServerPlayer p && !e.isCanceled()) {
            tell(p, e.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FALL) ? "fall" : "owner_hurt");
        }
    }

    private void death(LivingDeathEvent e) {
        if (e.getEntity() instanceof Lirael l) {          // она не умирает, а теряет силы
            if (e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))
                {
                net.minecraft.world.Containers.dropContents(l.level(), l, l.bag);
                for (var slot : Gear.SLOTS)
                    if (!Gear.bound(l.getItemBySlot(slot))) l.spawnAtLocation(l.getItemBySlot(slot).copy());
            }
            if (!e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                e.setCanceled(true);
                l.exhaust();
            }
            return;
        }
        LivingEntity victim = e.getEntity();
        boolean boss = Lirael.isBoss(victim);
        int xp = Math.max(3, (int) (victim.getMaxHealth() * (boss ? 1.5f : 0.75f)));
        Entity killer = e.getSource().getEntity();
        Lirael l = null;
        boolean hers = killer instanceof Lirael;
        if (killer instanceof Lirael x) l = x;
        else if (killer instanceof ServerPlayer p) l = AmuletItem.find(p);
        else if (boss && e.getEntity().getKillCredit() instanceof ServerPlayer p) l = AmuletItem.find(p);
        if (l == null || l.level() != victim.level() || l.isFriend(victim) || (!hers && l.distanceTo(victim) > 48)) return;
        if (hers) l.event(Live.KILL);
        if (boss) {
            l.say("boss_kill");
            l.addXp(xp);
            l.trophy(victim);
        } else {
            if (l.getRandom().nextInt(hers ? 3 : 5) == 0) l.remark(hers ? "kill" : "owner_kill");
            l.addXp(hers ? xp : xp / 2);
        }
    }
}
