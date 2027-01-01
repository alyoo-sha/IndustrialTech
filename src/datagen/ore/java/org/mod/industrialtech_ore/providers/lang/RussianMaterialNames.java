package org.mod.industrialtech_ore.providers.lang;

import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.core.material.MaterialForm;
import org.mod.industrialtech_ore.core.material.ModMaterial;

import java.util.Locale;
import java.util.Map;

import static java.util.Map.entry;

/**
 * Русские названия с правильными падежами и родом.
 *
 * <pre>
 *   есть прилагательное:  "Оловянная руда", "Глубинная оловянная руда", "Незерская оловянная руда"
 *   нет прилагательного:  "Руда висмута",   "Глубинная руда висмута",   "Незерская руда висмута"
 *   предметы:             "Слиток олова", "Необработанное олово", "Блок необработанной меди"
 * </pre>
 * Ванильные руды называются так же, как в русском Minecraft ("Железная руда", "Глубинная алмазная руда").
 *
 * <p>Новый материал — добавь строку в {@link #WORDS}. Нет строки — будет английское имя и предупреждение.
 */
public class RussianMaterialNames implements MaterialNames {

    private enum Gender { M, F, N }

    /** именительный, родительный, род, прилагательное к "руда" (или null). */
    private record Word(String nom, String gen, Gender gender, String oreAdj) {
    }

    private static Word w(String nom, String gen, Gender g, String adj) {
        return new Word(nom, gen, g, adj);
    }

    private static final Gender M = Gender.M, F = Gender.F, N = Gender.N;

    private static final Map<String, Word> WORDS = Map.ofEntries(
            // ванильные
            entry("coal",       w("уголь", "угля", M, "угольная")),
            entry("iron",       w("железо", "железа", N, "железная")),
            entry("copper",     w("медь", "меди", F, "медная")),
            entry("gold",       w("золото", "золота", N, "золотая")),
            entry("redstone",   w("редстоун", "редстоуна", M, "редстоуновая")),
            entry("lapis",      w("лазурит", "лазурита", M, "лазуритовая")),
            entry("diamond",    w("алмаз", "алмаза", M, "алмазная")),
            entry("emerald",    w("изумруд", "изумруда", M, "изумрудная")),
            entry("quartz",     w("кварц", "кварца", M, "кварцевая")),
            // мод
            entry("aluminium",  w("алюминий", "алюминия", M, "алюминиевая")),
            entry("americium",  w("америций", "америция", M, null)),
            entry("arsenic",    w("мышьяк", "мышьяка", M, "мышьяковая")),
            entry("barium",     w("барий", "бария", M, null)),
            entry("bismuth",    w("висмут", "висмута", M, null)),
            entry("cadmium",    w("кадмий", "кадмия", M, null)),
            entry("chromium",   w("хром", "хрома", M, "хромовая")),
            entry("cobalt",     w("кобальт", "кобальта", M, "кобальтовая")),
            entry("gadolinium", w("гадолиний", "гадолиния", M, null)),
            entry("gallium",    w("галлий", "галлия", M, null)),
            entry("germanium",  w("германий", "германия", M, null)),
            entry("hafnium",    w("гафний", "гафния", M, null)),
            entry("iridium",    w("иридий", "иридия", M, null)),
            entry("lead",       w("свинец", "свинца", M, "свинцовая")),
            entry("magnesium",  w("магний", "магния", M, null)),
            entry("manganese",  w("марганец", "марганца", M, "марганцевая")),
            entry("mikhail",    w("михаилий", "михаилия", M, null)),
            entry("molybdenum", w("молибден", "молибдена", M, "молибденовая")),
            entry("neodymium",  w("неодим", "неодима", M, null)),
            entry("nickel",     w("никель", "никеля", M, "никелевая")),
            entry("niobium",    w("ниобий", "ниобия", M, null)),
            entry("osmium",     w("осмий", "осмия", M, null)),
            entry("palladium",  w("палладий", "палладия", M, null)),
            entry("platium",    w("платина", "платины", F, "платиновая")),
            entry("polonium",   w("полоний", "полония", M, null)),
            entry("silver",     w("серебро", "серебра", N, "серебряная")),
            entry("strontium",  w("стронций", "стронция", M, null)),
            entry("tantalum",   w("тантал", "тантала", M, "танталовая")),
            entry("thallium",   w("таллий", "таллия", M, null)),
            entry("thorium",    w("торий", "тория", M, "ториевая")),
            entry("tin",        w("олово", "олова", N, "оловянная")),
            entry("titanium",   w("титан", "титана", M, "титановая")),
            entry("uranium",    w("уран", "урана", M, "урановая")),
            entry("vanadium",   w("ванадий", "ванадия", M, "ванадиевая")),
            entry("wolfram",    w("вольфрам", "вольфрама", M, "вольфрамовая")),
            entry("yttrium",    w("иттрий", "иттрия", M, null)),
            entry("zinc",       w("цинк", "цинка", M, "цинковая")),
            entry("zirconium",  w("цирконий", "циркония", M, "циркониевая"))
    );

    private static Word word(ModMaterial m) {
        Word w = WORDS.get(m.getName());
        if (w == null) {
            String en = m.getName();
            System.err.println("[lang ru] Нет русского названия для материала " + en + " — добавь в RussianMaterialNames.WORDS");
            return new Word(en, en, M, null);
        }
        return w;
    }

    @Override
    public String ore(OreType type, ModMaterial m) {
        Word w = word(m);
        String prefix = switch (type) {
            case STONE -> "";
            case DEEPSLATE -> "глубинная ";
            case NETHER -> "незерская ";
            case END -> "";
        };
        String suffix = type == OreType.END ? " Края" : "";
        String core = w.oreAdj() != null
                ? prefix + w.oreAdj() + " руда"         // незерская оловянная руда
                : prefix + "руда " + w.gen();            // незерская руда висмута
        return cap(core + suffix);                        // ... Края
    }

    @Override
    public String form(MaterialForm form, ModMaterial m) {
        Word w = word(m);
        return cap(switch (form) {
            case INGOT -> "слиток " + w.gen();
            case NUGGET -> "самородок " + w.gen();
            case RAW_ITEM -> raw(w.gender()) + " " + w.nom();       // необработанное олово
            case DUST -> "пыль " + w.gen();
            case PLATE -> "пластина " + w.gen();
            case ROD -> "стержень " + w.gen();
            case STORAGE_BLOCK -> "блок " + w.gen();
            case RAW_BLOCK -> "блок " + rawGen(w.gender()) + " " + w.gen(); // блок необработанной меди
            default -> throw new IllegalArgumentException("Руды называются через ore(): " + form);
        });
    }

    private static String raw(Gender g) {
        return switch (g) {
            case M -> "необработанный";
            case F -> "необработанная";
            case N -> "необработанное";
        };
    }

    private static String rawGen(Gender g) {
        return g == F ? "необработанной" : "необработанного";
    }

    private static String cap(String s) {
        return s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1);
    }
}
