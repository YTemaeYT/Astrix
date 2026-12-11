package ru.astrixa.hud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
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

    private String fill(String s, Player p) {
        UUID id = p.getUniqueId();
        return s.replace("{player}", p.getName())
                .replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("{main}", String.valueOf(economy.get(id, "main")))
                .replace("{credit}", String.valueOf(economy.get(id, "credit")))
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
        String fmt = plugin.getConfig().getString("actionbar.format", "{coin} &e{main}  &8|  {amethyst} &d{credit}");
        p.sendActionBar(legacy(AstrixaHUD.BOTTOM_BAR + AstrixaHUD.BACK + AstrixaHUD.FWD + fill(fmt, p)));
    }

    static String row(int i) { return Character.toString((char) (0xE020 + i)); }
    static final String PANEL_BACK = Character.toString((char) 0xF003);
    static final String PANEL_PAD = Character.toString((char) 0xF004);

    private void updateScoreboard(Player p) {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        UUID id = p.getUniqueId();
        Objective obj = board.registerNewObjective("astrixa", "dummy", row(0));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        String[] lines = {
            ChatColor.GREEN + "ПРОФИЛЬ",
            ChatColor.GREEN + "✦ " + ChatColor.WHITE + "Ник: " + p.getName(),
            ChatColor.GREEN + "✦ " + ChatColor.WHITE + "Ранг: " + ChatColor.GRAY + "[Игрок]",
            ChatColor.GREEN + "✦ " + ChatColor.WHITE + "Экономика:",
            ChatColor.LIGHT_PURPLE + AstrixaHUD.AMETHYST + " Аметисты: " + ChatColor.LIGHT_PURPLE + economy.get(id, "credit"),
            ChatColor.YELLOW + AstrixaHUD.COIN + " Монеты: " + ChatColor.YELLOW + economy.get(id, "main"),
            " ",
            ChatColor.GREEN + "СТАТИСТИКА",
            ChatColor.GRAY + AstrixaHUD.SWORD + " Убийства: " + ChatColor.LIGHT_PURPLE + kills(id),
            ChatColor.GRAY + AstrixaHUD.SKULL + " Смерти: " + ChatColor.LIGHT_PURPLE + deaths(id),
            "  ", "   ", ChatColor.GREEN + "astrixa.mcsh.gg", "    "
        };
        for (int r = 0; r < lines.length; r++) {
            String entry = row(r + 1) + PANEL_BACK + PANEL_PAD + lines[r];
            obj.getScore(entry).setScore(lines.length - r);
        }
        p.setScoreboard(board);
    }

    private void updateTab(Player p) {
        StringBuilder header = new StringBuilder();
        if (plugin.getConfig().getBoolean("tab.banner", true)) {
            header.append(AstrixaHUD.BANNER);
            int n = plugin.getConfig().getInt("tab.banner-lines", 5);
            for (int i = 0; i < n; i++) header.append("\n");
        }
        for (String line : plugin.getConfig().getStringList("tab.header")) header.append(fill(line, p)).append("\n");
        StringBuilder footer = new StringBuilder();
        for (String line : plugin.getConfig().getStringList("tab.footer")) footer.append(fill(line, p)).append("\n");
        p.sendPlayerListHeaderAndFooter(legacy(header.toString()), legacy(footer.toString()));
        p.playerListName(legacy("&a✦ &f" + p.getName()));
    }
}