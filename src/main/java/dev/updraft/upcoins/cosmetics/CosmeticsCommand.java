package dev.updraft.upcoins.cosmetics;

import dev.updraft.upcoins.Msg;
import dev.updraft.upcoins.UpCoinsPlugin;
import dev.updraft.upcoins.model.PlayerData;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class CosmeticsCommand implements CommandExecutor, TabCompleter {

    private final UpCoinsPlugin plugin;

    public CosmeticsCommand(UpCoinsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            Msg.send(sender, "&cOnly players can use cosmetics.");
            return true;
        }
        if (args.length == 0) {
            listCosmetics(player);
            return true;
        }

        String id = args[0].toLowerCase(Locale.ROOT);
        if (!Cosmetics.IDS.contains(id)) {
            Msg.send(player, "&cUnknown cosmetic. Use &e/cosmetics &cto see the collection.");
            return true;
        }
        plugin.cosmetics().toggle(player, id);
        return true;
    }

    private void listCosmetics(Player player) {
        PlayerData data = plugin.coins().cached(player.getUniqueId());
        if (data == null) {
            Msg.send(player, "&7Your balance is still loading. Try again in a moment.");
            return;
        }

        Set<String> active = plugin.cosmetics().activeOf(player.getUniqueId());
        Msg.send(player, "&8&m--------------------------------");
        Msg.send(player, "&b&lUPDRAFT COSMETICS");
        Msg.send(player, "&7Balance: &e" + data.coins + " &7UpCoins");
        Msg.send(player, "&8Click-free menu: &f/cosmetics <name>");
        for (String id : Cosmetics.IDS) {
            long price = Math.max(0L, plugin.getConfig().getLong("cosmetics." + id + ".price", 0L));
            String name = plugin.cosmetics().title(id);
            String status = data.owns(id)
                    ? (active.contains(id) ? "&a&lACTIVE" : "&aOWNED &8(click to toggle)")
                    : "&e" + price + " coins";
            Msg.send(player, "&8• &f" + name + " &8[" + status + "&8] &7(" + id + ")");
        }
        Msg.send(player, "&8&m--------------------------------");
        Msg.send(player, "&7Purchases are permanent. Toggling owned effects is free.");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            for (String id : Cosmetics.IDS) {
                if (id.startsWith(prefix)) out.add(id);
            }
        }
        return out;
    }
}
