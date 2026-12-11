package it.hpmod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class WandItem extends Item {
    public WandItem(Settings settings) {
        super(settings);
    }

    public static String getSpellId(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        if (nbt != null && nbt.contains("Spell")) {
            return nbt.getString("Spell");
        }
        return Spells.all().get(0).id();
    }

    public static void setSpell(ItemStack stack, String id) {
        stack.getOrCreateNbt().putString("Spell", id);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!(world instanceof ServerWorld sw) || !(player instanceof ServerPlayerEntity sp)) {
            return TypedActionResult.success(stack, world.isClient());
        }

        if (player.isSneaking()) {
            Spells.Spell next = Spells.next(getSpellId(stack));
            setSpell(stack, next.id());
            sp.sendMessage(Text.literal("Incantesimo: " + next.name()), true);
        } else {
            Spells.Spell spell = Spells.get(getSpellId(stack));
            if (spell != null) {
                spell.cast().run(sw, sp);
                sp.sendMessage(Text.literal(spell.name() + "!"), true);
                player.getItemCooldownManager().set(this, 15);
            }
        }
        return TypedActionResult.success(stack, false);
    }
}
