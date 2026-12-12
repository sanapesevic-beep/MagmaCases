package ru.magmaworld.cases;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class CaseListener implements Listener {

    private final MagmaCases plugin;

    public CaseListener(MagmaCases plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null) return;

        String caseType = plugin.getCaseManager().getCaseTypeByLocation(block.getLocation());
        if (caseType == null) return;

        event.setCancelled(true);
        Player player = event.getPlayer();

        if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            openPreviewMenu(player, caseType);
            return;
        }

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (plugin.getCaseManager().isAnimating(block.getLocation())) {
                player.sendMessage(plugin.format("<red>Подождите, кейс сейчас открывается!"));
                return;
            }

            int keys = plugin.getCaseManager().getKeys(player.getUniqueId(), caseType);
            if (keys <= 0) {
                player.sendMessage(plugin.format("<red>У вас нет ключей! Купить можно на сайте или в /shop"));
                return;
            }

            plugin.getCaseManager().addKeys(player.getUniqueId(), caseType, -1);
            plugin.getCaseManager().openCase(player, caseType, block.getLocation());
        }
    }

    private void openPreviewMenu(Player player, String caseType) {
        String title = plugin.getConfig().getString("cases." + caseType + ".title", "Кейс");
        ConfigurationSection rewards = plugin.getConfig().getConfigurationSection("cases." + caseType + ".rewards");
        int count = rewards != null ? rewards.getKeys(false).size() : 0;
        int size = count > 14 ? 45 : (count > 7 ? 36 : 27);

        Inventory inv = Bukkit.createInventory(null, size, plugin.format(title));

        if (rewards != null) {
            int[] slots = {
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                38, 39, 40
            };
            int index = 0;
            for (String key : rewards.getKeys(false)) {
                if (index >= slots.length) break;
                Material mat = Material.matchMaterial(rewards.getString(key + ".material", "CHEST"));
                ItemStack item = new ItemStack(mat != null ? mat : Material.CHEST);
                ItemMeta meta = item.getItemMeta();
                meta.displayName(plugin.format(rewards.getString(key + ".display")));
                double chance = rewards.getDouble(key + ".chance");
                meta.lore(List.of(plugin.format("<gray>Шанс выпадения: <#FF5500>" + chance + "%")));
                item.setItemMeta(meta);
                inv.setItem(slots[index++], item);
            }
        }
        player.openInventory(inv);
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        if (event.getView().title().toString().contains("Кейс") || event.getView().title().toString().contains("Магмустиками")) {
            event.setCancelled(true);
        }
    }
}
