package fun.celestix.coins;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class CoinCommand implements CommandExecutor, TabCompleter {

    private final CelesCoins plugin;

    public CoinCommand(CelesCoins plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        CoinManager manager = plugin.getCoinManager();
        String prefix = manager.getPrefix();

        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                send(sender, prefix + manager.getMessage("usage"));
                return true;
            }
            double coins = manager.getCoins(player.getUniqueId());
            String msg = manager.getMessage("balance-self").replace("%coins%", manager.formatCoins(coins));
            send(sender, prefix + msg);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        if (!sub.equals("give") && !sub.equals("take") && !sub.equals("set") && !sub.equals("reset")) {
            OfflinePlayer target = resolvePlayer(args[0]);
            if (target == null) {
                send(sender, prefix + manager.getMessage("player-not-found"));
                return true;
            }
            double coins = manager.getCoins(target.getUniqueId());
            String targetName = target.getName() != null ? target.getName() : args[0];
            String msg = manager.getMessage("balance-other")
                    .replace("%player%", targetName)
                    .replace("%coins%", manager.formatCoins(coins));
            send(sender, prefix + msg);
            return true;
        }

        if (!sender.hasPermission("celescoins.admin")) {
            send(sender, prefix + manager.getMessage("no-permission"));
            return true;
        }

        if (args.length < 2) {
            send(sender, prefix + manager.getMessage("usage"));
            return true;
        }

        OfflinePlayer target = resolvePlayer(args[1]);
        if (target == null) {
            send(sender, prefix + manager.getMessage("player-not-found"));
            return true;
        }
        String targetName = target.getName() != null ? target.getName() : args[1];

        if (sub.equals("reset")) {
            manager.resetCoins(target.getUniqueId());
            String msg = manager.getMessage("reset").replace("%player%", targetName);
            send(sender, prefix + msg);
            return true;
        }

        if (args.length < 3) {
            send(sender, prefix + manager.getMessage("usage"));
            return true;
        }

        double amount;
        try {
            amount = Double.parseDouble(args[2].replace(",", ""));
        } catch (NumberFormatException e) {
            send(sender, prefix + manager.getMessage("invalid-amount"));
            return true;
        }

        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            send(sender, prefix + manager.getMessage("invalid-amount"));
            return true;
        }

        switch (sub) {
            case "give" -> {
                manager.addCoins(target.getUniqueId(), amount);
                double newBalance = manager.getCoins(target.getUniqueId());
                String msg = manager.getMessage("gave")
                        .replace("%amount%", manager.formatCoins(amount))
                        .replace("%player%", targetName)
                        .replace("%coins%", manager.formatCoins(newBalance));
                send(sender, prefix + msg);
            }
            case "take" -> {
                manager.takeCoins(target.getUniqueId(), amount);
                double newBalance = manager.getCoins(target.getUniqueId());
                String msg = manager.getMessage("took")
                        .replace("%amount%", manager.formatCoins(amount))
                        .replace("%player%", targetName)
                        .replace("%coins%", manager.formatCoins(newBalance));
                send(sender, prefix + msg);
            }
            case "set" -> {
                manager.setCoins(target.getUniqueId(), amount);
                double newBalance = manager.getCoins(target.getUniqueId());
                String msg = manager.getMessage("set")
                        .replace("%player%", targetName)
                        .replace("%coins%", manager.formatCoins(newBalance));
                send(sender, prefix + msg);
            }
            default -> send(sender, prefix + manager.getMessage("usage"));
        }
        return true;
    }

    private OfflinePlayer resolvePlayer(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return online;
        }
        OfflinePlayer cached = Bukkit.getOfflinePlayerIfCached(name);
        if (cached != null) {
            return cached;
        }
        for (OfflinePlayer off : Bukkit.getOfflinePlayers()) {
            if (name.equalsIgnoreCase(off.getName())) {
                return off;
            }
        }
        return null;
    }

    private void send(CommandSender sender, String message) {
        sender.sendMessage(CoinManager.color(message));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> options = new ArrayList<>();
            if (sender.hasPermission("celescoins.admin")) {
                options.addAll(Arrays.asList("give", "take", "set", "reset"));
            }
            for (Player p : Bukkit.getOnlinePlayers()) {
                options.add(p.getName());
            }
            return filter(options, args[0]);
        }
        if (args.length == 2) {
            List<String> names = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) {
                names.add(p.getName());
            }
            return filter(names, args[1]);
        }
        if (args.length == 3 && !args[0].equalsIgnoreCase("reset")) {
            return filter(Arrays.asList("100", "500", "1000", "5000"), args[2]);
        }
        return List.of();
    }

    private List<String> filter(List<String> list, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String s : list) {
            if (s.toLowerCase(Locale.ROOT).startsWith(lower)) {
                out.add(s);
            }
        }
        return out;
    }
}
