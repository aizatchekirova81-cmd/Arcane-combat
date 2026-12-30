package dev.arcanecombat;

import dev.arcanecombat.combat.CombatEvents;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class ArcaneCombat implements ModInitializer {
    public static final String MOD_ID = "arcanecombat";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModItems.register();
        CombatEvents.register();
    }
}
