package ru.astrixa.hud;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class AstrixaHUD extends JavaPlugin {
    // HUD7 resource-pack glyphs.
    public static final String COIN = "\uE000";
    public static final String AMETHYST = "\uE001";
    public static final String SWORD = "\uE002";
    public static final String SKULL = "\uE003";
    public static final String CRYSTAL = "\uE004";
    public static final String BANNER = "\uE010";
    public static final String BOTTOM_BAR = "\uE011";
    public static final String BACK = "\uF001";
    public static final String FWD = "\uF002";

    private Economy economy;
    private HudManager hud;
    private BukkitTask task;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        economy = new Economy(this);
        hud = new HudManager(this, economy);
        getServer().getPluginManager().registerEvents(new HudListener(this, hud), this);
        getCommand("eco").setExecutor(this::onEco);
        getCommand("profile").setExecutor(this::onProfile);
        getCommand("astrixa").setExecutor(this::onAdmin);
        new ExpansionSystem(this);
        new AdvancedCaseSystem(this);
        scheduleHudTask();
        getLogger().info("AstrixaHUD 7.1 включён");
    }

    private void scheduleHudTask() {
        if (task != null) task.cancel();
        long interval = Math.max(1L, getConfig().getLong("update-interval-ticks", 20L));
        task = Bukkit.getScheduler().runTaskTimer(this, hud::refreshAll, 20L, interval);
    }

    @Override
    public void onDisable() {
        if (task != null) task.cancel();
        if (economy != null) economy.save();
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
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Сумма должна быть положительным числом");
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
        target.sendMessage(ChatColor.GREEN + "Баланс обновлён: " + currency + " = "
                + economy.get(target.getUniqueId(), currency));
        return true;
    }

    private boolean onAdmin(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            scheduleHudTask();
            hud.refreshAll();
            sender.sendMessage(ChatColor.GREEN + "config.yml перезагружен, HUD обновлён");
        } else {
            sender.sendMessage(ChatColor.RED + "Использование: /astrixa reload");
        }
        return true;
    }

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