package com.chaseoes.firstjoinplus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

class FirstJoinCommandTest extends MockBukkitTest {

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
}
