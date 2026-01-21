package me.colonelneon.plotProtection.Manager.GUI;

import me.colonelneon.plotProtection.PlotProtection;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;

public class GUIManager implements InventoryHolder {
    private HashMap<Integer, ItemStack> claimGUIItems;
    private HashMap<Integer, ItemStack> declaimGUIItems;
    private HashMap<Integer, ItemStack> defaultGUIItems;
    private final Inventory defaultGUI;
    private final Inventory claimGUI;
    private final Inventory declaimGUI;
    public final NamespacedKey gui_type;
    public final NamespacedKey action_type;
    private final PlotProtection plugin;

    public GUIManager(PlotProtection plugin) {
        this.defaultGUI = plugin.getServer().createInventory(this, 9, Component.text("Plot Protection > Main Menu"));
        this.claimGUI = plugin.getServer().createInventory(this, 9, "Plot Protection > New Plot");
        this.declaimGUI = plugin.getServer().createInventory(this, 18, "Plot Protection > Remove Plot");
        this.gui_type = new NamespacedKey(plugin, "gui_type");
        this.action_type = new NamespacedKey(plugin, "action_type");
        this.plugin = plugin;

        claimGUIItems = new HashMap<>();
        declaimGUIItems = new HashMap<>();
        defaultGUIItems = new HashMap<>();



        initialiseItemHashMaps();

        setupDefaultGUI();
        setupClaimGUI();
        setupDeclaimGUI();
    }

    @Override
    public @NotNull Inventory getInventory() {
        return this.defaultGUI;
    }
    public @NotNull Inventory getDeclaimGUI() {
        return this.declaimGUI;
    }
    public @NotNull Inventory getClaimGUI() {
        return this.claimGUI;
    }

    private void setupDefaultGUI() {

    }
    private void setupClaimGUI() {
        for (int i = 0; i < claimGUI.getSize(); i++) {
            this.claimGUI.setItem(i, claimGUIItems.get(i));
        }

    }
    private void setupDeclaimGUI() {
        this.declaimGUI.setItem(4, new ItemStack(Material.ACACIA_LOG, 1));
    }

    private void initialiseItemHashMaps() {
        ItemStack cancelButton = newButton(Material.RED_DYE, "Cancel", NamedTextColor.RED, "", "", "", "cancelButton");

        // Default GUI Items

        // Claim GUI Buttons
        ItemStack pos1Button = newButton(Material.COMPASS, "Set the first corner", NamedTextColor.RED, "Right click to set the position of the corner.", "Sneak + Right click to cancel.", "claimGUI", "pos1Button");
        ItemStack pos2Button = newButton(Material.COMPASS, "Set the second corner", NamedTextColor.RED, "Right click to set the position of the corner.", "Sneak + Right click to cancel.", "claimGUI", "pos2Button");
        ItemStack confirmButton = newButton(Material.REDSTONE_BLOCK, "Confirm plot creation", NamedTextColor.RED, "Click this to confirm claim creation.", "Both positions must be set to confirm creation.", "claimGUI", "confirmButton");

//        ItemStack pos1ButtonConfirmed = newButton(Material.GREEN_STAINED_GLASS, "First corner confirmed", NamedTextColor.GREEN, "Right click to re-set the position of the corner.", "Sneak + Right click to cancel", "claimGUI", "pos1Button");
//        ItemStack pos2ButtonConfirmed = newButton(Material.GREEN_STAINED_GLASS, "Second corner confirmed", NamedTextColor.GREEN, "Right click to re-set the position of the corner.", "Sneak + Right click to cancel", "claimGUI", "pos2Button");


        claimGUIItems.put(3, pos1Button);
        claimGUIItems.put(5, pos2Button);
        claimGUIItems.put(8, cancelButton);
        claimGUIItems.put(0, confirmButton);

        // Declaim GUI Items

    }


    public ItemStack newButton(Material buttonMaterial, String buttonName, NamedTextColor buttonNameColor, String lorePrimaryString, String loreSecondaryString, String guiTypeString, String actionTypeString) {
        ItemStack stack = new ItemStack(buttonMaterial, 1);
        stack.editMeta(meta -> {
            meta.itemName(Component.text(buttonName, buttonNameColor));

            if (!lorePrimaryString.isBlank()) {
                if (!loreSecondaryString.isBlank()) {
                    meta.lore(List.of(
                            Component.text(lorePrimaryString).color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                            Component.text(loreSecondaryString).color(NamedTextColor.DARK_GRAY)
                    ));
                }
                else {
                    meta.lore(List.of(
                            Component.text(lorePrimaryString).color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)
                    ));
                }

            }

        });
        stack.editPersistentDataContainer(container -> {
            if (!guiTypeString.isBlank()) {
                container.set(gui_type, PersistentDataType.STRING, guiTypeString);
            }
            if (actionTypeString.isBlank()) {
                Bukkit.getLogger().severe("INVALID GUI BUTTON ENTRY - NO ACTION ASSIGNED");
                plugin.disablePlugin();
            }
            container.set(action_type, PersistentDataType.STRING, actionTypeString);
        });
        return stack;
    }
}
