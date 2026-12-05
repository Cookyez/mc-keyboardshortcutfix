package com.cookyes.keyboardshortcutfix.mixin;

import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;

/**
 * Fixes MC-121278: vanilla compares the raw GLFW keycode (physical QWERTY position)
 * in text-field shortcut handling (Ctrl+A/C/V/X). On AZERTY and other non-QWERTY
 * layouts that matches the wrong key (Ctrl+A does nothing, Ctrl+Q selects all).
 * <p>
 * Here we resolve the key through the OS keyboard layout at the entry point
 * (KeyboardHandler#keyPress) and remap it to the QWERTY-equivalent keycode, so the
 * vanilla position-based checks trigger on the key that actually prints the expected
 * character. When the layout produces no printable Latin name for the key, the
 * original keycode is kept, so QWERTY behavior is unchanged.
 * <p>
 * The remap only applies while a text field (EditBox) is focused. Everywhere
 * else — gameplay, or screens like the inventory — the original keycode must
 * reach the key bindings untouched, otherwise Ctrl+letter would be rerouted to a
 * different key than the one the player bound (e.g. Ctrl+A failing to drop when
 * drop is bound to the key labeled A on AZERTY).
 */
@Mixin(KeyboardHandler.class)
@SuppressWarnings("unused")
public abstract class KeyEventMixin {

    @ModifyVariable(method = "keyPress", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int keyboardShortcutFix$remapKey(int key, long window, int origKey, int scancode, int action, int modifiers) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen == null || !(minecraft.screen.getFocused() instanceof EditBox)) {
            // Not editing text: leave the keycode alone so Ctrl+letter reaches key
            // bindings as the key the player actually bound.
            return key;
        }
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) == 0
                || (modifiers & (GLFW.GLFW_MOD_SHIFT | GLFW.GLFW_MOD_ALT)) != 0) {
            return key;
        }
        String keyName = GLFW.glfwGetKeyName(key, scancode);
        if (keyName == null || keyName.length() != 1) {
            return key;
        }
        char c = Character.toLowerCase(keyName.charAt(0));
        if (c >= 'a' && c <= 'z') {
            // Remap to the keycode of the printed letter, so position-based
            // vanilla checks fire on the labeled key, not the physical position.
            return GLFW.GLFW_KEY_A + (c - 'a');
        }
        return key;
    }
}
