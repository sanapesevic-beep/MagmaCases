package ru.magmaworld.cases;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.plugin.java.JavaPlugin;

public class MagmaCases extends JavaPlugin {

    private static MagmaCases instance;
    private CaseManager caseManager;
    private final MiniMessage mm = MiniMessage.miniMessage();

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        this.caseManager = new CaseManager(this);

        getCommand("mcase").setExecutor(new CaseCommand(this));
        getServer().getPluginManager().registerEvents(new CaseListener(this), this);
        getLogger().info("MagmaCases успешно загружен!");
    }

    @Override
    public void onDisable() {
        saveConfig();
    }

    public static MagmaCases getInstance() {
        return instance;
    }

    public CaseManager getCaseManager() {
        return caseManager;
    }

    public Component format(String text) {
        return mm.deserialize(text);
    }
}
