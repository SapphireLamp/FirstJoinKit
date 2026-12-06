package com.chaseoes.firstjoinplus;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;


import com.chaseoes.firstjoinplus.utilities.Utilities;

public class FirstJoinPlus extends JavaPlugin {

    private static FirstJoinPlus instance;
    public String smile = "Girls with the prettiest smiles, have the saddest stories.";

    private final Set<UUID> pvpDisabledPlayers = new HashSet<>();
    private final Set<UUID> godModePlayers = new HashSet<>();

    public static FirstJoinPlus getInstance() {
        return instance;
    }

    public boolean isPvpDisabled(UUID playerId) {
        return pvpDisabledPlayers.contains(playerId);
    }

    public void setPvpDisabled(UUID playerId, boolean disabled) {
        if (disabled) {
            pvpDisabledPlayers.add(playerId);
        } else {
            pvpDisabledPlayers.remove(playerId);
        }
    }

    public boolean isInGodMode(UUID playerId) {
        return godModePlayers.contains(playerId);
    }

    public void setGodMode(UUID playerId, boolean enabled) {
        if (enabled) {
            godModePlayers.add(playerId);
        } else {
            godModePlayers.remove(playerId);
        }
    }

    public void onEnable() {
        instance = this;
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new PlayerListeners(), this);
        pm.registerEvents(new FirstJoinListener(), this);
        Utilities.copyDefaultFiles();

        if (getConfig().getString("settings.teleport-delay") != null) {
            File configuration = new File(getDataFolder() + "/config.yml");
            configuration.setWritable(true);
            configuration.renameTo(new File(getDataFolder() + "/old-config.yml"));
            String[] sections = getConfig().getConfigurationSection("").getKeys(false).toArray(new String[0]);
            for (String s : sections) {
                getConfig().set(s, null);
            }
            saveConfig();
            getLogger().log(Level.SEVERE, "Your configuration was outdated, so we attempted to generate a new one for you.");
        }

    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> completions = new ArrayList<>();
            String argument = args[0].toLowerCase();
            if ("reload".startsWith(argument) && sender.hasPermission("firstjoinkit.reload")) {
                completions.add("reload");
            }
            if ("setspawn".startsWith(argument) && sender.hasPermission("firstjoinkit.setspawn")) {
                completions.add("setspawn");
            }
            if ("debug".startsWith(argument) && sender.hasPermission("firstjoinkit.debug")) {
                completions.add("debug");
            }
            if ("books".startsWith(argument) && sender.hasPermission("firstjoinkit.books")) {
                completions.add("books");
            }
            return completions;
        }
        return null;
    }

    public void onDisable() {
        getServer().getScheduler().cancelTasks(this);
        pvpDisabledPlayers.clear();
        godModePlayers.clear();
        reloadConfig();
        saveConfig();
    }

    public boolean onCommand(CommandSender cs, Command cmnd, String string, String[] strings) {
        if (strings.length == 0) {
            cs.sendMessage(ChatColor.YELLOW + "[FirstJoinKit] " + ChatColor.GRAY + "Version " + ChatColor.AQUA + getDescription().getVersion() + ChatColor.GRAY + " by " + getDescription().getAuthors().get(0) + ".");
            cs.sendMessage(Utilities.formatCommandResponse("https://github.com/SapphireLamp/FirstJoinKit/"));
            return true;
        }

        if (strings.length != 1) {
            cs.sendMessage(Utilities.formatCommandResponse("Usage: /firstjoinkit <reload|setspawn|books|debug>"));
            return true;
        }

        if (strings[0].equalsIgnoreCase("help")) {
            cs.sendMessage(Utilities.formatCommandResponse("Available Commands:"));
            cs.sendMessage(Utilities.formatCommandResponse(ChatColor.AQUA + "/fjk" + ChatColor.GRAY + ": General plugin information."));
            cs.sendMessage(Utilities.formatCommandResponse(ChatColor.AQUA + "/fjk reload" + ChatColor.GRAY + ": Reloads the configuration."));
            cs.sendMessage(Utilities.formatCommandResponse(ChatColor.AQUA + "/fjk setspawn" + ChatColor.GRAY + ": Sets the first-join spawnpoint."));
            cs.sendMessage(Utilities.formatCommandResponse(ChatColor.AQUA + "/fjk books" + ChatColor.GRAY + ": Gives you the configured written books."));
            cs.sendMessage(Utilities.formatCommandResponse(ChatColor.AQUA + "/fjk debug" + ChatColor.GRAY + ": Become a new player!"));
            return true;
        }

        if (strings[0].equalsIgnoreCase("reload")) {
            if (cs.hasPermission("firstjoinkit.reload")) {
                reloadConfig();
                saveConfig();
                Utilities.copyDefaultFiles();
                cs.sendMessage(Utilities.formatCommandResponse("Configuration reloaded."));
            } else {
                cs.sendMessage(Utilities.getNoPermissionMessage());
            }
            return true;
        }

        if (!(cs instanceof Player)) {
            cs.sendMessage(Utilities.formatCommandResponse("You must be a player to do that."));
            return true;
        }

        Player player = (Player) cs;
        if (strings[0].equalsIgnoreCase("books")) {
            if (cs.hasPermission("firstjoinkit.books")) {
                List<ItemStack> books = Utilities.getWrittenBooks(player);
                for (ItemStack book : books) {
                    player.getInventory().addItem(book);
                }
                cs.sendMessage(Utilities.formatCommandResponse("Given " + books.size() + " written book(s)."));
            } else {
                cs.sendMessage(Utilities.getNoPermissionMessage());
            }
            return true;
        }

        if (strings[0].equalsIgnoreCase("setspawn")) {
            if (cs.hasPermission("firstjoinkit.setspawn")) {
                getConfig().set("on-first-join.teleport.enabled", true);
                getConfig().set("on-first-join.teleport.x", player.getLocation().getBlockX());
                getConfig().set("on-first-join.teleport.y", player.getLocation().getBlockY());
                getConfig().set("on-first-join.teleport.z", player.getLocation().getBlockZ());
                getConfig().set("on-first-join.teleport.pitch", player.getLocation().getPitch());
                getConfig().set("on-first-join.teleport.yaw", player.getLocation().getYaw());
                getConfig().set("on-first-join.teleport.world", player.getLocation().getWorld().getName());
                saveConfig();
                reloadConfig();
                cs.sendMessage(Utilities.formatCommandResponse("Successfully set the first-join spawn location."));
            } else {
                cs.sendMessage(Utilities.getNoPermissionMessage());
            }
            return true;
        }

        if (strings[0].equalsIgnoreCase("debug")) {
            if (cs.hasPermission("firstjoinkit.debug")) {
                Utilities.debugPlayer(player, true);
            } else {
                cs.sendMessage(Utilities.getNoPermissionMessage());
            }
            return true;
        }

        cs.sendMessage(Utilities.formatCommandResponse("Unknown command. Type " + ChatColor.AQUA + "/fjk help" + ChatColor.GRAY + " for help."));
        return true;
    }

}
