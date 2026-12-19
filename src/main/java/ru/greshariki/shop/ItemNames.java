package ru.greshariki.shop;

import org.bukkit.Material;

import java.util.EnumMap;
import java.util.Map;

/** Русские названия предметов для меню. */
public final class ItemNames {

    private static final Map<Material, String> NAMES = new EnumMap<>(Material.class);

    static {
        NAMES.put(Material.COAL, "Уголь");
        NAMES.put(Material.RAW_COPPER, "Сырая медная руда");
        NAMES.put(Material.COPPER_INGOT, "Медный слиток");
        NAMES.put(Material.RAW_IRON, "Сырая железная руда");
        NAMES.put(Material.IRON_INGOT, "Железный слиток");
        NAMES.put(Material.RAW_GOLD, "Сырая золотая руда");
        NAMES.put(Material.GOLD_INGOT, "Золотой слиток");
        NAMES.put(Material.LAPIS_LAZULI, "Лазурит");
        NAMES.put(Material.REDSTONE, "Красная пыль");
        NAMES.put(Material.QUARTZ, "Кварц Нижнего мира");
        NAMES.put(Material.DIAMOND, "Алмаз");
        NAMES.put(Material.EMERALD, "Изумруд");
        NAMES.put(Material.ANCIENT_DEBRIS, "Древние обломки");
        NAMES.put(Material.NETHERITE_SCRAP, "Незеритовый лом");
        NAMES.put(Material.COBBLESTONE, "Булыжник");
        NAMES.put(Material.DIRT, "Земля");
        NAMES.put(Material.GRAVEL, "Гравий");
        NAMES.put(Material.ROTTEN_FLESH, "Гнилая плоть");
        NAMES.put(Material.BONE, "Кость");
        NAMES.put(Material.STRING, "Нить");
        NAMES.put(Material.GUNPOWDER, "Порох");
        NAMES.put(Material.SLIME_BALL, "Слизь");
        NAMES.put(Material.ENDER_PEARL, "Жемчуг Края");
        NAMES.put(Material.GOLD_NUGGET, "Золотой самородок");
        NAMES.put(Material.IRON_NUGGET, "Железный самородок");
        NAMES.put(Material.WHEAT, "Пшеница");
        NAMES.put(Material.CARROT, "Морковь");
        NAMES.put(Material.POTATO, "Картофель");
        NAMES.put(Material.BEEF, "Говядина");
        NAMES.put(Material.PORKCHOP, "Сырая свинина");
        NAMES.put(Material.CHICKEN, "Сырая курятина");
        NAMES.put(Material.OAK_LOG, "Дубовое бревно");

        NAMES.put(Material.OAK_PLANKS, "Дубовые доски");
        NAMES.put(Material.TORCH, "Факел");
        NAMES.put(Material.STONE, "Камень");
        NAMES.put(Material.GLASS, "Стекло");
        NAMES.put(Material.OAK_STAIRS, "Дубовые ступени");
        NAMES.put(Material.IRON_BLOCK, "Железный блок");
        NAMES.put(Material.GOLD_BLOCK, "Золотой блок");
        NAMES.put(Material.EXPERIENCE_BOTTLE, "Флакон опыта");
        NAMES.put(Material.SADDLE, "Седло");
        NAMES.put(Material.NAME_TAG, "Бирка");
        NAMES.put(Material.ANVIL, "Наковальня");
        NAMES.put(Material.ENCHANTING_TABLE, "Стол зачаровывания");
        NAMES.put(Material.GOLDEN_APPLE, "Золотое яблоко");
        NAMES.put(Material.SHULKER_BOX, "Шалкеровый ящик");
    }

    private ItemNames() {
    }

    public static String get(Material m) {
        String s = NAMES.get(m);
        if (s != null) return s;
        // запасной вариант: IRON_BARS -> "Iron Bars"
        String[] parts = m.name().toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return sb.toString();
    }
}
