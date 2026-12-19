package ru.greshariki.shop;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ShopManager {

    private final GresharikiShop plugin;
    private final Map<Material, Double> sellPrices = new LinkedHashMap<>();
    private final Map<Material, Double> buyPrices = new LinkedHashMap<>();

    public ShopManager(GresharikiShop plugin) {
        this.plugin = plugin;
        loadPrices(plugin.getConfig());
        migrateOldBalances();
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

    // ---------- баланс: теперь через Vault ----------

    /** Разовый перенос старой копилки balances.yml в Vault. */
    private void migrateOldBalances() {
        File balancesFile = new File(plugin.getDataFolder(), "balances.yml");
        if (!balancesFile.exists()) return;

        YamlConfiguration y = YamlConfiguration.loadConfiguration(balancesFile);
        int migrated = 0;
        for (String key : y.getKeys(false)) {
            UUID id;
            double amount;
            try {
                id = UUID.fromString(key);
                amount = y.getDouble(key);
            } catch (IllegalArgumentException e) {
                continue;
            }
            if (amount > 0) {
                EconomyHook.add(Bukkit.getOfflinePlayer(id), amount);
                migrated++;
            }
        }

        File done = new File(plugin.getDataFolder(), "balances.yml.migrated");
        if (balancesFile.renameTo(done)) {
            plugin.getLogger().info("Старая копилка перенесена в Vault: игроков " + migrated
                    + ". Файл переименован в balances.yml.migrated");
        } else {
            plugin.getLogger().warning("Не удалось переименовать balances.yml после миграции.");
        }
    }

    public double getBalance(UUID id) {
        return EconomyHook.get(Bukkit.getOfflinePlayer(id));
    }

    public void deposit(UUID id, double amount) {
        EconomyHook.add(Bukkit.getOfflinePlayer(id), amount);
    }

    public boolean withdraw(UUID id, double amount) {
        return EconomyHook.take(Bukkit.getOfflinePlayer(id), amount);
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
