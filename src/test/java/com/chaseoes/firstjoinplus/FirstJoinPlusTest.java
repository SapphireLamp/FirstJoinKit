package com.chaseoes.firstjoinplus;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicReference;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.MockBukkit;

class FirstJoinPlusTest extends MockBukkitTest {

    @Test
    void firstJoinSetsMessageAndGivesConfiguredKit() {
        plugin.getConfig().set("on-first-join.first-join-message.enabled", true);
        plugin.getConfig().set("on-first-join.first-join-message.message", "&dWelcome %player_name!");
        plugin.getConfig().set("on-first-join.first-join-kit.enabled", true);
        plugin.getConfig().set("on-first-join.first-join-kit.items", java.util.List.of("bread:3"));
        plugin.getConfig().set("on-first-join.fun-stuff.play-sound.enabled", false);
        plugin.getConfig().set("on-first-join.fun-stuff.smoke-effect.enabled", false);

        AtomicReference<PlayerJoinEvent> joinEvent = new AtomicReference<>();
        server.getPluginManager().registerEvents(new Listener() {
            @EventHandler(priority = EventPriority.MONITOR)
            public void captureJoin(PlayerJoinEvent event) {
                joinEvent.set(event);
            }
        }, MockBukkit.createMockPlugin("JoinEventCapture"));

        Player player = server.addPlayer("Newcomer");
        server.getScheduler().performTicks(1);

        assertEquals(ChatColor.LIGHT_PURPLE + "Welcome Newcomer!", joinEvent.get().getJoinMessage());
        assertEquals(new ItemStack(Material.BREAD, 3), player.getInventory().getItem(0));
    }
}
