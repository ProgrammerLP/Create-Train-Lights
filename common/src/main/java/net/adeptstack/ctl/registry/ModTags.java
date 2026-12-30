package net.adeptstack.ctl.registry;

import net.adeptstack.ctl.Main;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {

    public static final TagKey<Item> LIGHTBLOCK_ITEMS =
            TagKey.create(Registries.ITEM, Main.asResource("lightblock"));
}
