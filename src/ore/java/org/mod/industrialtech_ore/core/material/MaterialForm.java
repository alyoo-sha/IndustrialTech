package org.mod.industrialtech_ore.core.material;

/**
 * Все формы, в которых может существовать материал, и как они называются.
 *
 * <p>pattern — шаблон id: "%s_ingot" + tin -> "tin_ingot".
 * <br>textureFolder — подпапка в textures/item/ или textures/block/.
 * <br>fallbackTexture — ванильная заглушка, если своей png ещё нет.
 */
public enum MaterialForm {
    //            вид          шаблон id                      папка текстур                     заглушка (minecraft:)
    INGOT        (Kind.ITEM,  "%s_ingot",            "ingot",           "item/iron_ingot"),
    NUGGET       (Kind.ITEM,  "%s_nugget",           "nugget",          "item/iron_nugget"),
    RAW_ITEM     (Kind.ITEM,  "raw_%s",              "raw",             "item/raw_iron"),
    DUST         (Kind.ITEM,  "%s_dust",             "dust",            "item/gunpowder"),
    PLATE        (Kind.ITEM,  "%s_plate",            "plate",           "item/paper"),
    ROD          (Kind.ITEM,  "%s_rod",              "rod",             "item/stick"),

    STORAGE_BLOCK(Kind.BLOCK, "%s_block",            "storage_blocks",  "block/iron_block"),
    RAW_BLOCK    (Kind.BLOCK, "raw_%s_block",        "raw_blocks",      "block/raw_iron_block"),

    // Руды: прочие свойства (камень, звук, папка текстур) — в block/OreType
    ORE          (Kind.ORE,   "%s_ore",              null, null),
    DEEPSLATE_ORE(Kind.ORE,   "deepslate_%s_ore",    null, null),
    NETHER_ORE   (Kind.ORE,   "nether_%s_ore",       null, null),
    END_ORE      (Kind.ORE,   "end_%s_ore",          null, null);

    public enum Kind { ITEM, BLOCK, ORE }

    private final Kind kind;
    private final String pattern;
    private final String textureFolder;
    private final String fallbackTexture;

    MaterialForm(Kind kind, String pattern, String textureFolder, String fallbackTexture) {
        this.kind = kind;
        this.pattern = pattern;
        this.textureFolder = textureFolder;
        this.fallbackTexture = fallbackTexture;
    }

    /** tin + INGOT -> "tin_ingot" */
    public String id(ModMaterial material) {
        return String.format(pattern, material.getName());
    }

    public Kind kind()              { return kind; }
    public String textureFolder()   { return textureFolder; }
    public String fallbackTexture() { return fallbackTexture; }
}
