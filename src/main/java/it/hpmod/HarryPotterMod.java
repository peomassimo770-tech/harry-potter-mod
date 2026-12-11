package it.hpmod;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.command.CommandSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class HarryPotterMod implements ModInitializer {
    public static final String MODID = "hpmod";
    public static final Item WAND = new WandItem(new Item.Settings().maxCount(1));

    @Override
    public void onInitialize() {
        Registry.register(Registries.ITEM, new Identifier(MODID, "wand"), WAND);
        Spells.init();
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> e.add(WAND));

        // /incantesimo <nome> : seleziona direttamente un incantesimo sulla bacchetta in mano
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(CommandManager.literal("incantesimo")
                .then(CommandManager.argument("nome", StringArgumentType.word())
                    .suggests((ctx, b) -> CommandSource.suggestMatching(Spells.ids(), b))
                    .executes(ctx -> {
                        ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        ItemStack s = p.getMainHandStack();
                        Spells.Spell sp = Spells.get(StringArgumentType.getString(ctx, "nome"));
                        if (!(s.getItem() instanceof WandItem) || sp == null) {
                            ctx.getSource().sendError(Text.literal("Tieni la bacchetta in mano e usa un nome valido"));
                            return 0;
                        }
                        WandItem.setSpell(s, sp.id());
                        p.sendMessage(Text.literal("Incantesimo: " + sp.name()), true);
                        return 1;
                    }))));
    }
}
