package ru.astrixa.hud;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class AstrixaHUD extends JavaPlugin {

    // Символы шрифта из ресурспака (astrixa_resourcepack5)
    public static final String COIN = "\uE000";
    public static final String AMETHYST = "\uE001";
    public static final String SWORD = "\uE002";
    public static final String SKULL = "\uE003";
    public static final String CRYSTAL = "\uE004";
    // Картинки из ресурспака (ui/): баннер и нижняя полоса
    public static final String BANNER = "\uE010";
    public static final String BOTTOM_BAR = "\uE011";
    // Отрицательный пробел: возврат назад, чтобы текст лёг поверх полосы
    public static final String BACK = "\uF001";
    // Сдвиг вперёд: ставит текст по центру полосы
    public static final String FWD = "\uF002";

    private Economy economy;
    private HudManager hud;
    private BukkitTask task;

    @Override
    public void onEnable() {
        economy = new Economy(this);
        hud = new HudManager(this, economy);
        getServer().getPluginManager().registerEvents(new HudListener(this, hud), this);
        getCommand("eco").setExecutor(this::onEco);
        getCommand("profile").setExecutor(this::onProfile);
        task = Bukkit.getScheduler().runTaskTimer(this, hud::refreshAll, 20L, 20L);
        getLogger().info("AstrixaHUD 3.0 включён");
    }

    @Override
    public void onDisable() {
        if (task != null) task.cancel();
        economy.save();
    }

    public Economy economy() { return economy; }
    public HudManager hud() { return hud; }

    // /eco add|remove|set|balance <main|credit> <ник> [сумма]
    private boolean onEco(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(ChatColor.RED + "Использование: /eco <add|remove|set|balance> <main|credit> <ник> [сумма]");
            return true;
        }
        String action = args[0].toLowerCase();
        String currency = args[1].toLowerCase();
        if (!Economy.isValid(currency)) {
            sender.sendMessage(ChatColor.RED + "Валюта: main (монеты) или credit (аметисты)");
            return true;
        }
        Player target = Bukkit.getPlayerExact(args[2]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Игрок " + args[2] + " не в сети");
            return true;
        }
        if (action.equals("balance")) {
            sender.sendMessage(ChatColor.GREEN + target.getName() + ": " + currency + " = " + economy.get(target.getUniqueId(), currency));
            return true;
        }
        if (args.length < 4) {
            sender.sendMessage(ChatColor.RED + "Укажите сумму");
            return true;
        }
        long amount;
        try {
            amount = Long.parseLong(args[3]);
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Сумма должна быть числом");
            return true;
        }
        switch (action) {
            case "add" -> economy.add(target.getUniqueId(), currency, amount);
            case "remove" -> economy.remove(target.getUniqueId(), currency, amount);
            case "set" -> economy.set(target.getUniqueId(), currency, amount);
            default -> {
                sender.sendMessage(ChatColor.RED + "Действие: add, remove, set, balance");
                return true;
            }
        }
        sender.sendMessage(ChatColor.GREEN + "Готово: " + target.getName() + " " + currency + " = "
                + economy.get(target.getUniqueId(), currency));
        target.sendMessage(ChatColor.GREEN + "Баланс обновлён: " + currency + " = " + economy.get(target.getUniqueId(), currency));
        return true;
    }

    // /profile — блок ПРОФИЛЬ в чате
    private boolean onProfile(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("Только для игроков");
            return true;
        }
        p.sendMessage(ChatColor.GREEN + "ПРОФИЛЬ");
        p.sendMessage(ChatColor.GREEN + "✦ " + ChatColor.WHITE + "Ник: " + p.getName());
        p.sendMessage(ChatColor.GREEN + "✦ " + ChatColor.WHITE + "Ранг: " + ChatColor.GRAY + "[Игрок]");
        p.sendMessage(ChatColor.LIGHT_PURPLE + AMETHYST + " Аметисты: " + economy.get(p.getUniqueId(), "credit"));
        p.sendMessage(ChatColor.YELLOW + COIN + " Монеты: " + economy.get(p.getUniqueId(), "main"));
        p.sendMessage(ChatColor.GREEN + "СТАТИСТИКА");
        p.sendMessage(ChatColor.GRAY + SWORD + " Убийства: " + hud.kills(p.getUniqueId()));
        p.sendMessage(ChatColor.GRAY + SKULL + " Смерти: " + hud.deaths(p.getUniqueId()));
        return true;
    }
}