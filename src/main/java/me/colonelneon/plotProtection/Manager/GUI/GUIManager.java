package me.colonelneon.plotProtection.Manager.GUI;

import me.colonelneon.plotProtection.PlotProtection;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class GUIManager {

    public static final String GUI_CLAIM = "claimGUI";

    public static final String ACTION_POS1 = "pos1Button";
    public static final String ACTION_POS2 = "pos2Button";
    public static final String ACTION_CONFIRM = "confirmButton";
    public static final String ACTION_CANCEL = "cancelButton";

    public static final int SLOT_POS1 = 3;
    public static final int SLOT_CONFIRM = 4;
    public static final int SLOT_POS2 = 5;
    public static final int SLOT_CANCEL = 8;

    public static final Component TITLE_CLAIM = Component.text("Plot Protection > New Plot");

    public final NamespacedKey gui_type;
    public final NamespacedKey action_type;

    private final PlotProtection plugin;

    public GUIManager(PlotProtection plugin) {
        this.plugin = plugin;
        this.gui_type = new NamespacedKey(plugin, "gui_type");
        this.action_type = new NamespacedKey(plugin, "action_type");
    }

    public Inventory createClaimGUI(Player player) {
        Inventory inv = Bukkit.createInventory(new GuiHolder(GUI_CLAIM), 9, TITLE_CLAIM);
        renderClaimGUI(player, inv);
        return inv;
    }

    public void renderClaimGUI(Player player, Inventory inv) {
        boolean hasPos1 = GUIListener.hasPos1(player);
        boolean hasPos2 = GUIListener.hasPos2(player);

        inv.setItem(SLOT_POS1, buildStateButton(
                Material.COMPASS,
                "Set the first corner",
                hasPos1,
                "Right click to set the position of the corner.",
                "Sneak + Right click to cancel.",
                GUI_CLAIM,
                ACTION_POS1
        ));

        inv.setItem(SLOT_POS2, buildStateButton(
                Material.COMPASS,
                "Set the second corner",
                hasPos2,
                "Right click to set the position of the corner.",
                "Sneak + Right click to cancel.",
                GUI_CLAIM,
                ACTION_POS2
        ));

        inv.setItem(SLOT_CONFIRM, buildStateButton(
                Material.RED_STAINED_GLASS,
                "Confirm plot creation",
                hasPos1 && hasPos2,
                "Click this to confirm claim creation.",
                "Both positions must be set to confirm creation.",
                GUI_CLAIM,
                ACTION_CONFIRM
        ));

        inv.setItem(SLOT_CANCEL, buildFixedButton(
                Material.RED_DYE,
                "Cancel",
                NamedTextColor.RED,
                "",
                "",
                GUI_CLAIM,
                ACTION_CANCEL
        ));
    }

    private ItemStack buildStateButton(Material baseMaterial, String name, boolean ok,
                                       String lore1, String lore2,
                                       String guiType, String action) {

        Material mat = baseMaterial;
        if (action.equals(ACTION_POS1) || action.equals(ACTION_POS2)) {
            mat = ok ? Material.RECOVERY_COMPASS : Material.COMPASS;
        }
        if (action.equals(ACTION_CONFIRM)) {
            mat = ok ? Material.GREEN_STAINED_GLASS : Material.REDSTONE_BLOCK;
        }

        NamedTextColor color = ok ? NamedTextColor.GREEN : NamedTextColor.RED;
        return buildButton(mat, name, color, lore1, lore2, guiType, action);
    }

    private ItemStack buildFixedButton(Material mat, String name, NamedTextColor color,
                                       String lore1, String lore2,
                                       String guiType, String action) {
        return buildButton(mat, name, color, lore1, lore2, guiType, action);
    }

    private ItemStack buildButton(Material mat, String name, NamedTextColor color,
                                  String lore1, String lore2,
                                  String guiType, String action) {
        ItemStack stack = new ItemStack(mat, 1);

        stack.editMeta(meta -> {
            meta.itemName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
            meta.itemName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));

            if (!lore1.isBlank() && !lore2.isBlank()) {
                meta.lore(List.of(
                        Component.text(lore1).color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                        Component.text(lore2).color(NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)
                ));
            } else if (!lore1.isBlank()) {
                meta.lore(List.of(
                        Component.text(lore1).color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)
                ));
            }

            meta.getPersistentDataContainer().set(gui_type, PersistentDataType.STRING, guiType);
            meta.getPersistentDataContainer().set(action_type, PersistentDataType.STRING, action);
        });

        return stack;
    }

    public static final class GuiHolder implements InventoryHolder {
        private final String type;
        public GuiHolder(String type) { this.type = type; }
        public String type() { return type; }

        @Override public @NotNull Inventory getInventory() {
            return Bukkit.createInventory(this, 9);
        }
    }
}
