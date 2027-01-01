package org.mod.industrialtech_ore.providers.lang;

import net.minecraft.data.PackOutput;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.data.LanguageProvider;
import net.minecraftforge.registries.ForgeRegistries;
import org.mod.industrialtech_ore.common.block.MaterialBlocks;
import org.mod.industrialtech_ore.common.block.ModOres;
import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.common.item.MaterialItems;
import org.mod.industrialtech_ore.core.material.MaterialForm;

import java.util.Objects;

/**
 * База для всех языков мода. Наследник реализует addTranslations() и вызывает нужные методы.
 *
 * <p>Ключи, которые получаются:
 * <pre>
 *   addBlock("tin_ore", ..)            -> block.&lt;modid&gt;.tin_ore
 *   addItem("tin_ingot", ..)           -> item.&lt;modid&gt;.tin_ingot
 *   addCreativeTab("ores", ..)         -> itemGroup.&lt;modid&gt;.ores
 *   addLabel("energy", ..)             -> label.&lt;modid&gt;.energy
 *   addTooltip(item, ..)               -> &lt;ключ предмета&gt;.tooltip
 *   addOresAndMaterials(names)         -> все руды, блоки и предметы материалов разом
 * </pre>
 * Если один ключ добавить дважды, runData упадёт с ошибкой — это защита от опечаток.
 */
public abstract class ILangProvider extends LanguageProvider {

    protected final String modId;

    public ILangProvider(PackOutput output, String modId, String locale) {
        super(output, modId, locale);
        this.modId = modId;
    }

    // ===================== руды и материалы =====================

    /**
     * Названия для ВСЕХ руд, блоков хранения, raw-блоков и предметов материалов.
     * Новый материал в ModMaterial появится в переводе сам.
     */
    protected void addOresAndMaterials(MaterialNames names) {
        for (OreType type : OreType.values()) {
            ModOres.of(type).forEach((material, block) -> add(block.get(), names.ore(type, material)));
        }
        for (MaterialForm form : MaterialForm.values()) {
            switch (form.kind()) {
                case BLOCK -> MaterialBlocks.of(form).forEach((m, block) -> add(block.get(), names.form(form, m)));
                case ITEM -> MaterialItems.of(form).forEach((m, item) -> add(item.get(), names.form(form, m)));
                default -> { /* руды — выше */ }
            }
        }
    }

    // По объекту (без опечаток в id) уже умеет сам LanguageProvider:
    //   addBlock(ModBlocks.MY_BLOCK, "Мой блок");   addItem(ModItems.MY_ITEM, "Мой предмет");
    //   add(block, "...");  add(item, "...");

    // ===================== по строковому id =====================

    protected void addBlock(String name, String translate) {
        add("block." + modId + "." + name, translate);
    }

    protected void addItem(String name, String translate) {
        add("item." + modId + "." + name, translate);
    }

    /** Творческая вкладка: itemGroup.&lt;modid&gt;.&lt;tabId&gt; */
    protected void addCreativeTab(String tabId, String translate) {
        add("itemGroup." + modId + "." + tabId, translate);
    }

    /** Подписи в GUI и прочие тексты: label.&lt;modid&gt;.&lt;name&gt; */
    protected void addLabel(String name, String translate) {
        add("label." + modId + "." + name, translate);
    }

    /** @deprecated то же, что {@link #addCreativeTab} */
    @Deprecated
    protected void addGui(String name, String translate) {
        addCreativeTab(name, translate);
    }

    /** @deprecated переименовано в {@link #addLabel} */
    @Deprecated
    protected void addBlur(String name, String translate) {
        addLabel(name, translate);
    }

    // ===================== подсказки =====================

    /** Подсказка к предмету: &lt;ключ предмета&gt;.tooltip */
    protected void addTooltip(ItemLike item, String tooltip) {
        add(item.asItem().getDescriptionId() + ".tooltip", tooltip);
    }

    /** Подсказка с суффиксом: &lt;ключ предмета&gt;.tooltip.&lt;suffix&gt;, например для нескольких строк. */
    protected void addTooltip(ItemLike item, String suffix, String tooltip) {
        add(item.asItem().getDescriptionId() + ".tooltip." + suffix, tooltip);
    }

    /** Старый вариант со строковым ключом предмета. */
    protected void addTooltipWithKey(String itemKey, String tooltipKey, String tooltip) {
        add(itemKey + ".tooltip" + tooltipKey, tooltip);
    }

    // ===================== вспомогательное =====================

    protected String getItemPath(ItemLike item) {
        return Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(item.asItem())).getPath();
    }
}
