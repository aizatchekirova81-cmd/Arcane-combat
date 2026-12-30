package dev.arcanecombat.combat;

import dev.arcanecombat.ArcaneCombat;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class CombatEvents {
    private static final Identifier MODIFIER = ArcaneCombat.id("combo_damage");
    private static final Map<UUID, Fighter> FIGHTERS = new HashMap<>();

    private static final class Fighter {
        float stamina = CombatMath.MAX_STAMINA;
        long lastSpend;
        long lastHit;
        int combo;
    }

    public static void register() {
        // Вся логика на сервере: клиент не влияет на урон.
        AttackEntityCallback.EVENT.register((player, level, hand, target, hit) -> {
            if (!level.isClientSide() && !player.isSpectator()) {
                onAttack(player, target, level.getGameTime());
            }
            return InteractionResult.PASS;
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                FIGHTERS.remove(handler.getPlayer().getUUID()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> FIGHTERS.clear());
    }

    private static void onAttack(Player player, Entity target, long now) {
        AttributeInstance damage = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage == null) return;
        damage.removeModifier(MODIFIER);
        if (!(target instanceof LivingEntity) || !player.getMainHandItem().is(ItemTags.SWORDS)) return;

        Fighter f = FIGHTERS.computeIfAbsent(player.getUUID(), id -> new Fighter());
        float stamina = CombatMath.stamina(f.stamina, now - f.lastSpend);
        double bonus;
        if (!player.isCreative() && stamina < CombatMath.ATTACK_COST) {
            f.combo = 0;
            bonus = -0.5;
        } else {
            boolean charged = player.getAttackStrengthScale(0.5F) >= 0.9F;
            f.combo = CombatMath.nextCombo(f.combo, now - f.lastHit, charged);
            f.lastHit = now;
            if (!player.isCreative()) {
                stamina -= CombatMath.ATTACK_COST;
                f.stamina = stamina;
                f.lastSpend = now;
            }
            bonus = CombatMath.damageBonus(f.combo);
        }
        if (bonus != 0) {
            damage.addTransientModifier(new AttributeModifier(
                    MODIFIER, bonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        player.displayClientMessage(
                Component.translatable("hud.arcanecombat.status", (int) stamina, f.combo), true);
    }
}
