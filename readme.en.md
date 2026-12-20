# Upgrader

[Русский](readme.md) / **English**

**A coin upgrade wheel for Minecraft Bedrock.** Choose a bet, set your win chance, and spin the wheel.

<p align="center">
  <img src="img/img.png" alt="Coin upgrade wheel" width="560">
</p>

## Quick start

1. Install Upgrader, EconomyAPI, and FormConstructor on Nukkit-MOT, Lumi, or another MOT-compatible fork.
2. Start the server and accept the resource pack when you connect.
3. Run `/upgrader` in Survival or Adventure mode.

> In Creative mode, Bedrock opens the NPC editor, so the upgrader menu is unavailable.

## Configuration

The main settings are in `plugins/Upgrader/config.yml`.

```yaml
# Menu language. rus for Russian, eng for English.
language: "rus"

# Time between opening the menu, in seconds.
command-cooldown: 2

# Minimum and maximum bet.
min-bet: 10
max-bet: 1000000

# Preset bet amounts and available multipliers.
bets: [100, 1000, 5000, 10000, 50000]
multipliers: [1.2, 1.5, 2.0, 3.0, 6.0, 18.0]

# House edge as a percentage.
house-edge: 10

animation:
  # Duration of normal and fast spins, in seconds.
  spin-seconds: 5.6
  fast-spin-seconds: 1.2
  # Number of full turns made by the pointer.
  spin-turns: 2
```

An administrator can run `/upgrader reload` to apply the changes.

## Author

**SocialMoods** · [Telegram @socialmoods](https://t.me/socialmoods) · Discord `socialmoods`
