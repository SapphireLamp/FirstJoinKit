package com.chaseoes.firstjoinplus.utilities;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.logging.Level;


import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.FireworkMeta;

import com.chaseoes.firstjoinplus.FirstJoinEvent;
import com.chaseoes.firstjoinplus.FirstJoinPlus;

public class Utilities {

    public static int getTotalPlayerCount() {
        return FirstJoinPlus.getInstance().getServer().getOfflinePlayers().length;
    }

    public static Location getFirstJoinLocation() {
        String worldName = FirstJoinPlus.getInstance().getConfig().getString("on-first-join.teleport.world");
        World world = FirstJoinPlus.getInstance().getServer().getWorld(worldName);
        if (world == null) {
            FirstJoinPlus.getInstance().getLogger().warning("The configured first-join world could not be found: " + worldName);
            return null;
        }
        int x = FirstJoinPlus.getInstance().getConfig().getInt("on-first-join.teleport.x");
        int y = FirstJoinPlus.getInstance().getConfig().getInt("on-first-join.teleport.y");
        int z = FirstJoinPlus.getInstance().getConfig().getInt("on-first-join.teleport.z");
        float yaw = FirstJoinPlus.getInstance().getConfig().getInt("on-first-join.teleport.yaw");
        float pitch = FirstJoinPlus.getInstance().getConfig().getInt("on-first-join.teleport.pitch");
        return new Location(world, x + 0.5, y, z + 0.5, yaw, pitch);
    }

    public static List<ItemStack> getFirstJoinKit() {
        List<ItemStack> kit = new ArrayList<>();
        for (String s : FirstJoinPlus.getInstance().getConfig().getStringList("on-first-join.first-join-kit.items")) {
            String itemName = s;
            String amountText = null;
            int amount = 1;
            int separator = s.lastIndexOf(':');
            if (separator >= 0) {
                String suffix = s.substring(separator + 1);
                boolean namespacedMaterial = s.indexOf(':') == separator
                        && s.substring(0, separator).equalsIgnoreCase("minecraft");
                if (suffix.chars().allMatch(Character::isDigit)) {
                    itemName = s.substring(0, separator);
                    amountText = suffix;
                } else if (!namespacedMaterial) {
                    FirstJoinPlus.getInstance().getLogger().log(Level.SEVERE, "Error encountered while attempting to give a new player the first join kit.");
                    FirstJoinPlus.getInstance().getLogger().log(Level.SEVERE, "The item amount must be a number: " + suffix);
                    continue;
                }
            }

            itemName = normalizeLegacyMaterialName(itemName);
            Material mat = Material.matchMaterial(itemName);
            if (mat == null) {
                FirstJoinPlus.getInstance().getLogger().log(Level.SEVERE, "Error encountered while attempting to give a new player the first join kit. Unknown item name: " + itemName);
                FirstJoinPlus.getInstance().getLogger().log(Level.SEVERE, "Find and double check item names using this page:");
                FirstJoinPlus.getInstance().getLogger().log(Level.SEVERE, "https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Material.html");
            } else {
                if (amountText != null) {
                    try {
                        amount = Integer.parseInt(amountText);
                    } catch (NumberFormatException ex) {
                        amount = -1;
                    }
                }

                if (amount > 0) {
                    ItemStack is = new ItemStack(mat, amount);
                    kit.add(is);
                } else {
                    FirstJoinPlus.getInstance().getLogger().log(Level.SEVERE, "The item amount must be a positive number: " + amountText);
                }
            }
        }
        return kit;
    }

    private static String normalizeLegacyMaterialName(String itemName) {
        String normalized = itemName.toLowerCase(Locale.ROOT);
        if (normalized.startsWith("minecraft:")) {
            normalized = normalized.substring("minecraft:".length());
        }
        return normalized;
    }

