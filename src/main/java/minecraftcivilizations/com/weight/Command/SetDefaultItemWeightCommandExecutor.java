package minecraftcivilizations.com.weight.Command;

import minecraftcivilizations.com.weight.Config.WeightConfig;
import minecraftcivilizations.com.weight.Weight;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class SetDefaultItemWeightCommandExecutor implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if (!commandSender.isOp()) {
            commandSender.sendMessage(Component.text().content("You do not have permission to use this command."));
            return false;
        }
        if (strings.length != 1) {
            commandSender.sendMessage(Component.text().content("Usage: /setdefaultitemweight <real number>"));
            return false;
        }
        WeightConfig.getDefaultItemWeightConfig().set("defaultItemWeight", Double.parseDouble(strings[0]));
        WeightConfig.getDefaultItemWeightConfig().save();
        return true;
    }
}
