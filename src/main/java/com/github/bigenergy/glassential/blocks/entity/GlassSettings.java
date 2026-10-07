package com.github.bigenergy.glassential.blocks.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Everything the Glassential Brush can set on a colorable glass block.
 *
 * <p>Stored on the block entity and on the brush itself. Reading accepts the keys
 * used before this record existed (EmitLight, EmitRedstone, PassPlayer, PassEntity),
 * so blocks placed and brushes configured on older versions keep their settings.</p>
 */
public record GlassSettings(int color, LightMode light, int redstone, PassMode pass, boolean invisible) {

    public static final GlassSettings DEFAULT = new GlassSettings(0xFFFFFF, LightMode.NONE, 0, PassMode.NONE, false);

    private static final String COLOR = "Color";
    private static final String LIGHT = "Light";
    private static final String REDSTONE = "Redstone";
    private static final String PASS = "Pass";
    private static final String INVISIBLE = "Invisible";

    public GlassSettings {
        color &= 0xFFFFFF;
        redstone = Math.max(0, Math.min(15, redstone));
    }

    public GlassSettings withColor(int newColor) {
        return new GlassSettings(newColor, light, redstone, pass, invisible);
    }

    public void save(CompoundTag tag) {
        tag.putInt(COLOR, color);
        tag.putString(LIGHT, light.serializedName());
        tag.putInt(REDSTONE, redstone);
        tag.putString(PASS, pass.serializedName());
        tag.putBoolean(INVISIBLE, invisible);
        // Drop the pre-record keys so they can never shadow the new ones.
        tag.remove("EmitLight");
        tag.remove("EmitRedstone");
        tag.remove("PassPlayer");
        tag.remove("PassEntity");
    }

    public static GlassSettings load(CompoundTag tag) {
        LightMode light = tag.contains(LIGHT)
                ? LightMode.byName(tag.getStringOr(LIGHT, ""))
                : (tag.getBooleanOr("EmitLight", false) ? LightMode.LIGHT : LightMode.NONE);
        int redstone = tag.contains(REDSTONE)
                ? tag.getIntOr(REDSTONE, 0)
                : (tag.getBooleanOr("EmitRedstone", false) ? 15 : 0);
        PassMode pass = tag.contains(PASS)
                ? PassMode.byName(tag.getStringOr(PASS, ""))
                : PassMode.legacy(tag.getBooleanOr("PassPlayer", false), tag.getBooleanOr("PassEntity", false));
        return new GlassSettings(tag.getIntOr(COLOR, 0xFFFFFF), light, redstone, pass, tag.getBooleanOr(INVISIBLE, false));
    }

    public void save(ValueOutput output) {
        output.putInt(COLOR, color);
        output.putString(LIGHT, light.serializedName());
        output.putInt(REDSTONE, redstone);
        output.putString(PASS, pass.serializedName());
        output.putBoolean(INVISIBLE, invisible);
    }

    public static GlassSettings load(ValueInput input) {
        String lightName = input.getStringOr(LIGHT, "");
        LightMode light = lightName.isEmpty()
                ? (input.getBooleanOr("EmitLight", false) ? LightMode.LIGHT : LightMode.NONE)
                : LightMode.byName(lightName);
        int redstone = input.getIntOr(REDSTONE, -1);
        if (redstone < 0) {
            redstone = input.getBooleanOr("EmitRedstone", false) ? 15 : 0;
        }
        String passName = input.getStringOr(PASS, "");
        PassMode pass = passName.isEmpty()
                ? PassMode.legacy(input.getBooleanOr("PassPlayer", false), input.getBooleanOr("PassEntity", false))
                : PassMode.byName(passName);
        return new GlassSettings(input.getIntOr(COLOR, 0xFFFFFF), light, redstone, pass, input.getBooleanOr(INVISIBLE, false));
    }

    /** What the block does with light. */
    public enum LightMode {
        NONE, LIGHT, DARK;

        public String serializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static LightMode byName(String name) {
            for (LightMode mode : values()) {
                if (mode.serializedName().equals(name)) return mode;
            }
            return NONE;
        }

        public static LightMode byOrdinal(int ordinal) {
            return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : NONE;
        }
    }

    /** Which entities can walk through the block. */
    public enum PassMode {
        NONE, ALL, PLAYERS, NOT_PLAYERS, ANIMALS, HOSTILE;

        public String serializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static PassMode byName(String name) {
            for (PassMode mode : values()) {
                if (mode.serializedName().equals(name)) return mode;
            }
            return NONE;
        }

        public static PassMode byOrdinal(int ordinal) {
            return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : NONE;
        }

        static PassMode legacy(boolean passPlayer, boolean passEntity) {
            if (passEntity) return ALL;
            return passPlayer ? PLAYERS : NONE;
        }

        /**
         * Whether this entity may pass. A null entity means a collision query that is
         * not about an entity at all (placement, fluids), which always sees a solid block.
         */
        public boolean lets(@Nullable Entity entity) {
            if (entity == null) return false;
            return switch (this) {
                case NONE -> false;
                case ALL -> true;
                case PLAYERS -> entity instanceof Player;
                case NOT_PLAYERS -> !(entity instanceof Player);
                case ANIMALS -> entity instanceof Animal;
                case HOSTILE -> entity instanceof Enemy;
            };
        }
    }
}
