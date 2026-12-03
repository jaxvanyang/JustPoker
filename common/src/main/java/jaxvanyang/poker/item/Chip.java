package jaxvanyang.poker.item;

import jaxvanyang.poker.entity.ChipEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import static jaxvanyang.poker.platform.Services.PLATFORM;

public class Chip extends Item {
    public Chip(Properties properties) {
        super(properties);
    }

    public static ItemStack newStack(byte color) {
        return new ItemStack(PLATFORM.getChipItem(color));
    }

    public byte getColor() {
        var id = BuiltInRegistries.ITEM.getKey(this).toString();
        byte color = -1;
        if (id.contains("black")) {
            color = 0;
        } else if (id.contains("blue")) {
            color = 1;
        } else if (id.contains("green")) {
            color = 2;
        } else if (id.contains("red")) {
            color = 3;
        } else if (id.contains("white")) {
            color = 4;
        }
        assert color != -1;

        return color;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        var size = 1;
        var player = context.getPlayer();
        if (player != null) {
            if (player.isCrouching()) {
                size = context.getItemInHand().getCount();
            }

            if (size == 1) {
                player.playSound(PLATFORM.getChipPlace());
            } else {
                player.playSound(PLATFORM.getChipPlaceAll());
            }
        }

        // TODO: only place on the ground
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        var color = getColor();
        var entity = new ChipEntity(level, context.getClickLocation(), context.getRotation(), color, (byte) size);
        level.addFreshEntity(entity);
        context.getItemInHand().shrink(size);

        return InteractionResult.SUCCESS;
    }
}
