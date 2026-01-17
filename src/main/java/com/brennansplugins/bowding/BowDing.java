package com.brennansplugins.bowding;

import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BowDing extends JavaPlugin implements Listener {

    private float volume;
    private float pitch;
    private boolean dingPlayers;
    private long cooldownMs;

    // cooldown tracking per shooter
    private final Map<UUID, Long> lastDingTime = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();

        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("BowDing enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("BowDing disabled!");
    }

    private void loadSettings() {
        volume = (float) getConfig().getDouble("volume", 1.0);
        pitch = (float) getConfig().getDouble("pitch", 1.0);
        dingPlayers = getConfig().getBoolean("dingPlayers", false);
        cooldownMs = getConfig().getLong("cooldownMs", 150);
    }

    @EventHandler
    public void onArrowHit(EntityDamageByEntityEvent event) {
        // Must be an arrow-like projectile (covers bow + crossbow arrows)
        if (!(event.getDamager() instanceof AbstractArrow arrow)) return;

        // Must be shot by a player
        if (!(arrow.getShooter() instanceof Player shooter)) return;

        Entity hitEntity = event.getEntity();

        // If we DON'T want player hits, skip them to avoid vanilla double ding
        if (!dingPlayers && hitEntity instanceof Player) return;

        // Cooldown check
        if (cooldownMs > 0) {
            long now = System.currentTimeMillis();
            long last = lastDingTime.getOrDefault(shooter.getUniqueId(), 0L);

            if (now - last < cooldownMs) {
                return;
            }

            lastDingTime.put(shooter.getUniqueId(), now);
        }

        // Play the ding sound to the shooter only
        shooter.playSound(shooter.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, volume, pitch);
    }

    // /bowding reload
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!command.getName().equalsIgnoreCase("bowding")) return false;

        // /bowding (no args)
        if (args.length == 0) {
            sender.sendMessage("§eUsage: /bowding info | /bowding reload");
            return true;
        }

        // /bowding info (anyone can use this)
        if (args[0].equalsIgnoreCase("info")) {
            sender.sendMessage("§b§lBowDing §7- Plays the vanilla bow hit 'ding' when you hit any entity with an arrow.");
            sender.sendMessage("§5By: §fBrenge");
            sender.sendMessage("§7Version: §f" + getDescription().getVersion());
            sender.sendMessage("§7Volume: §f" + volume + " §7| Pitch: §f" + pitch);
            sender.sendMessage("§7Ding Players: §f" + dingPlayers + " §7| Cooldown: §f" + cooldownMs + "ms");
            sender.sendMessage("§7Tip: §fEdit plugins/BowDing/config.yml to change settings.");
            return true;
        }

        // /bowding reload (admin only)
        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("bowding.admin")) {
                sender.sendMessage("§cYou don't have permission to do that.");
                return true;
            }

            reloadConfig();
            loadSettings();
            sender.sendMessage("§aBowDing config reloaded!");
            return true;
        }

        sender.sendMessage("§eUsage: /bowding info | /bowding reload");
        return true;
    }

}
