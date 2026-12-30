package dev.jssd.itscroll;

import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.cyclops.cyclopscore.client.gui.component.input.WidgetTextFieldExtended;
import org.cyclops.integratedterminals.client.gui.container.ContainerScreenTerminalStorage;
import org.cyclops.integratedterminals.core.terminalstorage.TerminalStorageTabIngredientComponentClient;
import org.cyclops.integratedterminals.core.terminalstorage.slot.TerminalStorageSlotIngredient;
import org.cyclops.integratedterminals.core.terminalstorage.slot.TerminalStorageSlotIngredientCraftingOption;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageBase;

import java.util.Optional;

/**
 * Shift + wheel-down over an item in the storage terminal grid = move 1 item into the player
 * inventory (AE2-style quick pull). Handled before the screen sees the scroll, so the grid
 * neither scrolls nor changes the "selected quantity".
 */
@EventBusSubscriber(modid = ITScrewTake.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void onMouseScrolled(ScreenEvent.MouseScrolled.Pre event) {
        if (!(event.getScreen() instanceof ContainerScreenTerminalStorage<?, ?> screen)) {
            return;
        }
        if (!Screen.hasShiftDown()) {
            return;
        }
        // Positive deltaY = wheel up; only wheel down pulls items out (matches AE2's direction).
        if (event.getScrollDeltaY() >= 0) {
            return;
        }
        ContainerTerminalStorageBase menu = ((ContainerScreenTerminalStorage) screen).getMenu();
        if (menu == null || !menu.getCarried().isEmpty()) {
            return;
        }
        Optional<?> tabOpt = screen.getSelectedClientTab();
        if (tabOpt.isEmpty() || !(tabOpt.get() instanceof TerminalStorageTabIngredientComponentClient tab)) {
            return;
        }
        if (tab.getActiveSlotId() >= 0) {
            // A stack is already selected: keep IT's normal scroll-to-adjust behaviour.
            return;
        }
        int slot = screen.getStorageSlotIndexAtPosition(event.getMouseX(), event.getMouseY());
        if (slot < 0) {
            return;
        }
        int channel = menu.getSelectedChannel();
        Optional<TerminalStorageSlotIngredient> slotObj = tab.getSlot(channel, slot);
        if (slotObj.isEmpty() || slotObj.get() instanceof TerminalStorageSlotIngredientCraftingOption) {
            return;
        }
        if (slotObj.get().getInstance() == null) {
            return;
        }

        boolean handled;
        ForceShift.set(true);
        try {
            // mouseButton 2 = middle click; with Shift this becomes STORAGE_QUICK_MOVE_INCREMENTAL
            // (incremental item quantity = 1 per notch by default).
            handled = tab.handleClick(menu, channel, slot, 2, false, true, -1, false);
        } finally {
            ForceShift.set(false);
        }
        if (handled) {
            // IT (and ID Terminal Tweaks) focus the search box by calling fieldSearch.setFocused(true)
            // directly, leaving Screen.focused == null - so both Screen.clearFocus() and
            // Screen.setFocused(null) were no-ops and the box kept taking typed characters
            // (IT's charTyped checks fieldSearch.isFocused()). Unfocus the widget itself.
            WidgetTextFieldExtended search = screen.getFieldSearch();
            if (search != null && search.isFocused()) {
                search.setFocused(false);
            }
            screen.setFocused((GuiEventListener) null);
            event.setCanceled(true);
        }
    }
}
