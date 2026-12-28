package com.evandev.hold_your_horses.entity;

import com.evandev.hold_your_horses.ModTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public enum PlowTool {
    HOE, SHOVEL, SHEARS;

    @Nullable
    public static PlowTool of(ItemStack stack) {
        if (stack.is(ItemTags.HOES)) return HOE;
        if (stack.is(ItemTags.SHOVELS)) return SHOVEL;
        return stack.is(ModTags.Items.SHEARS) ? SHEARS : null;
    }
}
