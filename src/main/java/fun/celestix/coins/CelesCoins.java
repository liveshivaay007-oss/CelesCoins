package fun.celestix.coins;

import org.bukkit.plugin.java.JavaPlugin;

public class CelesCoins extends JavaPlugin {

    private static CelesCoins instance;
    private CoinManager coinManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        this.coinManager = new CoinManager(this);
        this.coinManager.load();

        CoinCommand coinCommand = new CoinCommand(this);
        if (getCommand("coin") != null) {
            getCommand("coin").setExecutor(coinCommand);
            getCommand("coin").setTabCompleter(coinCommand);
        }

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new CelesCoinsExpansion(this).register();
            getLogger().info("Hooked into PlaceholderAPI (%celes_coins%).");
        }

        getLogger().info("CelesCoins enabled.");
    }

    @Override
    public void onDisable() {
        if (coinManager != null) {
            coinManager.save();
        }
    }

    public static CelesCoins getInstance() {
        return instance;
    }

    public CoinManager getCoinManager() {
        return coinManager;
    }
}
