package dev.jssd.itscroll;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

/**
 * Shift + mouse wheel over the Integrated Terminals storage grid takes one item per notch
 * straight into the player inventory, mirroring AE2's "scroll to pull from the network".
 */
@Mod(ITScrewTake.MODID)
public class ITScrewTake {
    public static final String MODID = "itscroll";

    public ITScrewTake(IEventBus modBus, ModContainer container) {
        // All behaviour lives in ClientEvents + IngredientTabShiftMixin.
    }
}
