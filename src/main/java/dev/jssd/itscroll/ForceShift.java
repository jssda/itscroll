package dev.jssd.itscroll;

/**
 * Lets the client event handler borrow Integrated Terminals' own
 * "shift + middle click" quick-move code path (which moves the incremental
 * amount - 1 by default - of the hovered stack into the player inventory)
 * without the player actually holding Shift.
 */
public final class ForceShift {
    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private ForceShift() {}

    public static void set(boolean value) {
        ACTIVE.set(value);
    }

    public static boolean isActive() {
        return ACTIVE.get();
    }
}
