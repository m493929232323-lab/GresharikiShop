package ru.greshariki.shop;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

public class ShopListener implements Listener {

    private final ShopManager m;

    public ShopListener(ShopManager m) {
        this.m = m;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof MenuHolder holder)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (e.getClickedInventory() == null || e.getClickedInventory().getHolder() != holder) return;

        int slot = e.getSlot();

        switch (holder.getType()) {
            case SELL_TAB -> {
                if (slot == 45) ShopGUI.openBuy(p, m);
                else if (slot == 53) p.closeInventory();
                else {
                    Material mat = holder.getMaterial(slot);
                    if (mat != null) ShopGUI.openItemMenu(p, m, mat, true);
                }
            }
            case BUY_TAB -> {
                if (slot == 45) ShopGUI.openSell(p, m);
                else if (slot == 53) p.closeInventory();
                else {
                    Material mat = holder.getMaterial(slot);
                    if (mat != null) ShopGUI.openItemMenu(p, m, mat, false);
                }
            }
            case ITEM_MENU -> handleItemMenu(p, holder, slot);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof MenuHolder) {
            e.setCancelled(true);
        }
    }

    private void handleItemMenu(Player p, MenuHolder holder, int slot) {
        Material mat = holder.getMaterial();
        boolean sell = holder.isSell();
        double price = sell ? m.getSellPrice(mat) : m.getBuyPrice(mat);
        if (price < 0) return;

        if (slot == 31) { // назад
            if (sell) ShopGUI.openSell(p, m);
            else ShopGUI.openBuy(p, m);
            return;
        }
        if (slot == 53) { // закрыть
            p.closeInventory();
            return;
        }

        int qty = switch (slot) {
            case 19 -> 1;
            case 20 -> 8;
            case 21 -> 16;
            case 22 -> 32;
            case 23 -> 64;
            default -> -1;
        };

        if (sell) {
            if (slot == 25) { // продать всё
                double total = m.sellAll(p);
                if (total <= 0) {
                    error(p);
                    return;
                }
                m.deposit(p.getUniqueId(), total);
                ok(p, Sound.ENTITY_VILLAGER_YES);
                p.sendMessage("\u00A76[Магазин] \u00A7fПродано всё на сумму \u00A7a"
                        + ShopManager.formatMoney(total) + " \u00A7fмонет.");
            } else if (qty > 0) {
                int have = ShopManager.countItems(p, mat);
                int n = Math.min(qty, have);
                if (n <= 0) {
                    error(p);
                    return;
                }
                ShopManager.takeItems(p, mat, n);
                double total = price * n;
                m.deposit(p.getUniqueId(), total);
                ok(p, Sound.ENTITY_VILLAGER_YES);
                p.sendMessage("\u00A76[Магазин] \u00A7fПродано \u00A7f" + n + " шт \u00A7a" + ItemNames.get(mat)
                        + " \u00A7fза \u00A7a" + ShopManager.formatMoney(total) + " \u00A7fмонет.");
                ShopGUI.openItemMenu(p, m, mat, true); // обновить инфо
            }
        } else { // покупка
            if (qty > 0) {
                if (ShopManager.maxFit(p, mat) < qty) {
                    error(p);
                    p.sendMessage("\u00A76[Магазин] \u00A7cНет места в инвентаре для " + qty + " шт.");
                    return;
                }
                double cost = price * qty;
                if (!m.withdraw(p.getUniqueId(), cost)) {
                    error(p);
                    p.sendMessage("\u00A76[Магазин] \u00A7cНе хватает монет: нужно \u00A7e"
                            + ShopManager.formatMoney(cost) + "\u00A7c, у вас \u00A7e"
                            + ShopManager.formatMoney(m.getBalance(p.getUniqueId())) + "\u00A7c.");
                    return;
                }
                int remaining = qty;
                while (remaining > 0) {
                    int stack = Math.min(remaining, Math.min(mat.getMaxStackSize(), 64));
                    p.getInventory().addItem(new ItemStack(mat, stack));
                    remaining -= stack;
                }
                ok(p, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
                p.sendMessage("\u00A76[Магазин] \u00A7fКуплено \u00A7f" + qty + " шт \u00A7e" + ItemNames.get(mat)
                        + " \u00A7fза \u00A7e" + ShopManager.formatMoney(cost) + " \u00A7fмонет.");
                ShopGUI.openItemMenu(p, m, mat, false); // обновить инфо
            }
        }
    }

    private void error(Player p) {
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 0.8f);
    }

    private void ok(Player p, Sound sound) {
        p.playSound(p.getLocation(), sound, 0.8f, 1.0f);
    }
}
