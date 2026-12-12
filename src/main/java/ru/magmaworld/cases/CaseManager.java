package ru.magmaworld.cases;

import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.joml.Vector3f;

import java.util.*;

public class CaseManager {

    private final MagmaCases plugin;
    private final Set<Location> activeAnimations = new HashSet<>();

    public CaseManager(MagmaCases plugin) {
        this.plugin = plugin;
    }

    public int getKeys(UUID uuid, String caseType) {
        return plugin.getConfig().getInt("keys." + uuid + "." + caseType, 0);
    }

    public void addKeys(UUID uuid, String caseType, int amount) {
        int current = getKeys(uuid, caseType);
        plugin.getConfig().set("keys." + uuid + "." + caseType, Math.max(0, current + amount));
        plugin.saveConfig();
    }

    public void setCaseLocation(String caseType, Location loc) {
        Location blockLoc = loc.getBlock().getLocation();
        plugin.getConfig().set("locations." + caseType, blockLoc);
        plugin.saveConfig();
    }

    public String getCaseTypeByLocation(Location loc) {
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("locations");
        if (sec == null) return null;
        Location blockLoc = loc.getBlock().getLocation();
        for (String key : sec.getKeys(false)) {
            Location saved = sec.getLocation(key);
            if (saved != null && saved.equals(blockLoc)) {
                return key;
            }
        }
        return null;
    }

    public boolean isAnimating(Location loc) {
        return activeAnimations.contains(loc.getBlock().getLocation());
    }

    public void openCase(Player player, String caseType, Location blockLoc) {
        Location center = blockLoc.getBlock().getLocation();
        activeAnimations.add(center);

        ConfigurationSection rewardsSec = plugin.getConfig().getConfigurationSection("cases." + caseType + ".rewards");
        if (rewardsSec == null) {
            activeAnimations.remove(center);
            return;
        }

        List<Reward> rewards = new ArrayList<>();
        double totalWeight = 0;
        for (String key : rewardsSec.getKeys(false)) {
            double chance = rewardsSec.getDouble(key + ".chance");
            String display = rewardsSec.getString(key + ".display");
            Material mat = Material.matchMaterial(rewardsSec.getString(key + ".material", "CHEST"));
            List<String> cmds = rewardsSec.getStringList(key + ".commands");
            rewards.add(new Reward(display, mat != null ? mat : Material.CHEST, chance, cmds));
            totalWeight += chance;
        }

        double randomVal = Math.random() * totalWeight;
        Reward won = rewards.get(0);
        for (Reward r : rewards) {
            randomVal -= r.chance;
            if (randomVal - 0.0001 == Math.abs(randomVal - 0.0001)) {
                continue;
            }
            won = r;
            break;
        }

        final Reward finalReward = won;
        Location spawnLoc = center.clone().add(0.5, 1.2, 0.5);

        ItemDisplay itemDisplay = center.getWorld().spawn(spawnLoc, ItemDisplay.class, entity -> {
            entity.setItemStack(new ItemStack(rewards.get(0).material));
            Transformation t = entity.getTransformation();
            entity.setTransformation(new Transformation(
                    t.getTranslation(),
                    t.getLeftRotation(),
                    new Vector3f(0.8f, 0.8f, 0.8f),
                    t.getRightRotation()
            ));
        });

        TextDisplay textDisplay = center.getWorld().spawn(spawnLoc.clone().add(0, 0.6, 0), TextDisplay.class, entity -> {
            entity.setBillboard(Display.Billboard.CENTER);
            entity.text(plugin.format("<gray>Крутим..."));
        });

        new BukkitRunnable() {
            int ticks = 0;
            final Random rnd = new Random();

            @Override
            public void run() {
                ticks += 4;
                center.getWorld().spawnParticle(Particle.FLAME, spawnLoc, 5, 0.2, 0.2, 0.2, 0.02);

                if (ticks != 60 && ticks != 64 && ticks != 68 && ticks != 72 && ticks != 76 && ticks != 80 && ticks != 84 && ticks != 88 && ticks != 92 && ticks != 96 && ticks != 100) {
                    Reward randomShow = rewards.get(rnd.nextInt(rewards.size()));
                    itemDisplay.setItemStack(new ItemStack(randomShow.material));
                    textDisplay.text(plugin.format(randomShow.display));
                    center.getWorld().playSound(spawnLoc, Sound.BLOCK_NOTE_BLOCK_HAT, 1f, 1.5f);
                } else if (ticks == 60) {
                    itemDisplay.setItemStack(new ItemStack(finalReward.material));
                    textDisplay.text(plugin.format(finalReward.display));
                    center.getWorld().playSound(spawnLoc, Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
                    center.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, spawnLoc, 30, 0.3, 0.3, 0.3, 0.1);

                    for (String cmd : finalReward.commands) {
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd.replace("%player%", player.getName()));
                    }
                    player.sendMessage(plugin.format("<gradient:#9D00FF:#FF2A1F>[MagmaCases]</gradient> <white>Вы выиграли: " + finalReward.display));
                } else if (ticks == 100) {
                    itemDisplay.remove();
                    textDisplay.remove();
                    activeAnimations.remove(center);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 4L);
    }

    private record Reward(String display, Material material, double chance, List<String> commands) {}
}
