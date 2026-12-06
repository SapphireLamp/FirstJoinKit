package com.chaseoes.firstjoinplus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

class FirstJoinCommandTest extends MockBukkitTest {

    @Test
    void commandRequiresDefaultOpPermission() {
        PluginCommand command = plugin.getCommand("firstjoinkit");
        assertNotNull(command);
        assertEquals("firstjoinkit", command.getPermission());

        Player visitor = server.addPlayer("Visitor");
        Player admin = server.addPlayer("Admin");
        admin.setOp(true);

        assertFalse(command.testPermissionSilent(visitor));
        assertTrue(command.testPermissionSilent(admin));
    }

    @Test
    void tabCompletionOnlyShowsCommandsWithPermission() throws Exception {
        Player player = server.addPlayer("Visitor");
        PluginCommand command = plugin.getCommand("firstjoinkit");
        assertNotNull(command);

        assertEquals(List.of(), getCompletions(player, command, ""));

        player.addAttachment(plugin, "firstjoinkit.books", true);
        assertEquals(List.of("books"), getCompletions(player, command, "b"));

        player.addAttachment(plugin, "firstjoinkit.reload", true);
        assertEquals(List.of("reload"), getCompletions(player, command, "r"));
    }

    @Test
    void setSpawnRequiresPermission() throws Exception {
        Player player = server.addPlayer("Visitor");
        PluginCommand command = plugin.getCommand("firstjoinkit");
        assertNotNull(command);

        boolean handled = (boolean) callPlugin("onCommand",
                new Class<?>[] { org.bukkit.command.CommandSender.class, org.bukkit.command.Command.class,
                        String.class, String[].class },
                player, command, "fjk", new String[] { "setspawn" });

        assertTrue(handled);
        assertFalse(plugin.getConfig().getBoolean("on-first-join.teleport.enabled"));
    }

    @Test
    void permittedSetSpawnStoresPlayersLocation() throws Exception {
        Player player = server.addPlayer("Admin");
        player.addAttachment(plugin, "firstjoinkit.setspawn", true);
        PluginCommand command = plugin.getCommand("firstjoinkit");
        assertNotNull(command);

        boolean handled = (boolean) callPlugin("onCommand",
                new Class<?>[] { org.bukkit.command.CommandSender.class, org.bukkit.command.Command.class,
                        String.class, String[].class },
                player, command, "fjk", new String[] { "setspawn" });

        assertTrue(handled);
        assertTrue(plugin.getConfig().getBoolean("on-first-join.teleport.enabled"));
        assertEquals(player.getLocation().getBlockX(), plugin.getConfig().getInt("on-first-join.teleport.x"));
        assertEquals(player.getLocation().getBlockY(), plugin.getConfig().getInt("on-first-join.teleport.y"));
        assertEquals(player.getLocation().getBlockZ(), plugin.getConfig().getInt("on-first-join.teleport.z"));
        assertEquals(player.getWorld().getName(), plugin.getConfig().getString("on-first-join.teleport.world"));
    }

    @SuppressWarnings("unchecked")
    private List<String> getCompletions(Player player, Command command, String argument) throws Exception {
        return (List<String>) callPlugin("onTabComplete",
                new Class<?>[] { CommandSender.class, Command.class, String.class, String[].class },
                player, command, "fjk", new String[] { argument });
    }
}
