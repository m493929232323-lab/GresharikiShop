package ru.greshariki.shop;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ShopManager {

    private final GresharikiShop plugin;
    private final Map<Material, Double> sellPrices = new LinkedHashMap<>();
    private final Map<Material, Double> buyPrices = new LinkedHashMap<>();
    private final Map<UUID, Double> balances = new HashMap<>();
    private final File balancesFile;

    public ShopManager(GresharikiShop plugin) {
        this.plugin = plugin;
        this.balancesFile = new File(plugin.getDataFolder(), "balances.yml");
        loadPrices(plugin.getConfig());
        loadBalances();
    }

    private void loadPrices(FileConfiguration cfg) {
        sellPrices.clear();
        buyPrices.clear();
        if (cfg.isConfigurationSection("prices.sell")) {
            for (String key : cfg.getConfigurationSection("prices.sell").getKeys(false)) {
                Material m = Material.matchMaterial(key);
                if (m != null) sellPrices.put(m, cfg.getDouble("prices.sell." + key));
            }
        }
        if (cfg.isConfigurationSection("prices.buy")) {
            for (String key : cfg.getConfigurationSection("prices.buy").getKeys(false)) {
                Material m = Material.matchMaterial(key);
                if (m != null) buyPrices.put(m, cfg.getDouble("prices.buy." + key));
            }
        }
    }

    public double getSellPrice(Material m) {
        Double v = sellPrices.get(m);
        return v == null ? -1 : v;
    }

    public double getBuyPrice(Material m) {
        Double v = buyPrices.get(m);
        return v == null ? -1 : v;
    }

    public List<Material> sellItems() {
        return new ArrayList<>(sellPrices.keySet());
    }

    public List<Material> buyItems() {
        return new ArrayList<>(buyPrices.keySet());
    }

    // ---------- баланс ----------

    public void loadBalances() {
        balances.clear();
        if (!balancesFile.exists()) return;
        YamlConfiguration y = YamlConfiguration.loadConfiguration(balancesFile);
        for (String key : y.getKeys(false)) {
            try {
                balances.put(UUID.fromString(key), y.getDouble(key));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public void saveBalances() {
        YamlConfiguration y = new YamlConfiguration();
        for (Map.Entry<UUID, Double> en : balances.entrySet()) {
            y.set(en.getKey().toString(), en.getValue());
        }
        try {
            y.save(balancesFile);
        } catch (IOException e) {
            plugin.getLogger().warning("Не удалось сохранить balances.yml: " + e.getMessage());
        }
    }

    public double getBalance(UUID id) {
        return balances.getOrDefault(id, 0.0);
    }

    public void deposit(UUID id, double amount) {
        balances.put(id, getBalance(id) + amount);
        saveBalances();
    }

    public boolean withdraw(UUID id, double amount) {
        if (getBalance(id) < amount) return false;
        balances.put(id, getBalance(id) - amount);
        saveBalances();
        return true;
    }

    public static String formatMoney(double v) {
        if (v == Math.floor(v) && !Double.isInfinite(v)) {
            return String.format("%.0f", v);
        }
        return String.format("%.2f", v);
    }

    // ---------- операции с инвентарём ----------

    public static int countItems(Player p, Material m) {
        int total = 0;
        for (ItemStack it : p.getInventory().getStorageContents()) {
            if (it != null && it.getType() == m) total += it.getAmount();
        }
        return total;
    }

    /** Забирает до count предметов из инвентаря, возвращает сколько забрали. */
    public static int takeItems(Player p, Material m, int count) {
        int remaining = count;
        ItemStack[] st = p.getInventory().getStorageContents();
        for (int i = 0; i < st.length && remaining > 0; i++) {
            ItemStack it = st[i];
            if (it == null || it.getType() != m) continue;
            int take = Math.min(it.getAmount(), remaining);
            remaining -= take;
            if (take >= it.getAmount()) {
                p.getInventory().setItem(i, null);
            } else {
                it.setAmount(it.getAmount() - take);
            }
        }
        return count - remaining;
    }

    /** Сколько штук предмета поместится в инвентарь игрока. */
    public static int maxFit(Player p, Material m) {
        int maxStack = Math.min(m.getMaxStackSize(), 64);
        int total = 0;
        for (ItemStack it : p.getInventory().getStorageContents()) {
            if (it == null || it.getType().isAir()) {
                total += maxStack;
            } else if (it.getType() == m) {
                total += maxStack - it.getAmount();
            }
        }
        return total;
    }

    /** Продать всё наценённое из инвентаря. Возвращает выручку. */
    public double sellAll(Player p) {
        double total = 0;
        ItemStack[] st = p.getInventory().getStorageContents();
        for (int i = 0; i < st.length; i++) {
            ItemStack it = st[i];
            if (it == null || it.getType().isAir()) continue;
            Double price = sellPrices.get(it.getType());
            if (price == null) continue;
            total += price * it.getAmount();
            p.getInventory().setItem(i, null);
        }
        return total;
    }
}
