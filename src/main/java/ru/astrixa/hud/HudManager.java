package ru.astrixa.hud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class HudManager {
    private final AstrixaHUD plugin;
    private final Economy economy;
    private final Map<UUID, Integer> kills = new HashMap<>();
    private final Map<UUID, Integer> deaths = new HashMap<>();

    public HudManager(AstrixaHUD plugin, Economy economy) {
        this.plugin = plugin;
        this.economy = economy;
    }
    public int kills(UUID id) { return kills.getOrDefault(id, 0); }
    public int deaths(UUID id) { return deaths.getOrDefault(id, 0); }
    public void addKill(UUID id) { kills.merge(id, 1, Integer::sum); }
    public void addDeath(UUID id) { deaths.merge(id, 1, Integer::sum); }

    public void refreshAll() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            updateActionBar(p);
            updateScoreboard(p);
            updateTab(p);
        }
    }

    public String fill(String input, Player p) {
        UUID id = p.getUniqueId();
        String rank = plugin.getConfig().getString("placeholders.default-rank", "&7[Игрок]");
        for (String item : plugin.getConfig().getStringList("ranks.permissions")) {
            String[] pair = item.split("\\|", 2);
            if (pair.length == 2 && p.hasPermission(pair[0])) { rank = pair[1]; break; }
        }
        return input.replace("{player}", p.getName())
            .replace("{display_name}", p.getDisplayName())
            .replace("{rank}", rank)
            .replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()))
            .replace("{max_players}", String.valueOf(Bukkit.getMaxPlayers()))
            .replace("{world}", p.getWorld().getName())
            .replace("{ping}", String.valueOf(p.getPing()))
            .replace("{kills}", String.valueOf(kills(id)))
            .replace("{deaths}", String.valueOf(deaths(id)))
            .replace("{main}", String.valueOf(economy.get(id, "main")))
            .replace("{credit}", String.valueOf(economy.get(id, "credit")))
            .replace("{coin}", AstrixaHUD.COIN).replace("{amethyst}", AstrixaHUD.AMETHYST)
            .replace("{sword}", AstrixaHUD.SWORD).replace("{skull}", AstrixaHUD.SKULL)
            .replace("{crystal}", AstrixaHUD.CRYSTAL);
    }

    private Component legacy(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }

    private void updateActionBar(Player p) {
        if (!plugin.getConfig().getBoolean("actionbar.enabled", true)) return;
        String fmt = plugin.getConfig().getString("actionbar.format", "{coin} &e{main}  &8|  {amethyst} &d{credit}");
        String background = plugin.getConfig().getBoolean("actionbar.resource-pack-background", true)
            ? AstrixaHUD.BOTTOM_BAR + AstrixaHUD.BACK + AstrixaHUD.FWD : "";
        int offset = Math.max(0, Math.min(80, plugin.getConfig().getInt("actionbar.left-offset", 18)));
        p.sendActionBar(legacy(background + AstrixaHUD.BACK.repeat(offset) + fill(fmt, p)));
    }

    private void updateScoreboard(Player p) {
        if (!plugin.getConfig().getBoolean("scoreboard.enabled", true)) {
            p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
            return;
        }
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        String title = fill(plugin.getConfig().getString("scoreboard.title", "&a&lПРОФИЛЬ"), p);
        Objective obj = board.registerNewObjective("astrixa", "dummy", legacy(title));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);
        java.util.List<String> lines = plugin.getConfig().getStringList("scoreboard.lines");
        int score = lines.size();
        for (int i = 0; i < lines.size(); i++) {
            String line = fill(lines.get(i), p);
            if (plugin.getConfig().getBoolean("scoreboard.resource-pack-background", false))
                line = Character.toString((char)(0xE021 + Math.min(i, 13))) + AstrixaHUD.PANEL_BACK + AstrixaHUD.PANEL_PAD + line;
            String entry = line + "§" + Integer.toHexString(i % 16);
            obj.getScore(entry).setScore(score--);
        }
        p.setScoreboard(board);
    }

    private void updateTab(Player p) {
        if (!plugin.getConfig().getBoolean("tab.enabled", true)) return;
        StringBuilder header = new StringBuilder();
        if (plugin.getConfig().getBoolean("tab.banner", false)) {
            header.append(AstrixaHUD.BANNER);
            for (int i = 0; i < plugin.getConfig().getInt("tab.banner-lines", 5); i++) header.append("\n");
        }
        for (String line : plugin.getConfig().getStringList("tab.header")) {
            if (header.length() > 0) header.append("\n");
            header.append(fill(line, p));
        }
        StringBuilder footer = new StringBuilder();
        for (String line : plugin.getConfig().getStringList("tab.footer")) {
            if (footer.length() > 0) footer.append("\n");
            footer.append(fill(line, p));
        }
        p.sendPlayerListHeaderAndFooter(legacy(header.toString()), legacy(footer.toString()));
        p.playerListName(legacy(fill(plugin.getConfig().getString("tab.player-name-format", "&a✦ &f{player}"), p)));
    }
}