    public static List<ItemStack> getWrittenBooks(Player viewingPlayer) {
        List<ItemStack> books = new ArrayList<>();
        for (String file : FirstJoinPlus.getInstance().getConfig().getStringList("on-first-join.give-written-books.book-files")) {
            ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
            BookMeta bm = (BookMeta) book.getItemMeta();
            File f = new File(FirstJoinPlus.getInstance().getDataFolder() + "/" + file);
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                StringBuilder sb = new StringBuilder();
                String line = br.readLine();
                int i = 0;

                while (line != null) {
                    i++;
                    line = replaceVariables(line, viewingPlayer);
                    if (i != 1 && i != 2) {
                        if (line.equalsIgnoreCase("/newpage") || line.equalsIgnoreCase("/np")) {
                            bm.addPage(sb.toString());
                            sb = new StringBuilder();
                        } else {
                            sb.append(translateColors(line));
                            sb.append("\n");
                        }
                    } else {
                        if (i == 1) {
                            bm.setTitle(translateColors(line));
                        }
                        if (i == 2) {
                            bm.setAuthor(translateColors(line));
                        }
                    }
                    line = br.readLine();
                }

                bm.addPage(sb.toString());
            } catch (IOException e) {
                FirstJoinPlus.getInstance().getLogger().log(Level.WARNING, "Error encountered while trying to give a new player a written book! (File: " + file + ")");
                FirstJoinPlus.getInstance().getLogger().log(Level.WARNING, "Please check that the file exists and is readable.");
            }

            book.setItemMeta(bm);
            books.add(book);
        }
        return books;
    }

    public static void launchRandomFirework(Location location) {
        Random random = new Random();
        Firework fw = location.getWorld().spawn(location, Firework.class);
        FireworkMeta meta = fw.getFireworkMeta();

        meta.setPower(1 + random.nextInt(4));
        FireworkEffect.Builder builder = FireworkEffect.builder().
                trail(random.nextBoolean()).
                flicker(random.nextBoolean());

        builder.with(FireworkEffect.Type.values()[random.nextInt(FireworkEffect.Type.values().length)]);
        Set<Color> colors = new HashSet<>();
        for (int i = 0; i < 3; i++) {
            colors.add(Color.fromRGB(random.nextInt(256), random.nextInt(256), random.nextInt(256)));
        }

        builder.withColor(colors);
        meta.addEffect(builder.build());
        fw.setFireworkMeta(meta);
    }

    public static Player getRandomPlayer() {
        List<Player> players = new ArrayList<>(FirstJoinPlus.getInstance().getServer().getOnlinePlayers());
        if (players.isEmpty()) {
            return null;
        }
        return players.get(new Random().nextInt(players.size()));
    }

    public static String replaceVariables(String string, Player player) {
        string = string.replace("%player_name", player.getName());
        string = string.replace("%player_display_name", player.getDisplayName());
        string = string.replace("%player_uuid", player.getUniqueId().toString());
        string = string.replace("%total_players", getTotalPlayerCount() + "");
        Player randomPlayer = getRandomPlayer();
        if (randomPlayer != null) {
            string = string.replace("%random_player", randomPlayer.getName());
            string = string.replace("%random_player_display_name", randomPlayer.getDisplayName());
        }
        string = string.replace("%new_line", "\n");
        return translateColors(string);
    }

    public static String replaceVariables(String string, Player player, String reason) {
        return replaceVariables(string.replace("%reason", reason), player);
    }

    public static String translateColors(String string) {
        return ChatColor.translateAlternateColorCodes('&', string);
    }

    public static String formatCommandResponse(String string) {
        return ChatColor.YELLOW + "[FJK] " + ChatColor.GRAY + string;
    }

    public static String getNoPermissionMessage() {
        return formatCommandResponse(ChatColor.RED + "You don't have permission to do that.");
    }

    public static void copyDefaultFiles() {
        FirstJoinPlus.getInstance().getConfig().options().setHeader(Collections.singletonList("FirstJoinKit Version " + FirstJoinPlus.getInstance().getDescription().getVersion() + " Configuration -- Configuration Help: http://dev.bukkit.org/bukkit-plugins/firstjoinplus/ #"));
        FirstJoinPlus.getInstance().getConfig().options().copyDefaults(true);
        FirstJoinPlus.getInstance().saveConfig();

        String[] files = new String[] { "rules.txt" };

        for (String resourcePath : files) {
            if (resourcePath == null || resourcePath.equals("")) {
                return;
            }

            resourcePath = resourcePath.replace('\\', '/');
            Path outFile = FirstJoinPlus.getInstance().getDataFolder().toPath().resolve(resourcePath);

            try (InputStream source = FirstJoinPlus.getInstance().getResource(resourcePath)) {
                if (source == null) {
                    return;
                }

                if (!Files.exists(outFile)) {
                    Path outDir = outFile.toAbsolutePath().getParent();
                    if (outDir != null) {
                        Files.createDirectories(outDir);
                    }
                    Files.copy(source, outFile);
                }
            } catch (IOException ex) {
                FirstJoinPlus.getInstance().getLogger().log(Level.WARNING, "Could not copy default resource: " + resourcePath, ex);
            }
        }
    }

    public static void debugPlayer(Player player, boolean b) {
        player.getInventory().clear();
        player.getInventory().setHelmet(null);
        player.getInventory().setChestplate(null);
        player.getInventory().setLeggings(null);
        player.getInventory().setBoots(null);
        player.setHealth(player.getAttribute(Attribute.MAX_HEALTH).getValue());
        player.setAllowFlight(false);
        player.setFlying(false);
        player.setExhaustion(0);
        player.setExp(0);
        player.setFoodLevel(20);
        player.setLevel(0);
        player.setSaturation(0);
        player.closeInventory();
        player.setGameMode(FirstJoinPlus.getInstance().getServer().getDefaultGameMode());

        if (b) {
            FirstJoinPlus.getInstance().getServer().getPluginManager().callEvent(new FirstJoinEvent(new PlayerJoinEvent(player, player.getName() + " joined for the first time!")));
        }
    }

}
