package ru.greshariki.shop;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ShopGUI {

    /** Слоты, на которых лежат товары (3 ряда в центре). */
    private static final int[] ITEM_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };

    private static final int[] QTY_SLOTS = {19, 20, 21, 22, 23};
    private static final int[] QTY_VALUES = {1, 8, 16, 32, 64};

    private ShopGUI() {
    }

    // ---------- вкладки ----------

    public static void openSell(Player p, ShopManager m) {
        MenuHolder holder = new MenuHolder(MenuHolder.Type.SELL_TAB);
        Inventory inv = Bukkit.createInventory(holder, 54, "\u00A78Магазин Greshariki \u00A78\u00BB \u00A7aПродажа");
        holder.setInventory(inv);
        fillTab(inv, p, m, holder, true);
        p.openInventory(inv);
        p.playSound(p.getLocation(), Sound.BLOCK_BARREL_OPEN, 0.7f, 1.2f);
    }

    public static void openBuy(Player p, ShopManager m) {
        MenuHolder holder = new MenuHolder(MenuHolder.Type.BUY_TAB);
        Inventory inv = Bukkit.createInventory(holder, 54, "\u00A78Магазин Greshariki \u00A78\u00BB \u00A76Покупка");
        holder.setInventory(inv);
        fillTab(inv, p, m, holder, false);
        p.openInventory(inv);
        p.playSound(p.getLocation(), Sound.BLOCK_BARREL_OPEN, 0.7f, 1.2f);
    }

    private static void fillTab(Inventory inv, Player p, ShopManager m, MenuHolder holder, boolean sell) {
        List<Material> items = sell ? m.sellItems() : m.buyItems();
        Map<Integer, Material> map = new HashMap<>();

        for (int i = 0; i < ITEM_SLOTS.length && i < items.size(); i++) {
            Material mat = items.get(i);
            double price = sell ? m.getSellPrice(mat) : m.getBuyPrice(mat);
            if (price < 0) continue;

            ItemStack it = new ItemStack(mat);
            ItemMeta meta = it.getItemMeta();
            meta.setDisplayName((sell ? "\u00A7a" : "\u00A7e") + ItemNames.get(mat));
            meta.setLore(Arrays.asList(
                    sell
                            ? "\u00A77Цена продажи: \u00A7a" + ShopManager.formatMoney(price) + " монет/шт"
                            : "\u00A77Цена покупки: \u00A7e" + ShopManager.formatMoney(price) + " монет/шт",
                    "\u00A78Нажмите, чтобы открыть меню"
            ));
            it.setItemMeta(meta);
            inv.setItem(ITEM_SLOTS[i], it);
            map.put(ITEM_SLOTS[i], mat);
        }
        holder.setSlotMap(map);

        fillGlass(inv);

        inv.setItem(45, button(Material.ARROW, sell
                ? "\u00A7fПереключить на \u00A76Покупку"
                : "\u00A7fПереключить на \u00A7aПродажу"));
        inv.setItem(49, button(Material.GOLD_INGOT,
                "\u00A76Баланс: \u00A7e" + ShopManager.formatMoney(m.getBalance(p.getUniqueId())) + " монет"));
        inv.setItem(53, button(Material.BARRIER, "\u00A7cЗакрыть"));
    }

    // ---------- меню количества ----------

    public static void openItemMenu(Player p, ShopManager m, Material mat, boolean sell) {
        double price = sell ? m.getSellPrice(mat) : m.getBuyPrice(mat);
        if (price < 0) return;

        MenuHolder holder = new MenuHolder(MenuHolder.Type.ITEM_MENU, mat, sell);
        Inventory inv = Bukkit.createInventory(holder, 54,
                (sell ? "\u00A7aПродажа: \u00A7f" : "\u00A76Покупка: \u00A7f") + ItemNames.get(mat));
        holder.setInventory(inv);

        // центральный слот — информация о предмете
        ItemStack center = new ItemStack(mat);
        ItemMeta cm = center.getItemMeta();
        cm.setDisplayName((sell ? "\u00A7a" : "\u00A7e") + ItemNames.get(mat));
        List<String> lore = new ArrayList<>();
        lore.add(sell
                ? "\u00A77Цена продажи: \u00A7a" + ShopManager.formatMoney(price) + " монет/шт"
                : "\u00A77Цена покупки: \u00A7e" + ShopManager.formatMoney(price) + " монет/шт");
        lore.add("\u00A77В инвентаре: \u00A7f" + ShopManager.countItems(p, mat) + " шт");
        lore.add("\u00A77Баланс: \u00A7e" + ShopManager.formatMoney(m.getBalance(p.getUniqueId())) + " монет");
        cm.setLore(lore);
        center.setItemMeta(cm);
        inv.setItem(13, center);

        // кнопки количества
        for (int i = 0; i < QTY_VALUES.length; i++) {
            int q = QTY_VALUES[i];
            ItemStack b = new ItemStack(sell ? Material.LIME_CONCRETE : Material.YELLOW_CONCRETE, q);
            ItemMeta bm = b.getItemMeta();
            bm.setDisplayName((sell ? "\u00A7aПродать " : "\u00A7eКупить ") + "\u00A7f" + q + " шт"
                    + " \u00A78(\u00A7f" + ShopManager.formatMoney(price * q) + " монет\u00A78)");
            b.setItemMeta(bm);
            inv.setItem(QTY_SLOTS[i], b);
        }

        if (sell) {
            inv.setItem(25, button(Material.CHEST, "\u00A7aПродать ВСЁ"));
        }

        fillGlass(inv);

        inv.setItem(31, button(Material.ARROW, sell ? "\u00A7fНазад (Продажа)" : "\u00A7fНазад (Покупка)"));
        inv.setItem(53, button(Material.BARRIER, "\u00A7cЗакрыть"));

        p.openInventory(inv);
        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.4f);
    }

    // ---------- вспомогательное ----------

    private static ItemStack button(Material mat, String name) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        meta.setDisplayName(name);
        it.setItemMeta(meta);
        return it;
    }

    private static void fillGlass(Inventory inv) {
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = glass.getItemMeta();
        meta.setDisplayName("\u00A7r");
        glass.setItemMeta(meta);
        for (int i = 0; i < inv.getSize(); i++) {
            if (inv.getItem(i) == null) inv.setItem(i, glass);
        }
    }
}
