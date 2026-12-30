package dev.jssd.itscroll.mixin;

import dev.jssd.itscroll.ForceShift;
import org.cyclops.cyclopscore.helper.MinecraftHelpers;
import org.cyclops.integratedterminals.core.terminalstorage.TerminalStorageTabIngredientComponentClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * While ForceShift is active (only during our Shift+scroll handler), make
 * TerminalStorageTabIngredientComponentClient#handleClick believe Shift is held,
 * so it picks the STORAGE_QUICK_MOVE_INCREMENTAL branch and sends the real packet.
 */
@Mixin(value = TerminalStorageTabIngredientComponentClient.class, priority = 1100)
public abstract class IngredientTabShiftMixin {

    @Redirect(
        method = "handleClick",
        at = @At(
            value = "INVOKE",
            target = "Lorg/cyclops/cyclopscore/helper/MinecraftHelpers;isShifted()Z"
        )
    )
    private boolean itscroll$forcedShift() {
        return ForceShift.isActive() || MinecraftHelpers.isShifted();
    }
}
