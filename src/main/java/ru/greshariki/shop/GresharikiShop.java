package ru.greshariki.shop;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class GresharikiShop extends JavaPlugin {

    private ShopManager manager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        if (!EconomyHook.setup()) {
            getLogger().warning("Vault или плагин экономики не найден — GresharikiShop отключён!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getLogger().info("Экономика подключена через Vault!");

        manager = new ShopManager(this);
        getServer().getPluginManager().registerEvents(new ShopListener(manager), this);
        getLogger().info("GresharikiShop включён! Команды: /shop, /balance");
    }

    @Override
    public void onDisable() {
        // Баланс теперь хранится в Vault/EssentialsX — сохранять нечего
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("Команда доступна только игрокам.");
            return true;
        }
        switch (cmd.getName().toLowerCase()) {
            case "shop" -> ShopGUI.openSell(p, manager);
            case "balance" -> p.sendMessage("\u00A76[Магазин] \u00A7fВаш баланс: \u00A7e"
                    + EconomyHook.format(EconomyHook.get(p)) + " \u00A7fмонет.");
        }
        return true;
    }
}
