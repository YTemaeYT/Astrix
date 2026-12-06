package ru.astrixa.hud;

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
        e.getPlayer().sendMessage("§5§l✦ §fДобро пожаловать на §5ASTRIXA §5§l✦");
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