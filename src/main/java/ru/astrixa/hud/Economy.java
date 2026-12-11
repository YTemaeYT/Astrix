package ru.astrixa.hud;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

// Валюты: main = монеты, credit = аметисты. Хранится в data.yml.
public final class Economy {
    private final JavaPlugin plugin;
    private final File file;
    private YamlConfiguration data;

    public Economy(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data.yml");
        load();
    }

    private void load() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Не удалось создать папку плагина.");
        }
        data = YamlConfiguration.loadConfiguration(file);
    }

    public void save() {
        try {
            data.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Не удалось сохранить data.yml: " + e.getMessage());
        }
    }

    public long get(UUID id, String currency) {
        return data.getLong(id + "." + currency, 0L);
    }

    public void set(UUID id, String currency, long value) {
        data.set(id + "." + currency, Math.max(0L, value));
        save();
    }

    public void add(UUID id, String currency, long value) {
        if (value > 0) set(id, currency, get(id, currency) + value);
    }

    public void remove(UUID id, String currency, long value) {
        if (value > 0) set(id, currency, get(id, currency) - value);
    }

    public static boolean isValid(String currency) {
        return currency.equals("main") || currency.equals("credit");
    }
}