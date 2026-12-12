package ru.magmaworld.cases;

import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class CaseCommand implements CommandExecutor {

    private final MagmaCases plugin;

    public CaseCommand(MagmaCases plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sender.sendMessage(plugin.format("<#FF5500>/mcase set <donate|magmustiki> <gray>- привязать блок под прицелом"));
            sender.sendMessage(plugin.format("<#FF5500>/mcase give <игрок> <donate|magmustiki> <кол-во> <gray>- выдать ключи"));
            sender.sendMessage(plugin.format("<#FF5500>/mcase reload <gray>- перезагрузить конфиг"));
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            sender.sendMessage(plugin.format("<green>Конфиг MagmaCases перезагружен!"));
            return true;
        }

        if (args[0].equalsIgnoreCase("set") && args.length >= 2 && sender instanceof Player player) {
            Block target = player.getTargetBlockExact(5);
            if (target == null) {
                player.sendMessage(plugin.format("<red>Посмотрите на сундук или эндер-сундук в пределах 5 блоков!"));
                return true;
            }
            plugin.getCaseManager().setCaseLocation(args[1].toLowerCase(), target.getLocation());
            player.sendMessage(plugin.format("<green>Точка кейса <white>" + args[1] + " <green>успешно установлена!"));
            return true;
        }

        if (args[0].equalsIgnoreCase("give") && args.length >= 4) {
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage(plugin.format("<red>Игрок не найден в сети!"));
                return true;
            }
            String type = args[2].toLowerCase();
            int amount = Integer.parseInt(args[3]);
            plugin.getCaseManager().addKeys(target.getUniqueId(), type, amount);
            sender.sendMessage(plugin.format("<green>Выдано <white>" + amount + " <green>ключей (<white>" + type + "<green>) игроку <white>" + target.getName()));
            target.sendMessage(plugin.format("<gradient:#9D00FF:#FF2A1F>[MagmaCases]</gradient> <white>Вам начислено <#FF5500>" + amount + " <white>ключей!"));
            return true;
        }

        return true;
    }
}
