package fun.celestix.coins;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CoinManager {

    private final CelesCoins plugin;
    private final Map<UUID, Double> balances = new ConcurrentHashMap<>();
    private File dataFile;
    private FileConfiguration dataConfig;

    public CoinManager(CelesCoins plugin) {
        this.plugin = plugin;
    }

    public void load() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        dataFile = new File(plugin.getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create data.yml: " + e.getMessage());
            }
        }

        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        balances.clear();

        if (dataConfig.getConfigurationSection("coins") != null) {
            for (String key : dataConfig.getConfigurationSection("coins").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(key);
                    double amount = dataConfig.getDouble("coins." + key, 0.0);
                    balances.put(uuid, Math.max(0.0, amount));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    public void save() {
        if (dataConfig == null || dataFile == null) {
            return;
        }

        dataConfig.set("coins", null);
        for (Map.Entry<UUID, Double> entry : balances.entrySet()) {
            dataConfig.set("coins." + entry.getKey().toString(), entry.getValue());
        }

        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save data.yml: " + e.getMessage());
        }
    }

    public double getCoins(UUID uuid) {
        double defaultBalance = plugin.getConfig().getDouble("settings.starting-balance", 0.0);
        return balances.getOrDefault(uuid, defaultBalance);
    }

    public void setCoins(UUID uuid, double amount) {
        balances.put(uuid, Math.max(0.0, amount));
        save();
    }

    public void addCoins(UUID uuid, double amount) {
        setCoins(uuid, getCoins(uuid) + Math.max(0.0, amount));
    }

    public void takeCoins(UUID uuid, double amount) {
        setCoins(uuid, Math.max(0.0, getCoins(uuid) - Math.max(0.0, amount)));
    }

    public void resetCoins(UUID uuid) {
        setCoins(uuid, 0.0);
    }

    public String formatCoins(double amount) {
        if (amount == Math.floor(amount)) {
            return String.format(Locale.US, "%,.0f", amount);
        }
        return String.format(Locale.US, "%,.2f", amount);
    }

    public String getPrefix() {
        return plugin.getConfig().getString("prefix", "&8[&eCeles&6Coins&8] ");
    }

    public String getMessage(String key) {
        return plugin.getConfig().getString("messages." + key, "");
    }

    public static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
