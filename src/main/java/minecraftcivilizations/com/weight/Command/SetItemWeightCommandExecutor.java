package minecraftcivilizations.com.weight.Command;

import minecraftcivilizations.com.weight.Config.WeightConfig;
import minecraftcivilizations.com.weight.Weight;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public class SetItemWeightCommandExecutor implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if (!commandSender.isOp()) {
            commandSender.sendMessage(Component.text().content("You do not have permission to use this command."));
            return false;
        }
        if (strings.length != 2 || Material.getMaterial(strings[0]) == null || !Weight.isNumeric(strings[1])) {
            commandSender.sendMessage(Component.text().color(NamedTextColor.RED).content("Usage: /setitemweight <material> weight"));
            return false;
        }
        WeightConfig.getItemWeightConfig().set(strings[0], Double.parseDouble(strings[1]));
        WeightConfig.getItemWeightConfig().save();
        return true;
    }
}
