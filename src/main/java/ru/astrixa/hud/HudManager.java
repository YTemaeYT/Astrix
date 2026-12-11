package ru.astrixa.hud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// HUD7 base: resource-pack glyphs are preserved; display content is configurable.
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

    public String fill(String s, Player p) {
        UUID id = p.getUniqueId();
        String rank = plugin.getConfig().getString("placeholders.default-rank", "&7[Игрок]");
        for (String item : plugin.getConfig().getStringList("ranks.permissions")) {
            String[] pair = item.split("\\|", 2);
            if (pair.length == 2 && p.hasPermission(pair[0])) {
                rank = pair[1];
                break;
            }
        }
        return s.replace("{player}", p.getName())
                .replace("{display_name}", p.getDisplayName())
                .replace("{rank}", rank)
                .replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("{max_players}", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("{world}", p.getWorld().getName())
                .replace("{ping}", String.valueOf(p.getPing()))
                .replace("{main}", String.valueOf(economy.get(id, "main")))
                .replace("{credit}", String.valueOf(economy.get(id, "credit")))
                .replace("{kills}", String.valueOf(kills(id)))
                .replace("{deaths}", String.valueOf(deaths(id)))
                .replace("{coin}", AstrixaHUD.COIN)
                .replace("{amethyst}", AstrixaHUD.AMETHYST)
                .replace("{sword}", AstrixaHUD.SWORD)
                .replace("{skull}", AstrixaHUD.SKULL)
                .replace("{crystal}", AstrixaHUD.CRYSTAL);
    }

    private Component legacy(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }

    private void updateActionBar(Player p) {
        if (!plugin.getConfig().getBoolean("actionbar.enabled", true)) {
            p.sendActionBar(Component.empty());
            return;
        }
        String fmt = plugin.getConfig().getString(
                "actionbar.format",
                "{coin} &e{main}  &8|  {amethyst} &d{credit}"
        );
        String background = plugin.getConfig().getBoolean("actionbar.resource-pack-background", true)
                ? AstrixaHUD.BOTTOM_BAR + AstrixaHUD.BACK + AstrixaHUD.FWD : "";
        int offset = Math.max(0, Math.min(80, plugin.getConfig().getInt("actionbar.left-offset", 18)));
        String leftShift = AstrixaHUD.BACK.repeat(offset);
        p.sendActionBar(legacy(background + leftShift + fill(fmt, p)));
    }

    // HUD7 scoreboard background uses the custom font row glyphs E020-E02E.
    static String row(int i) { return Character.toString((char) (0xE020 + i)); }
    static final String PANEL_BACK = Character.toString((char) 0xF003);
    static final String PANEL_PAD = Character.toString((char) 0xF004);

    private void updateScoreboard(Player p) {
        if (!plugin.getConfig().getBoolean("scoreboard.enabled", true)) {
            p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
            return;
        }

        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        String configuredTitle = fill(plugin.getConfig().getString("scoreboard.title", ""), p);
        String title = plugin.getConfig().getBoolean("scoreboard.resource-pack-title", true)
                ? row(0) : configuredTitle;
        Objective obj = board.registerNewObjective("astrixa", "dummy", legacy(title));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        List<String> lines = plugin.getConfig().getStringList("scoreboard.lines");
        int maxLines = Math.min(lines.size(), 14); // 14 rows + optional title glyph
        for (int i = 0; i < maxLines; i++) {
            String line = fill(lines.get(i), p);
            if (plugin.getConfig().getBoolean("scoreboard.resource-pack-rows", true)) {
                line = row(i + 1) + PANEL_BACK + PANEL_PAD + line;
            }
            // Unique invisible suffix allows repeated/blank lines.
            String entry = line + "§" + Integer.toHexString(i % 16);
            obj.getScore(entry).setScore(maxLines - i);
        }
        p.setScoreboard(board);
    }

    private void updateTab(Player p) {
        if (!plugin.getConfig().getBoolean("tab.enabled", true)) {
            p.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty());
            p.playerListName(null);
            return;
        }

        StringBuilder header = new StringBuilder();
        if (plugin.getConfig().getBoolean("tab.banner", true)) {
            header.append(AstrixaHUD.BANNER);
            int n = Math.max(0, Math.min(20, plugin.getConfig().getInt("tab.banner-lines", 5)));
            for (int i = 0; i < n; i++) header.append("\n");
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
        String nameFormat = plugin.getConfig().getString("tab.player-name-format", "&a✦ &f{player}");
        p.playerListName(legacy(fill(nameFormat, p)));
    }
}