package minecraftcivilizations.com.weight.Command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SetDefaultItemWeightCommandCompleter implements TabCompleter {
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        List<String> completions = new ArrayList<>();
        if (!commandSender.isOp()) return completions;
        if (args.length == 1) {
            // Second argument: weight suggestions
            String input = args[0].toLowerCase();

            // Common weight values as suggestions
            List<String> weightSuggestions = Arrays.asList(
                    "0.1", "0.5", "1.0", "2.0", "5.0", "10.0", "25.0", "50.0", "100.0"
            );

            // Filter weight suggestions based on input
            for (String weight : weightSuggestions) {
                if (weight.startsWith(input)) {
                    completions.add(weight);
                }
            }

            // If input is numeric, also suggest the input itself
            try {
                Double.parseDouble(input);
                if (!completions.contains(input)) {
                    completions.add(input);
                }
            } catch (NumberFormatException ignored) {
                // Input is not a number, continue with suggestions
            }
        }
        return completions;
    }
}
