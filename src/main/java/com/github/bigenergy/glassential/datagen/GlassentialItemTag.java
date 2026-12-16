package com.github.bigenergy.glassential.datagen;

import com.github.bigenergy.glassential.Glassential;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagCopyingItemTagProvider;

import java.util.concurrent.CompletableFuture;

public class GlassentialItemTag extends BlockTagCopyingItemTagProvider {
    public GlassentialItemTag(PackOutput output,
                              CompletableFuture<HolderLookup.Provider> lookup,
                              CompletableFuture<TagsProvider.TagLookup<Block>> blockTags) {
        super(output, lookup, blockTags, Glassential.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.copy(GlassentialTags.Blocks.DOORS_DYED, GlassentialTags.Items.DOORS_DYED);
        this.copy(GlassentialTags.Blocks.TRAPDOORS_DYED, GlassentialTags.Items.TRAPDOORS_DYED);
        GlassentialTags.Blocks.DOORS_DYED_BY_COLOR.forEach((color, bTag) ->
                this.copy(bTag, GlassentialTags.Items.DOORS_DYED_BY_COLOR.get(color)));
        GlassentialTags.Blocks.TRAPDOORS_DYED_BY_COLOR.forEach((color, bTag) ->
                this.copy(bTag, GlassentialTags.Items.TRAPDOORS_DYED_BY_COLOR.get(color)));
        for (DyeColor color : DyeColor.values()) {
            this.copy(cDyedBlock(color), cDyedItem(color));
        }
    }

    private static TagKey<Block> cDyedBlock(DyeColor color) {
        return BlockTags.create(Identifier.fromNamespaceAndPath("c", "dyed/" + color.getName()));
    }

    private static TagKey<Item> cDyedItem(DyeColor color) {
        return ItemTags.create(Identifier.fromNamespaceAndPath("c", "dyed/" + color.getName()));
    }
}
