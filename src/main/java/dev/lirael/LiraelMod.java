package dev.lirael;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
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

    public LiraelMod(IEventBus bus) {
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(LIRAEL.get(), Lirael.attributes().build()));
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(AMULET.get());
        });
        NeoForge.EVENT_BUS.addListener(this::commands);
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
        e.getDispatcher().register(root);
    }

    // никакого дружественного огня
    private void damage(LivingIncomingDamageEvent e) {
        Entity attacker = e.getSource().getEntity();
        LivingEntity victim = e.getEntity();
        if (attacker instanceof Lirael l && l.isFriend(victim)) e.setCanceled(true);
        if (victim instanceof Lirael l && attacker != null && attacker.getUUID().equals(l.getOwnerUUID())) {
            e.setCanceled(true);
            l.feel(Emotion.SAD, 100);
        }
    }

    private void death(LivingDeathEvent e) {
        if (e.getEntity() instanceof Lirael l) {          // она не умирает, а теряет силы
            if (!e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                e.setCanceled(true);
                l.exhaust();
            }
            return;
        }
        int xp = Math.max(2, (int) (e.getEntity().getMaxHealth() / 2));
        Entity killer = e.getSource().getEntity();
        if (killer instanceof Lirael l) l.addXp(xp);
        else if (killer instanceof ServerPlayer p) {
            Lirael l = AmuletItem.find(p);
            if (l != null && l.level() == p.level() && l.distanceTo(p) < 32) l.addXp(xp / 2);
        }
    }
}
