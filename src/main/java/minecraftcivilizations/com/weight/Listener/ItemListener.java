package minecraftcivilizations.com.weight.Listener;

import minecraftcivilizations.com.minecraftCivilizationsCore.Item.CustomItem;
import minecraftcivilizations.com.weight.API.WeightAPI;
import minecraftcivilizations.com.weight.Config.WeightConfig;
import minecraftcivilizations.com.weight.Weight;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.logging.Level;

public class ItemListener implements Listener {
    public static final Map<UUID, Map<Material, Integer>> previousInventories = new HashMap<>();

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    checkInventoryChanges(player);
                    addItemLore(event.getItem().getItemStack());
                }
            }.runTaskLater(Weight.getInstance(), 1L);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemPickup(EntityDropItemEvent event) {
        if (event.getEntity() instanceof Player player) {

            new BukkitRunnable() {
                @Override
                public void run() {
                    checkInventoryChanges(player);
                    addItemLore(event.getItemDrop().getItemStack());
                }
            }.runTaskLater(Weight.getInstance(), 1L);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player) {

            ItemStack cursor = event.getCursor();
            ItemStack current = event.getCurrentItem();

            if (cursor == null || current == null) return;
            if(event.getSlotType().equals(InventoryType.SlotType.RESULT)) return;
            if (cursor.getType() == current.getType())  {
                // Prevent default behavior
                event.setCancelled(true);

                mergeItemStacks(current, cursor);

            }

            new BukkitRunnable() {
                @Override
                public void run() {
                    checkInventoryChanges(player);
                    addItemLore(event.getCurrentItem());
                }
            }.runTaskLater(Weight.getInstance(), 1L);
        }
    }

    public void mergeItemStacks(ItemStack first, ItemStack second) {
        if (first == null || second == null) return;
        if (first.getType() != second.getType()) return;
        if (first.getMaxStackSize() == 1) return; // Don't merge unstackables like tools
        addItemLore(first);
        addItemLore(second);
        if(!first.getPersistentDataContainer().getKeys().equals(second.getPersistentDataContainer().getKeys())) return;

        // Clone one to be the result
        int totalAmount = first.getAmount() + second.getAmount();

        // Cap to max stack size
        int maxStack = first.getMaxStackSize();
        if (totalAmount <= maxStack) {
            second.setAmount(0);
        } else {
            second.setAmount(totalAmount - maxStack);
        }

        first.setAmount(Math.min(totalAmount, maxStack));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player) {

            new BukkitRunnable() {
                @Override
                public void run() {
                    checkInventoryChanges(player);
                }
            }.runTaskLater(Weight.getInstance(), 1L);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryDrink(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();

        new BukkitRunnable() {
            @Override
            public void run() {
                checkInventoryChanges(player);
                addItemLore(event.getItem());
            }
        }.runTaskLater(Weight.getInstance(), 1L);
    }

    private void checkInventoryChanges(Player player) {
        UUID playerId = player.getUniqueId();
        Map<Material, Integer> currentInventory = getInventoryContents(player);
        Map<Material, Integer> previousInventory = previousInventories.get(playerId);

        if (previousInventory == null) {
            previousInventories.put(playerId, currentInventory);
            return;
        }

        if (previousInventory.entrySet() != currentInventory.entrySet()) {
            Double playerWeight = null;
            try {
                playerWeight = WeightAPI.calculateWeight(playerId);
            } catch (Exception e) {
                Weight.logger.log(Level.SEVERE, e.getMessage());
            }
            if (playerWeight == null) return;

            if (playerWeight > WeightConfig.getDefaultPlayerWeightConfig().get("WeightBeforeAPersonBecomesHeavilyEncumbered", Double.class)) {
                for (PotionEffectType potionEffectType : PotionEffectType.values()) {
                    if(Weight.shouldUsePotionEffect(WeightConfig.getLightWeightEffectsConfig().get(potionEffectType.getName(), String.class))) {
                        player.removePotionEffect(PotionEffectType.getByName(potionEffectType.getName()));
                    }
                    if(Weight.shouldUsePotionEffect(WeightConfig.getHeavyWeightEffectsConfig().get(potionEffectType.getName(), String.class))) {
                        player.addPotionEffect(PotionEffectType.getByName(potionEffectType.getName()).createEffect(10000000, Integer.parseInt(WeightConfig.getHeavyWeightEffectsConfig().get(potionEffectType.getName(), String.class))));
                    }
                }
            } else if (playerWeight > WeightConfig.getDefaultPlayerWeightConfig().get("WeightBeforeAPersonBecomesLightlyEncumbered", Double.class)) {
                for (PotionEffectType potionEffectType : PotionEffectType.values()) {
                    if(Weight.shouldUsePotionEffect(WeightConfig.getHeavyWeightEffectsConfig().get(potionEffectType.getName(), String.class))) {
                        player.removePotionEffect(PotionEffectType.getByName(potionEffectType.getName()));
                    }
                    if(Weight.shouldUsePotionEffect(WeightConfig.getLightWeightEffectsConfig().get(potionEffectType, String.class))) {
                        player.addPotionEffect(PotionEffectType.getByName(potionEffectType.getName()).createEffect(10000000, Integer.parseInt(WeightConfig.getLightWeightEffectsConfig().get(potionEffectType.getName(), String.class))));
                    }
                }
            } else {
                for (PotionEffectType potionEffectType : PotionEffectType.values()) {
                    if(Weight.shouldUsePotionEffect(WeightConfig.getLightWeightEffectsConfig().get(potionEffectType.getName(), String.class))
                    || Weight.shouldUsePotionEffect(WeightConfig.getHeavyWeightEffectsConfig().get(potionEffectType.getName(), String.class))) {
                        player.removePotionEffect(PotionEffectType.getByName(potionEffectType.getName()));
                    }
                }
            }
            previousInventories.remove(playerId);
            previousInventories.put(playerId, currentInventory);
        }
    }

    private Map<Material, Integer> getInventoryContents(Player player) {
        Map<Material, Integer> contents = new HashMap<>();

        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() != Material.AIR) {
                contents.merge(item.getType(), item.getAmount(), Integer::sum);
            }
        }

        for (ItemStack item : player.getInventory().getArmorContents()) {
            if (item != null && item.getType() != Material.AIR) {
                contents.merge(item.getType(), item.getAmount(), Integer::sum);
            }
        }

        ItemStack offHand = player.getInventory().getItemInOffHand();
        if (offHand != null && offHand.getType() != Material.AIR) {
            contents.merge(offHand.getType(), offHand.getAmount(), Integer::sum);
        }

        return contents;
    }

    @EventHandler
    public void onPlayerQuit(org.bukkit.event.player.PlayerQuitEvent event) {
        previousInventories.remove(event.getPlayer().getUniqueId());
    }

    private void addItemLore(ItemStack itemStack) {
        CustomItem customItem = new CustomItem();
        customItem.setItem(itemStack);
        customItem.reloadItem();
        try {
            customItem.setLore(Weight.getInstance(), List.of(Component.text(itemStack.getAmount() * WeightAPI.getWeightOfItem(itemStack)).color(NamedTextColor.WHITE).decorations(Set.of(TextDecoration.OBFUSCATED, TextDecoration.ITALIC), false)));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
