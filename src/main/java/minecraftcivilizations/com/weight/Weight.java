package minecraftcivilizations.com.weight;

import minecraftcivilizations.com.weight.API.WeightAPI;
import minecraftcivilizations.com.weight.Command.SetDefaultItemWeightCommandCompleter;
import minecraftcivilizations.com.weight.Command.SetDefaultItemWeightCommandExecutor;
import minecraftcivilizations.com.weight.Command.SetItemWeightCommandCompleter;
import minecraftcivilizations.com.weight.Command.SetItemWeightCommandExecutor;
import minecraftcivilizations.com.weight.Config.WeightConfig;
import minecraftcivilizations.com.weight.Listener.ItemListener;
import org.bukkit.Material;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

import java.util.logging.Logger;

public final class Weight extends JavaPlugin {

    @Override
    public void onEnable() {
        logger = this.getLogger();


        WeightConfig.initialize();

        // Plugin startup logic
        this.getServer().getPluginManager().registerEvents(new ItemListener(), this);
        this.getCommand("setitemweight").setExecutor(new SetItemWeightCommandExecutor());
        this.getCommand("setitemweight").setTabCompleter(new SetItemWeightCommandCompleter());
        this.getCommand("setdefaultitemweight").setExecutor(new SetDefaultItemWeightCommandExecutor());
        this.getCommand("setdefaultitemweight").setTabCompleter(new SetDefaultItemWeightCommandCompleter());

        logger.info("Loaded configs... ");
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public static Weight getInstance() {
        return getPlugin(Weight.class);
    }

    public static Logger logger;

    public static boolean isNumeric(String strNum) {
        if (strNum == null) {
            return false;
        }
        try {
            Double.parseDouble(strNum);
            return true;
        } catch (NumberFormatException nfe) {
            return false;
        }
    }


    public static boolean shouldUsePotionEffect(String effect) {
        if (effect == null || effect.isEmpty() || !isNumeric(effect) || effect.equals("off")) {
            return false;
        }
        return !effect.equals("-1");
    }
}
