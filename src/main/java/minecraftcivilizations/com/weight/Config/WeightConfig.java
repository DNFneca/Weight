package minecraftcivilizations.com.weight.Config;

import lombok.Getter;
import minecraftcivilizations.com.minecraftCivilizationsCore.Config.ConfigFile;
import minecraftcivilizations.com.minecraftCivilizationsCore.Options.Pair;
import minecraftcivilizations.com.weight.API.WeightAPI;
import minecraftcivilizations.com.weight.Weight;
import org.bukkit.Material;
import org.bukkit.potion.PotionEffectType;

public class WeightConfig {
    @Getter
    private static ConfigFile itemWeightConfig;
    @Getter
    private static ConfigFile defaultItemWeightConfig;
    @Getter
    private static ConfigFile defaultPlayerWeightConfig;
    @Getter
    private static ConfigFile lightWeightEffectsConfig;
    @Getter
    private static ConfigFile heavyWeightEffectsConfig;
    @Getter
    private static ConfigFile bundleMultiplier;

    public static void initialize() {
        defaultItemWeightConfig = new ConfigFile(Weight.getInstance(), "defaultItemWeight", null, fields -> {
            fields.add(new Pair<>("DefaultItemWeight", 1D));
            fields.add(new Pair<>("DefaultItemGroupWeight", 1D));
        });

        bundleMultiplier = new ConfigFile(Weight.getInstance(), "bundleMultiplier", null, fields -> {
            fields.add(new Pair<>("BundleMultiplier", 1D));
        });

        itemWeightConfig = new ConfigFile(Weight.getInstance(), "itemWeight", "Put the weight of an item by material", fields -> {
            for (Material material : Material.values()) {
                fields.add(new Pair<>(material, 1D));
            }
        });

        defaultPlayerWeightConfig = new ConfigFile(Weight.getInstance(), "defaultPlayerWeight", null, fields -> {
            fields.add(new Pair<>("WeightBeforeAPersonBecomesLightlyEncumbered", 1000D));
            fields.add(new Pair<>("WeightBeforeAPersonBecomesHeavilyEncumbered", 3000D));
        });

        heavyWeightEffectsConfig = new ConfigFile(Weight.getInstance(), "heavyWeightEffects", """
                Put the effect strength, or if you don't want to use the effect, you can either:\s
                1. Specify the effect strength as -1
                2. Just set the effect to "off" (SLOWNESS: off) (caps do not matter)""", fields -> {
            for (PotionEffectType potionEffectType : PotionEffectType.values()) {
                fields.add(new Pair<>(potionEffectType.getName(), "off"));
            }
        }); // test

        lightWeightEffectsConfig = new ConfigFile(Weight.getInstance(), "lightWeightEffects", """
                Put the effect strength, or if you don't want to use the effect, you can either:\s
                1. Specify the effect strength as -1
                2. Just set the effect to "off" (SLOWNESS: off) (caps do not matter)""", fields -> {
            for (PotionEffectType potionEffectType : PotionEffectType.values()) {
                fields.add(new Pair<>(potionEffectType.getName(), "off"));
            }
        });

        Weight.logger.info("Loading configs...");
    }
}
