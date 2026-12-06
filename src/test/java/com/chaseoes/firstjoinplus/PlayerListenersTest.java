package com.chaseoes.firstjoinplus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicReference;
import org.bukkit.ChatColor;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.MockBukkit;

class PlayerListenersTest extends MockBukkitTest {

    @Test
    void godModeAndDisabledPvpCancelDamage() throws Exception {
        Player protectedPlayer = server.addPlayer("Protected");
        Player attacker = server.addPlayer("Attacker");
        callPlugin("setGodMode", new Class<?>[] { java.util.UUID.class, boolean.class },
                protectedPlayer.getUniqueId(), true);
        callPlugin("setPvpDisabled", new Class<?>[] { java.util.UUID.class, boolean.class },
                attacker.getUniqueId(), true);

        EntityDamageEvent environmentalDamage = new EntityDamageEvent(
                protectedPlayer, EntityDamageEvent.DamageCause.FALL,
                DamageSource.builder(DamageType.FALL).build(), 2.0);
        server.getPluginManager().callEvent(environmentalDamage);

        EntityDamageEvent playerDamage = new EntityDamageEvent(
                protectedPlayer, EntityDamageEvent.DamageCause.ENTITY_ATTACK,
                DamageSource.builder(DamageType.PLAYER_ATTACK)
                        .withCausingEntity(attacker)
                        .withDirectEntity(attacker)
                        .build(),
                2.0);
        server.getPluginManager().callEvent(playerDamage);

        assertTrue(environmentalDamage.isCancelled());
        assertTrue(playerDamage.isCancelled());
    }

    @Test
    void joinQuitAndKickMessagesReplacePlayerAndReasonVariables() {
        plugin.getConfig().set("on-first-join.first-join-message.enabled", false);
        plugin.getConfig().set("other-messages.join-message.enabled", true);
        plugin.getConfig().set("other-messages.join-message.message", "&eWelcome %player_name");
        plugin.getConfig().set("other-messages.quit-message.enabled", true);
        plugin.getConfig().set("other-messages.quit-message.message", "&eGoodbye %player_name");
        plugin.getConfig().set("other-messages.kick-message.enabled", true);
        plugin.getConfig().set("other-messages.kick-message.message", "&c%player_name: %reason");

        AtomicReference<PlayerJoinEvent> joinEvent = new AtomicReference<>();
        server.getPluginManager().registerEvents(new Listener() {
            @EventHandler(priority = EventPriority.MONITOR)
            public void captureJoin(PlayerJoinEvent event) {
                joinEvent.set(event);
            }
        }, MockBukkit.createMockPlugin("JoinEventCapture"));

        Player player = server.addPlayer("Visitor");
        PlayerQuitEvent quit = new PlayerQuitEvent(player, "Visitor left");
        PlayerKickEvent kick = new PlayerKickEvent(player, "Rule violation", "Visitor left");

        server.getPluginManager().callEvent(quit);
        server.getPluginManager().callEvent(kick);

        assertEquals(ChatColor.YELLOW + "Welcome Visitor", joinEvent.get().getJoinMessage());
        assertEquals(ChatColor.YELLOW + "Goodbye Visitor", quit.getQuitMessage());
        assertEquals(ChatColor.RED + "Visitor: Rule violation", kick.getLeaveMessage());
    }
}
