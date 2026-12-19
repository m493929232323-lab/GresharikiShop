package ru.greshariki.shop;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;

public class EconomyHook {

    private static Economy economy;

    public static boolean setup() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp =
                Bukkit.getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return true;
    }

    public static boolean isReady() {
        return economy != null;
    }

    public static double get(OfflinePlayer player) {
        return economy.getBalance(player);
    }

    public static void add(OfflinePlayer player, double amount) {
        economy.depositPlayer(player, amount);
    }

    public static boolean take(OfflinePlayer player, double amount) {
        if (economy.getBalance(player) < amount) {
            return false;
        }
        economy.withdrawPlayer(player, amount);
        return true;
    }

    public static String format(double amount) {
        return economy.format(amount);
    }
}
