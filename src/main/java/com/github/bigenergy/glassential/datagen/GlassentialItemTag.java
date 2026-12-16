package com.github.bigenergy.glassential.datagen;

import com.github.bigenergy.glassential.init.GlassentialBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

/**
 * Item counterparts of the dyed door and trapdoor block tags. 26.4 dropped the
 * block-tag copying provider, so the items are listed directly: every block here
 * has a block item of the same name.
 */
public class GlassentialItemTag extends ItemTagsProvider {
    public GlassentialItemTag(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(GlassentialTags.Items.DOORS_DYED).add(items(GlassentialBlocks.DOORS_DYED));
        tag(GlassentialTags.Items.TRAPDOORS_DYED).add(items(GlassentialBlocks.TRAPDOORS_DYED));
        GlassentialBlocks.DOOR_COLOR.forEach((def, color) -> {
            tag(GlassentialTags.Items.DOORS_DYED_BY_COLOR.get(color)).add(item(def));
            tag(cDyedItem(color)).add(item(def));
        });
        GlassentialBlocks.TRAPDOOR_COLOR.forEach((def, color) -> {
            tag(GlassentialTags.Items.TRAPDOORS_DYED_BY_COLOR.get(color)).add(item(def));
            tag(cDyedItem(color)).add(item(def));
        });
    }

    private static ResourceKey<Item> item(DeferredHolder<Block, ? extends Block> block) {
        return ResourceKey.create(Registries.ITEM, block.getId());
    }

    @SuppressWarnings("unchecked")
    private static ResourceKey<Item>[] items(Collection<? extends DeferredHolder<Block, ? extends Block>> blocks) {
        return blocks.stream().map(GlassentialItemTag::item).toArray(ResourceKey[]::new);
    }

    private static TagKey<Item> cDyedItem(DyeColor color) {
        return ItemTags.create(Identifier.fromNamespaceAndPath("c", "dyed/" + color.getName()));
    }
}
