package org.mod.industrialtech_ore.common.block;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;
import org.mod.industrialtech_ore.Industrialtech_ore;
import org.mod.industrialtech_ore.core.material.MaterialForm;
import org.mod.industrialtech_ore.core.material.ModMaterial;

import java.util.function.Supplier;

/**
 * Четыре вида камня, в которых бывает руда. Всё, чем руды отличаются, — здесь.
 * Новый тип (например, руда в блэкстоуне) = новая строка + форма в MaterialForm.
 */
public enum OreType {
    //        форма                       базовый блок             звук                  прочн. взрыв. камень (бока)        камень (верх/низ)
    STONE    (MaterialForm.ORE,           () -> Blocks.STONE,      SoundType.STONE,      3.0F, 3.0F, "block/stone",      null),
    DEEPSLATE(MaterialForm.DEEPSLATE_ORE, () -> Blocks.DEEPSLATE,  SoundType.DEEPSLATE,  4.5F, 3.0F, "block/deepslate",  "block/deepslate_top"),
    NETHER   (MaterialForm.NETHER_ORE,    () -> Blocks.NETHERRACK, SoundType.NETHER_ORE, 3.0F, 3.0F, "block/netherrack", null),
    END      (MaterialForm.END_ORE,       () -> Blocks.END_STONE,  SoundType.STONE,      3.0F, 9.0F, "block/end_stone",  null);

    private final MaterialForm form;
    private final Supplier<Block> baseBlock;
    private final SoundType sound;
    private final float hardness;
    private final float resistance;
    /** Ванильная текстура камня, на которую кладутся пятна руды (minecraft:block/...). */
    private final String stoneTexture;
    @Nullable private final String stoneTopTexture;
    /** Тег industrialtech_ore:ores / deepslate_ores / nether_ores / end_ores */
    private final TagKey<Block> tag;

    OreType(MaterialForm form, Supplier<Block> baseBlock, SoundType sound,
            float hardness, float resistance, String stoneTexture, @Nullable String stoneTopTexture) {
        this.form = form;
        this.baseBlock = baseBlock;
        this.sound = sound;
        this.hardness = hardness;
        this.resistance = resistance;
        this.stoneTexture = stoneTexture;
        this.stoneTopTexture = stoneTopTexture;
        this.tag = BlockTags.create(Industrialtech_ore.makeId(
                this.name().equals("STONE") ? "ores" : this.name().toLowerCase(java.util.Locale.ROOT) + "_ores"));
    }

    /** tin + NETHER -> "nether_tin_ore" */
    public String blockName(ModMaterial material) {
        return form.id(material);
    }

    public boolean isEnabledFor(ModMaterial material) {
        return material.has(form);
    }

    /** Свойства блока: копия камня + своя прочность и звук, ломается только нужным инструментом. */
    public BlockBehaviour.Properties createProperties() {
        return BlockBehaviour.Properties.copy(baseBlock.get())
                .strength(hardness, resistance)
                .sound(sound)
                .requiresCorrectToolForDrops();
    }

    public MaterialForm form()  { return form; }
    public TagKey<Block> tag()  { return tag; }

    /** Камень для боков модели: minecraft:block/deepslate и т.п. */
    public ResourceLocation stoneTexture() {
        return Industrialtech_ore.makeId("minecraft", stoneTexture);
    }

    /** Камень для верха/низа (только у deepslate), иначе тот же, что бока. */
    public ResourceLocation stoneTopTexture() {
        return stoneTopTexture != null ? Industrialtech_ore.makeId("minecraft", stoneTopTexture) : stoneTexture();
    }
}