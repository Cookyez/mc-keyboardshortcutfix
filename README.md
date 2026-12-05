# Keyboard Shortcut Fix

A small client-side NeoForge mod that fixes [MC-121278](https://bugs.mojang.com/browse/MC-121278):
on non-QWERTY keyboard layouts (AZERTY, etc.), where text-field shortcuts are bound to the physical
key position of a US keyboard instead of the character printed on the key. In practice, on
AZERTY, `Ctrl+A` does nothing and `Ctrl+Q` selects all; same for copy/paste/cut/undo positions.

## What it does

- Fixes vanilla text fields (chat, creative search, anvils, signs, command blocks, ...) and
  modded text fields that use the vanilla input helpers (JEI, AE2 terminals, ...).
- Behavior-neutral on QWERTY: key name and physical position coincide, so nothing changes.
- Falls back to the vanilla position-based check when the layout produces no printable Latin
  character for the key.
- Client-side only. No server component; safe to include pack-wide for mixed-layout players.

## Supported versions

- Minecraft 26.1.2 / NeoForge 26.1.2.71+
- Minecraft 1.21.1 / NeoForge 21.1.1+

## Available on

- [Curseforge](https://www.curseforge.com/minecraft/mc-mods/keyboard-shortcut-fix)
- [Modrinth](https://modrinth.com/mod/keyboard-shortcut-fix)

## License

[WTFPL](LICENSE) — do what the fuck you want to. The approach is ported from
[Universal Shortcuts](https://github.com/MDLC01/universal-shortcuts-mc), also WTFPL.
