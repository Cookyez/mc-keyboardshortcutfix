package com.cookyes.keyboardshortcutfix.mixin;

import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.client.input.KeyEvent;

/**
 * Fixes MC-121278: vanilla compares the raw GLFW keycode (physical QWERTY position)
 * in InputWithModifiers#isSelectAll/isCopy/isPaste/isCut. On AZERTY and other non-QWERTY
 * layouts that matches the wrong key (Ctrl+A does nothing, Ctrl+Q selects all).
 * <p>
 * Here we resolve the key through the OS keyboard layout instead, so the shortcut
 * triggers on the key that actually prints the expected character. When the layout
 * produces no printable Latin name for the key, we fall back to the vanilla
 * position-based check, so QWERTY behavior is unchanged.
 */
@Mixin(KeyEvent.class)
@SuppressWarnings("unused")
public abstract class KeyEventMixin {

    // @Unique is safe here: KeyEvent itself does not declare these methods,
    // they only exist as interface defaults on InputWithModifiers.
    @Unique
    public boolean isSelectAll() {
        return keyboardShortcutFix$isShortcut('A');
    }

    @Unique
    public boolean isCopy() {
        return keyboardShortcutFix$isShortcut('C');
    }

    @Unique
    public boolean isPaste() {
        return keyboardShortcutFix$isShortcut('V');
    }

    @Unique
    public boolean isCut() {
        return keyboardShortcutFix$isShortcut('X');
    }

    @Unique
    private boolean keyboardShortcutFix$isShortcut(char expected) {
        KeyEvent self = (KeyEvent) (Object) this;
        if (!self.hasControlDownWithQuirk() || self.hasShiftDown() || self.hasAltDown()) {
            return false;
        }
        String keyName = GLFW.glfwGetKeyName(self.key(), self.scancode());
        if (keyName != null && keyName.length() == 1) {
            return Character.toLowerCase(keyName.charAt(0)) == Character.toLowerCase(expected);
        }
        // No layout-specific printable name: keep vanilla position-based behavior.
        return self.input() == Character.toUpperCase(expected);
    }
}
