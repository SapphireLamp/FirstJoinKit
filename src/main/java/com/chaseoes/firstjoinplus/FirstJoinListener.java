package com.chaseoes.firstjoinplus;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.bukkit.Location;
import org.bukkit.Effect;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import com.chaseoes.firstjoinplus.utilities.Utilities;

public class FirstJoinListener implements Listener {

    @EventHandler
    public void onFirstJoin(final FirstJoinEvent event) {
        final Player player = event.getPlayer();

        if (FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.first-join-message.enabled")) {
            event.setFirstJoinMessage(Utilities.replaceVariables(FirstJoinPlus.getInstance().getConfig().getString("on-first-join.first-join-message.message"), player));
        }

        FirstJoinPlus.getInstance().getServer().getScheduler().runTaskLater(FirstJoinPlus.getInstance(), new Runnable() {
            public void run() {
                boolean teleportEnabled = FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.teleport.enabled");
                Location firstJoinLocation = event.getFirstJoinLocation();
                if (teleportEnabled) {
                    if (firstJoinLocation != null) {
                        player.teleport(firstJoinLocation);
                    } else {
                        firstJoinLocation = player.getLocation();
                    }
                }

                if (FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.first-join-kit.enabled")) {
                    for (ItemStack i : Utilities.getFirstJoinKit()) {
                        player.getInventory().addItem(i);
                    }
                }

                if (FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.give-written-books.enabled")) {
                    for (ItemStack i : Utilities.getWrittenBooks(player)) {
                        player.getInventory().addItem(i);
                    }
                }

                if (FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.give-experience.enabled")) {
                    player.setLevel(FirstJoinPlus.getInstance().getConfig().getInt("on-first-join.give-experience.level-amount"));
                }

                if (FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.send-messages.enabled")) {
                    for (String message : FirstJoinPlus.getInstance().getConfig().getStringList("on-first-join.send-messages.messages")) {
                        player.sendMessage(Utilities.replaceVariables(message, player));
                    }
                }

                if (FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.fun-stuff.play-sound.enabled")) {
                    String soundName = FirstJoinPlus.getInstance().getConfig().getString("on-first-join.fun-stuff.play-sound.sound-name");
                    Sound sound = getConfiguredSound(soundName);
                    if (sound != null) {
                        String permission = FirstJoinPlus.getInstance().getConfig().getString("on-first-join.fun-stuff.play-sound.listen-permission");
                        if (permission == null || permission.isBlank()) {
                            FirstJoinPlus.getInstance().getLogger().warning("The permission for the first-join sound is missing.");
                        } else {
                            for (Player p : FirstJoinPlus.getInstance().getServer().getOnlinePlayers()) {
                                if (p!= null && p.hasPermission(permission)) {
                                    p.playSound(p.getLocation(), sound, 1, 1);
                                }
                            }
                        }
                    }
                }

                if (FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.fun-stuff.smoke-effect.enabled") && firstJoinLocation != null) {
                    for (int i = 0; i <= 25; i++) {
                        firstJoinLocation.getWorld().playEffect(firstJoinLocation, Effect.SMOKE, i);
                    }
                }

                if (FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.fun-stuff.launch-firework.enabled") && firstJoinLocation != null) {
                    Utilities.launchRandomFirework(firstJoinLocation);
                }

                if (FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.run-commands.enabled")) {
                    for (String command : FirstJoinPlus.getInstance().getConfig().getStringList("on-first-join.run-commands.commands")) {
                        String cmnd = Utilities.replaceVariables(command, player);
                        player.performCommand(cmnd);
                    }
                }

                if (FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.run-console-commands.enabled")) {
                    for (String command : FirstJoinPlus.getInstance().getConfig().getStringList("on-first-join.run-console-commands.commands")) {
                        String cmnd = Utilities.replaceVariables(command, player);
                        FirstJoinPlus.getInstance().getServer().dispatchCommand(FirstJoinPlus.getInstance().getServer().getConsoleSender(), cmnd);
                    }
                }

                if (FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.apply-potion-effects.enabled")) {
                    List<PotionEffect> effects = new ArrayList<PotionEffect>();
                    for (String s : FirstJoinPlus.getInstance().getConfig().getStringList("on-first-join.apply-potion-effects.effects")) {
                        PotionEffect effect = parsePotionEffect(s);
                        if (effect != null) {
                            effects.add(effect);
                        }
                    }
                    if (!effects.isEmpty()) {
                        player.addPotionEffects(effects);
                    }
                }

                if (FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.modify-damage.disable-pvp.enabled")) {
                    int expire = FirstJoinPlus.getInstance().getConfig().getInt("on-first-join.modify-damage.disable-pvp.expire-after");
                    FirstJoinPlus.getInstance().setPvpDisabled(player.getUniqueId(), true);
                    FirstJoinPlus.getInstance().getServer().getScheduler().runTaskLater(FirstJoinPlus.getInstance(), new Runnable() {
                        public void run() {
                            FirstJoinPlus.getInstance().setPvpDisabled(player.getUniqueId(), false);
                        }
                    }, expire * 20L);
                }

                if (FirstJoinPlus.getInstance().getConfig().getBoolean("on-first-join.modify-damage.god-mode.enabled")) {
                    int expire = FirstJoinPlus.getInstance().getConfig().getInt("on-first-join.modify-damage.god-mode.expire-after");
                    FirstJoinPlus.getInstance().setGodMode(player.getUniqueId(), true);
                    FirstJoinPlus.getInstance().getServer().getScheduler().runTaskLater(FirstJoinPlus.getInstance(), new Runnable() {
                        public void run() {
                            FirstJoinPlus.getInstance().setGodMode(player.getUniqueId(), false);
                        }
                    }, expire * 20L);
                }
            }
        }, FirstJoinPlus.getInstance().getConfig().getInt("on-first-join.delay-everything-below-by"));
    }

