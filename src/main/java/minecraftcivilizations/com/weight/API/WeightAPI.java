package minecraftcivilizations.com.weight.API;

import com.google.gson.reflect.TypeToken;
import minecraftcivilizations.com.weight.Config.WeightConfig;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BundleMeta;

import java.util.UUID;
import java.util.logging.Level;

public final class WeightAPI {


    /**
     * This function calculates, weight, it returns null if the user is not in the system (an error has occurred)
     *
     * @param uuid {@link UUID}
     * @return {@link Double}
     *
     */

    public static Double calculateWeight(UUID uuid) throws Exception {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) throw new Exception("User doesn't exist");
        if (!player.isOnline()) throw new Exception("User is not online");
        Inventory inventory = player.getInventory();
        if (inventory.isEmpty()) return 0D;
        double total = 0;
        for (ItemStack item : inventory.getContents()) {
            if (item != null && item.getType() != Material.AIR){
                total += getWeightOfItem(item);
            }
        }
        return total;
    }


    /**
     * Gets the weight of an item by material, if it isn't specifically specified, returns the default variable.
     * The default variable can be set in the defaultItemWeight.properties file
     *
     * @param item {@link ItemStack}
     * @return {@link Integer}
     */
    public static double getWeightOfItem(ItemStack item) throws Exception {
        if (item == null) throw new Exception("ItemStack is null");
        if (item.getItemMeta() instanceof BundleMeta meta) {
            double total = 0;
            for (ItemStack stack : meta.getItems()) {
                total += stack.getAmount() * WeightConfig.getItemWeightConfig().get(stack.getType(), Double.class);
            }
            total *= WeightConfig.getBundleMultiplier().get("BundleMultiplier", Double.class);
            total += WeightConfig.getItemWeightConfig().get(item.getType(), Double.class);
            return total;
        }
        return WeightConfig.getItemWeightConfig().get(item.getType(), Double.class);
    }
}
