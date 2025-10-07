package minecraftcivilizations.com.weight.Command;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SetItemWeightCommandCompleter implements TabCompleter {

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (!sender.isOp()) return completions;

        if (args.length == 1) {
            // First argument: material names
            String input = args[0].toLowerCase();

            // Get all material names and filter by input
            for (Material material : Material.values()) {
                String materialName = material.name().toLowerCase();
                if (materialName.startsWith(input)) {
                    completions.add(material.name());
                }
            }

            // Sort completions alphabetically
            completions.sort(String.CASE_INSENSITIVE_ORDER);

        } else if (args.length == 2) {
            // Second argument: weight suggestions
            String input = args[1].toLowerCase();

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

    // Alternative version with more specific material filtering
    // You can replace the material completion section with this if you want to filter by item types
    private List<String> getFilteredMaterials(String input) {
        List<String> materials = new ArrayList<>();

        for (Material material : Material.values()) {
            // Only include materials that are items (not blocks like AIR, BARRIER, etc.)
            if (material.isItem()) {
                String materialName = material.name().toLowerCase();
                if (materialName.startsWith(input.toLowerCase())) {
                    materials.add(material.name());
                }
            }
        }

        return materials;
    }
}
