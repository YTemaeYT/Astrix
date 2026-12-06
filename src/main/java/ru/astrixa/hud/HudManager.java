package ru.astrixa.hud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// Скорборд, таб и action bar в стиле фото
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

    // Нижняя строка: монеты | аметисты
    private void updateActionBar(Player p) {
        // полоса из пака, затем сдвиг назад и текст поверх неё
        p.sendActionBar(
                net.kyori.adventure.text.Component.text(
                        AstrixaHUD.BOTTOM_BAR + AstrixaHUD.BACK + AstrixaHUD.FWD
                        + ChatColor.YELLOW + AstrixaHUD.COIN + " " + economy.get(p.getUniqueId(), "main")
                        + ChatColor.DARK_GRAY + "  |  "
                        + ChatColor.LIGHT_PURPLE + AstrixaHUD.AMETHYST + " " + economy.get(p.getUniqueId(), "credit")));
    }

    // Строки панели: полоски пака (E020..E02E), текст поверх через сдвиг назад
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
            "  ",
            "   ",
            ChatColor.GREEN + "astrixa.mcsh.gg",
            "    ",
        };
        for (int r = 0; r < lines.length; r++) {
            // полоска строки -> сдвиг назад -> небольшой отступ -> текст
            String entry = row(r + 1) + PANEL_BACK + PANEL_PAD + lines[r];
            obj.getScore(entry).setScore(lines.length - r);
        }
        p.setScoreboard(board);
    }

    // Таб: шапка с онлайном и аметистами, подвал с адресом
    private void updateTab(Player p) {
        int online = Bukkit.getOnlinePlayers().size();
        Component header = Component.empty()
                .append(Component.text(AstrixaHUD.BANNER, NamedTextColor.WHITE))
                .append(Component.newline())
                .append(Component.text(AstrixaHUD.CRYSTAL + " ", NamedTextColor.GREEN))
                .append(Component.text("ASTRIXA", NamedTextColor.LIGHT_PURPLE).decorate(TextDecoration.BOLD))
                .append(Component.text(" " + AstrixaHUD.CRYSTAL, NamedTextColor.GREEN))
                .append(Component.newline())
                .append(Component.text("── АНАРХИЯ #1 ──", NamedTextColor.DARK_PURPLE))
                .append(Component.newline())
                .append(Component.text("Онлайн: ", NamedTextColor.WHITE))
                .append(Component.text(online, NamedTextColor.LIGHT_PURPLE))
                .append(Component.text(" | ", NamedTextColor.DARK_GRAY))
                .append(Component.text(AstrixaHUD.AMETHYST + " " + economy.get(p.getUniqueId(), "credit"), NamedTextColor.LIGHT_PURPLE));
        Component footer = Component.empty()
                .append(Component.text("✦ ДОБРО ПОЖАЛОВАТЬ ✦", NamedTextColor.GREEN).decorate(TextDecoration.BOLD))
                .append(Component.newline())
                .append(Component.text("astrixa.mcsh.gg", NamedTextColor.GREEN));
        p.sendPlayerListHeaderAndFooter(header, footer);
        p.playerListName(Component.text("✦ ", NamedTextColor.GREEN).append(Component.text(p.getName(), NamedTextColor.WHITE)));
    }
}