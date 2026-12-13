# Actions Fox's - Paper 1.21.11

Tame foxes with 1 sweet berry each. They follow you like dogs, pick up items, and fight with the weapon they hold.

## How to use
- Tame: Right-click any fox with SWEET BERRIES. Exactly 1 is consumed per fox.
- Give weapon: Right-click your tamed fox with an axe / sword / trident / mace in hand. It takes 1 of that item into its mouth.
- Fight: Hit any entity. All your foxes within 40 blocks target it.
- Damage: Fox deals the same damage a player would with that held weapon. Stone axe = 9 + Sharpness bonus. No weapon = 2 bite.
- No crit unless divebomb: Fox must be 2.5+ blocks above the victim, within 2.5 blocks horizontally, falling faster than -0.6 Y velocity. Then damage x1.5 + crit particles.
- Pickup: Fox with empty mouth picks up items. Fox with a weapon will not swap it for junk, only for a stronger weapon.
- Sit: Sneak + right-click your fox with empty hand, or /actionsfox sit. Stand with /actionsfox stand.
- Commands: /actionsfox <sit|stand|list|release|give|info> [player]  Alias: /fox

## Build
Push this folder to GitHub, go to Actions tab, run "Manual Jar Builder", download the jar artifact.
Or locally: mvn clean package -> target/Actions-Foxs-1.0.0.jar
Put jar in plugins/ and restart.
