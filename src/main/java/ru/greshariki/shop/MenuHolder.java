package ru.greshariki.shop;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

/**
 * Holder всех меню магазина. Позволяет Listener'у понять,
 * какое меню открыто и какой предмет на каком слоте.
 */
public class MenuHolder implements InventoryHolder {

    public enum Type { SELL_TAB, BUY_TAB, ITEM_MENU }

    private final Type type;
    private final Material material;
    private final boolean sell;
    private final Map<Integer, Material> slotMap = new HashMap<>();
    private Inventory inventory;

    public MenuHolder(Type type) {
        this(type, null, true);
    }

    public MenuHolder(Type type, Material material, boolean sell) {
        this.type = type;
        this.material = material;
        this.sell = sell;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inv) {
        this.inventory = inv;
    }

    public Type getType() {
        return type;
    }

    public Material getMaterial() {
        return material;
    }

    public boolean isSell() {
        return sell;
    }

    public void setSlotMap(Map<Integer, Material> map) {
        slotMap.clear();
        slotMap.putAll(map);
    }

    public Material getMaterial(int slot) {
        return slotMap.get(slot);
    }
}
