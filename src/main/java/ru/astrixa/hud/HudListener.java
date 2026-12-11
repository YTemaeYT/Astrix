package ru.astrixa.hud;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public final class HudListener implements Listener {
    private final AstrixaHUD plugin;
    private final HudManager hud;

    public HudListener(AstrixaHUD plugin, HudManager hud) {
        this.plugin = plugin;
        this.hud = hud;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if (plugin.getConfig().getBoolean("join-message.enabled", true)) {
            String message = plugin.getConfig().getString(
                    "join-message.format",
                    "&5&l✦ &fДобро пожаловать на &5ASTRIXA &5&l✦"
            );
            e.getPlayer().sendMessage(
                    LegacyComponentSerializer.legacyAmpersand().deserialize(hud.fill(message, e.getPlayer()))
            );
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player victim = e.getEntity();
        hud.addDeath(victim.getUniqueId());
        if (victim.getKiller() != null) {
            hud.addKill(victim.getKiller().getUniqueId());
        }
    }
}