package com.chaseoes.firstjoinplus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

class UtilitiesTest extends MockBukkitTest {

    @Test
    void getFirstJoinKitParsesMaterialNamesAndAmounts() throws Exception {
        plugin.getConfig().set("on-first-join.first-join-kit.items",
                List.of("bread:3", "minecraft:torch"));

        @SuppressWarnings("unchecked")
        List<ItemStack> kit = (List<ItemStack>) callUtilities("getFirstJoinKit", new Class<?>[0]);

        assertEquals(2, kit.size());
        assertEquals(new ItemStack(Material.BREAD, 3), kit.get(0));
        assertEquals(new ItemStack(Material.TORCH), kit.get(1));
    }

    @Test
    void replaceVariablesExpandsPlayerDetailsAndColorCodes() throws Exception {
        Player player = server.addPlayer("Ada");
        player.setDisplayName("Display Ada");
        String input = "%player_name|%player_display_name|%player_uuid|%new_line&cDone";

        String result = (String) callUtilities("replaceVariables",
                new Class<?>[] { String.class, Player.class }, input, player);

        assertTrue(result.startsWith("Ada|Display Ada|" + player.getUniqueId()));
        assertTrue(result.endsWith("\n" + ChatColor.RED + "Done"));
    }

    @Test
    void replaceVariablesIncludesKickReason() throws Exception {
        Player player = server.addPlayer("Ada");

        assertEquals("Ada was kicked", callUtilities("replaceVariables",
                new Class<?>[] { String.class, Player.class, String.class },
                "%player_name %reason", player, "was kicked"));
    }
}
