package fun.celestix.coins;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public class CelesCoinsExpansion extends PlaceholderExpansion {

    private final CelesCoins plugin;

    public CelesCoinsExpansion(CelesCoins plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "celes";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Celestix";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) {
            return "0";
        }

        if (params.equalsIgnoreCase("coins")) {
            double amount = plugin.getCoinManager().getCoins(player.getUniqueId());
            return plugin.getCoinManager().formatCoins(amount);
        }

        return null;
    }
}