    private Sound getConfiguredSound(String soundName) {
        if (soundName == null || soundName.isBlank()) {
            FirstJoinPlus.getInstance().getLogger().warning("The configured first-join sound is missing.");
            return null;
        }

        String normalized = soundName.toLowerCase(Locale.ROOT);
        NamespacedKey soundKey;
        try {
            soundKey = normalized.contains(":")
                    ? NamespacedKey.fromString(normalized)
                    : NamespacedKey.minecraft(normalized.replace('_', '.'));
        } catch (IllegalArgumentException ex) {
            soundKey = null;
        }
        Sound sound = soundKey == null ? null : Registry.SOUNDS.get(soundKey);
        if (sound == null) {
            FirstJoinPlus.getInstance().getLogger().warning("Unknown configured first-join sound: " + soundName);
        }
        return sound;
    }

    private PotionEffect parsePotionEffect(String configuredEffect) {
        if (configuredEffect == null) {
            FirstJoinPlus.getInstance().getLogger().warning("Ignoring an empty configured potion effect.");
            return null;
        }

        int durationSeparator = configuredEffect.lastIndexOf(':');
        int amplifierSeparator = durationSeparator > 0
                ? configuredEffect.lastIndexOf(':', durationSeparator - 1)
                : -1;
        if (amplifierSeparator <= 0 || durationSeparator == configuredEffect.length() - 1) {
            FirstJoinPlus.getInstance().getLogger().warning("Invalid configured potion effect: " + configuredEffect);
            return null;
        }

        String effectName = configuredEffect.substring(0, amplifierSeparator).toLowerCase(Locale.ROOT);
        int amplifier;
        int durationSeconds;
        try {
            amplifier = Integer.parseInt(configuredEffect.substring(amplifierSeparator + 1, durationSeparator));
            durationSeconds = Integer.parseInt(configuredEffect.substring(durationSeparator + 1));
        } catch (NumberFormatException ex) {
            FirstJoinPlus.getInstance().getLogger().warning("Invalid configured potion effect: " + configuredEffect);
            return null;
        }
        if (amplifier < 1 || durationSeconds < 1 || durationSeconds > Integer.MAX_VALUE / 20) {
            FirstJoinPlus.getInstance().getLogger().warning("Invalid configured potion effect level or duration: " + configuredEffect);
            return null;
        }

        NamespacedKey effectKey;
        try {
            effectKey = effectName.contains(":")
                    ? NamespacedKey.fromString(effectName)
                    : NamespacedKey.minecraft(effectName);
        } catch (IllegalArgumentException ex) {
            effectKey = null;
        }
        PotionEffectType effectType = effectKey == null ? null : Registry.EFFECT.get(effectKey);
        if (effectType == null) {
            FirstJoinPlus.getInstance().getLogger().warning("Unknown configured potion effect: " + effectName);
            return null;
        }
        return new PotionEffect(effectType, durationSeconds * 20, amplifier - 1);
    }

}
